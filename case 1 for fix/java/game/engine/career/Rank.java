package game.engine.career;

/**
 * Detective career ranks. There are exactly four ranks and they depend only on the number of
 * distinct completed cases (never on hints, grades or achievements).
 */
public enum Rank {
    ROOKIE("ROOKIE", 0, 2,
            "assets/achievement/ranks/rookie_avatar.png",
            "assets/achievement/ranks/rookie_icon.png",
            "Fresh badge, sharp eyes. Close cases to earn your place in the unit."),
    DETECTIVE("DETECTIVE", 3, 5,
            "assets/achievement/ranks/detective_avatar.png",
            "assets/achievement/ranks/detective_icon.png",
            "A trusted investigator handling active case files with steady judgement."),
    SENIOR_DETECTIVE("SENIOR DETECTIVE", 6, 8,
            "assets/achievement/ranks/senior_detective_avatar.png",
            "assets/achievement/ranks/senior_detective_icon.png",
            "A veteran of the unit, relied on for the hardest investigations."),
    SERGEANT("SERGEANT", 9, 12,
            "assets/achievement/ranks/sergeant_avatar.png",
            "assets/achievement/ranks/sergeant_icon.png",
            "The highest career rank. Leading the unit with a closed-case record to match.");

    public static final int TOTAL_CASES = 12;

    public final String displayName;
    public final int minCompleted;
    public final int maxCompleted;
    public final String avatarAsset;
    public final String iconAsset;
    public final String description;

    Rank(String displayName, int minCompleted, int maxCompleted, String avatarAsset, String iconAsset, String description) {
        this.displayName = displayName;
        this.minCompleted = minCompleted;
        this.maxCompleted = maxCompleted;
        this.avatarAsset = avatarAsset;
        this.iconAsset = iconAsset;
        this.description = description;
    }

    public static Rank forCompleted(int completedCases) {
        int c = Math.max(0, Math.min(TOTAL_CASES, completedCases));
        if (c <= 2) return ROOKIE;
        if (c <= 5) return DETECTIVE;
        if (c <= 8) return SENIOR_DETECTIVE;
        return SERGEANT;
    }

    public Rank next() {
        int i = ordinal() + 1;
        return i < values().length ? values()[i] : null;
    }

    /** Cases still needed to reach the next rank; 0 for Sergeant. */
    public int casesToNext(int completedCases) {
        Rank n = next();
        if (n == null) return 0;
        return Math.max(0, n.minCompleted - Math.max(0, completedCases));
    }

    /** Cases left before the whole 12-case career is complete. */
    public static int casesRemainingToCareerComplete(int completedCases) {
        return Math.max(0, TOTAL_CASES - Math.max(0, Math.min(TOTAL_CASES, completedCases)));
    }

    public String rangeLabel() {
        return minCompleted + "–" + maxCompleted + " cases";
    }
}
