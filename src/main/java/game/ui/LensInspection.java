package game.ui;

import javafx.geometry.Bounds;
import javafx.geometry.Point2D;
import javafx.scene.Group;
import javafx.scene.Node;
import javafx.scene.paint.Color;
import javafx.scene.paint.CycleMethod;
import javafx.scene.paint.RadialGradient;
import javafx.scene.paint.Stop;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Ellipse;
import javafx.scene.shape.Line;
import javafx.scene.shape.MoveTo;
import javafx.scene.shape.Path;
import javafx.scene.shape.QuadCurveTo;
import javafx.scene.shape.Rectangle;
import javafx.scene.shape.StrokeLineCap;
import javafx.scene.transform.Affine;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

/**
 * Optical-instrument inspection overlays shown inside the magnifying glass:
 * subtle feather/beak/claw sheen on the raven, a deep-red eye reflection that only appears
 * after the glass dwells on the raven's eye, warm metallic highlights on the lamp, paper
 * fibre detail on the profile tag, and tiny rain/glass glints on the window.
 *
 * <p>Every overlay is drawn in magnified lens-local coordinates and clipped by the lens glass.
 * Overlays fade smoothly in and out and reset when the lens is switched off/left.</p>
 */
final class LensInspection extends Group {
    private static final double EYE_DWELL_SECONDS = 0.55;

    private static final class UnitArt {
        final Group node = new Group();
        final Affine affine = new Affine();

        UnitArt() {
            node.setMouseTransparent(true);
            node.setOpacity(0);
            node.getTransforms().add(affine);
        }

        void place(Bounds b, double lensX, double lensY, double zoom) {
            double x0 = (b.getMinX() - lensX) * zoom;
            double y0 = (b.getMinY() - lensY) * zoom;
            double w = b.getWidth() * zoom;
            double h = b.getHeight() * zoom;
            affine.setToTransform(w, 0, x0, 0, h, y0);
        }
    }

    private final List<InspectSpot> spots = new ArrayList<>();
    private final UnitArt ravenArt = new UnitArt();
    private final UnitArt lampArt = new UnitArt();
    private final UnitArt tagArt = new UnitArt();
    private final UnitArt windowArt = new UnitArt();
    private final Circle eyeHalo = new Circle(0, 0, 8.5);
    private final Circle eyeCore = new Circle(0, 0, 2.0);

    private double ravenAlpha, lampAlpha, tagAlpha, windowAlpha;
    private double dwell, reveal, time;

    LensInspection() {
        setMouseTransparent(true);
        buildRavenArt(ravenArt.node);
        buildLampArt(lampArt.node);
        buildTagArt(tagArt.node);
        buildWindowArt(windowArt.node);

        eyeHalo.setMouseTransparent(true);
        eyeHalo.setOpacity(0);
        eyeHalo.setFill(new RadialGradient(0, 0, 0.5, 0.5, 0.5, true, CycleMethod.NO_CYCLE,
                new Stop(0, Color.rgb(126, 20, 26, 0.82)),
                new Stop(0.42, Color.rgb(92, 14, 20, 0.40)),
                new Stop(1, Color.rgb(60, 8, 12, 0))));
        eyeCore.setMouseTransparent(true);
        eyeCore.setOpacity(0);
        eyeCore.setFill(Color.rgb(148, 28, 32, 0.88));

        getChildren().addAll(windowArt.node, lampArt.node, tagArt.node, ravenArt.node, eyeHalo, eyeCore);
    }

    void addSpot(InspectSpot spot) {
        if (spot != null) spots.add(spot);
    }

    void reset() {
        ravenAlpha = lampAlpha = tagAlpha = windowAlpha = 0;
        dwell = 0;
        reveal = 0;
        time = 0;
        ravenArt.node.setOpacity(0);
        lampArt.node.setOpacity(0);
        tagArt.node.setOpacity(0);
        windowArt.node.setOpacity(0);
        eyeHalo.setOpacity(0);
        eyeCore.setOpacity(0);
    }

