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

        // Nothing is spoiled on a fresh case.
        GameState st = new GameState(); st.scene = "classroom";
        check(!idsFor(st, "scene", "classroom").contains("scene_after_puzzle"), "future scene hidden");
        check(!idsFor(st, "case", "classroom").contains("case_detective_recap"), "future conclusion hidden");
        check(!idsFor(st, "scene", "classroom").contains("scene_classroom_major"), "translator gate");
        st.notes.put("translator", false);                         // discovered, not read: still valid
        check(idsFor(st, "scene", "classroom").contains("scene_classroom_major"), "translator discovered unlocks board hint");
        check(!idsFor(st, "scene", "classroom").contains("scene_classroom_done"), "not done gate");
        st.flags.add("detective_board_done");
        check(idsFor(st, "scene", "classroom").contains("scene_classroom_done"), "done unlocks recap");
        check(!idsFor(st, "scene", "classroom").contains("scene_classroom_major"), "major hidden when done");

        // The final classroom (after_puzzle) advances through three separate hints:
        // letter -> board -> final confrontation. Later hints never appear early.
        GameState f = new GameState(); f.scene = "after_puzzle"; f.inventory.add("deutsch_letter");
        Set<String> f0 = idsFor(f, "scene", "after_puzzle");
        check(f0.contains("scene_after_puzzle_letter"), "final classroom: letter hint after receiving the letter");
        check(!f0.contains("scene_after_puzzle_board"), "final classroom: board hint hidden before translator note");
        check(!f0.contains("scene_after_puzzle"), "final classroom: final hint hidden before board");
        f.inventory.remove("deutsch_letter"); f.notes.put("translator", false);   // handed to Kaung, note unread
        Set<String> f1 = idsFor(f, "scene", "after_puzzle");
        check(!f1.contains("scene_after_puzzle_letter"), "final classroom: letter hint hidden after handing it over");
        check(f1.contains("scene_after_puzzle_board"), "final classroom: board hint after handing letter to Kaung");
        check(!f1.contains("scene_after_puzzle"), "final classroom: final hint still hidden before board done");
        f.flags.add("detective_board_done");
        Set<String> f2 = idsFor(f, "scene", "after_puzzle");
        check(!f2.contains("scene_after_puzzle_board"), "final classroom: board hint hidden after board done");
        check(f2.contains("scene_after_puzzle"), "final classroom: final hint appears after board done");

        check(HintSelector.available(st, "case1", "scene", "entrance").stream().noneMatch(h -> "scene_classroom".equals(h.id)), "scene scope matching");
        check(HintSelector.available(st, "case1", null, null).isEmpty(), "null scope safe");
        check(HintSelector.available(null, "case1", "scene", "classroom").isEmpty(), "null state safe");
        check(!HintSelector.safeEval(st, "a &"), "malformed conjunction rejected");
        check(!HintSelector.safeEval(st, "!"), "malformed negation rejected");
        check(!HintSelector.safeEval(st, "has_note:"), "malformed note rejected");
        check(!HintSelector.safeEval(st, "has:foo & ! & bar"), "malformed token rejected");
        check(!HintSelector.safeEval(st, "has_note:nothing & !has_note:nothing"), "unknown note evaluated without inventing it");
        check(HintSelector.safeEval(st, "!has_note:nothing"), "safe negated absent note");

        // Progressive revelation order + evidence conditions + no accidental investigation changes.
        GameState p = new GameState(); p.scene = "classroom";
        ProgressiveHint q1 = find(hints, "board_q1_how_kaung_got_knife");
        check(q1 != null, "Q1 exists");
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
        check(HintSelector.revealNext(p, q1), "all evidence unlocks final");
        check(HintSelector.revealed(p, q1) == q1.tiers.size(), "complete progress");
        check(!HintSelector.revealNext(p, q1), "no repeated final reveal");
        check(HintSelector.revealed(p, q1) == q1.tiers.size(), "no duplicate tier");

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
        check(questions.size() == 4, "four real board questions");
        for (game.ui.DetectiveBoardScreen.BoardQuestion q : questions) {
            String scope = game.ui.DetectiveBoardScreen.flagFor(q);
            ProgressiveHint matching = null;
            for (ProgressiveHint h : hints) if (scope.equals(h.scope)) { matching = h; break; }
            check(matching != null, "progressive hints for " + scope);
            if (matching != null) check(matching.tiers.size() >= 3, "progressive levels for " + scope);
            for (String note : q.requiredNoteIds) check(story.notes.containsKey(note), "real required note " + note + " in " + scope);
            check(!q.requiredNoteIds.contains("renderSlots") && !q.requiredNoteIds.contains("note"), "no placeholder ids");
        }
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
