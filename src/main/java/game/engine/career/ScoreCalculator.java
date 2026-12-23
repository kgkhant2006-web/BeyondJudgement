package game.engine.career;

import game.engine.GameState;
import game.engine.HintCatalog;
import game.engine.HintSelector;
import game.engine.ProgressiveHint;

/**
 * Pure case scoring.
 * Total 100 = Hint 60 + Deduction 40.
 * HintScore = 60 * (1 - hintsUsed / totalHints), full 60 when the case has no hints.
 * DeductionScore = 40 * (correctFirstAttempts / totalRequiredPlacements), full 40 when there are no required placements.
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

    public static int correctFirstAttempts(GameState st) {
        if (st == null || st.boardQuestionStats == null) return 0;
        int correct = 0;
        for (GameState.BoardQuestionStat s : st.boardQuestionStats.values()) {
            if (s == null || !s.firstAttemptCorrect) continue;
            correct += Math.max(0, s.requiredPlacements);
        }
        return Math.max(0, correct);
    }

    public static ScoreBreakdown score(GameState st, String caseId) {
        String safeCase = caseId == null ? "" : caseId;
        int totalHints = totalHints(safeCase);
        int hintsUsed = hintsUsed(st, safeCase);

        double hintScore;
        if (totalHints == 0) {
            hintScore = 60.0;
        } else {
            double ratio = Math.max(0.0, Math.min(1.0, hintsUsed / (double) totalHints));
            hintScore = 60.0 * (1.0 - ratio);
        }

        int totalRequired = totalRequiredPlacements(st);
        int correct = totalRequired == 0 ? 0 : Math.min(totalRequired, correctFirstAttempts(st));
        double deductionAccuracy = totalRequired == 0 ? 1.0 : correct / (double) totalRequired;
        double deductionScore = totalRequired == 0 ? 40.0 : 40.0 * correct / (double) totalRequired;

        boolean allPlacementsCorrect = totalRequired == 0 || correct == totalRequired;
        boolean perfect = hintsUsed == 0 && allPlacementsCorrect;

        int finalScore = (int) Math.round(hintScore + deductionScore);
        finalScore = Math.max(0, Math.min(100, finalScore));
        // S is reserved for a truly perfect run (zero hints and every required placement first try).
        if (!perfect) finalScore = Math.min(99, finalScore);
        Grade grade = Grade.fromScore(finalScore, perfect);

        return new ScoreBreakdown(safeCase, hintScore, deductionScore, finalScore, grade,
                hintsUsed, totalHints, correct, totalRequired, deductionAccuracy, perfect);
    }
}
