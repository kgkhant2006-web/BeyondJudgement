package game.ui;

import javafx.animation.Animation;
import javafx.animation.Interpolator;
import javafx.animation.KeyFrame;
import javafx.animation.KeyValue;
import javafx.animation.Timeline;
import javafx.scene.Group;
import javafx.scene.layout.Pane;
import javafx.scene.paint.Color;
import javafx.scene.paint.CycleMethod;
import javafx.scene.paint.LinearGradient;
import javafx.scene.paint.Stop;
import javafx.scene.shape.Line;
import javafx.scene.shape.Rectangle;
import javafx.util.Duration;

import java.util.Random;

/**
 * Small night-time arched window with subtle rain streaks, used as the perch backdrop behind the
 * office raven. Purely decorative: the whole component and every child are mouse-transparent.
 * The slow rain timeline is started and stopped with the office screen's lifecycle.
 */
final class RainWindow extends Pane {
    private final Timeline rainLoop;
    private boolean running;

    RainWindow(double w, double h) {
        setPrefSize(w, h);
        setMinSize(w, h);
        setMaxSize(w, h);
        setMouseTransparent(true);
        setPickOnBounds(false);

        // Dark wooden outer frame, slightly larger than the glass.
        Rectangle frame = new Rectangle(-6, -6, w + 12, h + 18);
        frame.setArcWidth(46);
        frame.setArcHeight(46);
        frame.setFill(Color.rgb(16, 11, 9, 0.92));
        frame.setStroke(Color.web("#3a2a1c"));
        frame.setStrokeWidth(3);
        frame.setMouseTransparent(true);

        // Rounded glass pane, clipped so rain and glow stay inside.
        Pane glass = new Pane();
        glass.setPrefSize(w, h);
        glass.setMinSize(w, h);
        glass.setMaxSize(w, h);
        glass.setMouseTransparent(true);
        Rectangle clip = new Rectangle(0, 0, w, h);
        clip.setArcWidth(40);
        clip.setArcHeight(40);
        glass.setClip(clip);

        Rectangle night = new Rectangle(0, 0, w, h);
        night.setFill(new LinearGradient(0, 0, 0, 1, true, CycleMethod.NO_CYCLE,
                new Stop(0, Color.web("#1b273a")),
                new Stop(0.55, Color.web("#121c2c")),
                new Stop(1, Color.web("#0b1220"))));
        night.setMouseTransparent(true);

        // Faint street/city glow low in the glass.
        Rectangle streetGlow = new Rectangle(-10, h - 54, w + 20, 74);
        streetGlow.setFill(new LinearGradient(0, 0, 0, 1, true, CycleMethod.NO_CYCLE,
                new Stop(0, Color.rgb(70, 82, 104, 0)),
                new Stop(1, Color.rgb(78, 88, 108, 0.34))));
        streetGlow.setMouseTransparent(true);

        // Sparse slanted rain streaks tiled vertically for a seamless slow loop.
        Group rain = new Group();
        rain.setMouseTransparent(true);
        Random r = new Random(19);
        for (int i = 0; i < 10; i++) {
            double x = 8 + r.nextDouble() * (w - 14);
            double y = r.nextDouble() * h;
            double len = 8 + r.nextDouble() * 18;
            double slant = 2 + r.nextDouble() * 4;
            double alpha = 0.10 + r.nextDouble() * 0.20;
            for (double off : new double[]{0, -h}) {
                Line ln = new Line(x, y + off, x - slant, y + len + off);
                ln.setStroke(Color.rgb(170, 190, 215, alpha));
                ln.setStrokeWidth(1);
                ln.setMouseTransparent(true);
                rain.getChildren().add(ln);
            }
        }
        rainLoop = new Timeline(
                new KeyFrame(Duration.ZERO, new KeyValue(rain.translateYProperty(), 0)),
                new KeyFrame(Duration.millis(2300), new KeyValue(rain.translateYProperty(), h, Interpolator.LINEAR)));
        rainLoop.setCycleCount(Animation.INDEFINITE);

        // Mullions and a thin glass highlight.
        Rectangle vMullion = new Rectangle(w / 2.0 - 2.5, 0, 5, h);
        vMullion.setFill(Color.rgb(18, 13, 10, 0.94));
        vMullion.setMouseTransparent(true);
        Rectangle hMullion = new Rectangle(0, h * 0.46 - 2.5, w, 5);
        hMullion.setFill(Color.rgb(18, 13, 10, 0.94));
        hMullion.setMouseTransparent(true);
        Rectangle edge = new Rectangle(1, 1, w - 2, h - 2);
        edge.setArcWidth(38);
        edge.setArcHeight(38);
        edge.setFill(null);
        edge.setStroke(Color.rgb(150, 170, 200, 0.16));
        edge.setStrokeWidth(1.2);
        edge.setMouseTransparent(true);

        glass.getChildren().addAll(night, streetGlow, rain, vMullion, hMullion, edge);

        // Wooden sill and its small drop shadow.
        Rectangle sill = new Rectangle(-12, h - 1, w + 24, 11);
        sill.setArcWidth(6);
        sill.setArcHeight(6);
        sill.setFill(Color.web("#261b13"));
        sill.setStroke(Color.web("#4b3722"));
        sill.setStrokeWidth(1);
        sill.setMouseTransparent(true);
        Rectangle sillShadow = new Rectangle(-9, h + 10, w + 18, 3);
        sillShadow.setFill(Color.rgb(8, 6, 5, 0.86));
        sillShadow.setMouseTransparent(true);

        getChildren().addAll(frame, glass, sill, sillShadow);
    }

    void start() {
        if (running) return;
        running = true;
        rainLoop.play();
    }

    void stop() {
        running = false;
        rainLoop.stop();
    }
}
