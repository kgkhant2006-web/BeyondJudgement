package game.ui;

import javafx.animation.Animation;
import javafx.animation.Interpolator;
import javafx.animation.KeyFrame;
import javafx.animation.KeyValue;
import javafx.animation.Timeline;
import javafx.beans.value.ChangeListener;
import javafx.beans.value.ObservableValue;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.input.MouseEvent;
import javafx.scene.shape.Rectangle;
import javafx.util.Duration;

import java.util.ArrayList;
import java.util.List;
import java.util.WeakHashMap;

/**
 * Small, dependency-free motion helpers for JavaFX. Everything is short and subtle so
 * entrances feel instant; transforms never change layout. Animations always play.
 */
final class Motion {
    private static final WeakHashMap<Node, Timeline> RUNNING_FADE = new WeakHashMap<>();
    private static final WeakHashMap<Node, Timeline> RUNNING_SHAKE = new WeakHashMap<>();
    private static final WeakHashMap<Node, Double> SHAKE_BASE = new WeakHashMap<>();
    private static final WeakHashMap<Node, Timeline> RUNNING_PULSE = new WeakHashMap<>();
    private static final WeakHashMap<Node, double[]> PULSE_BASE = new WeakHashMap<>();
    private static final WeakHashMap<Node, Timeline> RUNNING_GLIDE = new WeakHashMap<>();
    private static final WeakHashMap<Node, Timeline> RUNNING_SCALE = new WeakHashMap<>();
    private static final WeakHashMap<Rectangle, Timeline> RUNNING_WIDTH = new WeakHashMap<>();

    private Motion() { }

    /** Fades a node in while sliding it a few pixels to its resting position. */
    static Timeline slideFadeIn(Node n, double dx, double dy, double millis, double delayMillis) {
        if (n == null) return null;
        double baseX = n.getTranslateX(), baseY = n.getTranslateY();
        Timeline old = RUNNING_FADE.remove(n);
        if (old != null) old.stop();
        n.setOpacity(0);
        n.setTranslateX(baseX + dx);
        n.setTranslateY(baseY + dy);
        Timeline t = new Timeline(new KeyFrame(Duration.millis(millis),
                new KeyValue(n.opacityProperty(), 1, Interpolator.EASE_OUT),
                new KeyValue(n.translateXProperty(), baseX, Interpolator.EASE_OUT),
                new KeyValue(n.translateYProperty(), baseY, Interpolator.EASE_OUT)));
        if (delayMillis > 0) t.setDelay(Duration.millis(delayMillis));
        RUNNING_FADE.put(n, t);
        t.setOnFinished(e -> { if (RUNNING_FADE.get(n) == t) RUNNING_FADE.remove(n); });
        t.play();
        return t;
    }

    /** Fades and scales a node up from a slightly smaller size. */
    static Timeline popIn(Node n, double millis, double fromScale) {
        return popIn(n, millis, fromScale, 0);
    }

    /** Delayed pop-in, useful for stamps and small pieces that follow a card entrance. */
    static Timeline popIn(Node n, double millis, double fromScale, double delayMillis) {
        if (n == null) return null;
        double sx = n.getScaleX(), sy = n.getScaleY();
        double tx = n.getTranslateX(), ty = n.getTranslateY();
        Timeline old = RUNNING_FADE.remove(n);
        if (old != null) old.stop();
        n.setOpacity(0);
        n.setScaleX(sx * fromScale);
        n.setScaleY(sy * fromScale);
        Timeline t = new Timeline(new KeyFrame(Duration.millis(millis),
                new KeyValue(n.opacityProperty(), 1, Interpolator.EASE_OUT),
                new KeyValue(n.scaleXProperty(), sx, Interpolator.EASE_OUT),
                new KeyValue(n.scaleYProperty(), sy, Interpolator.EASE_OUT),
                new KeyValue(n.translateXProperty(), tx),
                new KeyValue(n.translateYProperty(), ty)));
        if (delayMillis > 0) t.setDelay(Duration.millis(delayMillis));
        RUNNING_FADE.put(n, t);
        t.setOnFinished(e -> { if (RUNNING_FADE.get(n) == t) RUNNING_FADE.remove(n); });
        t.play();
        return t;
    }

