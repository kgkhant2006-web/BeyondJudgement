package game.engine.career;

import game.content.CaseDefinition;
import game.content.CaseRegistry;
import game.db.SaveStore;
import game.engine.GameState;
import game.engine.progression.CaseUnlockSystem;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Coordinator of the career system: records deduction-board completions, scores case completions,
 * unlocks achievements, promotes ranks by distinct completed cases and builds the dashboard snapshot.
 * Rank depends ONLY on completed case count.
 */
public final class CareerService {
    private CareerService() {}

    private static final DateTimeFormatter STAMP = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss.SSS");

    public static String nowStamp() { return LocalDateTime.now().format(STAMP); }

    // ---------------------------------------------------------------- outcome models
    public record BoardOutcome(boolean recorded, boolean flawless, List<Achievement> newlyUnlocked, CareerStats stats) {
        public BoardOutcome {
            newlyUnlocked = newlyUnlocked == null ? List.of() : List.copyOf(newlyUnlocked);
        }
    }

    public record CompletionOutcome(
            ScoreBreakdown score,
            boolean newCompletion,
            boolean bestImproved,
            CaseRecord bestRecord,
            Rank previousRank,
            Rank currentRank,
            boolean promoted,
            List<Achievement> newlyUnlocked,
            CareerStats stats,
            int completedCases
    ) {
        public CompletionOutcome {
            newlyUnlocked = newlyUnlocked == null ? List.of() : List.copyOf(newlyUnlocked);
        }
    }

    // ---------------------------------------------------------------- board completion
    /** A board is flawless when every expected question's very first evaluation was correct. */
    public static boolean isFlawlessBoard(GameState st, int expectedQuestions) {
        if (st == null || st.boardQuestionStats == null || st.boardQuestionStats.isEmpty()) return false;
        if (expectedQuestions > 0 && st.boardQuestionStats.size() < expectedQuestions) return false;
        for (GameState.BoardQuestionStat stat : st.boardQuestionStats.values()) {
            if (stat == null || stat.requiredPlacements <= 0 || !stat.firstAttemptCorrect
                    || stat.wrongRounds > 0) return false;
            if (stat.scoringVersion >= 2 && !stat.solved) return false;
        }
        return true;
    }

    /** State-mutating convenience used by tests/direct callers; guards against counting the same board twice. */
    public static BoardOutcome recordBoardCompletion(int pid, String caseId, GameState st, int expectedQuestions) {
        if (st == null) return new BoardOutcome(false, false, List.of(), CareerStore.loadStats(pid));
        if (st.boardCompletionRecorded) return new BoardOutcome(false, false, List.of(), CareerStore.loadStats(pid));
        boolean flawless = isFlawlessBoard(st, expectedQuestions);
        st.boardCompletionRecorded = true;
        return recordBoardCompletion(pid, caseId, flawless);
    }

    /** Records one completed Detective Board (flawless or not) and unlocks board achievements. */
    public static BoardOutcome recordBoardCompletion(int pid, String caseId, boolean flawless) {
        CareerStats stats = CareerStore.loadStats(pid);
        stats.boardsCompleted++;
        if (flawless) stats.flawlessBoards++;
        stats.updatedAt = nowStamp();
        CareerStore.saveStats(pid, stats);

        Map<String, CaseRecord> records = CareerStore.loadCaseRecords(pid);
        List<Achievement> unlocked = evaluateAndUnlock(pid, records, stats);
        return new BoardOutcome(true, flawless, unlocked, stats);
    }

