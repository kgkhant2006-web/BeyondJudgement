package game.ui;

import com.google.gson.Gson;

/** Per-player settings (saved in the database). 'lang' only changes dialogue; everything else stays English.
 *  Text speed, dialogue size, the hint guide and jump scares are no longer options: they are fixed (see cps(), fontSize()). */
public final class Settings {
    public String lang = "en";
    public int master = 80, music = 50, sfx = 70;
    public boolean full = false;
    public boolean howToPlaySeen = false;   // the How To Play card is shown automatically only the first time

    public static Settings fromJson(String json) {
        try {
            Settings s = new Gson().fromJson(json, Settings.class);
            return s == null ? new Settings() : s;
        } catch (Exception e) {
            return new Settings();
        }
    }

    public String toJson() { return new Gson().toJson(this); }

    /** Characters per second for the typing effect (fixed: normal speed). */
    public double cps() { return 70; }

    /** Dialogue font size (fixed: medium). */
    public double fontSize() { return 35; }
}
