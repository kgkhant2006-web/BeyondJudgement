package game.engine.career;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** Immutable view model for the Achievement / Career dashboard. */
public final class CareerSnapshot {
    public final String detectiveName;
    public final int completedCases;
    public final int totalCases;
    public final Rank rank;
    public final Rank nextRank;
    public final int casesToNextRank;
    public final int casesRemainingForCareer;
    public final double careerProgress;
    public final CareerStats stats;
    public final int flawlessBoards;
    public final int sGradeCases;
    public final int bestSStreak;
    public final List<CaseSlot> caseSlots;
    public final List<AchievementState> achievements;

    public CareerSnapshot(String detectiveName, int completedCases, int totalCases, Rank rank, Rank nextRank,
                          int casesToNextRank, int casesRemainingForCareer, double careerProgress,
                          CareerStats stats, int flawlessBoards, int sGradeCases, int bestSStreak,
                          List<CaseSlot> caseSlots, List<AchievementState> achievements) {
        this.detectiveName = detectiveName == null || detectiveName.isBlank() ? "Detective" : detectiveName;
        this.completedCases = completedCases;
        this.totalCases = totalCases;
        this.rank = rank;
        this.nextRank = nextRank;
        this.casesToNextRank = casesToNextRank;
        this.casesRemainingForCareer = casesRemainingForCareer;
        this.careerProgress = careerProgress;
        this.stats = stats == null ? new CareerStats() : stats;
        this.flawlessBoards = flawlessBoards;
        this.sGradeCases = sGradeCases;
        this.bestSStreak = bestSStreak;
        this.caseSlots = Collections.unmodifiableList(new ArrayList<>(caseSlots == null ? List.of() : caseSlots));
        this.achievements = Collections.unmodifiableList(new ArrayList<>(achievements == null ? List.of() : achievements));
    }

    /** One of the 12 case-record slots. Unfinished cases never carry an invented score/grade. */
    public static final class CaseSlot {
        public final String caseId;
        public final int number;
        public final String label;
        public final String title;
        public final String status;          // COMPLETED, NOT COMPLETED, LOCKED
        public final boolean completed;
        public final boolean locked;
        public final boolean open;
        public final boolean comingSoon;     // story not released yet (still shown as LOCKED)
        public final CaseRecord record;      // null unless completed

        public CaseSlot(String caseId, int number, String label, String title, String status,
                        boolean completed, boolean locked, boolean open, CaseRecord record) {
            this(caseId, number, label, title, status, completed, locked, open, false, record);
        }

        public CaseSlot(String caseId, int number, String label, String title, String status,
                        boolean completed, boolean locked, boolean open, boolean comingSoon, CaseRecord record) {
            this.caseId = caseId;
            this.number = number;
            this.label = label;
            this.title = title;
            this.status = status;
            this.completed = completed;
            this.locked = locked;
            this.open = open;
            this.comingSoon = comingSoon;
            this.record = record;
        }

        public boolean clickable() { return completed && record != null; }
    }

    /** One of the seven achievements, including live progress while locked. */
    public static final class AchievementState {
        public final Achievement achievement;
        public final boolean unlocked;
        public final String unlockedAt;
        public final int current;
        public final int target;
        public final String progressText;

        public AchievementState(Achievement achievement, boolean unlocked, String unlockedAt,
                                int current, int target, String progressText) {
            this.achievement = achievement;
            this.unlocked = unlocked;
            this.unlockedAt = unlockedAt == null ? "" : unlockedAt;
            this.current = Math.max(0, current);
            this.target = Math.max(1, target);
            this.progressText = progressText == null ? "" : progressText;
        }
    }
}
