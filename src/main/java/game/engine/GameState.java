package game.engine;

import com.google.gson.Gson;
import com.google.gson.JsonElement;
import com.google.gson.JsonParser;

import java.util.*;

/** Everything that is saved: flags, inventory, notebook, current scene and the way back. */
public final class GameState {
    public Set<String> flags = new LinkedHashSet<>();
    public Set<String> inventory = new LinkedHashSet<>();
    public Map<String, Boolean> notes = new LinkedHashMap<>();   // note id -> already read?
    public List<String> history = new ArrayList<>();
    public Set<String> visited = new LinkedHashSet<>();
    /** Interview options the player already asked, as "menu:index". */
    public Set<String> asked = new LinkedHashSet<>();
    public Set<String> used = new LinkedHashSet<>();            // items already used: hidden from the item bar, still listed in the notebook
    /** Unfinished puzzle layouts, keyed by puzzle id; saved with the game. */
    public Map<String, String> puzzleState = new LinkedHashMap<>();
    public String scene;
    /** Identifies this playthrough, so its ending is recorded only once. */
    public String runId = UUID.randomUUID().toString();
    public long playSeconds;
    /** How many times a hint was actually revealed (opening the hint menu does not count). */
    public int hintsUsed;
    /** Progressive hints already revealed, keyed by stable hint id; value = number of revealed tiers. */
    public Map<String, Integer> hintProgress = new LinkedHashMap<>();
    /** First-attempt outcome for each deduction-board question in this playthrough. */
    public Map<String, BoardQuestionStat> boardQuestionStats = new LinkedHashMap<>();
    /** True once this playthrough's board completion was sent to the career tracker. */
    public boolean boardCompletionRecorded;

    /**
     * A board question's required placement count, whether its very first evaluation was correct,
     * how many complete submissions were made, how many were wrong rounds, whether it was eventually
     * solved and notes ruled out for this question.
     */
    public static final class BoardQuestionStat {
        public int requiredPlacements;
        public boolean firstAttemptCorrect;
        public int attempts;
        public int wrongRounds;
        public boolean solved;
        /** 0 in saves from before wrong-round tracking; 2 once recorded by the current scoring rules. */
        public int scoringVersion;
        public List<String> ruledOutNotes = new ArrayList<>();
        public BoardQuestionStat() { }
        public BoardQuestionStat(int requiredPlacements, boolean firstAttemptCorrect) {
            this.requiredPlacements = Math.max(0, requiredPlacements);
            this.firstAttemptCorrect = firstAttemptCorrect;
            this.attempts = 1;
            this.wrongRounds = firstAttemptCorrect ? 0 : 1;
            this.solved = firstAttemptCorrect;
            this.scoringVersion = 2;
        }
    }

    /** Opening the hint menu costs nothing; this remains for source compatibility only. */
    public void recordHintOpen() {
        // Intentionally does not increment hintsUsed. Hints count only when a hint is revealed.
    }

    /** Record one hint tier actually revealed by the player. */
    public void recordHintActivation() {
        if (hintsUsed < 0) hintsUsed = 0;
        hintsUsed++;
    }

    /** Record one complete board submission. Retries never overwrite firstAttemptCorrect. */
    public void recordBoardAttempt(String questionId, int requiredPlacements, boolean correct) {
        recordBoardSubmission(questionId, requiredPlacements, correct);
    }

    /**
     * Record one complete submission for a question. The first submission still decides
     * first-attempt accuracy (for display/achievements); every complete submission increments
     * the attempt count, a wrong one adds a wrong round, and a correct one marks it solved.
     */
    public void recordBoardSubmission(String questionId, int requiredPlacements, boolean correct) {
        if (questionId == null || questionId.isBlank()) return;
        if (boardQuestionStats == null) boardQuestionStats = new LinkedHashMap<>();
        int required = Math.max(0, requiredPlacements);
        BoardQuestionStat stat = boardQuestionStats.get(questionId);
        if (stat == null) {
            boardQuestionStats.put(questionId, new BoardQuestionStat(required, correct));
            return;
        }
        stat.scoringVersion = 2;
        if (required > stat.requiredPlacements) stat.requiredPlacements = required;
        stat.attempts = Math.max(0, stat.attempts) + 1;
        if (correct) stat.solved = true;
        else stat.wrongRounds = Math.max(0, stat.wrongRounds) + 1;
    }

