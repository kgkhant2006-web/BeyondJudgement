package game.engine;

/** A text in the three game languages. Missing languages fall back to English, then Myanmar. */
public final class Text {
    public String my, en, ja;

    public String get(String lang) {
        String s = "my".equals(lang) ? my : "ja".equals(lang) ? ja : en;
        if (s == null || s.isEmpty()) s = (en != null && !en.isEmpty()) ? en : my;
        return s == null ? "" : s;
    }

    /** Menus, notebook and toasts always use English (only dialogue changes with the language setting). */
    public String en() { return get("en"); }
}
