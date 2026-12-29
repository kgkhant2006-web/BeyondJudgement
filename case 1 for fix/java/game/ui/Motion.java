package game.ui;

import javafx.animation.Interpolator;
import javafx.animation.KeyFrame;
import javafx.animation.KeyValue;
import javafx.animation.Timeline;
import javafx.scene.Node;
import javafx.util.Duration;

import java.util.List;
import java.util.WeakHashMap;

/**
 * Small, dependency-free motion helpers for JavaFX. Everything is short and subtle so
 * entrances feel instant; transforms never change layout.
 */
final class Motion {
    private static final WeakHashMap<Node, Timeline> RUNNING_FADE = new WeakHashMap<>();

    private Motion() { }

    /** Fades a node in while sliding it a few pixels to its resting position. */
    static void slideFadeIn(Node n, double dx, double dy, double millis, double delayMillis) {
        if (n == null) return;
        double baseX = n.getTranslateX(), baseY = n.getTranslateY();
        n.setOpacity(0);
        n.setTranslateX(baseX + dx);
        n.setTranslateY(baseY + dy);
        Timeline old = RUNNING_FADE.remove(n);
        if (old != null) old.stop();
        Timeline t = new Timeline(new KeyFrame(Duration.millis(millis),
                new KeyValue(n.opacityProperty(), 1, Interpolator.EASE_OUT),
                new KeyValue(n.translateXProperty(), baseX, Interpolator.EASE_OUT),
                new KeyValue(n.translateYProperty(), baseY, Interpolator.EASE_OUT)));
        if (delayMillis > 0) t.setDelay(Duration.millis(delayMillis));
        RUNNING_FADE.put(n, t);
        t.setOnFinished(e -> { if (RUNNING_FADE.get(n) == t) RUNNING_FADE.remove(n); });
        t.play();
    }

    /** Fades and scales a node up from a slightly smaller size. */
    static void popIn(Node n, double millis, double fromScale) {
        if (n == null) return;
        double sx = n.getScaleX(), sy = n.getScaleY();
        double tx = n.getTranslateX(), ty = n.getTranslateY();
        n.setOpacity(0);
        n.setScaleX(sx * fromScale);
        n.setScaleY(sy * fromScale);
        Timeline old = RUNNING_FADE.remove(n);
        if (old != null) old.stop();
        Timeline t = new Timeline(new KeyFrame(Duration.millis(millis),
                new KeyValue(n.opacityProperty(), 1, Interpolator.EASE_OUT),
                new KeyValue(n.scaleXProperty(), sx, Interpolator.EASE_OUT),
                new KeyValue(n.scaleYProperty(), sy, Interpolator.EASE_OUT),
                new KeyValue(n.translateXProperty(), tx),
                new KeyValue(n.translateYProperty(), ty)));
        RUNNING_FADE.put(n, t);
        t.setOnFinished(e -> { if (RUNNING_FADE.get(n) == t) RUNNING_FADE.remove(n); });
        t.play();
    }

    /** Staggers a group of nodes in from an offset, keeping any existing translate as the resting point. */
    static void staggerIn(List<? extends Node> nodes, double dx, double dy,
                          double millis, double stepMillis, double startDelayMillis) {
        if (nodes == null) return;
        double delay = startDelayMillis;
        for (Node n : nodes) {
            if (n == null) continue;
            slideFadeIn(n, dx, dy, millis, delay);
            delay += stepMillis;
        }
    }

}
