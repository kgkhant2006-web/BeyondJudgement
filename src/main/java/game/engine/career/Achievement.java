package game.engine.career;

/** The seven career achievements, in fixed order, with their fixed names, descriptions and badge assets. */
public enum Achievement {
    FIRST_CASE_CLOSED("first_case_closed", "FIRST CASE CLOSED",
            "Complete your first case",
            "assets/achievement/badges/first_case_closed.png", false),
    FLAWLESS_LOGIC("flawless_logic", "FLAWLESS LOGIC",
            "Prove your deduction skills",
            "assets/achievement/badges/flawless_logic.png", false),
    NO_HINT_NEEDED("no_hint_needed", "NO HINT NEEDED",
            "Trust your own investigation",
            "assets/achievement/badges/no_hint_needed.png", false),
    MASTER_OF_DEDUCTION("master_of_deduction", "MASTER OF DEDUCTION",
            "Become an expert at connecting evidence",
            "assets/achievement/badges/master_of_deduction.png", true),
    PERFECT_INVESTIGATION("perfect_investigation", "PERFECT INVESTIGATION",
            "Leave no room for doubt",
            "assets/achievement/badges/perfect_investigation.png", true),
    UNBREAKABLE_MIND("unbreakable_mind", "UNBREAKABLE MIND",
            "Maintain perfect investigative performance",
            "assets/achievement/badges/unbreakable_mind.png", true),
    LEGENDARY_DETECTIVE("legendary_detective", "LEGENDARY DETECTIVE",
            "Reach the highest level of investigative excellence",
            "assets/achievement/badges/legendary_detective.png", true);

    public final String code;
    public final String title;
    public final String description;
    public final String asset;
    /** Rare badges get a subtle extra golden glow and drifting particles in the outer UI. */
    public final boolean rare;

    Achievement(String code, String title, String description, String asset, boolean rare) {
        this.code = code;
        this.title = title;
        this.description = description;
        this.asset = asset;
        this.rare = rare;
    }

    public static Achievement byCode(String code) {
        if (code == null) return null;
        for (Achievement a : values()) if (a.code.equals(code)) return a;
        return null;
    }
}
