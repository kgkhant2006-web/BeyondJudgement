package game.ui;

import javafx.animation.AnimationTimer;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.PixelWriter;
import javafx.scene.image.WritableImage;
import javafx.scene.layout.Pane;
import javafx.scene.paint.Color;

import java.util.Random;

/**
 * Subtle animated film grain: a handful of tiny pre-baked noise frames drawn on one canvas and
 * cycled slowly. Very cheap (one scaled image draw per grain tick) and mouse-transparent, so it
 * can sit over any outer screen or modal without touching layout or input.
 */
final class FilmGrain extends Pane {
    private static final int FW = 320, FH = 180;
    private static final int FRAMES = 5;
    private static final long FRAME_NANOS = 110_000_000L;
    /** Noise frames are identical for every screen, so build them once and share them (read-only). */
    private static WritableImage[] sharedFrames;

    private final Canvas canvas;
    private final WritableImage[] frames;
    private final AnimationTimer timer;
    private final double width, height;
    private int index;
    private long lastNanos;
    private boolean running;

    FilmGrain(double width, double height) {
        this.width = width;
        this.height = height;
        setPrefSize(width, height);
        setMinSize(width, height);
        setMaxSize(width, height);
        setMouseTransparent(true);
        setPickOnBounds(false);
        canvas = new Canvas(width, height);
        canvas.setMouseTransparent(true);
        getChildren().add(canvas);
        frames = frames();
        timer = new AnimationTimer() {
            @Override public void handle(long now) {
                if (lastNanos != 0 && now - lastNanos < FRAME_NANOS) return;
                lastNanos = now;
                index = (index + 1) % FRAMES;
                draw();
            }
        };
        sceneProperty().addListener((obs, oldScene, newScene) -> {
            if (newScene == null && running) stopTimer();
        });
        draw();
    }

    private static WritableImage[] frames() {
        if (sharedFrames != null) return sharedFrames;
        WritableImage[] built = new WritableImage[FRAMES];
        Random rnd = new Random(90210L);
        for (int f = 0; f < FRAMES; f++) {
            WritableImage img = new WritableImage(FW, FH);
            PixelWriter pw = img.getPixelWriter();
            for (int y = 0; y < FH; y++) {
                for (int x = 0; x < FW; x++) {
                    double v = rnd.nextDouble();
                    int argb = 0;
                    if (v < 0.16) {                       // dark speck
                        int a = 10 + rnd.nextInt(20);
                        argb = (a << 24);
                    } else if (v < 0.30) {                // light speck
                        int a = 4 + rnd.nextInt(12);
                        argb = (a << 24) | 0xE8DCC0;
                    }
                    pw.setArgb(x, y, argb);
                }
            }
            built[f] = img;
        }
        sharedFrames = built;
        return built;
    }

    private void draw() {
        GraphicsContext gc = canvas.getGraphicsContext2D();
        gc.clearRect(0, 0, width, height);
        gc.setImageSmoothing(false);
        gc.drawImage(frames[index], 0, 0, width, height);
    }

    void start() {
        if (running) return;
        running = true;
        lastNanos = 0;
        timer.start();
    }

    void stop() {
        stopTimer();
    }

    private void stopTimer() {
        running = false;
        timer.stop();
    }

    /** Convenience: a full-screen grain layer at the given overall opacity. */
    static FilmGrain screen(double width, double height, double opacity) {
        FilmGrain g = new FilmGrain(width, height);
        g.setOpacity(opacity);
        return g;
    }
}