    /** Fades a panel in while lifting it and settling its scale. */
    static Timeline enterPanel(Node n, double dy, double fromScale, double millis, double delayMillis) {
        if (n == null) return null;
        double sx = n.getScaleX(), sy = n.getScaleY();
        double ty = n.getTranslateY();
        Timeline old = RUNNING_FADE.remove(n);
        if (old != null) old.stop();
        n.setOpacity(0);
        n.setTranslateY(ty + dy);
        n.setScaleX(sx * fromScale);
        n.setScaleY(sy * fromScale);
        Timeline t = new Timeline(new KeyFrame(Duration.millis(millis),
                new KeyValue(n.opacityProperty(), 1, Interpolator.EASE_OUT),
                new KeyValue(n.translateYProperty(), ty, Interpolator.EASE_OUT),
                new KeyValue(n.scaleXProperty(), sx, Interpolator.EASE_OUT),
                new KeyValue(n.scaleYProperty(), sy, Interpolator.EASE_OUT)));
        if (delayMillis > 0) t.setDelay(Duration.millis(delayMillis));
        RUNNING_FADE.put(n, t);
        t.setOnFinished(e -> { if (RUNNING_FADE.get(n) == t) RUNNING_FADE.remove(n); });
        t.play();
        return t;
    }

    /** Fades a panel in while "unfolding" it vertically and lifting it into place, like an opened folder. */
    static Timeline unfoldPanel(Node n, double fromScaleX, double fromScaleY, double dy,
                                double millis, double delayMillis) {
        if (n == null) return null;
        double sx = n.getScaleX(), sy = n.getScaleY();
        double ty = n.getTranslateY();
        Timeline old = RUNNING_FADE.remove(n);
        if (old != null) old.stop();
        n.setOpacity(0);
        n.setTranslateY(ty + dy);
        n.setScaleX(sx * fromScaleX);
        n.setScaleY(sy * fromScaleY);
        Timeline t = new Timeline(new KeyFrame(Duration.millis(Math.max(80, millis)),
                new KeyValue(n.opacityProperty(), 1, Interpolator.EASE_OUT),
                new KeyValue(n.translateYProperty(), ty, Interpolator.EASE_OUT),
                new KeyValue(n.scaleXProperty(), sx, Interpolator.EASE_OUT),
                new KeyValue(n.scaleYProperty(), sy, Interpolator.EASE_OUT)));
        if (delayMillis > 0) t.setDelay(Duration.millis(delayMillis));
        RUNNING_FADE.put(n, t);
        t.setOnFinished(e -> { if (RUNNING_FADE.get(n) == t) RUNNING_FADE.remove(n); });
        t.play();
        return t;
    }

    /** Lifts and settles a panel without touching opacity, for content the modal host already fades in. */
    static Timeline panelRise(Node n, double dy, double fromScale, double millis) {
        if (n == null) return null;
        Timeline old = RUNNING_FADE.remove(n);
        if (old != null) old.stop();
        double sx = n.getScaleX(), sy = n.getScaleY();
        double ty = n.getTranslateY();
        n.setTranslateY(ty + dy);
        n.setScaleX(sx * fromScale);
        n.setScaleY(sy * fromScale);
        Timeline t = new Timeline(new KeyFrame(Duration.millis(Math.max(80, millis)),
                new KeyValue(n.translateYProperty(), ty, Interpolator.EASE_OUT),
                new KeyValue(n.scaleXProperty(), sx, Interpolator.EASE_OUT),
                new KeyValue(n.scaleYProperty(), sy, Interpolator.EASE_OUT)));
        RUNNING_FADE.put(n, t);
        t.setOnFinished(e -> { if (RUNNING_FADE.get(n) == t) RUNNING_FADE.remove(n); });
        t.play();
        return t;
    }

    /** Eases a node's translate position to a target, replacing any earlier glide on the same node. */
    static Timeline glide(Node n, double x, double y, double millis) {
        if (n == null) return null;
        Timeline old = RUNNING_GLIDE.remove(n);
        if (old != null) old.stop();
        Timeline t = new Timeline(new KeyFrame(Duration.millis(Math.max(40, millis)),
                new KeyValue(n.translateXProperty(), x, Interpolator.EASE_OUT),
                new KeyValue(n.translateYProperty(), y, Interpolator.EASE_OUT)));
        RUNNING_GLIDE.put(n, t);
        t.setOnFinished(e -> { if (RUNNING_GLIDE.get(n) == t) RUNNING_GLIDE.remove(n); });
        t.play();
        return t;
    }

