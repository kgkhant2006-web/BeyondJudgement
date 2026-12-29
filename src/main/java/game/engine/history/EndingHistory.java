package game.engine.history;

import game.content.CaseDefinition;
import game.db.EndingStore;
import game.db.SaveStore;
import game.engine.GameState;
import game.engine.Story;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

/**
 * Which ending the player reached in each case. Works for every case in story/cases.json.
 * A later case reads earlier results with {@link #current} or {@link #flags}; nothing is guessed: a case closed
 * before this system existed has no record and therefore no ending flag.
 */
public final class EndingHistory {
    private EndingHistory() {}

    /** Save the ending that {@code st} leads to. {@code alt} is null for the true ending. */
    public static void record(int pid, CaseDefinition def, Story.AltEnding alt, GameState st) {
        if (def == null) return;
        if (st.runId == null || st.runId.isBlank()) st.runId = UUID.randomUUID().toString();
        String type = alt == null ? "true" : alt.type == null ? "incomplete" : alt.type;
        String id = alt == null ? "true" : alt.id == null ? type : alt.id;
        String title = alt == null ? def.endingHeadline : alt.headline;
        if (title == null || title.isBlank()) title = alt == null ? "Case Closed" : "Unfinished";
        EndingStore.add(pid, def.id, st.runId, id, title, type, !"wrong".equals(type));
    }

    /** All endings reached in one case, newest first (wrong deductions included). */
    public static List<CaseEndingRecord> history(int pid, String caseId) {
        List<CaseEndingRecord> out = new ArrayList<>();
        for (CaseEndingRecord r : EndingStore.all(pid)) if (r.caseId().equals(caseId)) out.add(r);
        return out;
    }

    /** The current ending of a case: the newest one that closed it. Empty when the ending is unknown. */
    public static Optional<CaseEndingRecord> current(int pid, String caseId) {
        return Optional.ofNullable(currentAll(EndingStore.all(pid)).get(caseId));
    }

    /** Current ending per case id, from records given newest first. */
    public static Map<String, CaseEndingRecord> currentAll(List<CaseEndingRecord> newestFirst) {
        Map<String, CaseEndingRecord> out = new LinkedHashMap<>();
        for (CaseEndingRecord r : newestFirst) if (r.completed()) out.putIfAbsent(r.caseId(), r);
        return out;
    }

    /**
     * Story flags for a later case: "closed:case4" for every closed case, plus "ending:case4:true" (the type)
     * and "ending_id:case4:true" when the ending is known. Add them to a GameState to use them in "when"/"if".
     */
    public static Set<String> flags(int pid) {
        Set<String> out = new LinkedHashSet<>();
        for (String code : SaveStore.solvedCases(pid)) out.add("closed:" + code);
        for (CaseEndingRecord r : currentAll(EndingStore.all(pid)).values()) {
            out.add("ending:" + r.caseId() + ":" + r.endingType());
            out.add("ending_id:" + r.caseId() + ":" + r.endingId());
        }
        return out;
    }
}