    // ---------------------------------------------------------------- case completion
    public static CompletionOutcome recordCaseCompletion(int pid, String caseId, ScoreBreakdown score) {
        if (score == null) throw new IllegalArgumentException("score is required");
        String safeCase = caseId == null || caseId.isBlank() ? score.caseId() : caseId;
        String stamp = nowStamp();

        Map<String, CaseRecord> before = CareerStore.loadCaseRecords(pid);
        int previousCompleted = knownRecords(before).size();
        Rank previousRank = Rank.forCompleted(previousCompleted);
        CaseRecord existing = before.get(safeCase);
        boolean newCompletion = existing == null;

        CaseRecord record = existing == null ? new CaseRecord() : existing.copy();
        boolean bestImproved = existing == null || existing.legacyUnscored || existing.bestScore < 0
                || score.finalScore() > existing.bestScore;
        if (bestImproved) {
            record.caseId = safeCase;
            record.bestScore = score.finalScore();
            record.grade = score.grade().name();
            record.hintScore = score.hintScore();
            record.deductionScore = score.deductionScore();
            record.hintsUsed = score.hintsUsed();
            record.totalHints = score.totalHints();
            record.correctFirstAttempts = score.correctFirstAttempts();
            record.totalRequiredPlacements = score.totalRequiredPlacements();
            record.deductionAccuracy = score.deductionAccuracy();
            record.solvedQuestions = score.solvedQuestions();
            record.totalQuestions = score.totalQuestions();
            record.wrongRounds = score.wrongRounds();
            record.scoringVersion = 2;
            record.legacyUnscored = false;
            record.updatedAt = stamp;
            if (record.completedAt == null || record.completedAt.isBlank()) record.completedAt = stamp;
        }
        record.completions = Math.max(0, record.completions) + 1;
        if (record.caseId == null) record.caseId = safeCase;
        if (record.completedAt == null || record.completedAt.isBlank()) record.completedAt = stamp;
        if (record.updatedAt == null || record.updatedAt.isBlank()) record.updatedAt = stamp;
        CareerStore.saveCaseRecord(pid, safeCase, record);

        CareerStats stats = CareerStore.loadStats(pid);
        stats.totalCompletions++;
        if (score.hintsUsed() == 0) stats.noHintClears++;
        // Every completion updates the current S streak from its grade; replays follow the same rule
        // (a worse replay breaks the current streak, an S replay continues it). The best streak is kept.
        if (score.grade() == Grade.S) {
            stats.currentSStreak++;
            stats.bestSStreak = Math.max(stats.bestSStreak, stats.currentSStreak);
        } else {
            stats.currentSStreak = 0;
        }
        stats.updatedAt = stamp;
        CareerStore.saveStats(pid, stats);

        Map<String, CaseRecord> after = knownRecords(CareerStore.loadCaseRecords(pid));
        List<Achievement> unlocked = evaluateAndUnlock(pid, after, stats);

        int completedCases = after.size();
        Rank currentRank = Rank.forCompleted(completedCases);
        boolean promoted = currentRank.ordinal() > previousRank.ordinal();
        return new CompletionOutcome(score, newCompletion, bestImproved, record, previousRank, currentRank,
                promoted, unlocked, stats, completedCases);
    }

    // ---------------------------------------------------------------- achievements
    private static List<Achievement> evaluateAndUnlock(int pid, Map<String, CaseRecord> records, CareerStats stats) {
        Set<String> have = new LinkedHashSet<>(CareerStore.loadUnlocked(pid).keySet());
        List<Achievement> unlocked = new ArrayList<>();
        Map<String, CaseRecord> known = knownRecords(records);
        int completedCases = known.size();
        int sGradeCases = countSGradeCases(known);
        CareerStats s = stats == null ? new CareerStats() : stats;

        for (Achievement a : Achievement.values()) {
            if (have.contains(a.code)) continue;
            boolean condition = switch (a) {
                case FIRST_CASE_CLOSED -> completedCases >= 1;
                case FLAWLESS_LOGIC -> s.flawlessBoards >= 1;
                case NO_HINT_NEEDED -> s.noHintClears >= 1;
                case MASTER_OF_DEDUCTION -> s.flawlessBoards >= 5;
                case PERFECT_INVESTIGATION -> sGradeCases >= 1;
                case UNBREAKABLE_MIND -> Math.max(s.currentSStreak, s.bestSStreak) >= 3;
                case LEGENDARY_DETECTIVE -> sGradeCases >= Rank.TOTAL_CASES;
            };
            if (condition && CareerStore.unlockAchievement(pid, a.code, nowStamp())) {
                unlocked.add(a);
            }
        }
        return unlocked;
    }

    /** Only the 12 planned case IDs count toward rank, slots and case-based achievements. */
    private static Map<String, CaseRecord> knownRecords(Map<String, CaseRecord> records) {
        Map<String, CaseRecord> out = new LinkedHashMap<>();
        if (records == null) return out;
        for (CaseDefinition def : CaseRegistry.get().all()) {
            if (def == null || def.id == null) continue;
            CaseRecord r = records.get(def.id);
            if (r != null) out.put(def.id, r);
        }
        return out;
    }

    public static int countSGradeCases(Map<String, CaseRecord> records) {
        if (records == null) return 0;
        int n = 0;
        for (CaseRecord r : records.values()) {
            if (r != null && !r.legacyUnscored && r.gradeEnum() == Grade.S) n++;
        }
        return n;
    }