    /** Eases a node to a new scale, replacing any earlier scale tween on the same node. */
    static Timeline scaleTo(Node n, double scale, double millis) {
        return scaleTo(n, scale, scale, millis);
    }

    static Timeline scaleTo(Node n, double scaleX, double scaleY, double millis) {
        if (n == null) return null;
        Timeline old = RUNNING_SCALE.remove(n);
        if (old != null) old.stop();
        Timeline t = new Timeline(new KeyFrame(Duration.millis(Math.max(40, millis)),
                new KeyValue(n.scaleXProperty(), scaleX, Interpolator.EASE_OUT),
                new KeyValue(n.scaleYProperty(), scaleY, Interpolator.EASE_OUT)));
        RUNNING_SCALE.put(n, t);
        t.setOnFinished(e -> { if (RUNNING_SCALE.get(n) == t) RUNNING_SCALE.remove(n); });
        t.play();
        return t;
    }

    /**
     * Adds a reusable hover scale response without disturbing click/armed feedback on other controls.
     * Uses event handlers (not on* properties), so existing click/hover handlers keep working.
     */
    static void hoverScale(Node n, double scale, double inMillis, double outMillis) {
        interactive(n, scale, scale * 0.97, inMillis, outMillis);
    }

    /**
     * Reusable outer-UI interaction helper: hovers gently up, presses down, and eases back.
     * Installed once per node; safe with existing onMouseClicked/onMouseEntered handlers and with
     * disabled buttons. Uses the shared scale tween map so rapid enter/exit/press never stacks.
     * Buttons that already use {@link #tactile(Button)} keep their armed press feedback instead.
     */
    static void interactive(Node n, double hoverScale, double pressScale, double inMillis, double outMillis) {
        if (n == null) return;
        if (Boolean.TRUE.equals(n.getProperties().get("motionInteractive"))) return;
        n.getProperties().put("motionInteractive", Boolean.TRUE);
        n.getProperties().put("motionHoverScale", hoverScale);
        n.addEventHandler(MouseEvent.MOUSE_ENTERED, e -> {
            if (!n.isDisabled()) scaleTo(n, hoverScale, inMillis);
        });
        n.addEventHandler(MouseEvent.MOUSE_EXITED, e -> {
            scaleTo(n, 1.0, outMillis);
        });
        if (Boolean.TRUE.equals(n.getProperties().get("motionTactile"))) return;
        n.addEventHandler(MouseEvent.MOUSE_PRESSED, e -> {
            if (!n.isDisabled()) scaleTo(n, pressScale, 70);
        });
        n.addEventHandler(MouseEvent.MOUSE_RELEASED, e -> {
            if (!n.isDisabled() && n.isHover()) scaleTo(n, hoverScale, 130);
            else scaleTo(n, 1.0, outMillis);
        });
    }

    /** Animates a rectangle's width to a target value, replacing any earlier width tween on it. */
    static Timeline widthTo(Rectangle r, double width, double millis, double delayMillis) {
        if (r == null) return null;
        Timeline old = RUNNING_WIDTH.remove(r);
        if (old != null) old.stop();
        Timeline t = new Timeline(new KeyFrame(Duration.millis(Math.max(80, millis)),
                new KeyValue(r.widthProperty(), Math.max(0, width), Interpolator.EASE_OUT)));
        if (delayMillis > 0) t.setDelay(Duration.millis(delayMillis));
        RUNNING_WIDTH.put(r, t);
        t.setOnFinished(e -> { if (RUNNING_WIDTH.get(r) == t) RUNNING_WIDTH.remove(r); });
        t.play();
        return t;
    }

    /** Slow, endless opacity breath between two levels. Stop it when the screen or panel leaves. */
    static Timeline breatheOpacity(Node n, double low, double high, double millis, double delayMillis) {
        if (n == null) return null;
        n.setOpacity(low);
        Timeline t = new Timeline(
                new KeyFrame(Duration.ZERO, new KeyValue(n.opacityProperty(), low, Interpolator.EASE_BOTH)),
                new KeyFrame(Duration.millis(Math.max(200, millis)),
                        new KeyValue(n.opacityProperty(), high, Interpolator.EASE_BOTH)));
        t.setAutoReverse(true);
        t.setCycleCount(Animation.INDEFINITE);
        if (delayMillis > 0) t.setDelay(Duration.millis(delayMillis));
        t.play();
        return t;
    }

