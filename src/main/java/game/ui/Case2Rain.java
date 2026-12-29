package game.ui;

import javafx.animation.AnimationTimer;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import javafx.scene.shape.ClosePath;
import javafx.scene.shape.FillRule;
import javafx.scene.shape.HLineTo;
import javafx.scene.shape.LineTo;
import javafx.scene.shape.MoveTo;
import javafx.scene.shape.Path;
import javafx.scene.shape.QuadCurveTo;
import javafx.scene.shape.VLineTo;

import java.util.List;
import java.util.Random;

/**
 * Case 2's ambient rain, drawn in code like Case 4's weather but clipped to the glass / outdoor
 * openings of the current background. The clip is an even-odd path in the fixed 1280x720 logical
 * screen space, so it stays aligned with the background at every window size (the whole screen is
 * scaled uniformly by App). The canvas sits beneath the object/dialogue layers and ignores the mouse.
 */
final class Case2Rain extends Canvas {
    private static final int RAIN = 260;
    private final Random rnd = new Random();
    private final double[] x = new double[RAIN];
    private final double[] y = new double[RAIN];
    private final double[] z = new double[RAIN];
    private long last;

    private final AnimationTimer timer = new AnimationTimer() {
        @Override public void handle(long now) {
            double dt = last == 0L ? 0.016 : Math.min(0.05, (now - last) / 1_000_000_000.0);
            last = now;
            draw(dt);
        }
    };

    Case2Rain(double w, double h) {
        super(w, h);
        setMouseTransparent(true);
        setVisible(false);
    }

    /** Show rain clipped for this background, or hide + stop the timer when it has no opening. */
    void show(String bgPath) {
        List<Object> shapes = Case2RainGeometry.clip(bgPath);
        if (shapes.isEmpty()) {
            stop();
            return;
        }
        Path clip = buildClip(shapes);
        setClip(clip);
        if (isVisible()) return;
        // Seed fresh whenever the layer becomes visible again so drops do not bunch up in one place.
        seed();
        getGraphicsContext2D().clearRect(0, 0, getWidth(), getHeight());
        setVisible(true);
        last = 0L;
        timer.start();
    }

    /** Stop drawing and hide the layer (used when the background changes to one without glass). */
    void stop() {
        timer.stop();
        last = 0L;
        setVisible(false);
    }

    /** Hard stop when leaving the game screen. */
    void leave() {
        stop();
        getGraphicsContext2D().clearRect(0, 0, getWidth(), getHeight());
    }

    private void seed() {
        for (int i = 0; i < RAIN; i++) {
            x[i] = rnd.nextDouble() * (getWidth() + 40);
            y[i] = rnd.nextDouble() * getHeight();
            z[i] = 0.35 + rnd.nextDouble() * 0.65;
        }
    }

    private void draw(double dt) {
        GraphicsContext g = getGraphicsContext2D();
        double w = getWidth(), h = getHeight();
        g.clearRect(0, 0, w, h);
        for (int i = 0; i < RAIN; i++) {
            y[i] += 900 * z[i] * dt;
            x[i] -= 140 * z[i] * dt;
            if (y[i] > h) {
                y[i] = -30;
                x[i] = rnd.nextDouble() * (w + 120);
            }
            g.setStroke(Color.rgb(185, 205, 245, 0.1 + 0.3 * z[i]));
            g.setLineWidth(z[i] * 1.6);
            g.strokeLine(x[i], y[i], x[i] - 4 * z[i], y[i] + 26 * z[i]);
        }
    }

    private static Path buildClip(List<Object> shapes) {
        Path path = new Path();
        path.setFill(Color.BLACK);   // a Path with no fill clips everything away
        path.setFillRule(FillRule.EVEN_ODD);
        for (Object o : shapes) {
            if (o instanceof Case2RainGeometry.RoundRect r) addRoundRect(path, r);
            else if (o instanceof Case2RainGeometry.Poly p) addPoly(path, p);
        }
        return path;
    }

    private static void addPoly(Path path, Case2RainGeometry.Poly p) {
        double[] pts = p.pts();
        if (pts.length < 6) return;
        path.getElements().add(new MoveTo(pts[0], pts[1]));
        for (int i = 2; i + 1 < pts.length; i += 2) path.getElements().add(new LineTo(pts[i], pts[i + 1]));
        path.getElements().add(new ClosePath());
    }

    private static void addRoundRect(Path path, Case2RainGeometry.RoundRect r) {
        double x = r.x(), y = r.y(), w = r.w(), h = r.h();
        double rad = Math.min(r.r(), Math.min(w, h) / 2);
        if (rad <= 0) {
            path.getElements().addAll(new MoveTo(x, y), new HLineTo(x + w), new VLineTo(y + h),
                    new HLineTo(x), new ClosePath());
            return;
        }
        path.getElements().addAll(
                new MoveTo(x + rad, y),
                new HLineTo(x + w - rad),
                new QuadCurveTo(x + w, y, x + w, y + rad),
                new VLineTo(y + h - rad),
                new QuadCurveTo(x + w, y + h, x + w - rad, y + h),
                new HLineTo(x + rad),
                new QuadCurveTo(x, y + h, x, y + h - rad),
                new VLineTo(y + rad),
                new QuadCurveTo(x, y, x + rad, y),
                new ClosePath());
    }
}
