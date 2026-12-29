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
    public String killerTag;
    public String finalWords;
    public String endingHeadline;
    /** Optional alternative title for the dossier when an incomplete/wrong ending is shown. */
    public transient String closedTitle;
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

    /**
     * Copy of this case with ending-screen overrides. Normal (localized) manifests keep their
     * localized fields; an alternative ending's English headline/words replace the matching
     * localized fields so the override is never masked by {@code *I18n} fallbacks.
     */
    public CaseDefinition withEnding(String headline, String words) {
        CaseDefinition c = new CaseDefinition();
        c.id = id;
        c.number = number;
        c.file = file;
        c.title = title;
        c.description = description;
        c.available = available;
        c.killerName = killerName;
        c.killerAsset = killerAsset;
        c.killerFullFrame = killerFullFrame;
        c.killerAlias = killerAlias;
        c.killerTag = killerTag;
        c.endingHeadline = headline == null ? endingHeadline : headline;
        c.finalWords = words == null ? finalWords : words;
        c.closedTitle = closedTitle;
        c.cardTheme = cardTheme;
        c.titleI18n = titleI18n;
        c.descriptionI18n = descriptionI18n;
        c.killerNameI18n = killerNameI18n;
        c.killerAliasI18n = killerAliasI18n;
        c.finalWordsI18n = finalWordsI18n;
        if (headline != null) c.endingHeadline = headline;
        if (words != null) {
            // The alternative ending text is supplied in English; don't let the normal
            // localized finalWordsI18n shadow it.
            c.finalWordsI18n = null;
            c.finalWords = words;
        }
        return c;
    }
}
