package game.ui;

import game.db.Db;

/** The one local profile (no login). Settings are loaded from the save file at start. */
public final class Session {
    public static final int pid = Db.PROFILE;
    /** The detective's name ("" until the player has typed one on the first start). */
    public static String name = "";
    /** The chosen profile portrait: "" follows the rank portrait, a default asset path, or "custom:file". */
    public static String avatar = "";
    /** True once this profile has confirmed the player is old enough (13+) to play. */
    public static boolean ageConfirmed = false;
    public static Settings settings = new Settings();
    private Session() {}
}