    /** Plays one-shot animations now and stops them if the host leaves the scene (modal closed / screen removed). */
    static void playScoped(Node host, Animation... animations) {
        if (animations == null) return;
        List<Animation> started = new ArrayList<>();
        for (Animation a : animations) {
            if (a == null) continue;
            started.add(a);
            if (a.getStatus() != Animation.Status.RUNNING) a.play();
        }
        if (host == null || started.isEmpty()) return;
        final boolean[] attached = {host.getScene() != null};
        final ChangeListener<Scene>[] listenerHolder = new ChangeListener[1];
        final Runnable[] cleanup = new Runnable[1];
        cleanup[0] = () -> {
            ChangeListener<Scene> l = listenerHolder[0];
            if (l != null) host.sceneProperty().removeListener(l);
        };
        ChangeListener<Scene> sceneListener = new ChangeListener<>() {
            @Override public void changed(ObservableValue<? extends Scene> obs, Scene oldScene, Scene newScene) {
                if (newScene != null) {
                    attached[0] = true;
                } else if (attached[0]) {
                    for (Animation a : started) a.stop();
                    cleanup[0].run();
                }
            }
        };
        listenerHolder[0] = sceneListener;
        host.sceneProperty().addListener(sceneListener);
        // Detach the scene listener as soon as every animation in this batch has finished or been stopped.
        final int[] running = {started.size()};
        for (Animation a : started) {
            a.statusProperty().addListener((obs, oldStatus, newStatus) -> {
                if (newStatus == Animation.Status.STOPPED || newStatus == Animation.Status.PAUSED) {
                    if (running[0] > 0) running[0]--;
                    if (running[0] == 0) cleanup[0].run();
                }
            });
        }
    }

    /** Keeps an ongoing ambient animation running only while the host is attached to a scene. */
    static void bindToScene(Node host, Animation... animations) {
        if (host == null || animations == null) return;
        List<Animation> list = new ArrayList<>();
        for (Animation a : animations) if (a != null) list.add(a);
        if (list.isEmpty()) return;
        ChangeListener<Scene> listener = (obs, oldScene, newScene) -> {
            if (newScene != null) {
                for (Animation a : list) {
                    a.stop();
                    a.play();
                }
            } else {
                for (Animation a : list) a.stop();
            }
        };
        host.sceneProperty().addListener(listener);
        if (host.getScene() != null) {
            for (Animation a : list) {
                a.stop();
                a.play();
            }
        }
    }

    /** Staggers a group of nodes in from an offset, keeping any existing translate as the resting point. */
    static List<Timeline> staggerIn(List<? extends Node> nodes, double dx, double dy,
                                    double millis, double stepMillis, double startDelayMillis) {
        List<Timeline> started = new ArrayList<>();
        if (nodes == null) return started;
        double delay = startDelayMillis;
        for (Node n : nodes) {
            if (n == null) continue;
            Timeline t = slideFadeIn(n, dx, dy, millis, delay);
            if (t != null) started.add(t);
            delay += stepMillis;
        }
        return started;
    }

    /** Builds staggered lift-in timelines without changing opacity; the caller adds/plays them. */
    static List<Timeline> staggerLift(List<? extends Node> nodes, double dy, double millis,
                                      double stepMillis, double startDelayMillis) {
        List<Timeline> started = new ArrayList<>();
        if (nodes == null) return started;
        double delay = startDelayMillis;
        for (Node n : nodes) {
            if (n == null) continue;
            double baseY = n.getTranslateY();
            n.setTranslateY(baseY + dy);
            Timeline t = new Timeline(new KeyFrame(Duration.millis(Math.max(80, millis)),
                    new KeyValue(n.translateYProperty(), baseY, Interpolator.EASE_OUT)));
            if (delay > 0) t.setDelay(Duration.millis(delay));
            started.add(t);
            delay += stepMillis;
        }
        return started;
    }

