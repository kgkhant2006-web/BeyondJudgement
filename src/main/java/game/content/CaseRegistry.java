package game.content;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;

import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Loads story/cases.json once. All case-aware code reads from here instead of hardcoding case1. */
public final class CaseRegistry {
    private static CaseRegistry instance;

    private final List<CaseDefinition> all;
    private final Map<String, CaseDefinition> byId;
    private final Map<Integer, CaseDefinition> byNumber;

    private CaseRegistry(List<CaseDefinition> all) {
        this.all = all;
        this.byId = new LinkedHashMap<>();
        this.byNumber = new LinkedHashMap<>();
        for (CaseDefinition c : all) {
            if (c.id == null || c.id.isBlank() || c.number <= 0) continue;
            c.id = c.id.trim();
            byId.putIfAbsent(c.id, c);
            byNumber.putIfAbsent(c.number, c);
        }
    }

    public static synchronized CaseRegistry get() {
        if (instance == null) instance = new CaseRegistry(load());
        return instance;
    }

    private static List<CaseDefinition> load() {
        try (InputStream in = CaseRegistry.class.getResourceAsStream("/story/cases.json")) {
            if (in == null) return new ArrayList<>();
            List<CaseDefinition> list = new Gson().fromJson(new InputStreamReader(in, StandardCharsets.UTF_8),
                    new TypeToken<List<CaseDefinition>>() {}.getType());
            if (list == null) list = new ArrayList<>();
            list.removeIf(c -> c == null || c.id == null || c.id.isBlank() || c.number <= 0);
            list.sort(Comparator.comparingInt(c -> c.number));
            return list;
        } catch (Exception e) {
            System.err.println("[CaseRegistry] cannot load story/cases.json: " + e.getMessage());
            return new ArrayList<>();
        }
    }

    public List<CaseDefinition> all() { return List.copyOf(all); }

    public CaseDefinition byId(String id) { return id == null ? null : byId.get(id); }

    public CaseDefinition byNumber(int number) { return byNumber.get(number); }

    /** Default playable case (case1) for legacy callers. */
    public static CaseDefinition defaultCase() {
        CaseRegistry r = get();
        CaseDefinition c = r.byId("case1");
        if (c != null) return c;
        return r.all.isEmpty() ? null : r.all.get(0);
    }
}