    /**
     * @param lensX/lensY lens centre in screen-local coordinates
     * @param zoom magnification factor inside the glass
     * @param radius glass radius in screen pixels
     * @param active whether the lens is switched on and not blocked by a modal
     */
    void update(double dt, double lensX, double lensY, double zoom, double radius, boolean active) {
        time += dt;
        Bounds ravenB = null, lampB = null, tagB = null, windowB = null;
        Point2D eye = null;
        for (InspectSpot s : spots) {
            Bounds b = safeBounds(s.bounds);
            switch (s.kind) {
                case RAVEN -> {
                    ravenB = b;
                    if (s.focus != null) eye = safePoint(s.focus);
                }
                case LAMP -> lampB = b;
                case TAG -> tagB = b;
                case WINDOW -> windowB = b;
            }
        }

        // Red eye reflection: the eye has to sit inside the magnified area and be held there.
        double visibleWorldRadius = Math.max(10, (radius - 12) / zoom);
        boolean canEye = active && eye != null
                && Math.hypot(lensX - eye.getX(), lensY - eye.getY()) <= visibleWorldRadius;
        if (canEye) dwell = Math.min(EYE_DWELL_SECONDS, dwell + dt);
        else dwell = Math.max(0, dwell - dt * 1.6);
        if (canEye && dwell >= EYE_DWELL_SECONDS) reveal = Math.min(1, reveal + dt / 0.32);
        else reveal = Math.max(0, reveal - dt / 0.55);

        double ravenTarget = active && ravenB != null && near(ravenB, lensX, lensY, 24) ? 1 : 0;
        double lampTarget = active && lampB != null && near(lampB, lensX, lensY, 14) ? 1 : 0;
        double tagTarget = active && tagB != null && near(tagB, lensX, lensY, 12) ? 1 : 0;
        double windowTarget = active && windowB != null && near(windowB, lensX, lensY, 12) ? 1 : 0;

        ravenAlpha = approach(ravenAlpha, ravenTarget, dt, 7.0, 4.0);
        lampAlpha = approach(lampAlpha, lampTarget, dt, 7.0, 4.0);
        tagAlpha = approach(tagAlpha, tagTarget, dt, 7.0, 4.0);
        windowAlpha = approach(windowAlpha, windowTarget, dt, 7.0, 4.0);

        if (ravenB != null) ravenArt.place(ravenB, lensX, lensY, zoom);
        if (lampB != null) lampArt.place(lampB, lensX, lensY, zoom);
        if (tagB != null) tagArt.place(tagB, lensX, lensY, zoom);
        if (windowB != null) windowArt.place(windowB, lensX, lensY, zoom);

        ravenArt.node.setOpacity(ravenAlpha);
        lampArt.node.setOpacity(lampAlpha);
        tagArt.node.setOpacity(tagAlpha);
        windowArt.node.setOpacity(windowAlpha);

        if (eye != null) {
            double ex = (eye.getX() - lensX) * zoom;
            double ey = (eye.getY() - lensY) * zoom;
            eyeHalo.setCenterX(ex);
            eyeHalo.setCenterY(ey);
            eyeCore.setCenterX(ex);
            eyeCore.setCenterY(ey);
        }
        double pulse = 0.9 + 0.1 * Math.sin(time * 2.1);
        eyeHalo.setOpacity(reveal * 0.88 * pulse);
        eyeCore.setOpacity(reveal * 0.95);
    }

    // ------------------------------------------------------------------ accessors for checks

    double eyeReveal() { return reveal; }
    double eyeDwell() { return dwell; }
    double ravenAlpha() { return ravenAlpha; }
    double lampAlpha() { return lampAlpha; }
    double tagAlpha() { return tagAlpha; }
    double windowAlpha() { return windowAlpha; }

    private static Bounds safeBounds(Supplier<Bounds> s) {
        if (s == null) return null;
        try { return s.get(); } catch (RuntimeException e) { return null; }
    }

    private static Point2D safePoint(Supplier<Point2D> s) {
        if (s == null) return null;
        try { return s.get(); } catch (RuntimeException e) { return null; }
    }

