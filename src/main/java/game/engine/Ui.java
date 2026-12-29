package game.engine;

import java.util.List;
import java.util.function.Consumer;
import java.util.function.IntConsumer;

/** What the engine needs from the screen. The JavaFX game implements it; the self-test implements it too. */
public interface Ui {
    /** One dialogue line. Speaker is a character id; text is already resolved for '@'. */
    final class Line {
        public final String speaker; public final Text text;
        /** Optional mood of the speaker (think, confused, scared...). Picture chars/<id>_<mood>.png is used when it exists. */
        public final String mood;
        public Line(String speaker, Text text) { this(speaker, text, null); }
        public Line(String speaker, Text text, String mood) { this.speaker = speaker; this.text = text; this.mood = mood; }
    }

    void dialogue(List<Line> lines, Runnable done);
    /**
     * Dialogue with its story id (e.g. "k_board"), so the screen can pick dialogue-specific music.
     * Headless UIs only implement the id-less method; the default drops the id.
     */
    default void dialogue(String id, List<Line> lines, Runnable done) { dialogue(lines, done); }
    /** Show interview options. Call picked with the index in 'visible', or -1 for Goodbye. */
    void menu(Story.Menu menu, List<Story.Option> visible, IntConsumer picked);
    void choice(List<Story.Choice> visible, IntConsumer picked);
    void toast(String message);
    /** A message the player has to close. */
    default void popup(String title, String text, Runnable done) { done.run(); }
    void sceneChanged(Story.Scene scene);
    void show(List<String> images, Runnable done);
    /** Show images with an optional localized caption, used by story-driven evidence interactions. */
    default void show(List<String> images, Text caption, Runnable done) { show(images, done); }
    void puzzle(String id, Consumer<Boolean> result);
    void ending();
    void refresh();
    void sfx(String name);
    /** Elevator ride. mid = swap the scene while the doors are closed, done = doors open again. */
    void elevator(int from, int to, String title, Runnable mid, Runnable done);
    /** kind: flash, ghost, flicker, whisper. */
    void scare(String kind, Runnable done);
    /** Flip a card/photo: shows the front image, flips it to reveal the back text, then calls done. */
    default void flip(String image, Text back, Runnable done) { done.run(); }
    /**
     * Room-to-room transition: fade the current room out, call swap (switch GameState + sceneChanged),
     * show the destination name and fade in, then call after (entry actions / restore interaction).
     * The default keeps headless UIs immediate; the JavaFX screen overrides it with the cinematic fade.
     */
    default void transition(Runnable swap, Runnable after) {
        swap.run();
        if (after != null) after.run();
    }
    /**
     * Hard-cut room change for a scene marked instantFirstEnter: no fade or title card, so its first-entry
     * actions start on the same click. Headless UIs treat it as one ordinary transition.
     */
    default void instantTransition(Runnable swap, Runnable after) { transition(swap, after); }
}
