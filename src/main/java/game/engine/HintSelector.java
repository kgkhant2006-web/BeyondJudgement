package game.engine;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/** Pure, null-safe filtering + progressive revelation logic. Never changes investigation state, only hint progress. */
public final class HintSelector {
    private HintSelector() {}

    public static List<ProgressiveHint> available(GameState st, String caseId, String scope, String currentScene) {
        if (st == null || caseId == null || scope == null) return List.of();
        String scene = currentScene == null ? st.scene : currentScene;
        List<ProgressiveHint> out = new ArrayList<>();
        Set<String> ids = new LinkedHashSet<>();
        for (ProgressiveHint h : HintCatalog.forCase(caseId)) {
            if (h == null || h.id == null || h.id.isBlank() || !ids.add(h.id)) continue;
            if (!scope.equals(h.scope)) continue;
            if ("scene".equals(scope)) {
                if (h.scene == null || h.scene.isBlank() || !sameScene(h.scene, scene)) continue;
            }
            if (!safeEval(st, h.when)) continue;
            out.add(h);
        }
        return out;
    }

    public static boolean baseAvailable(GameState st, ProgressiveHint h) {
        return st != null && h != null && h.id != null && !h.id.isBlank() && safeEval(st, h.when);
    }

    public static int revealed(GameState st, ProgressiveHint h) {
        if (st == null || h == null || h.id == null || h.tiers == null) return 0;
        int total = h.tiers.size();
        if (total == 0) return 0;
        Map<String, Integer> progress = st.hintProgress;
        if (progress == null) return 0;
        Integer value = progress.get(h.id);
        if (value == null) return 0;
        return Math.max(0, Math.min(total, value));
    }

    public static HintTier nextTier(GameState st, ProgressiveHint h) {
        int revealed = revealed(st, h);
        if (h == null || h.tiers == null || revealed >= h.tiers.size()) return null;
        HintTier tier = h.tiers.get(revealed);
        return tier == null ? null : tier;
    }

    public static boolean canRevealNext(GameState st, ProgressiveHint h) {
        HintTier next = nextTier(st, h);
        return next != null && safeEval(st, next.when);
    }

    /** Atomically reveal one more tier. No story flag, evidence, note, scene, or puzzle state is touched. */
    public static boolean revealNext(GameState st, ProgressiveHint h) {
        if (!baseAvailable(st, h) || !canRevealNext(st, h)) return false;
        if (st.hintProgress == null) st.hintProgress = new java.util.LinkedHashMap<>();
        int revealed = revealed(st, h);
        st.hintProgress.put(h.id, revealed + 1);
        return true;
    }

    public static boolean complete(GameState st, ProgressiveHint h) {
        return h != null && h.tiers != null && revealed(st, h) >= h.tiers.size();
    }

    /** Strict, read-only evaluation for hint conditions. Invalid/malformed conditions fail closed. */
    public static boolean safeEval(GameState st, String cond) {
        if (st == null) return false;
        if (cond == null || cond.isBlank()) return true;
        String[] parts = cond.split("&", -1);
        for (String part : parts) {
            String token = part.trim();
            if (token.isEmpty() || !validToken(token)) return false;
        }
        try { return st.eval(cond); } catch (RuntimeException e) { return false; }
    }

    /** Lit variants (e.g. yard_lit) are the same location as their base scene for hint selection. */
    private static boolean sameScene(String a, String b) {
        if (a == null || b == null) return false;
        return a.equals(b) || sceneKey(a).equals(sceneKey(b));
    }

    private static String sceneKey(String s) {
        return s.endsWith("_lit") ? s.substring(0, s.length() - 4) : s;
    }

    private static boolean validToken(String token) {
        String body = token.startsWith("!") ? token.substring(1).trim() : token;
        // `eval` trims after !. Keep accepted syntax intentionally identical, but reject empty targets.
        if (body.isEmpty()) return false;
        if (body.startsWith("has_note:")) return validName(body.substring(9));
        if (body.startsWith("has:")) return validName(body.substring(4));
        return validName(body);
    }

    private static boolean validName(String name) {
        return name != null && !name.isBlank() && name.trim().equals(name)
                && name.chars().allMatch(c -> Character.isLetterOrDigit(c) || c == '_' || c == '.' || c == '-');
    }
}
