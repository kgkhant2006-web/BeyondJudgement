package game.ui;

import javafx.geometry.Bounds;
import javafx.geometry.Rectangle2D;
import javafx.scene.Group;
import javafx.scene.Node;
import javafx.scene.SnapshotParameters;
import javafx.scene.effect.GaussianBlur;
import javafx.scene.image.ImageView;
import javafx.scene.image.WritableImage;
import javafx.scene.layout.Pane;
import javafx.scene.paint.Color;
import javafx.scene.paint.CycleMethod;
import javafx.scene.paint.LinearGradient;
import javafx.scene.paint.RadialGradient;
import javafx.scene.paint.Stop;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Ellipse;
import javafx.scene.shape.Line;
import javafx.scene.transform.Scale;

/**
 * Full-screen toggleable detective magnifying lens.
 *
 * <p>The lens follows the pointer smoothly across the whole outer screen and shows a real,
 * pixel-crisp 2x magnified snapshot of the world directly underneath the glass (all office
 * layers including the animated raven, lamp, tag, rain window and particles in the scene),
 * so alignment and content always stay truthful. Over that snapshot it draws subtle optical
 * inspection overlays, a delicate brass rim with engraved ticks and glass reflections.
 * The lens itself is entirely mouse-transparent so buttons/UI underneath stay clickable.
 * Switching it off fades it out and stops snapshots; {@link #stop()} releases everything.</p>
 */
final class MenuLens extends Pane {
    static final double R = 92;                 // glass radius
    static final double ZOOM = 2.0;             // integer magnification keeps pixel art crisp
    private static final double REST_X = 606, REST_Y = 506;
    private static final double FOLLOW_RESPONSE = 8.5; // 1/s easing while following the pointer
    private static final double REST_RESPONSE = 4.2;   // 1/s easing back to the resting spot
    private static final double SNAP_IDLE_INTERVAL = 1.0 / 18.0; // seconds between snapshots when still
    private static final double HANDLE_FOLLOW_RESPONSE = 14.0; // 1/s handle turn toward movement trail
    private static final double HANDLE_RETURN_RESPONSE = 8.0;  // 1/s handle settles back to lower-right
    private static final double POINTER_ACTIVE_SECONDS = 0.18; // keep trailing direction briefly after a move
    private static final double EDGE_MARGIN = 4.0;

    private final Node world;
    private final LensHandle handle = new LensHandle(R);
    /** Unrotated local extents of the whole handle (incl. shadow + strokes) used for edge steering. */
    private final Bounds handleLocal = handle.getBoundsInLocal();
    private final WritableImage snapshot = new WritableImage((int) (2 * R), (int) (2 * R));
    private final ImageView snapView = new ImageView(snapshot);
    private final SnapshotParameters snapParams = new SnapshotParameters();
    private final Scale zoomTransform = new Scale(ZOOM, ZOOM, 0, 0);
    private final Group lensGroup = new Group();
    private final Group glassGroup = new Group();
    private final LensInspection inspection = new LensInspection();

    private double curX = REST_X, curY = REST_Y, targX = REST_X, targY = REST_Y;
    private double pointerX = REST_X, pointerY = REST_Y;
    private double lastPointerX = REST_X, lastPointerY = REST_Y;
    private boolean hasLastPointer = true;
    private double handleDirX, handleDirY;
    private boolean hasHandleDir;
    private double handleAngle = LensHandle.DEFAULT_ANGLE;
    private double pointerMoveAge = POINTER_ACTIVE_SECONDS + 1.0;
    private boolean following;
    private boolean active = true;
    private boolean blocked;
    private double visibility = 1.0;
    private boolean hasSnapshot;
    private double snapTimer;
    private double lastSnapX = Double.NaN, lastSnapY = Double.NaN;

