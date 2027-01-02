package game.ui;

import javafx.animation.Interpolator;
import javafx.animation.KeyFrame;
import javafx.animation.KeyValue;
import javafx.animation.Timeline;
import javafx.geometry.BoundingBox;
import javafx.geometry.Bounds;
import javafx.geometry.Point2D;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.Pane;
import javafx.util.Duration;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;

/**
 * Pixel-art raven living on the office window ledge. All frames come from the Gothic Raven
 * animation sheet, normalised to a 320x220 canvas with the claws on a shared baseline (y = 200)
 * and the feet centred on x = 160 so every pose stands on the same point of the sill.
 *
 * <p>The controller is a small, explicit state machine with separate states for idle, head
 * movements, feather ruffling/shaking, wing stretches, the rare direct stare, takeoff, flight,
 * being away and landing. Only one timeline can own the bird at a time, so states can never
 * conflict. Transitions and waits use controlled random ranges so the loop never feels robotic.
 * Callbacks report takeoff, landing and feather shakes to the screen (lamp/tag/particles).</p>
 */
final class RavenController extends Pane {
    enum State { IDLE, HEAD, FEATHER, WING, STARE, TAKEOFF, FLYING, AWAY, LANDING }

    /** Display scale preserving the sprite sheet's proportions (canvas becomes 240x165). */
    static final double SCALE = 0.75;
    /** Feet baseline in source-canvas pixels; matches the extraction script. */
    static final double FEET_Y = 200.0;
    /** Horizontal anchor (feet centre) in source-canvas pixels. */
    static final double ANCHOR_X = 160.0;
    static final double CANVAS_W = 320.0 * SCALE;
    static final double CANVAS_H = 220.0 * SCALE;

    private static final String DIR = "assets/ambient/raven/";
    private static final int FLY_FRAME_COUNT = 16;

    /** Functional callback: emits a small feather burst at scene coordinates. */
    interface FeatherEmitter {
        void emit(double sceneX, double sceneY, int count);
    }

    private final ImageView view = new ImageView();
    private final Random rnd = new Random(System.nanoTime() ^ 0x5A17L);
    private Timeline idleScheduler;
    private Timeline actionTimeline;
    private Timeline flightTimeline;
    private Timeline returnScheduler;

    private boolean started;
    private boolean flying;
    private boolean away;
    private int idleActions;
    private State state = State.IDLE;
    private String frameName = "perch_00";

    private Runnable onTakeoff;
    private Runnable onLanding;
    private FeatherEmitter onFeathers;

    RavenController() {
        setPrefSize(CANVAS_W, CANVAS_H);
        setMinSize(CANVAS_W, CANVAS_H);
        setMaxSize(CANVAS_W, CANVAS_H);
        setMouseTransparent(true);
        setPickOnBounds(false);
        view.setFitWidth(CANVAS_W);
        view.setFitHeight(CANVAS_H);
        view.setPreserveRatio(false);
        view.setSmooth(false);
        view.setMouseTransparent(true);
        showFrame("perch_00");
        getChildren().add(view);
    }

    // ------------------------------------------------------------------ callbacks

    void setOnTakeoff(Runnable r) { onTakeoff = r; }
    void setOnLanding(Runnable r) { onLanding = r; }
    void setOnFeathers(FeatherEmitter e) { onFeathers = e; }

    // ------------------------------------------------------------------ lifecycle

    void start() {
        if (started) return;
        started = true;
        cancelTimelines();
        flying = false;
        away = false;
        idleActions = 0;
        state = State.IDLE;
        resetPose();
        showFrame("perch_00");
        scheduleIdle(2600 + rnd.nextDouble() * 2200);
    }

    void stop() {
        started = false;
        flying = false;
        away = false;
        cancelTimelines();
        state = State.IDLE;
        resetPose();
        showFrame("perch_00");
    }

    private void cancelTimelines() {
        stopTimeline(idleScheduler);
        stopTimeline(actionTimeline);
        stopTimeline(flightTimeline);
        stopTimeline(returnScheduler);
        idleScheduler = actionTimeline = flightTimeline = returnScheduler = null;
    }

    private static void stopTimeline(Timeline t) {
        if (t != null) t.stop();
    }

    private void resetPose() {
        view.setVisible(true);
        view.setOpacity(1);
        view.setTranslateX(0);
        view.setTranslateY(0);
        view.setRotate(0);
    }

