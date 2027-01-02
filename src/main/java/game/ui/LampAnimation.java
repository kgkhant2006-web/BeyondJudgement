package game.ui;

import javafx.animation.Animation;
import javafx.animation.FadeTransition;
import javafx.animation.Interpolator;
import javafx.animation.KeyFrame;
import javafx.animation.KeyValue;
import javafx.animation.RotateTransition;
import javafx.animation.Timeline;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.Pane;
import javafx.scene.paint.Color;
import javafx.scene.paint.CycleMethod;
import javafx.scene.paint.RadialGradient;
import javafx.scene.paint.Stop;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Ellipse;
import javafx.util.Duration;

import java.util.ArrayList;
import java.util.List;

/**
 * Reusable hanging-lamp ambience: the extracted pixel-art lamp swings very gently from its chain
 * pivot ({@link RotateTransition}), a soft shadow sways in step ({@link Timeline}), the warm amber
 * glow breathes with rare low-intensity dips ({@link Timeline}), and the bulb carries a subtle
 * shimmer ({@link FadeTransition}). Every node is mouse-transparent; call {@link #start()} and
 * {@link #stop()} with the host screen's lifecycle.
 */
final class LampAnimation extends Pane {
    private static final double SWING_MS = 4200;
    private static final String LAMP_ART = "assets/ambient/lamp/hanging_lamp.png";

    private final List<Animation> animations = new ArrayList<>();
    private final double bulbX, bulbY;
    private boolean running;

