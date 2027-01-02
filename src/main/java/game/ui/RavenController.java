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
 * <p>The controller is a reusable interaction state machine: it handles passive idling
 * (breathing, head glances, feather ruffles, wing stretches, a rare calm stare), hover reactions
 * (head turn toward the pointer or a quick blink-like dip), and pointer clicks (an alert head turn
 * and wing spread that leads into takeoff, flight, a 5-12 second absence and a return landing; or
 * occasionally a quick hop, wing stretch, feather shake or short shuffle along the ledge). A
 * frame-accurate transparent hitbox around the visible body (never the whole window) receives the
 * pointer events. Only one timeline can own the bird at a time, so animation sequences can never
 * overlap, and clicks during a reaction or flight are ignored. All timelines and input handlers are
 * released by {@link #stop()} when leaving the office.</p>
 */
final class RavenController extends Pane {
    enum State {
        IDLE, ALERT, HOP, LEDGE, WING_STRETCH, FEATHER, HEAD, STARE,
        TAKEOFF, FLYING, AWAY, LANDING, RETURN_TO_IDLE
    }

    /** Selectable click reactions; the first click always plays the full alert-flight sequence. */
    enum ClickVariant { ALERT_FLIGHT, HOP, WING_STRETCH, FEATHER, LEDGE }

    /** Display scale preserving the sprite sheet's proportions (canvas becomes 240x165). */
    static final double SCALE = 0.75;
    /** Feet baseline in source-canvas pixels; matches the extraction script. */
    static final double FEET_Y = 200.0;
    /** Horizontal anchor (feet centre) in source-canvas pixels. */
    static final double ANCHOR_X = 160.0;
    static final double CANVAS_W = 320.0 * SCALE;
    static final double CANVAS_H = 220.0 * SCALE;

    /** Randomised time the raven stays away after flying out through the window area. */
    static final long RETURN_MIN_MS = 5000;
    static final long RETURN_MAX_MS = 12000;

    private static final String DIR = "assets/ambient/raven/";
    private static final int FLY_FRAME_COUNT = 16;
    private static final long HOVER_COOLDOWN_NANOS = 1_600_000_000L;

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
    private Timeline returnScheduler;

    private boolean started;
    private boolean flying;
    private boolean away;
    private boolean clickReactionLocked;
    private boolean inputAttached;
    private int idleActions;
    private int clickCount;
    private ClickVariant nextClickVariant;
    private State state = State.IDLE;
    private String frameName = "perch_00";
    private long hoverReadyAtNanos;
    private double lastReturnDelayMs;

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
        away = false;
        clickReactionLocked = false;
        clickCount = 0;
        nextClickVariant = null;
        hoverReadyAtNanos = 0;
        idleActions = 0;
        state = State.IDLE;
        resetPose();
        showFrame("perch_00");
        attachInput();
        scheduleIdle(2600 + rnd.nextDouble() * 2200);
    }

    void stop() {
        started = false;
        flying = false;
        away = false;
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
        stopTimeline(returnScheduler);
        idleScheduler = actionTimeline = flightTimeline = returnScheduler = null;
    }

    private void stopAllSchedulers() {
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
        if (clickReact()) e.consume();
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
    boolean isAway() { return away; }
    String frameName() { return frameName; }
    double lastReturnDelayMs() { return lastReturnDelayMs; }
    boolean isInputAttached() { return inputAttached; }

    /** Explicit settled interaction lock (a click reaction is in progress or waiting to land). */
    boolean isReactionLocked() { return clickReactionLocked; }

    private boolean isPerchedState() {
        return switch (state) {
            case IDLE, ALERT, HOP, LEDGE, WING_STRETCH, FEATHER, HEAD, STARE, RETURN_TO_IDLE -> true;
            default -> false;
        };
    }

    /** True while perched (and possibly doing a passive micro-action) and a new click is allowed. */
    private boolean isClickable() {
        return started && !flying && !away && !clickReactionLocked
                && (state == State.IDLE || state == State.HEAD || state == State.FEATHER
                || state == State.WING_STRETCH || state == State.STARE);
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
        String[] frames = {"ruffle_01", "ruffle_00", "wing_l_01", "wing_l_00",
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

    // ------------------------------------------------------------------ hover interaction

    /**
     * Hover reaction: briefly turns the head toward the pointer or does a quick blink-like dip.
     * Only starts from IDLE, with a cooldown so moving the mouse across the bird cannot spam it.
     *
     * @return true if a hover reaction started
     */
    boolean hoverAt(double sceneX, double sceneY) {
        if (!started || flying || away || clickReactionLocked || state != State.IDLE) return false;
        long now = System.nanoTime();
        if (now < hoverReadyAtNanos) return false;
        if (getScene() == null) return false;
        Point2D p = sceneToLocal(sceneX, sceneY);
        if (p == null) return false;

        double dx = p.getX() - ANCHOR_X * SCALE;
        double dy = p.getY() - 92.0 * SCALE;
        boolean blink = rnd.nextDouble() < 0.18;
        String frame;
        if (blink) frame = "perch_04";
        else if (dx > 26) frame = "perch_away_00";
        else if (dy > 44) frame = "head_down_00";
        else if (dx < -26 && dy < -14) frame = "perch_06";
        else if (dx < -26) frame = "perch_02";
        else frame = "stare_00";

        hoverReadyAtNanos = now + HOVER_COOLDOWN_NANOS;
        playHoverAction(frame, blink);
        return true;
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

    /** Picks the next click reaction. The first click is always the full alert-flight sequence. */
    private ClickVariant pickClickVariant() {
        if (clickCount == 0) return ClickVariant.ALERT_FLIGHT;
        double r = rnd.nextDouble();
        if (r < 0.56) return ClickVariant.ALERT_FLIGHT;
        if (r < 0.68) return ClickVariant.HOP;
        if (r < 0.80) return ClickVariant.WING_STRETCH;
        if (r < 0.90) return ClickVariant.FEATHER;
        return ClickVariant.LEDGE;
    }

    /** Forces the next click to use a specific reaction (used by previews/tests). */
    void setNextClickVariant(ClickVariant variant) {
        nextClickVariant = variant;
    }

    /**
     * Main click entry point. Ignores clicks while already reacting, taking off, flying, away or
     * landing, and interrupts only a passive idle micro-action.
     *
     * @return true if a reaction sequence started
     */
    boolean clickReact() {
        if (!isClickable()) return false;
        stopAllSchedulers();
        resetPose();
        view.setVisible(true);
        view.setOpacity(1);
        clickReactionLocked = true;
        ClickVariant variant = nextClickVariant != null ? nextClickVariant : pickClickVariant();
        nextClickVariant = null;
        clickCount++;
        setState(State.ALERT);
        showFrame("stare_00");
        switch (variant) {
            case HOP -> playHopReaction();
            case WING_STRETCH -> playWingStretchReaction();
            case FEATHER -> playFeatherReaction();
            case LEDGE -> playLedgeReaction();
            default -> playAlertFlightReaction();
        }
        return true;
    }

    /**
     * Alert sequence: immediate head/body turn toward the player, brief pause and head tilt, alert
     * feather lift, then a full wing spread that flows straight into takeoff and flight.
     */
    private void playAlertFlightReaction() {
        List<KeyFrame> kfs = new ArrayList<>();
        kfs.add(new KeyFrame(Duration.ZERO, e -> {
            if (!started) return;
            setState(State.ALERT);
            showFrame("stare_00");
        }));
        kfs.add(new KeyFrame(Duration.millis(240), e -> { if (started) showFrame("stare_00"); }));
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
        }, new KeyValue(view.translateYProperty(), -1.5, Interpolator.EASE_BOTH)));
        kfs.add(new KeyFrame(Duration.millis(980), e -> { if (started) showFrame("wing_l_02"); }));
        kfs.add(new KeyFrame(Duration.millis(1120), e -> { if (started) showFrame("wing_l_01"); }));
        kfs.add(new KeyFrame(Duration.millis(1260), e -> { if (started) showFrame("wing_l_03"); }));
        kfs.add(new KeyFrame(Duration.millis(1380), e -> { if (started) showFrame("wing_l_03"); },
                new KeyValue(view.translateYProperty(), 0.0, Interpolator.EASE_BOTH)));
        startReactionTimeline(kfs, this::startTakeoff);
    }

    private void playHopReaction() {
        List<KeyFrame> kfs = new ArrayList<>();
        kfs.add(new KeyFrame(Duration.ZERO, e -> { if (started) showFrame("stare_00"); },
                new KeyValue(view.translateYProperty(), 0, Interpolator.LINEAR)));
        kfs.add(new KeyFrame(Duration.millis(170), e -> {
            if (!started) return;
            setState(State.HOP);
            showFrame("ruffle_00");
        }, new KeyValue(view.translateYProperty(), 0, Interpolator.LINEAR)));
        kfs.add(new KeyFrame(Duration.millis(310), e -> { if (started) showFrame("perch_02"); },
                new KeyValue(view.translateYProperty(), -16, Interpolator.EASE_OUT)));
        kfs.add(new KeyFrame(Duration.millis(440), e -> { if (started) showFrame("perch_01"); },
                new KeyValue(view.translateYProperty(), 0, Interpolator.EASE_IN)));
        kfs.add(new KeyFrame(Duration.millis(560), e -> { if (started) showFrame("perch_00"); }));
        startReactionTimeline(kfs, () -> beginReturnToIdle(false));
    }

    private void playWingStretchReaction() {
        double[] times = {0, 220, 400, 600, 860, 1120, 1340, 1580, 1800, 1960};
        String[] frames = {"stare_00", "ruffle_01", "wing_l_00", "wing_l_02", "wing_l_01",
                "wing_l_00", "wing_l_03", "ruffle_00", "ruffle_01", "perch_00"};
        List<KeyFrame> kfs = new ArrayList<>();
        for (int i = 0; i < times.length; i++) {
            final String fn = frames[i];
            final boolean wingState = i >= 1;
            kfs.add(new KeyFrame(Duration.millis(times[i]), e -> {
                if (!started) return;
                if (wingState) setState(State.WING_STRETCH);
                showFrame(fn);
            }));
        }
        startReactionTimeline(kfs, () -> beginReturnToIdle(false));
    }

    private void playFeatherReaction() {
        double[] times = {0, 180, 320, 470, 640, 810, 990};
        String[] frames = {"stare_00", "ruffle_01", "ruffle_00", "ruffle_01", "puff_03", "puff_02", "perch_00"};
        List<KeyFrame> kfs = new ArrayList<>();
        for (int i = 0; i < times.length; i++) {
            final String fn = frames[i];
            final boolean featherState = i >= 1;
            kfs.add(new KeyFrame(Duration.millis(times[i]), e -> {
                if (!started) return;
                if (featherState) setState(State.FEATHER);
                showFrame(fn);
            }));
        }
        kfs.add(new KeyFrame(Duration.millis(470), e -> { if (started) emitFeathers(2); }));
        startReactionTimeline(kfs, () -> beginReturnToIdle(false));
    }

    private void playLedgeReaction() {
        final double dir = rnd.nextBoolean() ? 1.0 : -1.0;
        List<KeyFrame> kfs = new ArrayList<>();
        kfs.add(new KeyFrame(Duration.ZERO, e -> { if (started) showFrame("stare_00"); },
                new KeyValue(view.translateXProperty(), 0, Interpolator.LINEAR)));
        kfs.add(new KeyFrame(Duration.millis(180), e -> {
            if (!started) return;
            setState(State.LEDGE);
            showFrame(dir > 0 ? "perch_01" : "perch_02");
        }, new KeyValue(view.translateXProperty(), 0, Interpolator.EASE_BOTH)));
        kfs.add(new KeyFrame(Duration.millis(380), e -> {
            if (started) showFrame(dir > 0 ? "perch_away_00" : "perch_06");
        }, new KeyValue(view.translateXProperty(), dir * 14.0, Interpolator.EASE_BOTH)));
        kfs.add(new KeyFrame(Duration.millis(720), e -> {
            if (started) showFrame(dir > 0 ? "perch_02" : "perch_01");
        }, new KeyValue(view.translateXProperty(), dir * 14.0, Interpolator.EASE_BOTH)));
        kfs.add(new KeyFrame(Duration.millis(880), e -> { if (started) showFrame("perch_01"); },
                new KeyValue(view.translateXProperty(), dir * 14.0, Interpolator.EASE_BOTH)));
        kfs.add(new KeyFrame(Duration.millis(1100), e -> { if (started) showFrame("perch_00"); },
                new KeyValue(view.translateXProperty(), 0, Interpolator.EASE_BOTH)));
        startReactionTimeline(kfs, () -> beginReturnToIdle(false));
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

    // ------------------------------------------------------------------ takeoff / flight / return / landing

    /** Starts the alert -> takeoff -> flight sequence immediately (previews/auto-flight). */
    void flyAwayNow() {
        if (!started || flying || away || !isPerchedState()) return;
        startTakeoff();
    }

    private void startTakeoff() {
        if (!started || flying || away || !isPerchedState()) return;
        stopAllSchedulers();
        resetPose();
        flying = true;
        away = false;
        setState(State.TAKEOFF);
        showFrame("wing_l_01");

        double flyStart = 380;
        double flyEnd = 3170;
        List<KeyFrame> kfs = new ArrayList<>();
        kfs.add(new KeyFrame(Duration.ZERO, e -> { if (started) showFrame("wing_l_01"); },
                new KeyValue(view.translateXProperty(), 0),
                new KeyValue(view.translateYProperty(), 0),
                new KeyValue(view.opacityProperty(), 1)));
        kfs.add(new KeyFrame(Duration.millis(110), e -> {
            if (!started) return;
            showFrame("wing_l_00");
            if (onTakeoff != null) onTakeoff.run();
        }, new KeyValue(view.translateYProperty(), -6, Interpolator.EASE_OUT)));
        kfs.add(new KeyFrame(Duration.millis(240), e -> { if (started) showFrame("wing_l_03"); },
                new KeyValue(view.translateYProperty(), -14, Interpolator.EASE_OUT)));
        kfs.add(new KeyFrame(Duration.millis(flyStart), e -> {
            if (!started) return;
            setState(State.FLYING);
            showFrame("fly_l_00");
        }, new KeyValue(view.translateXProperty(), 0, Interpolator.EASE_IN),
                new KeyValue(view.translateYProperty(), -24, Interpolator.EASE_BOTH)));

        int idx = 1;
        for (double t = flyStart + 82; t < flyEnd - 60; t += 84) {
            final String fn = String.format("fly_l_%02d", idx % FLY_FRAME_COUNT);
            idx++;
            kfs.add(new KeyFrame(Duration.millis(t), e -> { if (started) showFrame(fn); }));
        }
        kfs.add(new KeyFrame(Duration.millis(1520),
                new KeyValue(view.translateXProperty(), -520, Interpolator.LINEAR),
                new KeyValue(view.translateYProperty(), -95, Interpolator.EASE_BOTH)));
        kfs.add(new KeyFrame(Duration.millis(2420),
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
            setState(State.AWAY);
            double delay = RETURN_MIN_MS + rnd.nextDouble() * (RETURN_MAX_MS - RETURN_MIN_MS);
            scheduleReturn(delay);
        });
        t.play();
    }

    private void scheduleReturn(double delayMs) {
        if (!started || !away) return;
        stopTimeline(returnScheduler);
        lastReturnDelayMs = delayMs;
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
        stopTimeline(returnScheduler);
        returnScheduler = null;
        away = false;
        flying = true;
        setState(State.FLYING);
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
        setState(State.LANDING);
        flying = true;
        away = false;
        view.setVisible(true);
        view.setOpacity(1);
        view.setTranslateX(0);
        view.setTranslateY(0);
        view.setRotate(0);
        showFrame("land_r_00");

        Timeline t = new Timeline(
                new KeyFrame(Duration.ZERO, e -> { if (started) showFrame("land_r_00"); }),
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
     * Explicit settling state after a landing or alternate click reaction: fold wings, resettle on
     * the exact ledge anchor, then release the interaction lock and resume the idle scheduler.
     */
    private void beginReturnToIdle(boolean afterFlight) {
        if (!started) return;
        stopAllSchedulers();
        resetPose();
        flying = false;
        away = false;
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
            if (afterFlight) idleActions = -4; // long cooldown before the next rare auto-flight
            scheduleIdle(3200 + rnd.nextDouble() * 2800);
        });
        t.play();
    }

    // ------------------------------------------------------------------ explicit triggers for previews/tests

    private void prepareForcedAction() {
        if (!started || flying || away || clickReactionLocked) return;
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

    /** Preview/test trigger for the quick hop click reaction. */
    void forceHop() {
        if (prepareForcedReaction()) playHopReaction();
    }

    /** Preview/test trigger for the short ledge shuffle click reaction. */
    void forceLedgeShift() {
        if (prepareForcedReaction()) playLedgeReaction();
    }

    private boolean prepareForcedReaction() {
        if (!started || flying || away || clickReactionLocked) return false;
        if (!isClickable()) return false;
        stopAllSchedulers();
        resetPose();
        clickReactionLocked = true;
        setState(State.ALERT);
        showFrame("stare_00");
        return true;
    }
}
