package game.content;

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
    public String killerAlias;
    public String finalWords;
    /** Optional replacements for the ending screen's "THE KILLER HAS BEEN IDENTIFIED" line and "THE KILLER" tag. */
    public String endingHeadline;
    public String killerTag;

    public String label() { return String.format("CASE %03d", number); }

    /** A copy with different closing text (the registry entry itself is never changed). */
    public CaseDefinition withEnding(String headline, String words) {
        CaseDefinition c = new CaseDefinition();
        c.id = id; c.number = number; c.file = file; c.title = title; c.description = description; c.available = available;
        c.killerName = killerName; c.killerAsset = killerAsset; c.killerAlias = killerAlias; c.killerTag = killerTag;
        c.endingHeadline = headline == null ? endingHeadline : headline;
        c.finalWords = words == null ? finalWords : words;
        return c;
    }
}
