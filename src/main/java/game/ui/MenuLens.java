package game.ui;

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
import javafx.scene.shape.Rectangle;
import javafx.scene.transform.Rotate;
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

    private final Node world;
    private final WritableImage snapshot = new WritableImage((int) (2 * R), (int) (2 * R));
    private final ImageView snapView = new ImageView(snapshot);
    private final SnapshotParameters snapParams = new SnapshotParameters();
    private final Scale zoomTransform = new Scale(ZOOM, ZOOM, 0, 0);
    private final Group lensGroup = new Group();
    private final Group glassGroup = new Group();
    private final LensInspection inspection = new LensInspection();

    private double curX = REST_X, curY = REST_Y, targX = REST_X, targY = REST_Y;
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
        // compact brass focus knob at the lower-right of the rim (instrument, not a long handle)
        Group knob = new Group();
        knob.setRotate(52);
        Rectangle collar = new Rectangle(R - 1.5, -5.6, 12.5, 11.2);
        collar.setArcWidth(6);
        collar.setArcHeight(6);
        collar.setFill(new LinearGradient(0, 0, 0, 1, true, CycleMethod.NO_CYCLE,
                new Stop(0, Color.web("#f0d99f")),
                new Stop(0.45, Color.web("#b38545")),
                new Stop(1, Color.web("#5a3a16"))));
        collar.setStroke(Color.rgb(16, 10, 5, 0.9));
        collar.setStrokeWidth(1.0);
        Line knurl = new Line(R + 4.2, -4.2, R + 4.2, 4.2);
        knurl.setStroke(Color.rgb(30, 18, 8, 0.55));
        knurl.setStrokeWidth(0.9);
        collar.setMouseTransparent(true);
        knurl.setMouseTransparent(true);
        knob.getChildren().addAll(collar, knurl);
        knob.setMouseTransparent(true);
        rig.getChildren().add(knob);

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
        double pad = R + 4;
        targX = clamp((nx + 1.0) * 0.5 * App.W, pad, App.W - pad);
        targY = clamp((ny + 1.0) * 0.5 * App.H, pad, App.H - pad);
    }

    /** Drift back to the resting spot on the desk (pointer left, modal panel open). */
    void rest() {
        following = false;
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

        double k = 1.0 - Math.exp(-dt * (following ? FOLLOW_RESPONSE : REST_RESPONSE));
        curX += (targX - curX) * k;
        curY += (targY - curY) * k;
        if (Math.abs(targX - curX) < 0.05) curX = targX;
        if (Math.abs(targY - curY) < 0.05) curY = targY;
        render();

        boolean live = active && !blocked;
        inspection.update(dt, curX, curY, ZOOM, R, live);
        if (live) updateSnapshot(dt);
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
        inspection.reset();
        hasSnapshot = false;
        snapView.setImage(null);
    }

    private static double clamp(double v, double lo, double hi) {
        return Math.max(lo, Math.min(hi, v));
    }
}