    MenuLens(Node world) {
        this.world = world;
        setPrefSize(App.W, App.H);
        setMinSize(App.W, App.H);
        setMaxSize(App.W, App.H);
        setMouseTransparent(true);
        setPickOnBounds(false);

        // ---- soft shadow under the rim
        Circle shadow = new Circle(4, 6, R + 4, Color.rgb(0, 0, 0, 0.46));
        shadow.setEffect(new GaussianBlur(8));
        shadow.setMouseTransparent(true);

        // ---- glass interior: base tint, live 2x snapshot, inspection overlays, glass sheen
        Circle glassClip = new Circle(0, 0, R);
        glassGroup.setClip(glassClip);
        glassGroup.setMouseTransparent(true);

        Circle baseTint = new Circle(0, 0, R, Color.rgb(12, 14, 20, 0.26));
        baseTint.setMouseTransparent(true);

        snapView.setFitWidth(2 * R);
        snapView.setFitHeight(2 * R);
        snapView.setPreserveRatio(false);
        snapView.setSmooth(false);
        snapView.setLayoutX(-R);
        snapView.setLayoutY(-R);
        snapView.setOpacity(0.97);
        snapView.setMouseTransparent(true);

        Circle sheen = new Circle(0, 0, R);
        sheen.setFill(new RadialGradient(0, 0, 0.35, 0.30, 0.74, true, CycleMethod.NO_CYCLE,
                new Stop(0, Color.rgb(255, 248, 230, 0.16)),
                new Stop(0.30, Color.rgb(255, 244, 220, 0.04)),
                new Stop(0.60, Color.rgb(0, 0, 0, 0)),
                new Stop(0.86, Color.rgb(0, 0, 0, 0.11)),
                new Stop(1, Color.rgb(0, 0, 0, 0.38))));
        sheen.setMouseTransparent(true);

        // curved glass reflection streaks (upper-left)
        Ellipse glareA = new Ellipse(-36, -42, 34, 8);
        glareA.setRotate(-32);
        glareA.setFill(Color.rgb(255, 250, 238, 0.13));
        Ellipse glareB = new Ellipse(-20, -58, 15, 3.4);
        glareB.setRotate(-32);
        glareB.setFill(Color.rgb(255, 250, 238, 0.09));
        Ellipse glareC = new Ellipse(44, 50, 20, 5);
        glareC.setRotate(-32);
        glareC.setFill(Color.rgb(255, 244, 220, 0.05));
        glareA.setMouseTransparent(true);
        glareB.setMouseTransparent(true);
        glareC.setMouseTransparent(true);

        // faint chromatic bevel just inside the rim: optical-instrument cue
        Circle coolEdge = new Circle(0, 0, R - 3.0);
        coolEdge.setFill(null);
        coolEdge.setStroke(Color.rgb(144, 192, 224, 0.12));
        coolEdge.setStrokeWidth(1.6);
        coolEdge.setMouseTransparent(true);
        Circle warmEdge = new Circle(0, 0, R - 4.8);
        warmEdge.setFill(null);
        warmEdge.setStroke(Color.rgb(232, 184, 108, 0.08));
        warmEdge.setStrokeWidth(1.2);
        warmEdge.setMouseTransparent(true);

        inspection.setMouseTransparent(true);
        glassGroup.getChildren().addAll(baseTint, snapView, inspection, sheen, glareA, glareB, glareC,
                coolEdge, warmEdge);

        // ---- delicate brass rim with engraved tick marks and tiny rivets
        Group rig = new Group();
        rig.setMouseTransparent(true);
        // The long vintage handle sits under the rim edge so it reads as one connected instrument.
        rig.getChildren().add(handle);

        Circle rim = new Circle(0, 0, R);
        rim.setFill(null);
        rim.setStroke(new LinearGradient(0, 0, 1, 1, true, CycleMethod.NO_CYCLE,
                new Stop(0, Color.web("#f7e4ae")),
                new Stop(0.28, Color.web("#c69c55")),
                new Stop(0.55, Color.web("#77521f")),
                new Stop(0.78, Color.web("#b78b46")),
                new Stop(1, Color.web("#3a2610"))));
        rim.setStrokeWidth(8.0);
        Circle rimOuter = new Circle(0, 0, R + 4.2);
        rimOuter.setFill(null);
        rimOuter.setStroke(Color.rgb(14, 8, 4, 0.92));
        rimOuter.setStrokeWidth(1.3);
        Circle rimInner = new Circle(0, 0, R - 4.2);
        rimInner.setFill(null);
        rimInner.setStroke(Color.rgb(255, 236, 196, 0.30));
        rimInner.setStrokeWidth(1.1);
        Circle rimDark = new Circle(0, 0, R - 1.2);
        rimDark.setFill(null);
        rimDark.setStroke(Color.rgb(20, 12, 6, 0.42));
        rimDark.setStrokeWidth(2.2);
        rig.getChildren().addAll(rim, rimDark, rimInner, rimOuter);

        // engraved instrument ticks on the brass rim
        for (int i = 0; i < 24; i++) {
            double a = Math.toRadians(i * 15.0);
            boolean major = i % 6 == 0;
            double r1 = major ? R - 3.8 : R - 2.7;
            double r2 = major ? R + 3.8 : R + 2.7;
            Line tick = new Line(Math.cos(a) * r1, Math.sin(a) * r1, Math.cos(a) * r2, Math.sin(a) * r2);
            tick.setStroke(Color.rgb(22, 13, 6, major ? 0.62 : 0.42));
            tick.setStrokeWidth(major ? 1.1 : 0.8);
            tick.setMouseTransparent(true);
            rig.getChildren().add(tick);
        }
        for (int i = 0; i < 4; i++) {
            double a = Math.toRadians(45 + i * 90);
            Circle rivet = new Circle(Math.cos(a) * R, Math.sin(a) * R, 2.1);
            rivet.setFill(new RadialGradient(0, 0, 0.35, 0.35, 0.65, true, CycleMethod.NO_CYCLE,
                    new Stop(0, Color.web("#f4e0a8")),
                    new Stop(0.55, Color.web("#a97a3a")),
                    new Stop(1, Color.web("#4a3112"))));
            rivet.setStroke(Color.rgb(18, 11, 5, 0.85));
            rivet.setStrokeWidth(0.7);
            rivet.setMouseTransparent(true);
            rig.getChildren().add(rivet);
        }
        lensGroup.getChildren().addAll(shadow, glassGroup, rig);
        lensGroup.setLayoutX(curX);
        lensGroup.setLayoutY(curY);
        getChildren().add(lensGroup);
    }

