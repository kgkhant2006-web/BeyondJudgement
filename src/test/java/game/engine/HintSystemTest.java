package game.engine;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/** Headless checks for progressive, spoiler-safe, three-language hints. */
public final class HintSystemTest {
    private static int checks;
    private static final List<String> FAILURES = new ArrayList<>();

    public static void main(String[] args) throws Exception {
        Story story;
        try (InputStream in = HintSystemTest.class.getResourceAsStream("/story/case1.json")) {
            check(in != null, "case1 story exists"); story = Story.load(in);
        }
        List<ProgressiveHint> hints = HintCatalog.forCase("case1");
        check(!hints.isEmpty(), "case1 progressive hints loaded");
        check(HintCatalog.forCase("missing_case").isEmpty(), "missing case safe");
        check(HintCatalog.forCase("../case1").isEmpty(), "case id path traversal rejected");
        check(HintCatalog.forCase(null).isEmpty(), "null case safe");
        check(HintCatalog.load(new ByteArrayInputStream("{not-json".getBytes(StandardCharsets.UTF_8))).isEmpty(), "malformed JSON safe");
        check(HintCatalog.load(new ByteArrayInputStream("[null, {\"id\":\"x\"}, {}]".getBytes(StandardCharsets.UTF_8))).isEmpty(), "incomplete entries skipped");
        check(HintCatalog.load(null).isEmpty(), "null stream safe");
        check(HintCatalog.sanitize(null).isEmpty(), "null list safe");

        Set<String> ids = new HashSet<>();
        Set<String> allRenderedText = new HashSet<>();
        Set<String> scenes = new HashSet<>();
        for (ProgressiveHint h : hints) {
            check(h.id != null && !h.id.isBlank(), "nonblank id");
            check(ids.add(h.id), "duplicate hint id " + h.id);
            check(h.tiers != null && !h.tiers.isEmpty(), "tiers present " + h.id);
            check(h.scope != null && !h.scope.isBlank(), "scope " + h.id);
            check(validCondition(h.when), "valid base condition " + h.id + ": " + h.when);
            check(h.title != null && nonBlank(h.title.my) && nonBlank(h.title.en) && nonBlank(h.title.ja),
                    "trilingual title " + h.id);
            if ("scene".equals(h.scope)) scenes.add(h.scene);
            int expectedLevel = 1;
            for (HintTier tier : h.tiers) {
                check(tier.level == expectedLevel++, "contiguous levels " + h.id);
                check(tier.text != null, "text object " + h.id);
                check(tier.text != null && nonBlank(tier.text.my), "Burmese tier " + h.id);
                check(tier.text != null && nonBlank(tier.text.en), "English tier " + h.id);
                check(tier.text != null && nonBlank(tier.text.ja), "Japanese tier " + h.id);
                check(validCondition(tier.when), "valid tier condition " + h.id + ": " + tier.when);
                if (tier.locked != null && (nonBlank(tier.locked.my) || nonBlank(tier.locked.en) || nonBlank(tier.locked.ja))) {
                    check(nonBlank(tier.locked.my) && nonBlank(tier.locked.en) && nonBlank(tier.locked.ja), "trilingual locked reason " + h.id);
                }
                check(allRenderedText.add(tier.text.en.trim()), "duplicate hint content " + h.id + ": " + tier.text.en);
                check(tier.text.get("my").equals(tier.text.my == null ? "" : tier.text.my) || nonBlank(tier.text.get("my")), "Myanmar rendering " + h.id);
            }
        }
        check(scenes.containsAll(story.scenes.keySet()), "every actual scene has hints; missing=" + difference(story.scenes.keySet(), scenes));
        check(story.scenes.keySet().containsAll(scenes), "no invented scenes; extra=" + difference(scenes, story.scenes.keySet()));

        // Scene hints are scoped to their own room; case and puzzle hints use their own scopes.
        GameState st = new GameState(); st.scene = "classroom";
        Set<String> classroomHints = idsFor(st, "scene", "classroom");
        check(classroomHints.contains("scene_classroom"), "classroom scene hint available");
        check(!classroomHints.contains("scene_bag_view"), "other scene hints hidden");
        check(!classroomHints.contains("scene_entrance"), "entrance hint hidden in classroom");
        check(idsFor(st, "case", "classroom").contains("case_overview"), "case overview hint available");
        check(idsFor(st, "puzzle_phonelock", "classroom").contains("puzzle_phonelock"), "phone lock puzzle hint available");
        check(idsFor(st, "puzzle_timeline", "classroom").contains("puzzle_timeline"), "timeline puzzle hint available");
        check(!idsFor(st, "puzzle_timeline", "classroom").contains("puzzle_phonelock"), "puzzle scopes stay separate");
        check(idsFor(st, "puzzle_key", "classroom").contains("puzzle_key_overview"), "key puzzle hint available");
        check(idsFor(st, "puzzle_ascii", "classroom").contains("puzzle_ascii_overview"), "ascii puzzle hint available");
        check(idsFor(st, "puzzle_plan", "classroom").contains("puzzle_plan_overview"), "plan puzzle hint available");

        check(HintSelector.available(st, "case1", "scene", "entrance").stream().noneMatch(h -> "scene_classroom".equals(h.id)), "scene scope matching");
        check(HintSelector.available(st, "case1", null, null).isEmpty(), "null scope safe");
        check(HintSelector.available(null, "case1", "scene", "classroom").isEmpty(), "null state safe");
        check(!HintSelector.safeEval(st, "a &"), "malformed conjunction rejected");
        check(!HintSelector.safeEval(st, "!"), "malformed negation rejected");
        check(!HintSelector.safeEval(st, "has_note:"), "malformed note rejected");
        check(!HintSelector.safeEval(st, "has:foo & ! & bar"), "malformed token rejected");
        check(!HintSelector.safeEval(st, "has_note:nothing & !has_note:nothing"), "unknown note evaluated without inventing it");
        check(HintSelector.safeEval(st, "!has_note:nothing"), "safe negated absent note");

        // Progressive revelation order + tier conditions + no accidental investigation changes.
        GameState p = new GameState(); p.scene = "classroom";
        ProgressiveHint q1 = syntheticGatedHint();
        check(HintSelector.revealed(p, q1) == 0, "fresh progress");
        check(HintSelector.canRevealNext(p, q1), "first level available");
        check(HintSelector.revealNext(p, q1), "first level reveal");
        check(!HintSelector.canRevealNext(p, q1), "second needs n_knife");
        check(!HintSelector.revealNext(p, q1), "blocked level doesn't advance");
        check(HintSelector.revealed(p, q1) == 1, "no duplicate reveal");
        p.notes.put("n_knife", true);
        check(HintSelector.revealNext(p, q1), "n_knife unlocks second");
        check(!HintSelector.revealNext(p, q1), "third needs n_other");
        p.notes.put("n_other", true);
        check(HintSelector.revealNext(p, q1), "n_other unlocks third");
        check(HintSelector.revealed(p, q1) == q1.tiers.size(), "complete progress");
        check(!HintSelector.revealNext(p, q1), "no repeated final reveal");
        check(HintSelector.revealed(p, q1) == q1.tiers.size(), "no duplicate tier");

        // A real puzzle hint reveals its tiers in order.
        ProgressiveHint realPuzzle = find(hints, "puzzle_phonelock");
        check(realPuzzle != null, "phone lock hint exists");
        GameState pp = new GameState();
        int tierCount = realPuzzle == null ? 0 : realPuzzle.tiers.size();
        for (int i = 0; i < tierCount; i++) check(HintSelector.revealNext(pp, realPuzzle), "real hint tier " + (i + 1));
        check(realPuzzle != null && HintSelector.revealed(pp, realPuzzle) == tierCount, "real hint fully revealed");
        check(realPuzzle != null && !HintSelector.revealNext(pp, realPuzzle), "real hint stops at final tier");

        Set<String> flagsBefore = new HashSet<>(p.flags), inventoryBefore = new HashSet<>(p.inventory);
        MapSnapshot notesBefore = new MapSnapshot(p.notes);
        int hintsUsedBefore = p.hintsUsed;
        p.hintsUsed = hintsUsedBefore; // panel-open accounting belongs to UI, not HintSelector
        ProgressiveHint sceneHint = find(hints, "scene_entrance");
        p.scene = "entrance";
        Set<String> progressBefore = new HashSet<>(p.hintProgress.keySet());
        check(HintSelector.revealNext(p, sceneHint), "scene hint reveal");
        check(p.flags.equals(flagsBefore), "flags unchanged");
        check(p.inventory.equals(inventoryBefore), "inventory unchanged");
        check(p.notes.equals(notesBefore.notes), "notes unchanged");
        check(p.hintsUsed == hintsUsedBefore, "hintsUsed unchanged by selector");
        check(p.hintProgress.keySet().containsAll(progressBefore), "existing progress retained");
        check(p.hintProgress.size() == progressBefore.size() + 1, "only hint progress changed");

        p.hintProgress.put("clamped", -50); check(HintSelector.revealed(p, withId("clamped")) == 0, "negative clamped");
        p.hintProgress.put("clamped", 50); check(HintSelector.revealed(p, withId("clamped")) == 0, "empty hint safe");
        ProgressiveHint realClamped = sceneHint; p.hintProgress.put(realClamped.id, -4); check(HintSelector.revealed(p, realClamped) == 0, "negative saved value clamped");
        p.hintProgress.put(realClamped.id, 999); check(HintSelector.revealed(p, realClamped) == realClamped.tiers.size(), "oversize value clamped");
        p.hintProgress.put(realClamped.id, null); check(HintSelector.revealed(p, realClamped) == 0, "null saved value safe");

        // Save/load and backward compatibility.
        GameState saved = new GameState(); saved.hintProgress.put("scene_entrance", 1); saved.hintProgress.put("old_removed_hint", 3); saved.hintsUsed = 4;
        GameState loaded = GameState.fromJson(saved.toJson());
        check(loaded.hintProgress.get("scene_entrance") == 1, "hint progress persisted");
        check(loaded.hintProgress.get("old_removed_hint") == 3, "unknown saved ids don't break loading");
        check(loaded.hintsUsed == 4, "hintsUsed persisted");
        GameState legacy = GameState.fromJson("{\"flags\":[\"x\"],\"notes\":{\"n\":true}}");
        check(legacy.hintProgress != null && legacy.hintProgress.isEmpty(), "legacy save receives empty progress");
        check(legacy.flags.contains("x") && Boolean.TRUE.equals(legacy.notes.get("n")), "legacy state retained");
        check(GameState.fromJson("{broken").hintProgress.isEmpty(), "corrupt save safe");
        check(GameState.fromJson("").hintProgress.isEmpty(), "empty save safe");
        check(GameState.fromJson("null").hintProgress.isEmpty(), "null save safe");
        GameState nulls = GameState.fromJson("{\"hintProgress\":{\"a\":null,\"\":1,\"b\":-3,\"c\":2}}");
        check(!nulls.hintProgress.containsKey("a") || nulls.hintProgress.get("a") == 0, "null progress safe");
        check(!nulls.hintProgress.containsKey(""), "blank progress ids removed");
        check(nulls.hintProgress.getOrDefault("b", 0) == 0, "negative progress normalized");
        check(nulls.hintProgress.getOrDefault("c", 0) == 2, "valid progress retained");

        // Actual Detective Board questions are wired to matching scopes + real notes + progressive hints.
        checkBoardAgainstRealBoard(story, hints);

        if (!FAILURES.isEmpty()) {
            for (String failure : FAILURES) System.err.println("FAIL: " + failure);
            throw new AssertionError(FAILURES.size() + " hint check(s) failed");
        }
        System.out.println("ALL HINT CHECKS PASSED: " + checks + " checks, " + hints.size() + " hints");
    }

