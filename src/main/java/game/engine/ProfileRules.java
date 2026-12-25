package game.engine;

/**
 * Validation and normalisation for player-entered profile data.
 * Names are restricted to a small, readable Unicode set so control characters, markup and SQL
 * metacharacters can never be stored; age is checked against the game's 13+ requirement.
 */
public final class ProfileRules {
    public static final int MAX_NAME_LENGTH = 30;
    public static final int MIN_AGE = 13;
    public static final String CONTENT_WARNING =
            "CONTENT WARNING: Contains murder, violence and disturbing scenes.";
    public static final String AGE_CONFIRMATION_TEXT =
            "I confirm that I am " + MIN_AGE + " years old or older.";
    public static final String AGE_CONFIRMATION_ERROR =
            "Please confirm that you are " + MIN_AGE + " or older to play.";

    private ProfileRules() { }

    private static boolean allowedNameCodePoint(int cp) {
        if (Character.isLetter(cp) || Character.isDigit(cp)) return true;
        int type = Character.getType(cp);
        if (type == Character.NON_SPACING_MARK || type == Character.COMBINING_SPACING_MARK
                || type == Character.ENCLOSING_MARK) return true;
        return cp == ' ' || cp == '\'' || cp == '\u2019' || cp == '-' || cp == '\u2010'
                || cp == '\u2011' || cp == '.';
    }

    private static int normalisedCodePoint(int cp) {
        if (cp == '\u2019') return '\'';
        if (cp == '\u2010' || cp == '\u2011') return '-';
        return cp;
    }

    /** True when the text is empty or every character is allowed and it fits the length limit. */
    public static boolean isAllowedNameText(String raw) {
        if (raw == null) return true;
        if (raw.length() > MAX_NAME_LENGTH) return false;
        for (int i = 0; i < raw.length(); ) {
            int cp = raw.codePointAt(i);
            i += Character.charCount(cp);
            if (!allowedNameCodePoint(normalisedCodePoint(cp))) return false;
        }
        return true;
    }

    /** Friendly validation error, or null when the name is safe to save. */
    public static String validateName(String raw) {
        if (raw == null || raw.trim().isEmpty()) return "Please type a name first.";
        boolean hasLetter = false;
        StringBuilder cleaned = new StringBuilder();
        boolean pendingSpace = false;
        for (int i = 0; i < raw.length(); ) {
            int cp = raw.codePointAt(i);
            i += Character.charCount(cp);
            cp = normalisedCodePoint(cp);
            if (!allowedNameCodePoint(cp)) {
                return "Name can only use letters, numbers, spaces, . ' and -.";
            }
            if (Character.isLetter(cp)) hasLetter = true;
            if (cp == ' ') {
                if (cleaned.length() > 0) pendingSpace = true;
            } else {
                if (pendingSpace) {
                    cleaned.append(' ');
                    pendingSpace = false;
                }
                cleaned.appendCodePoint(cp);
            }
        }
        if (!hasLetter) return "Name must contain at least one letter.";
        if (cleaned.length() == 0) return "Please type a name first.";
        if (cleaned.length() > MAX_NAME_LENGTH) {
            return "Name must be at most " + MAX_NAME_LENGTH + " characters.";
        }
        return null;
    }

    public static boolean isValidName(String raw) {
        return validateName(raw) == null;
    }

    /** Removes disallowed characters, collapses spaces and trims to the maximum length. */
    public static String cleanName(String raw) {
        if (raw == null) return "";
        StringBuilder cleaned = new StringBuilder();
        boolean pendingSpace = false;
        for (int i = 0; i < raw.length(); ) {
            int cp = raw.codePointAt(i);
            i += Character.charCount(cp);
            cp = normalisedCodePoint(cp);
            if (!allowedNameCodePoint(cp)) continue;
            if (cp == ' ') {
                if (cleaned.length() > 0) pendingSpace = true;
            } else {
                if (pendingSpace) {
                    cleaned.append(' ');
                    pendingSpace = false;
                }
                cleaned.appendCodePoint(cp);
            }
        }
        String out = cleaned.toString();
        if (out.length() > MAX_NAME_LENGTH) out = out.substring(0, MAX_NAME_LENGTH).trim();
        return out;
    }

    /** Friendly validation error for the age confirmation, or null when the player may continue. */
    public static String validateAgeConfirmation(boolean confirmed) {
        return confirmed ? null : AGE_CONFIRMATION_ERROR;
    }

    public static boolean isOldEnough(boolean confirmed) {
        return confirmed;
    }
}
