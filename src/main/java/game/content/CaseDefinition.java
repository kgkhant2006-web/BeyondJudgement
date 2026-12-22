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

    public String label() { return String.format("CASE %03d", number); }
}
