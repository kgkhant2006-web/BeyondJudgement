package game.engine;

/** One progressive revelation inside a hint. All player-facing text has all three game languages. */
public final class HintTier {
    public int level = 1;
    public Text text = new Text();
    /** Optional extra condition in {@link GameState#eval(String)} syntax. */
    public String when = "";
    /** Optional trilingual explanation shown while {@link #when} is not satisfied. */
    public Text locked = new Text();
}
