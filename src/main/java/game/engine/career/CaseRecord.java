package game.engine.career;

/** Best saved record for one case. */
public final class CaseRecord {
    public String caseId;
    public int bestScore;
    public String grade;
    public double hintScore;
    public double deductionScore;
    public int hintsUsed;
    public int totalHints;
    public int correctFirstAttempts;
    public int totalRequiredPlacements;
    public double deductionAccuracy;
    public int completions;
    public String completedAt;
    public String updatedAt;
    /** Completed before scoring existed: counts for the career rank, but has no invented score/grade. */
    public boolean legacyUnscored;

    public Grade gradeEnum() { return Grade.parse(grade); }

    public CaseRecord copy() {
        CaseRecord r = new CaseRecord();
        r.caseId = caseId;
        r.bestScore = bestScore;
        r.grade = grade;
        r.hintScore = hintScore;
        r.deductionScore = deductionScore;
        r.hintsUsed = hintsUsed;
        r.totalHints = totalHints;
        r.correctFirstAttempts = correctFirstAttempts;
        r.totalRequiredPlacements = totalRequiredPlacements;
        r.deductionAccuracy = deductionAccuracy;
        r.completions = completions;
        r.completedAt = completedAt;
        r.updatedAt = updatedAt;
        r.legacyUnscored = legacyUnscored;
        return r;
    }
}