    /** Stops every animation in a list; safe to call with nulls. */
    static void stopAll(Iterable<? extends Animation> animations) {
        if (animations == null) return;
        for (Animation a : animations) if (a != null) a.stop();
    }

    /** Short horizontal shake that returns the node to its resting translateX. */
    static Timeline shakeX(Node n, double amplitude, double millis) {
        if (n == null) return null;
        Timeline old = RUNNING_SHAKE.remove(n);
        if (old != null) old.stop();
        Double stored = SHAKE_BASE.get(n);
        double base = stored != null ? stored : n.getTranslateX();
        SHAKE_BASE.put(n, base);
        n.setTranslateX(base);
        double m = Math.max(80, millis);
        Timeline t = new Timeline(
                new KeyFrame(Duration.ZERO, new KeyValue(n.translateXProperty(), base)),
                new KeyFrame(Duration.millis(m * 0.18), new KeyValue(n.translateXProperty(), base - amplitude, Interpolator.EASE_OUT)),
                new KeyFrame(Duration.millis(m * 0.38), new KeyValue(n.translateXProperty(), base + amplitude * 0.80, Interpolator.EASE_BOTH)),
                new KeyFrame(Duration.millis(m * 0.58), new KeyValue(n.translateXProperty(), base - amplitude * 0.50, Interpolator.EASE_BOTH)),
                new KeyFrame(Duration.millis(m * 0.78), new KeyValue(n.translateXProperty(), base + amplitude * 0.25, Interpolator.EASE_BOTH)),
                new KeyFrame(Duration.millis(m), new KeyValue(n.translateXProperty(), base, Interpolator.EASE_OUT)));
        RUNNING_SHAKE.put(n, t);
        t.setOnFinished(e -> {
            if (RUNNING_SHAKE.get(n) == t) {
                RUNNING_SHAKE.remove(n);
                SHAKE_BASE.remove(n);
                n.setTranslateX(base);
            }
        });
        t.play();
        return t;
    }

    /** Brief scale pulse, then back to the node's resting scale. */
    static Timeline pulse(Node n, double peakScale, double millis) {
        if (n == null) return null;
        double[] stored = PULSE_BASE.get(n);
        if (stored == null) {
            stored = new double[]{n.getScaleX(), n.getScaleY()};
            PULSE_BASE.put(n, stored);
        }
        Timeline old = RUNNING_PULSE.remove(n);
        if (old != null) old.stop();
        double bx = stored[0], by = stored[1];
        n.setScaleX(bx);
        n.setScaleY(by);
        double m = Math.max(80, millis);
        Timeline t = new Timeline(
                new KeyFrame(Duration.ZERO,
                        new KeyValue(n.scaleXProperty(), bx), new KeyValue(n.scaleYProperty(), by)),
                new KeyFrame(Duration.millis(m * 0.42),
                        new KeyValue(n.scaleXProperty(), bx * peakScale, Interpolator.EASE_OUT),
                        new KeyValue(n.scaleYProperty(), by * peakScale, Interpolator.EASE_OUT)),
                new KeyFrame(Duration.millis(m),
                        new KeyValue(n.scaleXProperty(), bx, Interpolator.EASE_BOTH),
                        new KeyValue(n.scaleYProperty(), by, Interpolator.EASE_BOTH)));
        RUNNING_PULSE.put(n, t);
        t.setOnFinished(e -> {
            if (RUNNING_PULSE.get(n) == t) {
                RUNNING_PULSE.remove(n);
                PULSE_BASE.remove(n);
                n.setScaleX(bx);
                n.setScaleY(by);
            }
        });
        t.play();
        return t;
    }

    /** Small press-and-release response for a button, following its armed state (so releasing outside recovers). */
    static void tactile(javafx.scene.control.Button b) {
        if (b == null) return;
        if (Boolean.TRUE.equals(b.getProperties().get("motionTactile"))) return;
        b.getProperties().put("motionTactile", Boolean.TRUE);
        b.armedProperty().addListener((obs, was, armed) -> {
            if (armed) {
                scaleTo(b, 0.94, 70);
            } else {
                Object hover = b.getProperties().get("motionHoverScale");
                double target = b.isHover() && hover instanceof Number num ? num.doubleValue() : 1.0;
                scaleTo(b, target, 130);
            }
        });
    }
}
