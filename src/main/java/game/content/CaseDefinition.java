package game.content;

import game.engine.Text;

/** One case entry from story/cases.json. New cases are added by adding a manifest entry and its resources. */
public final class CaseDefinition {
    public String id;
    public int number;
    public String file;
    public String title;
    public String description;
    public boolean available;
    /** Optional ending-screen data; shown by EndingScreen when present (keeps case 001 text out of the UI code). */
    public String killerName;
    public String killerAsset;
    /** true: killerAsset is a whole picture (like a mugshot), shown in a tall full frame instead of the small face card. */
    public boolean killerFullFrame;
    public String killerAlias;
    /** true: killerAsset is a whole picture (like a mugshot), shown in a tall frame instead of the small face card. */
    public boolean killerFullFrame;
    public String finalWords;
    /** Optional case-file card treatment; "pixel_bw" gives a black-and-white pixel indie card. */
    public String cardTheme;

    /** Localized metadata (my/en/ja). Plain fields above stay the English fallback for old manifests/tests. */
    public Text titleI18n;
    public Text descriptionI18n;
    public Text killerNameI18n;
    public Text killerAliasI18n;
    public Text finalWordsI18n;

    public String label() { return String.format("CASE %03d", number); }

    private static String pick(Text text, String fallback, String lang) {
        if (text != null) {
            String s = text.get(lang);
            if (s != null && !s.isBlank()) return s;
        }
        return fallback == null ? "" : fallback;
    }

    public String title(String lang) {
        String fallback = title == null || title.isBlank() ? label() : title;
        return pick(titleI18n, fallback, lang);
    }

    public String description(String lang) {
        return pick(descriptionI18n, description == null ? "" : description, lang);
    }

    public String killerName(String lang) {
        return pick(killerNameI18n, killerName == null ? "" : killerName, lang);
    }

    public String killerAlias(String lang) {
        return pick(killerAliasI18n, killerAlias == null ? "" : killerAlias, lang);
    }

    public String finalWords(String lang) {
        return pick(finalWordsI18n, finalWords == null ? "" : finalWords, lang);
    }
}
