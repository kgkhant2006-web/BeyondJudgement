package game.engine.career;

/** Persistent cumulative career counters (independent of the per-case best records). */
public final class CareerStats {
    public int flawlessBoards;
    public int boardsCompleted;
    public int noHintClears;
    public int currentSStreak;
    public int bestSStreak;
    public int totalCompletions;
    public String updatedAt;

    public CareerStats copy() {
        CareerStats s = new CareerStats();
        s.flawlessBoards = flawlessBoards;
        s.boardsCompleted = boardsCompleted;
        s.noHintClears = noHintClears;
        s.currentSStreak = currentSStreak;
        s.bestSStreak = bestSStreak;
        s.totalCompletions = totalCompletions;
        s.updatedAt = updatedAt;
        return s;
    }
}