    // ------------------------------------------------------------------ setup / control

    /** Adds an inspectable object (raven, lamp, tag, window) for special lens overlays. */
    void addSpot(InspectSpot spot) {
        inspection.addSpot(spot);
    }

    LensInspection inspection() { return inspection; }

    /** Ease the glass toward the pointer position, given normalized scene coordinates in [-1, 1]. */
    void aimAt(double nx, double ny) {
        following = true;
        pointerX = (nx + 1.0) * 0.5 * App.W;
        pointerY = (ny + 1.0) * 0.5 * App.H;
        // On the first event after a rest (e.g. the pointer re-entering the window) only record the
        // new position; a jump from the old resting spot must not swing the handle around.
        if (hasLastPointer) {
            double dx = pointerX - lastPointerX;
            double dy = pointerY - lastPointerY;
            double len = Math.hypot(dx, dy);
            if (len > 0.35) {
                // The handle trails opposite to the cursor's travel direction (like a carried
                // magnifier), then eases back to its lower-right rest angle once the pointer settles.
                handleDirX = dx / len;
                handleDirY = dy / len;
                hasHandleDir = true;
                pointerMoveAge = 0;
            }
        }
        hasLastPointer = true;
        lastPointerX = pointerX;
        lastPointerY = pointerY;
        updateTargetFromPointer();
    }

    /** Drift back to the resting spot on the desk (pointer left, modal panel open). */
    void rest() {
        following = false;
        pointerMoveAge = POINTER_ACTIVE_SECONDS + 1.0;
        hasLastPointer = false;
        targX = REST_X;
        targY = REST_Y;
    }

    /** While blocked (modal open) the lens stops taking snapshots and its overlays fade out. */
    void setBlocked(boolean blocked) {
        this.blocked = blocked;
    }

    boolean toggle() {
        active = !active;
        if (active) {
            lensGroup.setVisible(true);
            followImmediate();
        }
        return active;
    }

    void setActive(boolean on) {
        if (active == on) return;
        active = on;
        if (active) {
            lensGroup.setVisible(true);
            followImmediate();
        }
    }

    boolean isActive() { return active; }

    /** True once the glass has eased back to its resting spot (used by checks). */
    boolean atRest() {
        return !following && Math.abs(curX - REST_X) < 0.25 && Math.abs(curY - REST_Y) < 0.25;
    }

    double focusX() { return curX; }
    double focusY() { return curY; }
    double handleAngle() { return handleAngle; }
    double handleAngleDegrees() { return handle.angleDegrees(); }

    /** Current on-screen bounds of the handle (used by checks to verify it stays visible). */
    Bounds handleSceneBounds() {
        if (handle.getScene() == null) return null;
        return handle.localToScene(handle.getBoundsInLocal());
    }