    // ------------------------------------------------------------------ frames

    private void showFrame(String name) {
        if (name == null) return;
        Image img = Fx.img(DIR + name + ".png");
        if (img != null) {
            view.setImage(img);
            frameName = name;
        }
    }

    private static final Map<String, double[]> META = loadMeta();

    /** Parses frame_meta.properties: eyeX, eyeY, bboxX, bboxY, bboxW, bboxH in canvas pixels. */
    private static Map<String, double[]> loadMeta() {
        Map<String, double[]> map = new HashMap<>();
        URL url = RavenController.class.getResource("/assets/ambient/raven/frame_meta.properties");
        if (url == null) return map;
        try (InputStream in = url.openStream();
             BufferedReader r = new BufferedReader(new InputStreamReader(in, StandardCharsets.UTF_8))) {
            String line;
            while ((line = r.readLine()) != null) {
                line = line.trim();
                if (line.isEmpty() || line.startsWith("#")) continue;
                int eq = line.indexOf('=');
                if (eq <= 0) continue;
                String[] parts = line.substring(eq + 1).split(",");
                if (parts.length < 6) continue;
                double[] v = new double[6];
                for (int i = 0; i < 6; i++) v[i] = Double.parseDouble(parts[i].trim());
                map.put(line.substring(0, eq).trim(), v);
            }
        } catch (Exception ignored) {
            // Missing metadata only disables lens eye targets; animation still works.
        }
        return map;
    }

    private double[] meta() {
        return META.get(frameName);
    }

    // ------------------------------------------------------------------ state queries / lens hooks

    State state() { return state; }
    boolean isFlying() { return flying; }
    boolean isAway() { return away; }
    String frameName() { return frameName; }

    private boolean isPerchedState() {
        return state == State.IDLE || state == State.HEAD || state == State.FEATHER
                || state == State.WING || state == State.STARE;
    }

    /** Visible body bounds in scene coordinates (null when hidden/flying). Used by the lens. */
    Bounds bodySceneBounds() {
        if (!isPerchedState() || !view.isVisible() || view.getOpacity() < 0.15 || getScene() == null) return null;
        double[] m = meta();
        if (m == null) return null;
        BoundingBox imgBounds = new BoundingBox(m[2] * SCALE, m[3] * SCALE, m[4] * SCALE, m[5] * SCALE);
        return view.localToScene(imgBounds);
    }

    /** Current eye centre in scene coordinates (null when hidden/flying). Used by the lens. */
    Point2D eyeScenePosition() {
        if (!isPerchedState() || !view.isVisible() || view.getOpacity() < 0.15 || getScene() == null) return null;
        double[] m = meta();
        if (m == null) return null;
        return view.localToScene(m[0] * SCALE, m[1] * SCALE);
    }

    // ------------------------------------------------------------------ scheduling

    private void scheduleIdle(double delayMs) {
        if (!started || !isPerchedState()) return;
        stopTimeline(idleScheduler);
        Timeline t = new Timeline();
        t.getKeyFrames().add(new KeyFrame(Duration.millis(Math.max(120, delayMs)), e -> {
            if (idleScheduler == t) idleScheduler = null;
            if (started && state == State.IDLE) playIdleAction();
        }));
        idleScheduler = t;
        t.play();
    }

    private void playIdleAction() {
        if (!started || state != State.IDLE) return;
        stopTimeline(actionTimeline);
        // Rare, calm "stares straight at the player" behaviour after the bird has settled in.
        if (idleActions >= 3 && rnd.nextDouble() < 0.085) {
            playStare();
            return;
        }
        int roll = rnd.nextInt(100);
        if (roll < 34) playHead();
        else if (roll < 55) playFeather();
        else if (roll < 69) playWing();
        else playSubtleIdle();
    }

    private void playSubtleIdle() {
        double[] times = {0, 430, 820, 1210, 1620};
        String[] frames = {"perch_01", "perch_03", "perch_04", "perch_06", "perch_00"};
        runPerchedAction(State.IDLE, times, frames, -1, 0);
    }