    /** Progress current/target for an achievement at a snapshot moment. */
    public static int[] progressFor(Achievement a, Map<String, CaseRecord> records, CareerStats stats, int completedCases) {
        int sGrades = countSGradeCases(records);
        CareerStats s = stats == null ? new CareerStats() : stats;
        return switch (a) {
            case FIRST_CASE_CLOSED -> new int[]{Math.min(1, completedCases), 1};
            case FLAWLESS_LOGIC -> new int[]{Math.min(1, s.flawlessBoards), 1};
            case NO_HINT_NEEDED -> new int[]{Math.min(1, s.noHintClears), 1};
            case MASTER_OF_DEDUCTION -> new int[]{Math.min(5, s.flawlessBoards), 5};
            case PERFECT_INVESTIGATION -> new int[]{Math.min(1, sGrades), 1};
            case UNBREAKABLE_MIND -> new int[]{Math.min(3, s.currentSStreak), 3};
            case LEGENDARY_DETECTIVE -> new int[]{Math.min(Rank.TOTAL_CASES, sGrades), Rank.TOTAL_CASES};
        };
    }

    public static String progressText(Achievement a, int current, int target) {
        return switch (a) {
            case FIRST_CASE_CLOSED -> current + "/1 case completed";
            case FLAWLESS_LOGIC -> current + "/1 flawless board";
            case NO_HINT_NEEDED -> current + "/1 no-hint clear";
            case MASTER_OF_DEDUCTION -> current + "/5 boards";
            case PERFECT_INVESTIGATION -> current + "/1 S Grade";
            case UNBREAKABLE_MIND -> current + "/3 consecutive S Grades";
            case LEGENDARY_DETECTIVE -> current + "/12 S Grades";
        };
    }

    // ---------------------------------------------------------------- dashboard snapshot
    public static CareerSnapshot buildDashboard(int pid) {
        Map<String, CaseRecord> records = CareerStore.loadCaseRecords(pid);
        CareerStats stats = CareerStore.loadStats(pid);
        Map<String, String> unlockedMap = CareerStore.loadUnlocked(pid);
        String name = SaveStore.getName(pid);

        List<CaseDefinition> defs = CaseRegistry.get().all();
        int total = Math.max(Rank.TOTAL_CASES, defs.size());
        Set<String> completedIds = new LinkedHashSet<>();
        for (CaseRecord r : records.values()) if (r != null && r.caseId != null) completedIds.add(r.caseId);
        int completed = 0;
        Map<String, CaseRecord> knownRecords = new LinkedHashMap<>();
        for (CaseDefinition def : defs) {
            CaseRecord r = records.get(def.id);
            if (r != null) { knownRecords.put(def.id, r); completed++; }
        }
        Rank rank = Rank.forCompleted(completed);
        Rank next = rank.next();
        int toNext = next == null ? 0 : Math.max(0, next.minCompleted - completed);
        int remaining = Math.max(0, total - completed);
        double progress = total <= 0 ? 0 : Math.max(0, Math.min(1, completed / (double) total));

        List<CareerSnapshot.CaseSlot> slots = new ArrayList<>();
        for (CaseDefinition def : defs) {
            CaseRecord rec = records.get(def.id);
            boolean isCompleted = rec != null;
            CaseUnlockSystem.UnlockState us = CaseUnlockSystem.state(def, completedIds);
            String status;
            boolean locked;
            if (isCompleted) {
                status = "COMPLETED";
                locked = false;
            } else if (!us.open()) {
                status = "LOCKED";
                locked = true;
            } else {
                status = "NOT COMPLETED";
                locked = false;
            }
            String title = def.title == null || def.title.isBlank() ? def.label() : def.title;
            slots.add(new CareerSnapshot.CaseSlot(def.id, def.number, def.label(), title, status,
                    isCompleted, locked, us.open(), us.comingSoon(), rec == null ? null : rec.copy()));
        }

        List<CareerSnapshot.AchievementState> achStates = new ArrayList<>();
        for (Achievement a : Achievement.values()) {
            String at = unlockedMap.get(a.code);
            boolean unlocked = at != null;
            int[] pt = progressFor(a, knownRecords, stats, completed);
            int current = unlocked ? pt[1] : pt[0];
            achStates.add(new CareerSnapshot.AchievementState(a, unlocked, unlocked ? at : "",
                    current, pt[1], progressText(a, Math.min(current, pt[1]), pt[1])));
        }

        return new CareerSnapshot(name, completed, total, rank, next, toNext, remaining, progress,
                stats.copy(), stats.flawlessBoards, countSGradeCases(knownRecords), stats.bestSStreak,
                slots, achStates);
    }
}