    private static boolean near(Bounds b, double x, double y, double inflate) {
        return x >= b.getMinX() - inflate && x <= b.getMaxX() + inflate
                && y >= b.getMinY() - inflate && y <= b.getMaxY() + inflate;
    }

    private static double approach(double cur, double target, double dt, double upRate, double downRate) {
        if (target > cur) return Math.min(target, cur + dt * upRate);
        if (target < cur) return Math.max(target, cur - dt * downRate);
        return cur;
    }

    // ------------------------------------------------------------------ overlay artwork

    private static Path curve(Color stroke, double width, double sx, double sy, double cx, double cy, double ex, double ey) {
        Path p = new Path(new MoveTo(sx, sy), new QuadCurveTo(cx, cy, ex, ey));
        p.setFill(null);
        p.setStroke(stroke);
        p.setStrokeWidth(width);
        p.setStrokeLineCap(StrokeLineCap.ROUND);
        p.setMouseTransparent(true);
        return p;
    }

    private static Line line(Color stroke, double width, double x1, double y1, double x2, double y2) {
        Line l = new Line(x1, y1, x2, y2);
        l.setStroke(stroke);
        l.setStrokeWidth(width);
        l.setStrokeLineCap(StrokeLineCap.ROUND);
        l.setMouseTransparent(true);
        return l;
    }

    private static Circle circle(Color fill, Color stroke, double strokeWidth, double cx, double cy, double r) {
        Circle c = new Circle(cx, cy, r);
        c.setFill(fill);
        c.setStroke(stroke);
        c.setStrokeWidth(strokeWidth);
        c.setMouseTransparent(true);
        return c;
    }

    private static void buildRavenArt(Group g) {
        Rectangle wash = new Rectangle(0.14, 0.18, 0.74, 0.74);
        wash.setArcWidth(0.6);
        wash.setArcHeight(0.6);
        wash.setFill(new RadialGradient(0, 0, 0.55, 0.5, 0.56, true, CycleMethod.NO_CYCLE,
                new Stop(0, Color.rgb(196, 202, 240, 0.11)),
                new Stop(0.6, Color.rgb(170, 178, 224, 0.045)),
                new Stop(1, Color.rgb(150, 160, 210, 0))));
        wash.setMouseTransparent(true);
        g.getChildren().add(wash);

        Color featherSheen = Color.rgb(214, 208, 240, 0.52);
        g.getChildren().addAll(
                curve(featherSheen, 0.011, 0.42, 0.40, 0.62, 0.33, 0.82, 0.46),
                curve(featherSheen, 0.010, 0.47, 0.50, 0.69, 0.43, 0.88, 0.58),
                curve(featherSheen, 0.009, 0.51, 0.61, 0.71, 0.55, 0.87, 0.70),
                curve(Color.rgb(200, 196, 228, 0.40), 0.008, 0.24, 0.50, 0.31, 0.57, 0.26, 0.65),
                curve(Color.rgb(200, 196, 228, 0.34), 0.008, 0.30, 0.42, 0.36, 0.47, 0.33, 0.54));

        // tiny beak edge and claw glints
        Color glint = Color.rgb(246, 230, 192, 0.66);
        g.getChildren().addAll(
                line(glint, 0.013, 0.045, 0.265, 0.115, 0.305),
                line(Color.rgb(240, 222, 184, 0.45), 0.009, 0.075, 0.285, 0.12, 0.31),
                line(Color.rgb(226, 214, 190, 0.58), 0.011, 0.30, 0.925, 0.345, 0.965),
                line(Color.rgb(226, 214, 190, 0.58), 0.011, 0.37, 0.92, 0.415, 0.96),
                line(Color.rgb(226, 214, 190, 0.42), 0.009, 0.27, 0.945, 0.315, 0.985));
    }