    private void playHead() {
        int v = rnd.nextInt(5);
        double[] times;
        String[] frames;
        switch (v) {
            case 0 -> { // look down, tilt, return
                times = new double[]{0, 620, 1000};
                frames = new String[]{"head_down_00", "puff_01", "perch_00"};
            }
            case 1 -> { // look away (right), glance down, return
                times = new double[]{0, 560, 920};
                frames = new String[]{"perch_01", "perch_00", "puff_00"};
            }
            case 2 -> { // look left / alert
                times = new double[]{0, 360, 720, 1100};
                frames = new String[]{"perch_02", "perch_05", "puff_02", "perch_03"};
            }
            case 3 -> { // brief glance toward the player
                times = new double[]{0, 680, 980};
                frames = new String[]{"stare_00", "puff_00", "perch_01"};
            }
            default -> { // micro head/tail shifts
                times = new double[]{0, 420, 820, 1180};
                frames = new String[]{"perch_06", "perch_03", "perch_04", "perch_00"};
            }
        }
        runPerchedAction(State.HEAD, times, frames, -1, 0);
    }

    private void playFeather() {
        boolean strong = rnd.nextDouble() < 0.42;
        double[] times = {0, 150, 310, 470, 640, 820, 1040, 1280};
        String[] frames = {"ruffle_01", "ruffle_00", "ruffle_01", "ruffle_00",
                "puff_03", "puff_02", "puff_00", "perch_00"};
        int count = strong ? 2 + rnd.nextInt(3) : 0; // a few tiny feathers only on a strong shake
        runPerchedAction(State.FEATHER, times, frames, strong ? 300 : -1, count);
    }

    private void playWing() {
        // Slow stretch: half-open ruffles, both wings open, brief small flap, fold, settle.
        double[] times = {0, 320, 660, 1200, 1520, 1860, 2160, 2460};
        String[] frames = {"ruffle_01", "ruffle_00", "wing_l_01", "wing_l_00",
                "wing_l_03", "ruffle_00", "ruffle_01", "perch_00"};
        runPerchedAction(State.WING, times, frames, -1, 0);
    }

    private void playStare() {
        if (!started) return;
        stopTimeline(actionTimeline);
        state = State.STARE;
        resetPose();
        showFrame("stare_00");
        double holdMs = 1900 + rnd.nextDouble() * 1300;
        Timeline t = new Timeline(
                new KeyFrame(Duration.ZERO, e -> { if (started) showFrame("stare_00"); }),
                new KeyFrame(Duration.millis(holdMs), e -> { if (started) showFrame("perch_00"); }));
        actionTimeline = t;
        t.setOnFinished(e -> {
            if (actionTimeline == t) actionTimeline = null;
            if (!started) return;
            finishPerchedAction();
        });
        t.play();
    }

    private void runPerchedAction(State actionState, double[] times, String[] frames, int featherAtMs, int featherCount) {
        if (!started) return;
        stopTimeline(actionTimeline);
        state = actionState;
        Timeline t = new Timeline();
        int n = Math.min(times.length, frames.length);
        for (int i = 0; i < n; i++) {
            final String fn = frames[i];
            t.getKeyFrames().add(new KeyFrame(Duration.millis(times[i]), e -> {
                if (started) showFrame(fn);
            }));
        }
        if (featherAtMs >= 0 && featherCount > 0) {
            t.getKeyFrames().add(new KeyFrame(Duration.millis(featherAtMs), e -> {
                if (started) emitFeathers(featherCount);
            }));
        }
        actionTimeline = t;
        t.setOnFinished(e -> {
            if (actionTimeline == t) actionTimeline = null;
            if (!started) return;
            finishPerchedAction();
        });
        t.play();
    }

    private void finishPerchedAction() {
        if (!started) return;
        resetPose();
        showFrame("perch_00");
        state = State.IDLE;
        idleActions++;
        if (idleActions >= 2 && rnd.nextDouble() < 0.16) {
            flyAwayNow();
        } else {
            scheduleIdle(4600 + rnd.nextDouble() * 5800);
        }
    }

    private void emitFeathers(int count) {
        if (onFeathers == null || count <= 0 || getScene() == null) return;
        double[] m = meta();
        double cx = m != null ? (m[2] + m[4] / 2.0) * SCALE : CANVAS_W / 2.0;
        double cy = m != null ? (m[3] + m[5] * 0.45) * SCALE : CANVAS_H / 2.0;
        Point2D p = view.localToScene(cx, cy);
        if (p != null) onFeathers.emit(p.getX(), p.getY(), count);
    }