    /** How many complete submissions have been recorded for a board question. */
    public int boardAttempts(String questionId) {
        if (questionId == null || boardQuestionStats == null) return 0;
        BoardQuestionStat stat = boardQuestionStats.get(questionId);
        return stat == null ? 0 : Math.max(0, stat.attempts);
    }

    /** How many wrong complete rounds have been recorded for a board question. */
    public int boardWrongRounds(String questionId) {
        if (questionId == null || boardQuestionStats == null) return 0;
        BoardQuestionStat stat = boardQuestionStats.get(questionId);
        return stat == null ? 0 : Math.max(0, stat.wrongRounds);
    }

    /** Whether a board question has eventually been solved in this playthrough. */
    public boolean boardSolved(String questionId) {
        if (questionId == null || boardQuestionStats == null) return false;
        BoardQuestionStat stat = boardQuestionStats.get(questionId);
        return stat != null && stat.solved;
    }

    /** Notes already ruled out for one board question (never used to block other questions). */
    public List<String> boardRuledOut(String questionId) {
        if (questionId == null || boardQuestionStats == null) return List.of();
        BoardQuestionStat stat = boardQuestionStats.get(questionId);
        if (stat == null || stat.ruledOutNotes == null || stat.ruledOutNotes.isEmpty()) return List.of();
        return List.copyOf(stat.ruledOutNotes);
    }

    /** Persist additional notes ruled out for one board question. */
    public void recordBoardRuledOut(String questionId, Collection<String> noteIds) {
        if (questionId == null || questionId.isBlank() || noteIds == null || noteIds.isEmpty()) return;
        if (boardQuestionStats == null) boardQuestionStats = new LinkedHashMap<>();
        BoardQuestionStat stat = boardQuestionStats.get(questionId);
        if (stat == null) return;
        if (stat.ruledOutNotes == null) stat.ruledOutNotes = new ArrayList<>();
        LinkedHashSet<String> merged = new LinkedHashSet<>(stat.ruledOutNotes);
        for (String id : noteIds) {
            if (id != null && !id.isBlank()) merged.add(id);
        }
        stat.ruledOutNotes = new ArrayList<>(merged);
    }

    /** Clear the temporary ruled-out notes once the question has been passed. */
    public void clearBoardRuledOut(String questionId) {
        if (questionId == null || boardQuestionStats == null) return;
        BoardQuestionStat stat = boardQuestionStats.get(questionId);
        if (stat != null) {
            if (stat.ruledOutNotes == null) stat.ruledOutNotes = new ArrayList<>();
            else stat.ruledOutNotes.clear();
        }
    }

    /** Items shown in the bar on screen: owned and not used up yet. */
    public java.util.List<String> bar() {
        java.util.List<String> out = new ArrayList<>();
        for (String i : inventory) if (!used.contains(i)) out.add(i);
        return out;
    }

    public boolean has(String item) { return inventory.contains(item); }
    public boolean hasNote(String id) { return notes.containsKey(id); }

    /** Conditions: "a & !b & has:item & has_note:id". Empty = true. */
    public boolean eval(String cond) {
        if (cond == null || cond.isBlank()) return true;
        for (String part : cond.split("&")) {
            String t = part.trim();
            if (t.isEmpty()) continue;
            boolean neg = t.startsWith("!");
            if (neg) t = t.substring(1).trim();
            boolean v;
            if (t.startsWith("has:")) v = inventory.contains(t.substring(4));
            else if (t.startsWith("has_note:")) v = notes.containsKey(t.substring(9));
            else v = flags.contains(t);
            if (v == neg) return false;
        }
        return true;
    }

    /** Move to a scene. Going to a scene that is already on the way back simply goes back to it. */
    public void moveTo(String id) {
        if (id.equals(scene)) return;
        int i = history.indexOf(id);
        if (i >= 0) {
            while (history.size() > i) history.remove(history.size() - 1);
        } else if (scene != null) {
            history.add(scene);
        }
        scene = id;
    }

    public String back() {
        if (history.isEmpty()) return null;
        scene = history.remove(history.size() - 1);
        return scene;
    }

    public int unreadNotes() {
        int n = 0;
        for (boolean seen : notes.values()) if (!seen) n++;
        return n;
    }

