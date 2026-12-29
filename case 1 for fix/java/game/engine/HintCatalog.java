package game.engine;

import com.google.gson.Gson;

import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

/** Loads optional per-case progressive hints. Missing, malformed, or incomplete data simply disables those hints. */
public final class HintCatalog {
    private static final Gson GSON = new Gson();
    private static final Map<String, List<ProgressiveHint>> CACHE = new ConcurrentHashMap<>();

    private HintCatalog() {}

    public static List<ProgressiveHint> forCase(String caseId) {
        if (caseId == null || !caseId.matches("[A-Za-z0-9_-]+")) return List.of();
        return CACHE.computeIfAbsent(caseId, HintCatalog::readResource);
    }

    public static List<ProgressiveHint> load(InputStream in) {
        if (in == null) return List.of();
        try (InputStreamReader reader = new InputStreamReader(in, StandardCharsets.UTF_8)) {
            ProgressiveHint[] raw = GSON.fromJson(reader, ProgressiveHint[].class);
            return sanitize(rawList(raw));
        } catch (Exception e) {
            return List.of();
        }
    }

    private static List<ProgressiveHint> rawList(ProgressiveHint[] raw) {
        List<ProgressiveHint> out = new ArrayList<>();
        if (raw != null) Collections.addAll(out, raw);   // Gson may legally produce null array entries
        return out;
    }

    private static List<ProgressiveHint> readResource(String caseId) {
        try (InputStream in = HintCatalog.class.getResourceAsStream("/hints/" + caseId + ".json")) {
            if (in == null) return List.of();
            try (InputStreamReader reader = new InputStreamReader(in, StandardCharsets.UTF_8)) {
                ProgressiveHint[] raw = GSON.fromJson(reader, ProgressiveHint[].class);
                return sanitize(rawList(raw));
            }
        } catch (Exception e) {
            return List.of();
        }
    }

    public static List<ProgressiveHint> sanitize(List<ProgressiveHint> raw) {
        if (raw == null || raw.isEmpty()) return List.of();
        Map<String, ProgressiveHint> unique = new LinkedHashMap<>();
        for (ProgressiveHint h : raw) {
            if (h == null || h.id == null || h.id.isBlank() || unique.containsKey(h.id)) continue;
            ProgressiveHint clean = new ProgressiveHint();
            clean.id = h.id.trim();
            clean.title = safeText(h.title);
            clean.scene = h.scene == null ? "" : h.scene.trim();
            clean.scope = h.scope == null || h.scope.isBlank() ? "scene" : h.scope.trim();
            clean.when = h.when == null ? "" : h.when.trim();
            clean.tiers = new ArrayList<>();
            if (h.tiers != null) {
                Set<String> seenTierTexts = new LinkedHashSet<>();
                for (HintTier tier : h.tiers) {
                    if (tier == null) continue;
                    Text text = safeText(tier.text);
                    if (!hasText(text)) continue;
                    String fingerprint = (text.my == null ? "" : text.my) + "\u0000"
                            + (text.en == null ? "" : text.en) + "\u0000" + (text.ja == null ? "" : text.ja);
                    if (!seenTierTexts.add(fingerprint)) continue;   // no duplicated revelations inside one hint
                    HintTier copy = new HintTier();
                    copy.level = clean.tiers.size() + 1;
                    copy.text = text;
                    copy.when = tier.when == null ? "" : tier.when.trim();
                    copy.locked = safeText(tier.locked);
                    clean.tiers.add(copy);
                }
            }
            if (clean.tiers.isEmpty()) continue;
            unique.put(clean.id, clean);
        }
        return Collections.unmodifiableList(new ArrayList<>(unique.values()));
    }

    private static Text safeText(Text t) {
        Text out = new Text();
        if (t != null) { out.my = t.my; out.en = t.en; out.ja = t.ja; }
        return out;
    }

    private static boolean hasText(Text t) {
        return nonBlank(t.my) || nonBlank(t.en) || nonBlank(t.ja);
    }

    private static boolean nonBlank(String s) { return s != null && !s.isBlank(); }
}
