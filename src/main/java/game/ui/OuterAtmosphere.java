package game.ui;

import javafx.animation.Animation;
import javafx.animation.Interpolator;
import javafx.animation.KeyFrame;
import javafx.animation.KeyValue;
import javafx.animation.Timeline;
import javafx.scene.Node;
import javafx.scene.paint.Color;
import javafx.scene.paint.CycleMethod;
import javafx.scene.paint.RadialGradient;
import javafx.scene.paint.Stop;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Rectangle;
import javafx.util.Duration;

/**
 * Shared outer-screen atmosphere: gentle vignette, warm desk-lamp glow and a slow breathing
 * light with rare, low-intensity dips. Nothing here flashes or shakes; all timelines are
 * indefinite and must be stopped by the screen's leave().
 */
final class OuterAtmosphere {
    private OuterAtmosphere() { }

    /** Soft darkened corners over the 1280x720 screen. */
    static Rectangle vignette() {
        Rectangle v = new Rectangle(App.W, App.H);
        v.setFill(new RadialGradient(0, 0, 0.5, 0.5, 0.78, true, CycleMethod.NO_CYCLE,
                new Stop(0.44, Color.rgb(0, 0, 0, 0)), new Stop(1, Color.rgb(8, 4, 2, 0.62))));
        v.setMouseTransparent(true);
        return v;
    }

    /** Warm radial lamp pool. */
    static Circle warmGlow(double cx, double cy, double radius, double alpha) {
        Circle c = new Circle(cx, cy, radius);
        c.setMouseTransparent(true);
        c.setFill(new RadialGradient(0, 0, 0.5, 0.5, 0.5, true, CycleMethod.NO_CYCLE,
                new Stop(0, Color.rgb(255, 222, 162, alpha)),
                new Stop(0.45, Color.rgb(255, 190, 108, alpha * 0.42)),
                new Stop(1, Color.rgb(255, 168, 76, 0))));
        return c;
    }

    /**
     * Slow, low-intensity lamp breath with an occasional brief dip (two close frames), looping
     * smoothly. The node opacity is kept between {@code low} and {@code high}; the dip only
     * drops slightly below {@code low} and never blacks out.
     */
    static Timeline ambientFlicker(Node glow, double low, double high, double cycleMillis) {
        if (glow == null) return null;
        double c = Math.max(1600, cycleMillis);
        double dip = low * 0.72;
        glow.setOpacity(low);
        Timeline t = new Timeline(
                new KeyFrame(Duration.ZERO, new KeyValue(glow.opacityProperty(), low, Interpolator.EASE_BOTH)),
                new KeyFrame(Duration.millis(c * 0.22), new KeyValue(glow.opacityProperty(), high, Interpolator.EASE_BOTH)),
                new KeyFrame(Duration.millis(c * 0.36), new KeyValue(glow.opacityProperty(), low * 0.88, Interpolator.EASE_BOTH)),
                new KeyFrame(Duration.millis(c * 0.58), new KeyValue(glow.opacityProperty(), high * 0.97, Interpolator.EASE_BOTH)),
                new KeyFrame(Duration.millis(c * 0.70), new KeyValue(glow.opacityProperty(), high * 0.96, Interpolator.LINEAR)),
                new KeyFrame(Duration.millis(c * 0.705), new KeyValue(glow.opacityProperty(), dip, Interpolator.LINEAR)),
                new KeyFrame(Duration.millis(c * 0.72), new KeyValue(glow.opacityProperty(), low * 1.08, Interpolator.LINEAR)),
                new KeyFrame(Duration.millis(c * 0.73), new KeyValue(glow.opacityProperty(), low * 0.82, Interpolator.LINEAR)),
                new KeyFrame(Duration.millis(c * 0.75), new KeyValue(glow.opacityProperty(), high * 0.92, Interpolator.EASE_BOTH)),
                new KeyFrame(Duration.millis(c * 0.88), new KeyValue(glow.opacityProperty(), low * 0.95, Interpolator.EASE_BOTH)),
                new KeyFrame(Duration.millis(c), new KeyValue(glow.opacityProperty(), low, Interpolator.EASE_BOTH)));
        t.setCycleCount(Animation.INDEFINITE);
        return t;
    }
}