    private static void checkBoardAgainstRealBoard(Story story, List<ProgressiveHint> hints) {
        List<game.ui.DetectiveBoardScreen.BoardQuestion> questions = game.ui.DetectiveBoardScreen.questionList();
        check(questions.size() == 5, "five real board questions");
        for (game.ui.DetectiveBoardScreen.BoardQuestion q : questions) {
            String scope = game.ui.DetectiveBoardScreen.flagFor(q);
            ProgressiveHint matching = null;
            for (ProgressiveHint h : hints) if (scope.equals(h.scope)) { matching = h; break; }
            check(matching != null, "progressive hints for " + scope);
            if (matching != null) check(matching.tiers.size() >= 2, "progressive levels for " + scope);
            for (String note : q.requiredNoteIds) check(story.notes.containsKey(note), "real required note " + note + " in " + scope);
            check(!q.requiredNoteIds.contains("renderSlots") && !q.requiredNoteIds.contains("note"), "no placeholder ids");
        }
    }

    private static ProgressiveHint syntheticGatedHint() {
        ProgressiveHint h = new ProgressiveHint();
        h.id = "synthetic_gated";
        h.scope = "case";
        h.tiers = new ArrayList<>();
        h.tiers.add(tier(1, ""));
        h.tiers.add(tier(2, "has_note:n_knife"));
        h.tiers.add(tier(3, "has_note:n_knife & has_note:n_other"));
        return h;
    }

