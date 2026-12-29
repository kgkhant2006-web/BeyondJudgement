package game.engine.career;

import game.engine.GameState;
import game.engine.HintCatalog;
import game.engine.HintSelector;
import game.engine.ProgressiveHint;

/**
 * Pure case scoring.
 * Total 100 = Hint 50 + Deduction 50.
 * HintScore = 50 * (1 - hintsUsed / totalHints), full 50 when the case has no hints.
 * DeductionScore = 10 base + question marks + 10 perfect bonus, full 50 when there is no board.
 * For each question with n_q notes out of N total, allowed wrong rounds = max(3, n_q):
 * solved within the allowance earns 30 * n_q / N; solved later earns half (15 * n_q / N);
 * never solved earns 0. The perfect bonus needs every question solved with zero wrong rounds.
 */
public final class ScoreCalculator {
    private ScoreCalculator() { }

    /** Total hint tiers that can be revealed for this case. */
    public static int totalHints(String caseId) {
        int total = 0;
        for (ProgressiveHint h : HintCatalog.forCase(caseId)) {
            if (h == null || h.tiers == null) continue;
            total += h.tiers.size();
        }
        return Math.max(0, total);
    }

    /**
     * Hints actually used in this playthrough. Revealed tiers in hintProgress are authoritative;
     * the explicit counter is also honoured for older saves and direct callers.
     */
    public static int hintsUsed(GameState st, String caseId) {
        if (st == null) return 0;
        int fromProgress = 0;
        for (ProgressiveHint h : HintCatalog.forCase(caseId)) {
            if (h != null) fromProgress += HintSelector.revealed(st, h);
        }
        int explicit = Math.max(0, st.hintsUsed);
        return Math.max(fromProgress, explicit);
    }

    public static int totalRequiredPlacements(GameState st) {
        if (st == null || st.boardQuestionStats == null) return 0;
        int total = 0;
        for (GameState.BoardQuestionStat s : st.boardQuestionStats.values()) {
            if (s == null) continue;
            total += Math.max(0, s.requiredPlacements);
        }
        return Math.max(0, total);
    }

    /** Notes belonging to questions that were correct on their very first submission. */
    public static int correctFirstAttempts(GameState st) {
        if (st == null || st.boardQuestionStats == null) return 0;
        int correct = 0;
        for (GameState.BoardQuestionStat s : st.boardQuestionStats.values()) {
            if (s == null || !s.firstAttemptCorrect) continue;
            correct += Math.max(0, s.requiredPlacements);
        }
        return Math.max(0, correct);
    }

    private static boolean statSolved(GameState.BoardQuestionStat s) {
        return s != null && (s.solved || (s.firstAttemptCorrect && Math.max(0, s.wrongRounds) == 0));
    }

    /** Allowed wrong complete rounds for a question with the given required note count. */
    public static int allowedWrongRounds(int requiredPlacements) {
        return Math.max(3, Math.max(0, requiredPlacements));
    }

    public static ScoreBreakdown score(GameState st, String caseId) {
        String safeCase = caseId == null ? "" : caseId;
        int totalHints = totalHints(safeCase);
        int hintsUsed = hintsUsed(st, safeCase);

        double hintScore;
        if (totalHints == 0) {
            hintScore = 50.0;
        } else {
            double ratio = Math.max(0.0, Math.min(1.0, hintsUsed / (double) totalHints));
            hintScore = 50.0 * (1.0 - ratio);
        }

        int totalRequired = totalRequiredPlacements(st);
        int correct = totalRequired == 0 ? 0 : Math.min(totalRequired, correctFirstAttempts(st));
        double deductionAccuracy = totalRequired == 0 ? 1.0 : correct / (double) totalRequired;

        int solvedQuestions = 0;
        int totalQuestions = 0;
        int wrongRounds = 0;
        double deductionScore;
        boolean perfectDeduction;

        if (totalRequired == 0) {
            deductionScore = 50.0;
            perfectDeduction = true;
        } else {
            double questionMarks = 0.0;
            boolean allSolvedWithZeroWrong = true;
            for (GameState.BoardQuestionStat s : st.boardQuestionStats.values()) {
                if (s == null) continue;
                int n = Math.max(0, s.requiredPlacements);
                if (n <= 0) continue;
                totalQuestions++;
                int wrong = Math.max(0, s.wrongRounds);
                wrongRounds += wrong;
                boolean solved = statSolved(s);
                if (solved) {
                    solvedQuestions++;
                    double share = wrong <= allowedWrongRounds(n) ? 30.0 : 15.0;
                    questionMarks += share * n / (double) totalRequired;
                }
                if (!solved || wrong > 0) allSolvedWithZeroWrong = false;
            }
            deductionScore = 10.0 + questionMarks + (allSolvedWithZeroWrong ? 10.0 : 0.0);
            perfectDeduction = allSolvedWithZeroWrong;
        }

        boolean perfect = hintsUsed == 0 && perfectDeduction;
        int finalScore = (int) Math.round(hintScore + deductionScore);
        finalScore = Math.max(0, Math.min(100, finalScore));
        // S is reserved for a truly perfect run (zero hints and zero wrong rounds).
        if (!perfect) finalScore = Math.min(99, finalScore);
        Grade grade = Grade.fromScore(finalScore, perfect);

        return new ScoreBreakdown(safeCase, hintScore, deductionScore, finalScore, grade,
                hintsUsed, totalHints, correct, totalRequired, deductionAccuracy, perfect,
                solvedQuestions, totalQuestions, wrongRounds);
    }
}
