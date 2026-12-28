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
        boolean perfect,
        int solvedQuestions,
        int totalQuestions,
        int wrongRounds
) {
    public boolean flawlessDeduction() {
        return totalRequiredPlacements == 0
                || (totalQuestions > 0 && solvedQuestions == totalQuestions && wrongRounds == 0);
    }
}