    public String toJson() { return new Gson().toJson(this); }

    /**
     * Strict parser for saved-game data: returns null when the text is blank, corrupt, or not a JSON
     * object, instead of silently replacing it with an empty state. Use this when loading a save slot
     * so a damaged save can be reported/cleared rather than mistaken for a fresh game.
     */
    public static GameState tryFromJson(String json) {
        if (json == null || json.isBlank()) return null;
        try {
            JsonElement parsed = JsonParser.parseString(json);
            if (parsed == null || !parsed.isJsonObject()) return null;
            GameState g = new Gson().fromJson(parsed, GameState.class);
            return g == null ? null : normalize(g);
        } catch (Exception e) {
            return null;
        }
    }

    /** Lenient parser kept for backwards compatibility: corrupt/blank input yields an empty state. */
    public static GameState fromJson(String json) {
        try {
            if (json == null || json.isBlank()) return new GameState();
            GameState g = new Gson().fromJson(json, GameState.class);
            return g == null ? new GameState() : normalize(g);
        } catch (Exception e) {
            return new GameState();
        }
    }

    private static GameState normalize(GameState g) {
        {
            if (g.runId == null || g.runId.isBlank()) g.runId = UUID.randomUUID().toString();
            if (g.flags == null) g.flags = new LinkedHashSet<>();
            if (g.inventory == null) g.inventory = new LinkedHashSet<>();
            if (g.notes == null) g.notes = new LinkedHashMap<>();
            if (g.history == null) g.history = new ArrayList<>();
            if (g.visited == null) g.visited = new LinkedHashSet<>();
            if (g.asked == null) g.asked = new LinkedHashSet<>();
            if (g.used == null) g.used = new LinkedHashSet<>();
            if (g.puzzleState == null) g.puzzleState = new LinkedHashMap<>();
            if (g.hintProgress == null) g.hintProgress = new LinkedHashMap<>();
            else {
                Map<String, Integer> cleanHints = new LinkedHashMap<>();
                for (Map.Entry<String, Integer> e : g.hintProgress.entrySet()) {
                    if (e.getKey() == null || e.getKey().isBlank()) continue;
                    int revealed = e.getValue() == null ? 0 : Math.max(0, e.getValue());
                    cleanHints.put(e.getKey(), revealed);
                }
                g.hintProgress = cleanHints;
            }
            if (g.boardQuestionStats == null) g.boardQuestionStats = new LinkedHashMap<>();
            else {
                Map<String, BoardQuestionStat> cleanBoard = new LinkedHashMap<>();
                for (Map.Entry<String, BoardQuestionStat> e : g.boardQuestionStats.entrySet()) {
                    if (e.getKey() == null || e.getKey().isBlank() || e.getValue() == null) continue;
                    BoardQuestionStat s = e.getValue();
                    BoardQuestionStat clean = new BoardQuestionStat();
                    clean.requiredPlacements = Math.max(0, s.requiredPlacements);
                    clean.firstAttemptCorrect = s.firstAttemptCorrect;
                    clean.attempts = Math.max(1, s.attempts);
                    if (s.scoringVersion >= 2) {
                        clean.solved = s.solved;
                        clean.wrongRounds = Math.max(0, s.wrongRounds);
                    } else {
                        // Legacy saves only stored the first-attempt outcome and attempt count.
                        boolean solvedFlag = g.flags.contains("detective_board_" + e.getKey());
                        clean.solved = s.firstAttemptCorrect || solvedFlag;
                        if (s.firstAttemptCorrect) clean.wrongRounds = 0;
                        else if (clean.solved) clean.wrongRounds = Math.max(1, clean.attempts - 1);
                        else clean.wrongRounds = clean.attempts;
                    }
                    clean.scoringVersion = 2;
                    if (s.ruledOutNotes != null) {
                        LinkedHashSet<String> ruledOut = new LinkedHashSet<>();
                        for (String noteId : s.ruledOutNotes) {
                            if (noteId != null && !noteId.isBlank()) ruledOut.add(noteId);
                        }
                        clean.ruledOutNotes = new ArrayList<>(ruledOut);
                    }
                    cleanBoard.put(e.getKey(), clean);
                }
                g.boardQuestionStats = cleanBoard;
            }
            if (g.hintsUsed < 0) g.hintsUsed = 0;
            return g;
        }
    }
}