    /**
     * @param layerW  width of the coordinate space this component is placed in
     * @param layerH  height of that space
     * @param centerX x of the lamp's chain pivot in layer coordinates
     * @param topY    y of the top of the lamp sprite in layer coordinates
     * @param scale   pixel scale for the lamp sprite (e.g. 1.25)
     */
    LampAnimation(double layerW, double layerH, double centerX, double topY, double scale) {
        setPrefSize(layerW, layerH);
        setMinSize(layerW, layerH);
        setMaxSize(layerW, layerH);
        setMouseTransparent(true);
        setPickOnBounds(false);

        Image lampImg = Fx.img(LAMP_ART);
        double w = (lampImg == null ? 119 : lampImg.getWidth()) * scale;
        double h = (lampImg == null ? 186 : lampImg.getHeight()) * scale;
        bulbX = centerX;
        bulbY = topY + h * 0.93;

        // Soft moving shadow on the wall behind / below the shade.
        Ellipse shadow = new Ellipse(centerX, topY + h * 0.80, w * 0.64, h * 0.12);
        shadow.setMouseTransparent(true);
        shadow.setFill(new RadialGradient(0, 0, 0.5, 0.5, 0.5, true, CycleMethod.NO_CYCLE,
                new Stop(0, Color.rgb(10, 6, 4, 0.58)),
                new Stop(0.55, Color.rgb(10, 6, 4, 0.30)),
                new Stop(1, Color.rgb(10, 6, 4, 0))));

        // Warm desk-lamp pool and tighter core over the wall / board.
        Circle halo = OuterAtmosphere.warmGlow(centerX, bulbY, 250, 0.22);
        halo.setOpacity(0.72);
        Circle core = OuterAtmosphere.warmGlow(centerX, bulbY + 6, 98, 0.26);
        core.setOpacity(0.75);

        // Tiny bright bulb shimmer.
        Circle bulbSpark = new Circle(bulbX, bulbY, 26);
        bulbSpark.setMouseTransparent(true);
        bulbSpark.setFill(new RadialGradient(0, 0, 0.5, 0.5, 0.5, true, CycleMethod.NO_CYCLE,
                new Stop(0, Color.rgb(255, 246, 214, 0.50)),
                new Stop(0.5, Color.rgb(255, 202, 120, 0.18)),
                new Stop(1, Color.rgb(255, 180, 90, 0))));
        bulbSpark.setOpacity(0.45);

        ImageView lamp = new ImageView(lampImg);
        lamp.setFitWidth(w);
        lamp.setFitHeight(h);
        lamp.setPreserveRatio(false);
        lamp.setSmooth(false);
        lamp.setMouseTransparent(true);
        // A zero-size pivot at the ceiling mount: JavaFX rotates the pivot around its own centre
        // (the mount point), so the chain stays put while the shade sways gently below.
        Pane pivot = new Pane();
        pivot.setPrefSize(0, 0);
        pivot.setMinSize(0, 0);
        pivot.setMaxSize(0, 0);
        pivot.setMouseTransparent(true);
        pivot.setPickOnBounds(false);
        pivot.setLayoutX(centerX);
        pivot.setLayoutY(topY);
        lamp.setLayoutX(-w / 2.0);
        lamp.setLayoutY(0);
        pivot.getChildren().add(lamp);

        getChildren().addAll(shadow, halo, core, bulbSpark, pivot);

        // Gentle swing around the ceiling mount pivot.
        RotateTransition swing = new RotateTransition(Duration.millis(SWING_MS), pivot);
        swing.setFromAngle(-2.2);
        swing.setToAngle(2.2);
        swing.setAutoReverse(true);
        swing.setCycleCount(Animation.INDEFINITE);
        swing.setInterpolator(Interpolator.EASE_BOTH);
        animations.add(swing);

        // Shadow follows the swing with a tiny lateral drift.
        Timeline shadowSway = new Timeline(
                new KeyFrame(Duration.ZERO, new KeyValue(shadow.translateXProperty(), -4.0, Interpolator.EASE_BOTH)),
                new KeyFrame(Duration.millis(SWING_MS), new KeyValue(shadow.translateXProperty(), 4.0, Interpolator.EASE_BOTH)));
        shadowSway.setAutoReverse(true);
        shadowSway.setCycleCount(Animation.INDEFINITE);
        animations.add(shadowSway);

        // Slow glow breath with rare, brief low-intensity bulb dips.
        Timeline flicker = new Timeline(
                new KeyFrame(Duration.ZERO,
                        new KeyValue(halo.opacityProperty(), 0.62, Interpolator.EASE_BOTH),
                        new KeyValue(core.opacityProperty(), 0.64, Interpolator.EASE_BOTH)),
                new KeyFrame(Duration.millis(1700),
                        new KeyValue(halo.opacityProperty(), 0.82, Interpolator.EASE_BOTH),
                        new KeyValue(core.opacityProperty(), 0.86, Interpolator.EASE_BOTH)),
                new KeyFrame(Duration.millis(2150),
                        new KeyValue(halo.opacityProperty(), 0.70, Interpolator.EASE_BOTH),
                        new KeyValue(core.opacityProperty(), 0.73, Interpolator.EASE_BOTH)),
                new KeyFrame(Duration.millis(3980),
                        new KeyValue(halo.opacityProperty(), 0.84, Interpolator.EASE_BOTH),
                        new KeyValue(core.opacityProperty(), 0.87, Interpolator.EASE_BOTH)),
                new KeyFrame(Duration.millis(4028),
                        new KeyValue(halo.opacityProperty(), 0.58, Interpolator.LINEAR),
                        new KeyValue(core.opacityProperty(), 0.61, Interpolator.LINEAR)),
                new KeyFrame(Duration.millis(4068),
                        new KeyValue(halo.opacityProperty(), 0.82, Interpolator.EASE_BOTH),
                        new KeyValue(core.opacityProperty(), 0.84, Interpolator.EASE_BOTH)),
                new KeyFrame(Duration.millis(4105),
                        new KeyValue(halo.opacityProperty(), 0.64, Interpolator.LINEAR),
                        new KeyValue(core.opacityProperty(), 0.67, Interpolator.LINEAR)),
                new KeyFrame(Duration.millis(4180),
                        new KeyValue(halo.opacityProperty(), 0.82, Interpolator.EASE_BOTH),
                        new KeyValue(core.opacityProperty(), 0.84, Interpolator.EASE_BOTH)),
                new KeyFrame(Duration.millis(5800),
                        new KeyValue(halo.opacityProperty(), 0.72, Interpolator.EASE_BOTH),
                        new KeyValue(core.opacityProperty(), 0.75, Interpolator.EASE_BOTH)),
                new KeyFrame(Duration.millis(7000),
                        new KeyValue(halo.opacityProperty(), 0.78, Interpolator.EASE_BOTH),
                        new KeyValue(core.opacityProperty(), 0.80, Interpolator.EASE_BOTH)),
                new KeyFrame(Duration.millis(7800),
                        new KeyValue(halo.opacityProperty(), 0.62, Interpolator.EASE_BOTH),
                        new KeyValue(core.opacityProperty(), 0.64, Interpolator.EASE_BOTH)));
        flicker.setCycleCount(Animation.INDEFINITE);
        animations.add(flicker);

        // Slow warm-light drift over the desk.
        Timeline drift = new Timeline(
                new KeyFrame(Duration.ZERO,
                        new KeyValue(halo.translateXProperty(), 0),
                        new KeyValue(halo.translateYProperty(), 0),
                        new KeyValue(core.translateXProperty(), 0),
                        new KeyValue(core.translateYProperty(), 0)),
                new KeyFrame(Duration.millis(5400),
                        new KeyValue(halo.translateXProperty(), 13, Interpolator.EASE_BOTH),
                        new KeyValue(halo.translateYProperty(), -5, Interpolator.EASE_BOTH),
                        new KeyValue(core.translateXProperty(), 8, Interpolator.EASE_BOTH),
                        new KeyValue(core.translateYProperty(), -3, Interpolator.EASE_BOTH)));
        drift.setAutoReverse(true);
        drift.setCycleCount(Animation.INDEFINITE);
        animations.add(drift);

        // Subtle shimmer right at the bulb.
        FadeTransition pulse = new FadeTransition(Duration.millis(2100), bulbSpark);
        pulse.setFromValue(0.30);
        pulse.setToValue(0.72);
        pulse.setAutoReverse(true);
        pulse.setCycleCount(Animation.INDEFINITE);
        pulse.setInterpolator(Interpolator.EASE_BOTH);
        animations.add(pulse);
    }

    /** Lamp bulb centre in the component's layer coordinates. */
    double bulbX() { return bulbX; }
    double bulbY() { return bulbY; }

    void start() {
        if (running) return;
        running = true;
        for (Animation a : animations) a.play();
    }

    void stop() {
        running = false;
        for (Animation a : animations) a.stop();
    }
}
