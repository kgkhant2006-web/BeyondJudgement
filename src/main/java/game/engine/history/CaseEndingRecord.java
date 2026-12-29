package game.engine.history;

/**
 * One ending the player reached. {@code completed} is false for an ending that does not close the case
 * (a wrong deduction). {@code completedAt} is local time, "yyyy-MM-dd HH:mm".
 */
public record CaseEndingRecord(String caseId, String caseTitle, String endingId, String endingTitle,
                               String endingType, boolean completed, String completedAt) {
    /** The ending type as shown to the player. */
    public String typeLabel() {
        return switch (endingType == null ? "" : endingType) {
            case "true" -> "True ending";
            case "incomplete" -> "Incomplete ending";
            case "wrong" -> "Wrong deduction";
            default -> endingType;
        };
    }
}