    private void followImmediate() {
        // keep the current position; just make sure the group is visible right away
        lensGroup.setVisible(true);
    }

    // ------------------------------------------------------------------ frame update

    void tick(double dt) {
        double targetVis = active ? 1.0 : 0.0;
        visibility += (targetVis - visibility) * (1 - Math.exp(-dt * 12.0));
        if (Math.abs(targetVis - visibility) < 0.004) visibility = targetVis;

        boolean shown = visibility > 0.004;
        lensGroup.setVisible(shown);
        if (!shown) {
            lensGroup.setOpacity(0);
            // let overlays finish fading out cleanly
            inspection.update(dt, curX, curY, ZOOM, R, false);
            return;
        }
        lensGroup.setOpacity(visibility);

        if (following) updateTargetFromPointer();
        double k = 1.0 - Math.exp(-dt * (following ? FOLLOW_RESPONSE : REST_RESPONSE));
        curX += (targX - curX) * k;
        curY += (targY - curY) * k;
        if (Math.abs(targX - curX) < 0.05) curX = targX;
        if (Math.abs(targY - curY) < 0.05) curY = targY;
        // The rim itself eases all the way across the screen; the handle angle below is steered
        // within the feasible arc so the complete instrument can never leave the screen.
        curX = clampFocusX(curX);
        curY = clampFocusY(curY);
        updateHandleAngle(dt);
        render();

        boolean live = active && !blocked;
        inspection.update(dt, curX, curY, ZOOM, R, live);
        if (live) updateSnapshot(dt);
    }

    private void updateHandleAngle(double dt) {
        pointerMoveAge += dt;
        boolean moving = hasHandleDir && pointerMoveAge < POINTER_ACTIVE_SECONDS;
        double desired = moving ? Math.atan2(-handleDirY, -handleDirX) : LensHandle.DEFAULT_ANGLE;
        double response = moving ? HANDLE_FOLLOW_RESPONSE : HANDLE_RETURN_RESPONSE;

        // If lens motion pushed the handle past an edge, project it back onto the feasible arc.
        double current = constrainHandleAngle(handleAngle, curX, curY);
        double goal = constrainHandleAngle(desired, curX, curY);
        double k = 1.0 - Math.exp(-dt * response);

        double shortDelta = wrapAngle(goal - current);
        double step = shortDelta;
        if (!arcFits(current, shortDelta, curX, curY)) {
            // The direct sweep would drag the handle tip off-screen, so rotate the other way
            // around the lens (where the handle stays inside the screen the whole way).
            double longDelta = shortDelta > 0 ? shortDelta - 2 * Math.PI : shortDelta + 2 * Math.PI;
            if (arcFits(current, longDelta, curX, curY)) step = longDelta;
        }
        current += step * k;
        if (Math.abs(step) < 0.01) current = goal;
        handleAngle = wrapAngle(current);
        handle.setAngle(handleAngle);
    }

    private static double wrapAngle(double a) {
        return Math.atan2(Math.sin(a), Math.cos(a));
    }

    /** True when every sampled angle along current -> current + delta keeps the handle on-screen. */
    private boolean arcFits(double start, double delta, double cx, double cy) {
        if (Math.abs(delta) < 1e-6) return true;
        int steps = 24;
        for (int i = 1; i <= steps; i++) {
            double a = start + delta * (i / (double) steps);
            if (!handleFits(a, cx, cy)) return false;
        }
        return true;
    }

    /**
     * Exact on-screen test for the whole rotated handle (ferrule, grip, pommel and its small
     * shadow, including stroke widths) when the lens is centred at {@code (cx, cy)}.
     */
    private boolean handleFits(double angle, double cx, double cy) {
        double c = Math.cos(angle), s = Math.sin(angle);
        double x0 = handleLocal.getMinX(), x1 = handleLocal.getMaxX();
        double y0 = handleLocal.getMinY(), y1 = handleLocal.getMaxY();
        double minDX = Double.POSITIVE_INFINITY, maxDX = Double.NEGATIVE_INFINITY;
        double minDY = Double.POSITIVE_INFINITY, maxDY = Double.NEGATIVE_INFINITY;
        for (double x : new double[]{x0, x1}) {
            for (double y : new double[]{y0, y1}) {
                double dx = x * c - y * s;
                double dy = x * s + y * c;
                minDX = Math.min(minDX, dx); maxDX = Math.max(maxDX, dx);
                minDY = Math.min(minDY, dy); maxDY = Math.max(maxDY, dy);
            }
        }
        return cx + minDX >= EDGE_MARGIN - 1e-6 && cx + maxDX <= App.W - EDGE_MARGIN + 1e-6
                && cy + minDY >= EDGE_MARGIN - 1e-6 && cy + maxDY <= App.H - EDGE_MARGIN + 1e-6;
    }

