package game.ui;

import javafx.animation.AnimationTimer;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.Pane;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * Reusable, pooled ambient particle layer for outer UI screens.
 *
 * <p>All continuous particles are created once as mouse-transparent {@link ImageView}s and recycled
 * on respawn; one-shot amber bursts reuse spare slots from the same pool. A single animation timer,
 * capped at roughly 30 fps, updates positions and fades for every particle so slow dust and light
 * motes cost very little. Call {@link #start()} when the screen/panel is shown and {@link #stop()}
 * in {@code leave()} / {@code closed()}.</p>
 *
 * <p>Sprites come from {@code assets/ambient/particles/} and are drawn with smoothing disabled so
 * the pixel art stays crisp.</p>
 */
final class ParticleSystem extends Pane {
    private static final String DIR = "assets/ambient/particles/";
    private static final Image[] DUST_IMAGES = load("dust_tiny", "dust_soft", "dust_warm");
    private static final Image[] GLOW_IMAGES = load("amber_small", "amber_orb", "amber_big", "amber_halo");
    private static final Image[] SPARK_IMAGES = load("spark_cross", "spark_star");
    private static final Image[] FEATHER_IMAGES = loadFrom("assets/ambient/raven/",
            "feather_00", "feather_01", "feather_02", "feather_03", "feather_04",
            "feather_05", "feather_06", "feather_07", "feather_08");
    private static final double NO_SPAWN = Double.POSITIVE_INFINITY;

    private enum Role { DUST, GLOW, SPARK, BURST, FEATHER }

    private static final class Slot {
        final ImageView view;
        final Image[] images;
        final Role role;
        boolean loop;
        boolean active;
        double x, y, vx, vy, age, life;
        double alpha, fadeIn, fadeOut;
        double swayPhase, swayAmp, swayFreq;
        double rot, rotSpeed;
        double scaleMin, scaleMax;
        double alphaMin, alphaMax;
        // Spawn rectangle for looping/spark particles; burst origin + spread radius for bursts.
        double zx, zy, zw, zh;
        double vxMin, vxMax, vyMin, vyMax;
        double lifeMin, lifeMax;
        double respawnMin, respawnMax;
        double nextAt = NO_SPAWN;

        Slot(ImageView view, Image[] images, Role role) {
            this.view = view;
            this.images = images;
            this.role = role;
        }
    }

    private final double width;
    private final double height;
    private final Random rnd;
    private final List<Slot> slots = new ArrayList<>();
    private final AnimationTimer timer;
    private boolean running;
    private double time;
    private long lastFrameNanos;

    ParticleSystem(double width, double height, long seed) {
        this.width = Math.max(1, width);
        this.height = Math.max(1, height);
        this.rnd = new Random(seed);
        setPrefSize(this.width, this.height);
        setMinSize(this.width, this.height);
        setMaxSize(this.width, this.height);
        setMouseTransparent(true);
        setPickOnBounds(false);
        timer = new AnimationTimer() {
            @Override public void handle(long now) {
                if (!running) return;
                if (lastFrameNanos == 0) { lastFrameNanos = now; return; }
                long elapsed = now - lastFrameNanos;
                if (elapsed < 33_000_000L) return;      // cap at ~30 fps: slow drift does not need more
                double dt = Math.min(0.1, elapsed / 1e9);
                lastFrameNanos = now;
                step(dt);
            }
        };
    }

    private static Image[] load(String... names) {
        return loadFrom(DIR, names);
    }

    private static Image[] loadFrom(String dir, String... names) {
        List<Image> out = new ArrayList<>();
        for (String n : names) {
            Image img = Fx.img(dir + n + ".png");
            if (img != null) out.add(img);
        }
        return out.toArray(new Image[0]);
    }

    // ------------------------------------------------------------------ setup

    /** Slow floating dust spread over a rectangular zone. Created once and respawned in place. */
    void addDust(int count, double x, double y, double w, double h, double opacity) {
        for (int i = 0; i < count; i++) {
            Slot s = addSlot(Role.DUST, DUST_IMAGES);
            s.loop = true;
            s.zx = x; s.zy = y; s.zw = w; s.zh = h;
            s.scaleMin = 0.75; s.scaleMax = 1.25;
            s.alphaMin = 0.24 * opacity; s.alphaMax = 0.52 * opacity;
            s.vxMin = -7; s.vxMax = 7;
            s.vyMin = -10; s.vyMax = 4;
            s.lifeMin = 9; s.lifeMax = 20;
            spawnLoop(s, true);
        }
    }

    /** Small warm glows drifting around a lamp pool; low density and varied speed. */
    void addLampGlows(int count, double cx, double cy, double rx, double ry, double opacity) {
        for (int i = 0; i < count; i++) {
            Slot s = addSlot(Role.GLOW, GLOW_IMAGES);
            s.loop = true;
            s.zx = cx - rx; s.zy = cy - ry; s.zw = rx * 2; s.zh = ry * 2;
            s.scaleMin = 0.5; s.scaleMax = 0.9;
            s.alphaMin = 0.16 * opacity; s.alphaMax = 0.38 * opacity;
            s.vxMin = -6; s.vxMax = 6;
            s.vyMin = -14; s.vyMax = -2;
            s.lifeMin = 4.5; s.lifeMax = 9.5;
            spawnLoop(s, true);
        }
    }

    /** A few rare, tiny sparks around a point (e.g. the lamp bulb). Mostly hidden between bursts. */
    void addSparks(int count, double cx, double cy, double rx, double ry) {
        for (int i = 0; i < count; i++) {
            Slot s = addSlot(Role.SPARK, SPARK_IMAGES);
            s.loop = false;
            s.zx = cx - rx; s.zy = cy - ry; s.zw = rx * 2; s.zh = ry * 2;
            s.scaleMin = 0.42; s.scaleMax = 0.62;
            s.alphaMin = 0.45; s.alphaMax = 0.75;
            s.vxMin = -3; s.vxMax = 3;
            s.vyMin = -6; s.vyMax = 2;
            s.lifeMin = 0.45; s.lifeMax = 0.95;
            s.respawnMin = 8; s.respawnMax = 17;
            s.nextAt = time + 3.5 + rnd.nextDouble() * 6.0;
            s.active = false;
        }
    }

    /**
     * Schedules a one-shot burst of amber particles around (cx, cy) after {@code delayMs}.
     * Used for achievement unlocks; slots are created lazily and then reused on later bursts.
     */
    void scheduleBurst(double cx, double cy, int count, double delayMs, double spread) {
        for (int i = 0; i < count; i++) {
            Slot s = findFreeBurstSlot();
            if (s == null) s = addSlot(Role.BURST, GLOW_IMAGES);
            s.loop = false;
            s.zx = cx; s.zy = cy; s.zw = Math.max(1, spread); s.zh = spread;
            s.scaleMin = 0.42; s.scaleMax = 0.78;
            s.alphaMin = 0.34; s.alphaMax = 0.68;
            s.lifeMin = 1.1; s.lifeMax = 2.1;
            s.nextAt = time + Math.max(0, delayMs) / 1000.0 + rnd.nextDouble() * 0.16;
            s.active = false;
            s.view.setVisible(false);
            s.view.setOpacity(0);
        }
    }

    /** Stops and hides only one-shot burst particles (e.g. when the badges tab is left). */
    void clearOneShots() {
        for (Slot s : slots) {
            if (s.role == Role.BURST) {
                s.active = false;
                s.nextAt = NO_SPAWN;
                s.view.setVisible(false);
                s.view.setOpacity(0);
            }
        }
    }

    /**
     * A handful of tiny loose feathers drifting down from a raven feather-shake at (cx, cy).
     * Slots are pooled per role and reused on later shakes, so repeated shakes never grow the scene.
     */
    void spawnFeathers(double cx, double cy, int count) {
        if (FEATHER_IMAGES.length == 0) return;
        for (int i = 0; i < count; i++) {
            Slot s = findFreeFeatherSlot();
            if (s == null) s = addSlot(Role.FEATHER, FEATHER_IMAGES);
            s.loop = false;
            s.zx = cx; s.zy = cy; s.zw = 1; s.zh = 1;
            s.scaleMin = 0.15; s.scaleMax = 0.26; // tiny loose feathers (source sprites are ~40-80 px)
            s.age = 0;
            s.life = 2.4 + rnd.nextDouble() * 2.2;
            s.x = cx + (rnd.nextDouble() * 2 - 1) * 16;
            s.y = cy + (rnd.nextDouble() * 2 - 1) * 16;
            s.vx = (rnd.nextDouble() * 2 - 1) * 26 + 7;
            s.vy = 8 + rnd.nextDouble() * 22;
            s.alpha = 0.58 + rnd.nextDouble() * 0.28;
            s.swayPhase = rnd.nextDouble() * Math.PI * 2;
            s.swayAmp = 6 + rnd.nextDouble() * 10;
            s.swayFreq = 1.1 + rnd.nextDouble() * 1.4;
            s.fadeIn = 0.18;
            s.fadeOut = 1.2;
            s.rot = rnd.nextDouble() * 360 - 180;
            s.rotSpeed = (rnd.nextDouble() * 2 - 1) * 55;
            s.nextAt = NO_SPAWN;
            dress(s);
            s.active = true;
            s.view.setVisible(true);
            updateView(s);
        }
    }

    private Slot findFreeFeatherSlot() {
        for (Slot s : slots) {
            if (s.role == Role.FEATHER && !s.active && s.nextAt == NO_SPAWN) return s;
        }
        return null;
    }

    private Slot addSlot(Role role, Image[] images) {
        ImageView view = new ImageView();
        view.setMouseTransparent(true);
        view.setSmooth(false);
        view.setPreserveRatio(false);
        view.setVisible(false);
        view.setOpacity(0);
        getChildren().add(view);
        Slot s = new Slot(view, images, role);
        slots.add(s);
        return s;
    }

    private Slot findFreeBurstSlot() {
        for (Slot s : slots) {
            if (s.role == Role.BURST && !s.active && s.nextAt == NO_SPAWN) return s;
        }
        return null;
    }

    // ------------------------------------------------------------------ lifecycle

    void start() {
        if (running) return;
        running = true;
        lastFrameNanos = 0;
        timer.start();
        for (Slot s : slots) {
            if (s.active) updateView(s);
        }
    }

    void stop() {
        running = false;
        timer.stop();
        lastFrameNanos = 0;
    }

    // ------------------------------------------------------------------ simulation

    private void step(double dt) {
        time += dt;
        for (Slot s : slots) {
            if (!s.active) {
                if ((s.role == Role.SPARK || s.role == Role.BURST) && time >= s.nextAt) {
                    if (s.role == Role.SPARK) spawnSpark(s);
                    else spawnBurst(s);
                }
                continue;
            }
            s.age += dt;
            if (s.age >= s.life) {
                if (s.loop) {
                    spawnLoop(s, false);
                } else {
                    s.active = false;
                    s.view.setVisible(false);
                    s.view.setOpacity(0);
                    if (s.role == Role.SPARK) {
                        s.nextAt = time + s.respawnMin + rnd.nextDouble() * (s.respawnMax - s.respawnMin);
                    } else {
                        s.nextAt = NO_SPAWN;
                    }
                }
                continue;
            }
            if (s.role == Role.FEATHER) s.vy += 16 * dt; // feathers slowly accelerate downward
            s.x += (s.vx + Math.sin(time * s.swayFreq + s.swayPhase) * s.swayAmp) * dt;
            s.y += s.vy * dt;
            s.rot += s.rotSpeed * dt;
            updateView(s);
        }
    }

    private void spawnLoop(Slot s, boolean initial) {
        // keep image/scale choice varied across respawns
        dress(s);
        s.life = s.lifeMin + rnd.nextDouble() * (s.lifeMax - s.lifeMin);
        s.age = initial ? rnd.nextDouble() * s.life * 0.58 : 0;
        s.x = s.zx + rnd.nextDouble() * s.zw;
        s.y = s.zy + rnd.nextDouble() * s.zh;
        s.vx = s.vxMin + rnd.nextDouble() * (s.vxMax - s.vxMin);
        s.vy = s.vyMin + rnd.nextDouble() * (s.vyMax - s.vyMin);
        s.alpha = s.alphaMin + rnd.nextDouble() * (s.alphaMax - s.alphaMin);
        s.swayPhase = rnd.nextDouble() * Math.PI * 2;
        if (s.role == Role.DUST) {
            s.fadeIn = 1.8 + rnd.nextDouble() * 1.6;
            s.fadeOut = 2.4 + rnd.nextDouble() * 2.2;
            s.swayAmp = 2.5 + rnd.nextDouble() * 5.5;
            s.swayFreq = 0.25 + rnd.nextDouble() * 0.8;
            s.rot = rnd.nextDouble() * 360;
            s.rotSpeed = -2.0 + rnd.nextDouble() * 4.0;
        } else {
            s.fadeIn = 1.0 + rnd.nextDouble() * 1.0;
            s.fadeOut = 1.5 + rnd.nextDouble() * 1.5;
            s.swayAmp = 1.5 + rnd.nextDouble() * 3.0;
            s.swayFreq = 0.3 + rnd.nextDouble() * 0.8;
            s.rot = 0;
            s.rotSpeed = -1.0 + rnd.nextDouble() * 2.0;
        }
        s.active = true;
        s.view.setVisible(true);
        updateView(s);
    }

    private void spawnSpark(Slot s) {
        dress(s);
        s.age = 0;
        s.life = s.lifeMin + rnd.nextDouble() * (s.lifeMax - s.lifeMin);
        s.x = s.zx + rnd.nextDouble() * s.zw;
        s.y = s.zy + rnd.nextDouble() * s.zh;
        s.vx = s.vxMin + rnd.nextDouble() * (s.vxMax - s.vxMin);
        s.vy = s.vyMin + rnd.nextDouble() * (s.vyMax - s.vyMin);
        s.alpha = s.alphaMin + rnd.nextDouble() * (s.alphaMax - s.alphaMin);
        s.swayPhase = rnd.nextDouble() * Math.PI * 2;
        s.swayAmp = 1.0 + rnd.nextDouble() * 2.0;
        s.swayFreq = 1.2 + rnd.nextDouble() * 1.5;
        s.rot = rnd.nextDouble() * 30 - 15;
        s.rotSpeed = rnd.nextDouble() * 24 - 12;
        s.fadeIn = 0.06;
        s.fadeOut = Math.min(0.35, s.life * 0.55);
        s.active = true;
        s.view.setVisible(true);
        updateView(s);
    }

    private void spawnBurst(Slot s) {
        dress(s);
        s.age = 0;
        s.life = s.lifeMin + rnd.nextDouble() * (s.lifeMax - s.lifeMin);
        double a = rnd.nextDouble() * Math.PI * 2;
        double r = Math.sqrt(rnd.nextDouble()) * s.zw;
        s.x = s.zx + Math.cos(a) * r;
        s.y = s.zy + Math.sin(a) * r;
        double dir = rnd.nextDouble() * Math.PI * 2;
        double speed = 5 + rnd.nextDouble() * 22;
        s.vx = Math.cos(dir) * speed;
        s.vy = Math.sin(dir) * speed - 10;
        s.alpha = s.alphaMin + rnd.nextDouble() * (s.alphaMax - s.alphaMin);
        s.swayPhase = rnd.nextDouble() * Math.PI * 2;
        s.swayAmp = 1.0 + rnd.nextDouble() * 3.0;
        s.swayFreq = 0.4 + rnd.nextDouble() * 0.8;
        s.rot = rnd.nextDouble() * 40 - 20;
        s.rotSpeed = rnd.nextDouble() * 20 - 10;
        s.fadeIn = 0.18 + rnd.nextDouble() * 0.16;
        s.fadeOut = 0.7 + rnd.nextDouble() * 0.5;
        s.active = true;
        s.view.setVisible(true);
        updateView(s);
    }

    private void dress(Slot s) {
        if (s.images.length == 0) {
            s.view.setImage(null);
            return;
        }
        Image img = s.images[rnd.nextInt(s.images.length)];
        s.view.setImage(img);
        double scale = s.scaleMin + rnd.nextDouble() * (s.scaleMax - s.scaleMin);
        s.view.setFitWidth(Math.max(1, Math.round(img.getWidth() * scale)));
        s.view.setFitHeight(Math.max(1, Math.round(img.getHeight() * scale)));
    }

    private void updateView(Slot s) {
        double env = envelope(s);
        double twinkle = s.role == Role.DUST
                ? 0.78 + 0.22 * Math.sin(time * (0.6 + s.swayFreq) + s.swayPhase)
                : 1.0;
        s.view.setOpacity(clamp01(s.alpha * env * twinkle));
        s.view.setLayoutX(s.x - s.view.getFitWidth() / 2.0);
        s.view.setLayoutY(s.y - s.view.getFitHeight() / 2.0);
        s.view.setRotate(s.rot);
    }

    private static double envelope(Slot s) {
        double fadeIn = Math.min(1.0, s.age / Math.max(0.001, s.fadeIn));
        double fadeOut = Math.min(1.0, (s.life - s.age) / Math.max(0.001, s.fadeOut));
        double t = Math.max(0.0, Math.min(fadeIn, fadeOut));
        return t * t * (3.0 - 2.0 * t);
    }

    private static double clamp01(double v) {
        return Math.max(0.0, Math.min(1.0, v));
    }
}