    // ------------------------------------------------------------------ takeoff / flight / return / landing

    /** Starts the full takeoff -> fly across -> away -> return -> land sequence (also for previews/tests). */
    void flyAwayNow() {
        if (!started || !isPerchedState()) return;
        stopTimeline(idleScheduler);
        idleScheduler = null;
        stopTimeline(actionTimeline);
        actionTimeline = null;
        state = State.TAKEOFF;
        flying = true;
        away = false;
        resetPose();
        showFrame("wing_l_01");

        double flyStart = 360;
        double flyEnd = 3150;
        List<KeyFrame> kfs = new ArrayList<>();
        kfs.add(new KeyFrame(Duration.ZERO, e -> { if (started) showFrame("wing_l_01"); },
                new KeyValue(view.translateXProperty(), 0),
                new KeyValue(view.translateYProperty(), 0),
                new KeyValue(view.opacityProperty(), 1)));
        kfs.add(new KeyFrame(Duration.millis(110), e -> {
            if (!started) return;
            showFrame("wing_l_00");
            if (onTakeoff != null) onTakeoff.run();
        }));
        kfs.add(new KeyFrame(Duration.millis(240), e -> { if (started) showFrame("wing_l_03"); }));
        kfs.add(new KeyFrame(Duration.millis(flyStart), e -> {
            if (!started) return;
            state = State.FLYING;
            showFrame("fly_l_00");
        }, new KeyValue(view.translateXProperty(), 0, Interpolator.EASE_IN),
                new KeyValue(view.translateYProperty(), 0, Interpolator.EASE_IN)));

        int idx = 1;
        for (double t = flyStart + 82; t < flyEnd - 60; t += 84) {
            final String fn = String.format("fly_l_%02d", idx % FLY_FRAME_COUNT);
            idx++;
            kfs.add(new KeyFrame(Duration.millis(t), e -> { if (started) showFrame(fn); }));
        }
        kfs.add(new KeyFrame(Duration.millis(1500),
                new KeyValue(view.translateXProperty(), -520, Interpolator.LINEAR),
                new KeyValue(view.translateYProperty(), -95, Interpolator.EASE_BOTH)));
        kfs.add(new KeyFrame(Duration.millis(2400),
                new KeyValue(view.translateXProperty(), -1030, Interpolator.LINEAR),
                new KeyValue(view.translateYProperty(), -135, Interpolator.EASE_BOTH)));
        kfs.add(new KeyFrame(Duration.millis(flyEnd - 520),
                new KeyValue(view.opacityProperty(), 1, Interpolator.LINEAR)));
        kfs.add(new KeyFrame(Duration.millis(flyEnd),
                new KeyValue(view.translateXProperty(), -1420, Interpolator.LINEAR),
                new KeyValue(view.translateYProperty(), -80, Interpolator.EASE_BOTH),
                new KeyValue(view.opacityProperty(), 0, Interpolator.EASE_IN)));

        Timeline t = new Timeline(kfs.toArray(new KeyFrame[0]));
        flightTimeline = t;
        t.setOnFinished(e -> {
            if (flightTimeline == t) flightTimeline = null;
            if (!started) return;
            view.setVisible(false);
            view.setOpacity(0);
            flying = false;
            away = true;
            state = State.AWAY;
            scheduleReturn(8000 + rnd.nextDouble() * 9000);
        });
        t.play();
    }

    private void scheduleReturn(double delayMs) {
        if (!started || !away) return;
        stopTimeline(returnScheduler);
        Timeline t = new Timeline();
        t.getKeyFrames().add(new KeyFrame(Duration.millis(Math.max(200, delayMs)), e -> {
            if (returnScheduler == t) returnScheduler = null;
            if (started && away) startReturnFlight();
        }));
        returnScheduler = t;
        t.play();
    }