    private static void buildLampArt(Group g) {
        Circle warm = new Circle(0.5, 0.48, 0.48);
        warm.setFill(new RadialGradient(0, 0, 0.5, 0.5, 0.5, true, CycleMethod.NO_CYCLE,
                new Stop(0, Color.rgb(255, 214, 140, 0.16)),
                new Stop(0.55, Color.rgb(255, 190, 104, 0.07)),
                new Stop(1, Color.rgb(255, 180, 90, 0))));
        warm.setMouseTransparent(true);
        g.getChildren().add(warm);

        g.getChildren().addAll(
                circle(null, Color.rgb(255, 222, 158, 0.55), 0.018, 0.5, 0.5, 0.31),
                curve(Color.rgb(255, 232, 186, 0.62), 0.014, 0.27, 0.42, 0.28, 0.25, 0.5, 0.16),
                curve(Color.rgb(255, 226, 170, 0.42), 0.012, 0.5, 0.16, 0.72, 0.25, 0.73, 0.42),
                line(Color.rgb(255, 244, 214, 0.60), 0.016, 0.31, 0.35, 0.40, 0.28),
                line(Color.rgb(255, 244, 214, 0.38), 0.012, 0.36, 0.38, 0.45, 0.31),
                line(Color.rgb(214, 178, 112, 0.52), 0.012, 0.5, 0.66, 0.5, 0.76),
                line(Color.rgb(214, 178, 112, 0.42), 0.011, 0.44, 0.64, 0.56, 0.64));
    }

    private static void buildTagArt(Group g) {
        Rectangle glow = new Rectangle(0.08, 0.05, 0.84, 0.9);
        glow.setArcWidth(0.16);
        glow.setArcHeight(0.16);
        glow.setFill(new RadialGradient(0, 0, 0.42, 0.32, 0.72, true, CycleMethod.NO_CYCLE,
                new Stop(0, Color.rgb(255, 246, 220, 0.16)),
                new Stop(0.7, Color.rgb(255, 238, 200, 0.05)),
                new Stop(1, Color.rgb(255, 230, 180, 0))));
        glow.setMouseTransparent(true);
        g.getChildren().add(glow);

        Rectangle frame = new Rectangle(0.06, 0.05, 0.88, 0.9);
        frame.setArcWidth(0.1);
        frame.setArcHeight(0.1);
        frame.setFill(null);
        frame.setStroke(Color.rgb(255, 242, 208, 0.45));
        frame.setStrokeWidth(0.012);
        frame.setMouseTransparent(true);
        g.getChildren().add(frame);

        Color fibre = Color.rgb(62, 44, 24, 0.46);
        g.getChildren().addAll(
                line(fibre, 0.008, 0.12, 0.22, 0.34, 0.22),
                line(fibre, 0.007, 0.62, 0.26, 0.86, 0.26),
                line(fibre, 0.008, 0.15, 0.40, 0.27, 0.40),
                line(fibre, 0.007, 0.70, 0.46, 0.88, 0.46),
                line(fibre, 0.008, 0.16, 0.66, 0.38, 0.66),
                line(fibre, 0.007, 0.62, 0.78, 0.84, 0.78),
                line(fibre, 0.007, 0.40, 0.90, 0.58, 0.90),
                circle(null, Color.rgb(242, 222, 170, 0.62), 0.012, 0.5, 0.072, 0.062));
    }

    private static void buildWindowArt(Group g) {
        Color glint = Color.rgb(204, 224, 248, 0.42);
        g.getChildren().addAll(
                line(glint, 0.009, 0.10, 0.27, 0.27, 0.11),
                line(Color.rgb(204, 224, 248, 0.28), 0.008, 0.15, 0.32, 0.36, 0.12),
                line(Color.rgb(204, 224, 248, 0.30), 0.008, 0.68, 0.88, 0.86, 0.70),
                line(Color.rgb(214, 190, 140, 0.35), 0.009, 0.06, 0.06, 0.94, 0.06),
                line(Color.rgb(214, 190, 140, 0.25), 0.008, 0.05, 0.94, 0.95, 0.94),
                circle(null, Color.rgb(190, 214, 242, 0.34), 0.006, 0.31, 0.55, 0.012),
                circle(null, Color.rgb(190, 214, 242, 0.30), 0.006, 0.66, 0.41, 0.010),
                circle(null, Color.rgb(190, 214, 242, 0.26), 0.006, 0.46, 0.72, 0.009));
    }
}
