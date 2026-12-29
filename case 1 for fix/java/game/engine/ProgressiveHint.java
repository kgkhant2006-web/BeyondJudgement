package game.engine;

import java.util.ArrayList;
import java.util.List;

/** A conditionally available hint with progressively stronger, spoiler-gated revelations. */
public final class ProgressiveHint {
    public String id = "";
    public Text title = new Text();
    /** Optional current-scene restriction. Blank scenes are case-wide only when scope is not {@code scene}. */
    public String scene = "";
    /** {@code case}, {@code scene}, {@code puzzle_key}, {@code puzzle_language}, or Detective Board question scopes. */
    public String scope = "scene";
    /** Base availability condition in {@link GameState#eval(String)} syntax. */
    public String when = "";
    public List<HintTier> tiers = new ArrayList<>();

    public int revealed(GameState st) { return HintSelector.revealed(st, this); }
}