    private void startReturnFlight() {
        if (!started || !away) return;
        away = false;
        flying = true;
        state = State.FLYING;
        view.setVisible(true);
        view.setOpacity(0);
        view.setTranslateX(-1420);
        view.setTranslateY(-70);
        view.setRotate(0);
        showFrame("fly_r_00");

        double flyEnd = 2600;
        List<KeyFrame> kfs = new ArrayList<>();
        kfs.add(new KeyFrame(Duration.ZERO,
                new KeyValue(view.translateXProperty(), -1420, Interpolator.LINEAR),
                new KeyValue(view.translateYProperty(), -70, Interpolator.EASE_BOTH),
                new KeyValue(view.opacityProperty(), 0, Interpolator.LINEAR)));
        kfs.add(new KeyFrame(Duration.millis(280),
                new KeyValue(view.opacityProperty(), 1, Interpolator.EASE_OUT)));
        int idx = 1;
        for (double t = 82; t < flyEnd - 60; t += 84) {
            final String fn = String.format("fly_r_%02d", idx % FLY_FRAME_COUNT);
            idx++;
            kfs.add(new KeyFrame(Duration.millis(t), e -> { if (started) showFrame(fn); }));
        }
        kfs.add(new KeyFrame(Duration.millis(850),
                new KeyValue(view.translateXProperty(), -1010, Interpolator.LINEAR)));
        kfs.add(new KeyFrame(Duration.millis(1650),
                new KeyValue(view.translateXProperty(), -550, Interpolator.LINEAR)));
        kfs.add(new KeyFrame(Duration.millis(2200),
                new KeyValue(view.translateXProperty(), -170, Interpolator.LINEAR),
                new KeyValue(view.translateYProperty(), -40, Interpolator.EASE_BOTH)));
        kfs.add(new KeyFrame(Duration.millis(flyEnd),
                new KeyValue(view.translateXProperty(), 0, Interpolator.EASE_OUT),
                new KeyValue(view.translateYProperty(), 0, Interpolator.EASE_OUT)));

        Timeline t = new Timeline(kfs.toArray(new KeyFrame[0]));
        flightTimeline = t;
        t.setOnFinished(e -> {
            if (flightTimeline == t) flightTimeline = null;
            if (!started) return;
            startLanding();
        });
        t.play();
    }

    private void startLanding() {
        if (!started) return;
        state = State.LANDING;
        flying = true;
        away = false;
        view.setVisible(true);
        view.setOpacity(1);
        view.setTranslateX(0);
        view.setTranslateY(0);
        view.setRotate(0);
        showFrame("land_r_00");
        if (onLanding != null) onLanding.run();

        Timeline t = new Timeline(
                new KeyFrame(Duration.millis(140), e -> { if (started) showFrame("land_r_03"); }),
                new KeyFrame(Duration.millis(330), e -> { if (started) showFrame("land_l_04"); }),
                new KeyFrame(Duration.millis(540), e -> { if (started) showFrame("land_l_01"); }),
                new KeyFrame(Duration.millis(800), e -> { if (started) showFrame("land_l_02"); }),
                new KeyFrame(Duration.millis(1120), e -> { if (started) showFrame("perch_00"); }));
        flightTimeline = t;
        t.setOnFinished(e -> {
            if (flightTimeline == t) flightTimeline = null;
            if (!started) return;
            flying = false;
            away = false;
            state = State.IDLE;
            resetPose();
            showFrame("perch_00");
            idleActions = -4; // long cooldown before the next rare flight
            scheduleIdle(3200 + rnd.nextDouble() * 2800);
        });
        t.play();
    }

    // ------------------------------------------------------------------ explicit triggers for previews/tests

    private void prepareForcedAction() {
        if (!started || !isPerchedState()) return;
        stopTimeline(idleScheduler);
        stopTimeline(actionTimeline);
        idleScheduler = actionTimeline = null;
        resetPose();
        showFrame("perch_00");
        state = State.IDLE;
    }

    void forceStare() {
        prepareForcedAction();
        if (started && state == State.IDLE) playStare();
    }

    void forceFeatherShake() {
        prepareForcedAction();
        if (!started || state != State.IDLE) return;
        double[] times = {0, 150, 310, 470, 640, 820, 1040, 1280};
        String[] frames = {"ruffle_01", "ruffle_00", "ruffle_01", "ruffle_00",
                "puff_03", "puff_02", "puff_00", "perch_00"};
        runPerchedAction(State.FEATHER, times, frames, 300, 3);
    }

    void forceWingStretch() {
        prepareForcedAction();
        if (started && state == State.IDLE) playWing();
    }

    void forceHeadLook() {
        prepareForcedAction();
        if (started && state == State.IDLE) playHead();
    }
}
