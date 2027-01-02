package game.ui;

import javafx.animation.Interpolator;
import javafx.animation.KeyFrame;
import javafx.animation.KeyValue;
import javafx.animation.Timeline;
import javafx.geometry.BoundingBox;
import javafx.geometry.Bounds;
import javafx.geometry.Point2D;
import javafx.scene.Cursor;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.input.MouseButton;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.Pane;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;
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
 * <p>The controller is a reusable interaction state machine. Passive idling covers breathing, head
 * glances, feather ruffles, wing stretches and a rare calm stare. Hovering briefly turns the head
 * toward the pointer or plays a quick blink-like dip. Clicking randomly chooses one of two
 * reactions: a wing stretch/flap that stays on the window ledge, or an alert takeoff that flies a
 * smooth curved loop around the visible menu before landing back on the same perch. Independently,
 * a long randomized timer occasionally triggers a flight around the menu, but only from a settled
 * idle state so it can never interrupt another animation. A tight transparent hitbox around the
 * visible body receives pointer events only while perched. Only one timeline owns the bird at a
 * time, and all timelines and input handlers are released by {@link #stop()} on leaving the
 * office.</p>
 */
final class RavenController extends Pane {
    enum State {
        IDLE, ALERT, WING_STRETCH, WING_FLAP, FEATHER, HEAD, STARE,
        TAKEOFF, FLYING, LANDING, RETURN_TO_IDLE
    }

    /** The two click reactions; each click picks one at random. */
    enum ClickVariant { WING_MOVEMENT, FLY_AROUND }

    /** Display scale preserving the sprite sheet's proportions (canvas becomes 240x165). */
    static final double SCALE = 0.75;
    /** Feet baseline in source-canvas pixels; matches the extraction script. */
    static final double FEET_Y = 200.0;
    /** Horizontal anchor (feet centre) in source-canvas pixels. */
    static final double ANCHOR_X = 160.0;
    static final double CANVAS_W = 320.0 * SCALE;
    static final double CANVAS_H = 220.0 * SCALE;

    /** Long randomized intervals for spontaneous flights around the menu. */
    static final long AUTO_FLIGHT_MIN_MS = 28000;
    static final long AUTO_FLIGHT_MAX_MS = 70000;
    /** Extra calm-down window after any flight before another spontaneous flight. */
    static final long AUTO_FLIGHT_AFTER_FLIGHT_MIN_MS = 40000;
    static final long AUTO_FLIGHT_AFTER_FLIGHT_MAX_MS = 85000;
    /** Bounded duration of the curved menu loop from first wingbeat to landing approach. */
    static final long FLIGHT_DURATION_MIN_MS = 4400;
    static final long FLIGHT_DURATION_MAX_MS = 5600;
    static final double TAKEOFF_MS = 380.0;

    private static final String DIR = "assets/ambient/raven/";
    private static final int FLY_FRAME_COUNT = 16;
    private static final double FLY_FRAME_MS = 80.0;
    private static final double FLY_SAMPLE_MS = 40.0;
    private static final long HOVER_COOLDOWN_NANOS = 1_600_000_000L;

    /**
     * Flight waypoints as local offsets from the window perch. The loop sweeps left over the
     * upper board past the lamp, curves down the clear left edge of the evidence board, then
     * glides back across the open upper wall to the original window ledge. It stays above the
     * raised foreground photos and clear of the menu text, ID slip and corner buttons.
     * Interior points get a small random jitter per flight.
     */
    private static final double[][] FLIGHT_ROUTE_BASE = {
            {-45, -30}, {-160, -70}, {-330, -78}, {-500, -45}, {-610, 25},
            {-590, 100}, {-440, 100}, {-265, 88}, {-125, 45}, {-35, -10},
            {0, 0}
    };
    private static final double FLIGHT_TX_MIN = -650, FLIGHT_TX_MAX = -90;
    private static final double FLIGHT_TY_MIN = -100, FLIGHT_TY_MAX = 160;

    /** Functional callback: emits a small feather burst at scene coordinates. */
    interface FeatherEmitter {
        void emit(double sceneX, double sceneY, int count);
    }

    private final ImageView view = new ImageView();
    private final Rectangle hitbox = new Rectangle();
    private final Random rnd = new Random(System.nanoTime() ^ 0x5A17L);
    private Timeline idleScheduler;
    private Timeline actionTimeline;
    private Timeline flightTimeline;
    private Timeline autoFlightScheduler;

    private boolean started;
    private boolean flying;
    private boolean clickReactionLocked;
    private boolean inputAttached;
    private int idleActions;
    private int clickCount;
    private int autoFlightCount;
    private ClickVariant nextClickVariant;
    private State state = State.IDLE;
    private String frameName = "perch_00";
    private long hoverReadyAtNanos;
    private long lastAutoFlightDelayMs;

    private Runnable onTakeoff;
    private Runnable onLanding;
    private FeatherEmitter onFeathers;

    RavenController() {
        setPrefSize(CANVAS_W, CANVAS_H);
        setMinSize(CANVAS_W, CANVAS_H);
        setMaxSize(CANVAS_W, CANVAS_H);
        setMouseTransparent(false);
        setPickOnBounds(false);
        view.setFitWidth(CANVAS_W);
        view.setFitHeight(CANVAS_H);
        view.setPreserveRatio(false);
        view.setSmooth(false);
        view.setMouseTransparent(true);
        hitbox.setId("raven-hitbox");
        hitbox.setFill(Color.TRANSPARENT);
        hitbox.setStroke(null);
        hitbox.setPickOnBounds(true);
        hitbox.setMouseTransparent(true);
        hitbox.setVisible(false);
        getChildren().addAll(view, hitbox);
        showFrame("perch_00");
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
        clickReactionLocked = false;
        clickCount = 0;
        autoFlightCount = 0;
        nextClickVariant = null;
        hoverReadyAtNanos = 0;
        idleActions = 0;
        state = State.IDLE;
        resetPose();
        showFrame("perch_00");
        attachInput();
        scheduleIdle(2600 + rnd.nextDouble() * 2200);
        scheduleAutoFlight(pickAutoFlightDelayMs(false));
    }

    void stop() {
        started = false;
        flying = false;
        clickReactionLocked = false;
        nextClickVariant = null;
        cancelTimelines();
        detachInput();
        state = State.IDLE;
        resetPose();
        showFrame("perch_00");
        updateHitbox();
    }

    private void cancelTimelines() {
        stopTimeline(idleScheduler);
        stopTimeline(actionTimeline);
        stopTimeline(flightTimeline);
        stopTimeline(autoFlightScheduler);
        idleScheduler = actionTimeline = flightTimeline = autoFlightScheduler = null;
    }

    private void stopAllSchedulers() {
        stopTimeline(idleScheduler);
        stopTimeline(actionTimeline);
        stopTimeline(flightTimeline);
        stopTimeline(autoFlightScheduler);
        idleScheduler = actionTimeline = flightTimeline = autoFlightScheduler = null;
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

    // ------------------------------------------------------------------ frame / hitbox

    private void showFrame(String name) {
        if (name == null) return;
        Image img = Fx.img(DIR + name + ".png");
        if (img != null) {
            view.setImage(img);
            frameName = name;
            updateHitbox();
        }
    }

    /**
     * Tight clickable region around the raven's current visible body frame. Only active while the
     * bird is perched and ready for a click, so flights and reactions ignore extra clicks and the
     * empty window around the bird is never clickable.
     */
    private void updateHitbox() {
        double[] m = meta();
        if (m != null) {
            double pad = 2.0;
            hitbox.setX(m[2] * SCALE - pad);
            hitbox.setY(m[3] * SCALE - pad);
            hitbox.setWidth(m[4] * SCALE + pad * 2);
            hitbox.setHeight(m[5] * SCALE + pad * 2);
        } else {
            hitbox.setX(CANVAS_W * 0.24);
            hitbox.setY(CANVAS_H * 0.22);
            hitbox.setWidth(CANVAS_W * 0.52);
            hitbox.setHeight(CANVAS_H * 0.72);
        }
        boolean active = isClickable();
        hitbox.setVisible(active);
        hitbox.setMouseTransparent(!active);
        if (!active) hitbox.setCursor(Cursor.DEFAULT);
    }

    private void attachInput() {
        if (inputAttached) return;
        inputAttached = true;
        hitbox.setOnMouseClicked(this::onHitboxClicked);
        hitbox.setOnMouseEntered(this::onHitboxHover);
        hitbox.setOnMouseMoved(this::onHitboxHover);
        hitbox.setOnMouseExited(e -> hitbox.setCursor(Cursor.DEFAULT));
        updateHitbox();
    }

    private void detachInput() {
        if (!inputAttached) return;
        inputAttached = false;
        hitbox.setOnMouseClicked(null);
        hitbox.setOnMouseEntered(null);
        hitbox.setOnMouseMoved(null);
        hitbox.setOnMouseExited(null);
        hitbox.setCursor(Cursor.DEFAULT);
        hitbox.setMouseTransparent(true);
        hitbox.setVisible(false);
    }

    private void onHitboxClicked(MouseEvent e) {
        if (e.getButton() != MouseButton.PRIMARY) return;
        if (clickReact(e.getSceneX(), e.getSceneY())) e.consume();
    }

    private void onHitboxHover(MouseEvent e) {
        if (!isClickable()) return;
        hitbox.setCursor(Cursor.HAND);
        hoverAt(e.getSceneX(), e.getSceneY());
    }

    private void setState(State next) {
        state = next;
        updateHitbox();
    }

    // ------------------------------------------------------------------ metadata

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
            // Missing metadata only disables lens eye targets and hitbox fit; animation still works.
        }
        return map;
    }

    private double[] meta() {
        return META.get(frameName);
    }

    // ------------------------------------------------------------------ state queries / lens hooks

    State state() { return state; }
    boolean isFlying() { return flying; }
    String frameName() { return frameName; }
    boolean isInputAttached() { return inputAttached; }
    int clickCount() { return clickCount; }
    int autoFlightCount() { return autoFlightCount; }
    long lastAutoFlightDelayMs() { return lastAutoFlightDelayMs; }
    boolean hasAutoFlightScheduled() { return autoFlightScheduler != null; }

    /** Explicit settled interaction lock (a click reaction or flight is in progress). */
    boolean isReactionLocked() { return clickReactionLocked; }

    private boolean isPerchedState() {
        return switch (state) {
            case IDLE, ALERT, WING_STRETCH, WING_FLAP, FEATHER, HEAD, STARE, RETURN_TO_IDLE -> true;
            default -> false;
        };
    }

    /** True while perched (and possibly doing a passive micro-action) and a new click is allowed. */
    private boolean isClickable() {
        return started && !flying && !clickReactionLocked
                && (state == State.IDLE || state == State.HEAD || state == State.FEATHER
                || state == State.WING_STRETCH || state == State.STARE);
    }

    /** Visible body bounds in scene coordinates (null when hidden/flying). Used by the lens. */
    Bounds bodySceneBounds() {
        if (!isPerchedState()) return null;
        return visualBodySceneBounds();
    }

    /** Visible body bounds in scene coordinates regardless of state (used by verification checks). */
    Bounds visualBodySceneBounds() {
        if (!view.isVisible() || view.getOpacity() < 0.15 || getScene() == null) return null;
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

    /** Current body hitbox in scene coordinates (null while hidden/flying). Used by checks. */
    Bounds hitboxSceneBounds() {
        if (!hitbox.isVisible() || getScene() == null) return null;
        return hitbox.localToScene(hitbox.getBoundsInLocal());
    }

    // ------------------------------------------------------------------ passive idle scheduling

    private void scheduleIdle(double delayMs) {
        if (!started || !isPerchedState()) return;
        stopTimeline(idleScheduler);
        Timeline t = new Timeline();
        t.getKeyFrames().add(new KeyFrame(Duration.millis(Math.max(120, delayMs)), e -> {
            if (idleScheduler == t) idleScheduler = null;
            if (started && state == State.IDLE && actionTimeline == null) playIdleAction();
        }));
        idleScheduler = t;
        t.play();
    }

    // ------------------------------------------------------------------ independent random flight

    private long pickAutoFlightDelayMs(boolean afterFlight) {
        long min = afterFlight ? AUTO_FLIGHT_AFTER_FLIGHT_MIN_MS : AUTO_FLIGHT_MIN_MS;
        long max = afterFlight ? AUTO_FLIGHT_AFTER_FLIGHT_MAX_MS : AUTO_FLIGHT_MAX_MS;
        return min + (long) (rnd.nextDouble() * (max - min));
    }

    /**
     * Schedules a spontaneous flight around the menu after a long randomized delay. If the timer
     * fires while a passive micro-action is still playing, the flight is deferred instead of
     * interrupting that animation.
     */
    private void scheduleAutoFlight(long delayMs) {
        if (!started) return;
        stopTimeline(autoFlightScheduler);
        lastAutoFlightDelayMs = delayMs;
        Timeline t = new Timeline();
        t.getKeyFrames().add(new KeyFrame(Duration.millis(Math.max(200, delayMs)), e -> {
            if (autoFlightScheduler == t) autoFlightScheduler = null;
            if (!started) return;
            if (state == State.IDLE && actionTimeline == null && !flying && !clickReactionLocked) {
                beginAutoFlight();
            } else {
                scheduleAutoFlight(3200 + (long) (rnd.nextDouble() * 3600));
            }
        }));
        autoFlightScheduler = t;
        t.play();
    }

    private void beginAutoFlight() {
        if (!started || flying || clickReactionLocked || state != State.IDLE || actionTimeline != null) return;
        stopAllSchedulers();
        resetPose();
        clickReactionLocked = true;
        autoFlightCount++;
        startTakeoff();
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
                frames = new String[]{"perch_away_00", "perch_00", "puff_00"};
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
        // Slow stretch: half-open ruffles, wings open, brief small flap, fold, settle.
        double[] times = {0, 320, 660, 1200, 1520, 1860, 2160, 2460};
        String[] frames = {"ruffle_01", "ruffle_00", "wing_l_02", "wing_l_00",
                "wing_l_03", "ruffle_00", "ruffle_01", "perch_00"};
        runPerchedAction(State.WING_STRETCH, times, frames, -1, 0);
    }

    private void playStare() {
        if (!started) return;
        stopTimeline(actionTimeline);
        setState(State.STARE);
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
        setState(actionState);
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
        setState(State.IDLE);
        idleActions++;
        // Passive micro-actions resume after a relaxed random pause; spontaneous flights have
        // their own long timer so the bird mostly just stays on the window.
        scheduleIdle(4200 + rnd.nextDouble() * 7200);
        if (autoFlightScheduler == null) scheduleAutoFlight(pickAutoFlightDelayMs(false));
    }

    private void emitFeathers(int count) {
        if (onFeathers == null || count <= 0 || getScene() == null) return;
        double[] m = meta();
        double cx = m != null ? (m[2] + m[4] / 2.0) * SCALE : CANVAS_W / 2.0;
        double cy = m != null ? (m[3] + m[5] * 0.45) * SCALE : CANVAS_H / 2.0;
        Point2D p = view.localToScene(cx, cy);
        if (p != null) onFeathers.emit(p.getX(), p.getY(), count);
    }

    // ------------------------------------------------------------------ hover interaction

    /**
     * Hover reaction: briefly turns the head toward the pointer or does a quick blink-like dip.
     * Only starts from IDLE, with a cooldown so moving the mouse across the bird cannot spam it.
     *
     * @return true if a hover reaction started
     */
    boolean hoverAt(double sceneX, double sceneY) {
        if (!started || flying || clickReactionLocked || state != State.IDLE) return false;
        long now = System.nanoTime();
        if (now < hoverReadyAtNanos) return false;
        if (getScene() == null) return false;
        Point2D p = sceneToLocal(sceneX, sceneY);
        if (p == null) return false;

        boolean blink = rnd.nextDouble() < 0.18;
        String frame = blink ? "perch_04" : lookFrameAt(sceneX, sceneY);
        hoverReadyAtNanos = now + HOVER_COOLDOWN_NANOS;
        playHoverAction(frame, blink);
        return true;
    }

    /** Picks the perched frame that turns the raven's head toward a scene point. */
    private String lookFrameAt(double sceneX, double sceneY) {
        if (Double.isNaN(sceneX) || Double.isNaN(sceneY) || getScene() == null) return "stare_00";
        Point2D p = sceneToLocal(sceneX, sceneY);
        if (p == null) return "stare_00";
        double dx = p.getX() - ANCHOR_X * SCALE;
        double dy = p.getY() - 92.0 * SCALE;
        if (dx > 26) return "perch_away_00";
        if (dy > 44) return "head_down_00";
        if (dx < -26 && dy < -14) return "perch_06";
        if (dx < -26) return "perch_02";
        return "stare_00";
    }

    private void playHoverAction(String frame, boolean blink) {
        if (!started || state != State.IDLE) return;
        stopTimeline(idleScheduler);
        stopTimeline(actionTimeline);
        idleScheduler = null;
        resetPose();
        setState(State.HEAD);
        showFrame(frame);
        Timeline t;
        if (blink) {
            t = new Timeline(
                    new KeyFrame(Duration.ZERO, e -> { if (started) showFrame("perch_04"); }),
                    new KeyFrame(Duration.millis(120), e -> { if (started) showFrame("perch_00"); }));
        } else {
            t = new Timeline(
                    new KeyFrame(Duration.ZERO, e -> { if (started) showFrame(frame); }),
                    new KeyFrame(Duration.millis(560), e -> { if (started) showFrame("perch_00"); }));
        }
        actionTimeline = t;
        t.setOnFinished(e -> {
            if (actionTimeline == t) actionTimeline = null;
            if (!started) return;
            resetPose();
            showFrame("perch_00");
            setState(State.IDLE);
            scheduleIdle(3400 + rnd.nextDouble() * 3600);
        });
        t.play();
    }

    // ------------------------------------------------------------------ click interaction

    /** Picks one of the two click reactions with equal probability. */
    private ClickVariant pickClickVariant() {
        return rnd.nextBoolean() ? ClickVariant.WING_MOVEMENT : ClickVariant.FLY_AROUND;
    }

    /** Forces the next click to use a specific reaction (used by previews/tests). */
    void setNextClickVariant(ClickVariant variant) {
        nextClickVariant = variant;
    }

    /**
     * Main click entry point. Ignores clicks while already reacting, taking off, flying or
     * landing, and interrupts only a passive idle micro-action.
     *
     * @return true if a reaction sequence started
     */
    boolean clickReact() {
        return clickReact(Double.NaN, Double.NaN);
    }

    boolean clickReact(double sceneX, double sceneY) {
        if (!isClickable()) return false;
        stopAllSchedulers();
        resetPose();
        view.setVisible(true);
        view.setOpacity(1);
        clickReactionLocked = true;
        ClickVariant variant = nextClickVariant != null ? nextClickVariant : pickClickVariant();
        nextClickVariant = null;
        clickCount++;
        String lookFrame = lookFrameAt(sceneX, sceneY);
        setState(State.ALERT);
        showFrame(lookFrame);
        if (variant == ClickVariant.WING_MOVEMENT) {
            playWingMovementReaction(lookFrame);
        } else {
            playAlertFlightReaction(lookFrame);
        }
        return true;
    }

    /**
     * Stay-on-ledge reaction: head turns toward the cursor, body dips and shifts slightly while
     * feathers ruffle, both wings raise and flap briefly, then fold and settle back into idle.
     */
    private void playWingMovementReaction(String lookFrame) {
        double[] times = {0, 240, 430, 580, 720, 850, 970, 1090, 1210, 1330, 1450,
                1600, 1760, 1920, 2080, 2240, 2400};
        String[] frames = {lookFrame, lookFrame, "ruffle_01", "ruffle_00", "wing_l_00",
                "wing_l_02", "wing_l_01", "wing_l_03", "wing_l_02", "wing_l_01", "wing_l_03",
                "wing_l_00", "ruffle_00", "ruffle_01", "puff_03", "puff_00", "perch_00"};
        State[] states = {State.ALERT, State.ALERT, State.WING_STRETCH, State.WING_STRETCH,
                State.WING_STRETCH, State.WING_FLAP, State.WING_FLAP, State.WING_FLAP,
                State.WING_FLAP, State.WING_FLAP, State.WING_FLAP, State.WING_STRETCH,
                State.WING_STRETCH, State.WING_STRETCH, State.WING_STRETCH, State.WING_STRETCH,
                State.WING_STRETCH};
        // The full wing-spread frames reach further right, so the body leans left on those beats
        // to stay inside the window edge of the visible screen.
        double[] tx = {0, 0, -1.2, -1.5, -1.0, -0.8, -18.0, -0.6, -0.9, -18.0, -0.7, -1.0,
                0, 1.6, 1.0, 0, 0};
        double[] ty = {0, 0, 2.0, 2.4, -2.5, -4.0, -5.5, -2.0, -4.5, -5.0, -1.5, -2.8,
                0, 1.8, 1.0, 0, 0};
        List<KeyFrame> kfs = new ArrayList<>();
        for (int i = 0; i < times.length; i++) {
            final String fn = frames[i];
            final State st = states[i];
            final boolean emitAtRuffle = i == 3;
            kfs.add(new KeyFrame(Duration.millis(times[i]), e -> {
                if (!started) return;
                setState(st);
                showFrame(fn);
                if (emitAtRuffle) emitFeathers(1);
            }, new KeyValue(view.translateXProperty(), tx[i], Interpolator.EASE_BOTH),
                    new KeyValue(view.translateYProperty(), ty[i], Interpolator.EASE_BOTH)));
        }
        startReactionTimeline(kfs, () -> beginReturnToIdle(false));
    }

    /**
     * Flight reaction: immediate alert look toward the cursor, brief pause and body dip, feather
     * lift, then a full wing spread that flows straight into takeoff and an on-screen menu loop.
     */
    private void playAlertFlightReaction(String lookFrame) {
        List<KeyFrame> kfs = new ArrayList<>();
        kfs.add(new KeyFrame(Duration.ZERO, e -> {
            if (!started) return;
            setState(State.ALERT);
            showFrame(lookFrame);
        }));
        kfs.add(new KeyFrame(Duration.millis(240), e -> { if (started) showFrame(lookFrame); }));
        kfs.add(new KeyFrame(Duration.millis(430), e -> { if (started) showFrame("puff_01"); },
                new KeyValue(view.translateYProperty(), 2.0, Interpolator.EASE_BOTH)));
        kfs.add(new KeyFrame(Duration.millis(580), e -> { if (started) showFrame("puff_03"); }));
        kfs.add(new KeyFrame(Duration.millis(720), e -> {
            if (!started) return;
            setState(State.WING_STRETCH);
            showFrame("ruffle_01");
        }, new KeyValue(view.translateYProperty(), -3.0, Interpolator.EASE_BOTH)));
        kfs.add(new KeyFrame(Duration.millis(840), e -> {
            if (!started) return;
            showFrame("wing_l_00");
            emitFeathers(1);
        }, new KeyValue(view.translateXProperty(), 0.0, Interpolator.EASE_BOTH),
                new KeyValue(view.translateYProperty(), -1.5, Interpolator.EASE_BOTH)));
        kfs.add(new KeyFrame(Duration.millis(980), e -> { if (started) showFrame("wing_l_02"); },
                new KeyValue(view.translateXProperty(), 0.0, Interpolator.EASE_BOTH)));
        kfs.add(new KeyFrame(Duration.millis(1120), e -> { if (started) showFrame("wing_l_01"); },
                new KeyValue(view.translateXProperty(), -18.0, Interpolator.EASE_BOTH)));
        kfs.add(new KeyFrame(Duration.millis(1260), e -> { if (started) showFrame("wing_l_03"); },
                new KeyValue(view.translateXProperty(), -18.0, Interpolator.EASE_BOTH)));
        kfs.add(new KeyFrame(Duration.millis(1380), e -> { if (started) showFrame("wing_l_03"); },
                new KeyValue(view.translateXProperty(), 0.0, Interpolator.EASE_BOTH),
                new KeyValue(view.translateYProperty(), 0.0, Interpolator.EASE_BOTH)));
        startReactionTimeline(kfs, this::startTakeoff);
    }

    private void startReactionTimeline(List<KeyFrame> kfs, Runnable onFinish) {
        Timeline t = new Timeline(kfs.toArray(new KeyFrame[0]));
        actionTimeline = t;
        t.setOnFinished(e -> {
            if (actionTimeline == t) actionTimeline = null;
            if (!started) return;
            onFinish.run();
        });
        t.play();
    }

    // ------------------------------------------------------------------ takeoff / flight / landing

    /** Starts the takeoff -> on-screen menu loop -> landing sequence (previews/auto-flight). */
    void flyAwayNow() {
        if (!started || flying || clickReactionLocked || !isPerchedState()) return;
        stopAllSchedulers();
        resetPose();
        clickReactionLocked = true;
        startTakeoff();
    }

    private void startTakeoff() {
        if (!started || flying || !isPerchedState()) return;
        stopAllSchedulers();
        resetPose();
        clickReactionLocked = true;
        flying = true;
        setState(State.TAKEOFF);
        showFrame("wing_l_01");

        RavenFlightPath path = createFlightPath();
        double duration = path.durationMs();
        double flyStart = TAKEOFF_MS;
        List<KeyFrame> kfs = new ArrayList<>();
        kfs.add(new KeyFrame(Duration.ZERO, e -> { if (started) showFrame("wing_l_00"); },
                new KeyValue(view.translateXProperty(), 0),
                new KeyValue(view.translateYProperty(), 0),
                new KeyValue(view.opacityProperty(), 1)));
        kfs.add(new KeyFrame(Duration.millis(110), e -> {
            if (!started) return;
            showFrame("wing_l_00");
            if (onTakeoff != null) onTakeoff.run();
        }, new KeyValue(view.translateXProperty(), -4, Interpolator.EASE_BOTH),
                new KeyValue(view.translateYProperty(), -6, Interpolator.EASE_OUT)));
        kfs.add(new KeyFrame(Duration.millis(240), e -> { if (started) showFrame("wing_l_01"); },
                new KeyValue(view.translateXProperty(), -24, Interpolator.EASE_BOTH),
                new KeyValue(view.translateYProperty(), -14, Interpolator.EASE_OUT)));
        kfs.add(new KeyFrame(Duration.millis(flyStart), e -> {
            if (!started) return;
            setState(State.FLYING);
            showFrame("fly_l_00");
        }, new KeyValue(view.translateXProperty(), path.xAt(0), Interpolator.EASE_IN),
                new KeyValue(view.translateYProperty(), path.yAt(0), Interpolator.EASE_BOTH)));

        int wingIndex = 1;
        double nextFrameAt = FLY_FRAME_MS;
        int samples = (int) Math.round(duration / FLY_SAMPLE_MS);
        for (int i = 1; i <= samples; i++) {
            double t = i * FLY_SAMPLE_MS;
            double x = path.xAt(t);
            double y = path.yAt(t);
            KeyValue kx = new KeyValue(view.translateXProperty(), x, Interpolator.LINEAR);
            KeyValue ky = new KeyValue(view.translateYProperty(), y, Interpolator.LINEAR);
            String fn = null;
            if (i == samples) {
                // Keep the final approach frame narrow enough to stay inside the right screen edge.
                fn = "fly_r_15";
            } else if (t + 1e-6 >= nextFrameAt) {
                boolean right = path.vxAt(t) >= 0;
                if (right) {
                    // fly_r_00 sweeps its trailing wing far right; skip it near the window edge.
                    fn = String.format("fly_r_%02d", 1 + (wingIndex % (FLY_FRAME_COUNT - 1)));
                } else {
                    fn = String.format("fly_l_%02d", wingIndex % FLY_FRAME_COUNT);
                }
                wingIndex++;
                nextFrameAt += FLY_FRAME_MS;
            }
            double atMs = flyStart + t;
            if (fn != null) {
                final String frame = fn;
                kfs.add(new KeyFrame(Duration.millis(atMs), e -> { if (started) showFrame(frame); }, kx, ky));
            } else {
                kfs.add(new KeyFrame(Duration.millis(atMs), kx, ky));
            }
        }

        Timeline timeline = new Timeline(kfs.toArray(new KeyFrame[0]));
        flightTimeline = timeline;
        timeline.setOnFinished(e -> {
            if (flightTimeline == timeline) flightTimeline = null;
            if (!started) return;
            startLanding();
        });
        timeline.play();
    }

    /** Builds a smooth on-screen loop with a little random variation each flight. */
    private RavenFlightPath createFlightPath() {
        double[][] route = new double[FLIGHT_ROUTE_BASE.length][2];
        for (int i = 0; i < route.length; i++) {
            double x = FLIGHT_ROUTE_BASE[i][0];
            double y = FLIGHT_ROUTE_BASE[i][1];
            if (i >= 1 && i <= FLIGHT_ROUTE_BASE.length - 3) {
                x += (rnd.nextDouble() * 2 - 1) * 22.0;
                y += (rnd.nextDouble() * 2 - 1) * 18.0;
                x = Math.max(FLIGHT_TX_MIN, Math.min(FLIGHT_TX_MAX, x));
                y = Math.max(FLIGHT_TY_MIN, Math.min(FLIGHT_TY_MAX, y));
            }
            route[i][0] = x;
            route[i][1] = y;
        }
        long raw = FLIGHT_DURATION_MIN_MS
                + (long) (rnd.nextDouble() * (FLIGHT_DURATION_MAX_MS - FLIGHT_DURATION_MIN_MS));
        double duration = Math.round(raw / FLY_SAMPLE_MS) * FLY_SAMPLE_MS;
        duration = Math.max(FLIGHT_DURATION_MIN_MS, Math.min(FLIGHT_DURATION_MAX_MS, duration));
        return RavenFlightPath.through(route, duration);
    }

    private void startLanding() {
        if (!started) return;
        setState(State.LANDING);
        flying = true;
        view.setVisible(true);
        view.setOpacity(1);
        view.setTranslateX(0);
        view.setTranslateY(0);
        view.setRotate(0);
        showFrame("land_r_01");

        Timeline t = new Timeline(
                new KeyFrame(Duration.ZERO, e -> { if (started) showFrame("land_r_01"); }),
                new KeyFrame(Duration.millis(140), e -> {
                    if (!started) return;
                    // feet make contact with the ledge: fold wings and jostle lamp/tag
                    showFrame("land_r_03");
                    if (onLanding != null) onLanding.run();
                }),
                new KeyFrame(Duration.millis(330), e -> { if (started) showFrame("land_l_04"); }),
                new KeyFrame(Duration.millis(540), e -> { if (started) showFrame("land_l_01"); }),
                new KeyFrame(Duration.millis(800), e -> { if (started) showFrame("land_l_02"); }),
                new KeyFrame(Duration.millis(1120), e -> { if (started) showFrame("perch_00"); }));
        flightTimeline = t;
        t.setOnFinished(e -> {
            if (flightTimeline == t) flightTimeline = null;
            if (!started) return;
            beginReturnToIdle(true);
        });
        t.play();
    }

    /**
     * Explicit settling state after a landing or stay-on-ledge click reaction: fold wings, resettle
     * on the exact ledge anchor, then release the interaction lock and resume idle scheduling.
     */
    private void beginReturnToIdle(boolean afterFlight) {
        if (!started) return;
        stopAllSchedulers();
        resetPose();
        flying = false;
        setState(State.RETURN_TO_IDLE);
        showFrame("perch_00");
        Timeline t = new Timeline(
                new KeyFrame(Duration.ZERO, e -> { if (started) showFrame("perch_00"); }),
                new KeyFrame(Duration.millis(130), e -> { if (started) showFrame("perch_01"); }),
                new KeyFrame(Duration.millis(250), e -> { if (started) showFrame("perch_00"); }));
        actionTimeline = t;
        t.setOnFinished(e -> {
            if (actionTimeline == t) actionTimeline = null;
            if (!started) return;
            resetPose();
            view.setVisible(true);
            view.setOpacity(1);
            clickReactionLocked = false;
            setState(State.IDLE);
            showFrame("perch_00");
            if (afterFlight) idleActions = 0;
            scheduleIdle(3200 + rnd.nextDouble() * 2800);
            scheduleAutoFlight(pickAutoFlightDelayMs(afterFlight));
        });
        t.play();
    }

    // ------------------------------------------------------------------ explicit triggers for previews/tests

    private void prepareForcedAction() {
        if (!started || flying || clickReactionLocked) return;
        stopAllSchedulers();
        resetPose();
        showFrame("perch_00");
        setState(State.IDLE);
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

    /** Preview/test trigger for the stay-on-ledge wing movement reaction. */
    void forceWingMovement() {
        if (!isClickable()) return;
        stopAllSchedulers();
        resetPose();
        clickReactionLocked = true;
        clickCount++;
        setState(State.ALERT);
        showFrame("stare_00");
        playWingMovementReaction("stare_00");
    }
}
