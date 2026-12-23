package game.engine.career;

/** Complete scoring result of one case playthrough. */
public record ScoreBreakdown(
        String caseId,
        double hintScore,
        double deductionScore,
        int finalScore,
        Grade grade,
        int hintsUsed,
        int totalHints,
        int correctFirstAttempts,
        int totalRequiredPlacements,
        double deductionAccuracy,
        boolean perfect
) {
    public boolean flawlessDeduction() {
        return totalRequiredPlacements == 0 || correctFirstAttempts == totalRequiredPlacements;
    }
}