    private void updateTargetFromPointer() {
        targX = clampFocusX(pointerX);
        targY = clampFocusY(pointerY);
    }

    private double clampFocusX(double x) {
        return clamp(x, R + 4.0, App.W - R - 4.0);
    }

    private double clampFocusY(double y) {
        return clamp(y, R + 4.0, App.H - R - 4.0);
    }

    /**
     * Returns the feasible angle closest to {@code desired} that keeps the complete handle inside
     * the screen for a lens centred at {@code (cx, cy)}. Feasible angles form an arc; when the
     * desired angle is blocked by a screen edge we project onto that arc's nearest boundary.
     */
    private double constrainHandleAngle(double desired, double cx, double cy) {
        desired = wrapAngle(desired);
        if (handleFits(desired, cx, cy)) return desired;
        double[] samples = {1.0, 0.25};
        double best = Double.NaN, bestDist = Double.POSITIVE_INFINITY;
        for (double res : samples) {
            int n = (int) Math.round(360.0 / res);
            for (int i = 0; i < n; i++) {
                double a = Math.toRadians(i * res - 180.0);
                if (handleFits(a, cx, cy)) {
                    double d = angularDistance(a, desired);
                    if (d < bestDist) { bestDist = d; best = a; }
                }
            }
            if (!Double.isNaN(best)) break;
        }
        if (Double.isNaN(best)) return wrapAngle(LensHandle.DEFAULT_ANGLE);
        // Refine the nearest boundary to sub-degree precision with a short bisection.
        double step = Math.toRadians(1.0);
        for (double dir : new double[]{-1, 1}) {
            double probe = best + dir * step;
            if (handleFits(probe, cx, cy)) continue;
            double lo = best, hi = probe;
            for (int it = 0; it < 12; it++) {
                double mid = (lo + hi) * 0.5;
                if (handleFits(mid, cx, cy)) lo = mid; else hi = mid;
            }
            double d = angularDistance(lo, desired);
            if (d < bestDist) { bestDist = d; best = lo; }
        }
        return wrapAngle(best);
    }

    private static double angularDistance(double a, double b) {
        double d = a - b;
        return Math.abs(Math.atan2(Math.sin(d), Math.cos(d)));
    }

    private void render() {
        lensGroup.setLayoutX(curX);
        lensGroup.setLayoutY(curY);
    }

    private void updateSnapshot(double dt) {
        if (world == null || world.getScene() == null) return;
        boolean moved = !hasSnapshot || lastSnapX != lastSnapX || lastSnapY != lastSnapY
                || Math.hypot(curX - lastSnapX, curY - lastSnapY) > 0.2;
        snapTimer += dt;
        if (!moved && snapTimer < SNAP_IDLE_INTERVAL) return;
        snapTimer = 0;
        lastSnapX = curX;
        lastSnapY = curY;
        zoomTransform.setPivotX(curX);
        zoomTransform.setPivotY(curY);
        snapParams.setTransform(zoomTransform);
        snapParams.setViewport(new Rectangle2D(curX - R, curY - R, 2 * R, 2 * R));
        snapParams.setFill(Color.TRANSPARENT);
        try {
            world.snapshot(snapParams, snapshot);
            hasSnapshot = true;
        } catch (RuntimeException ignored) {
            // e.g. node not attached yet; the tinted empty glass stays visible until the next frame
        }
    }

    /** Stops the lens for good when leaving the office screen. */
    void stop() {
        blocked = true;
        following = false;
        visibility = 0;
        lensGroup.setVisible(false);
        lensGroup.setOpacity(0);
        handleAngle = LensHandle.DEFAULT_ANGLE;
        handle.setAngle(handleAngle);
        inspection.reset();
        hasSnapshot = false;
        snapView.setImage(null);
    }

    private static double clamp(double v, double lo, double hi) {
        return Math.max(lo, Math.min(hi, v));
    }
}