    private static HintTier tier(int level, String when) {
        HintTier t = new HintTier();
        t.level = level;
        t.when = when;
        t.text = new Text();
        t.text.en = "tier " + level;
        return t;
    }

    private static Set<String> idsFor(GameState st, String scope, String scene) {
        Set<String> ids = new HashSet<>();
        for (ProgressiveHint h : HintSelector.available(st, "case1", scope, scene)) ids.add(h.id);
        return ids;
    }
    private static ProgressiveHint find(List<ProgressiveHint> hints, String id) {
        for (ProgressiveHint h : hints) if (h.id.equals(id)) return h; return null;
    }
    private static ProgressiveHint withId(String id) { ProgressiveHint h=new ProgressiveHint(); h.id=id; h.tiers=List.of(); return h; }
    private static Set<String> difference(Set<String> a, Set<String> b) { Set<String> out=new HashSet<>(a); out.removeAll(b); return out; }
    private static boolean nonBlank(String s) { return s != null && !s.isBlank(); }

    private static boolean validCondition(String cond) {
        if (cond == null || cond.isBlank()) return true;
        for (String raw : cond.split("&", -1)) {
            String token=raw.trim(); if (token.isEmpty()) return false;
            String body=token.startsWith("!") ? token.substring(1).trim() : token;
            if (body.isEmpty()) return false;
            if (body.startsWith("has_note:")) { if (body.substring(9).isEmpty()) return false; }
            else if (body.startsWith("has:")) { if (body.substring(4).isEmpty()) return false; }
        }
        return true;
    }

    private static void check(boolean ok, String message) {
        checks++;
        if (!ok) FAILURES.add(message);
    }

    private record MapSnapshot(java.util.Map<String,Boolean> notes) { }
}
