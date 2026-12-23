package game.ui;

import javafx.animation.AnimationTimer;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.layout.Pane;
import javafx.scene.paint.Color;

import java.util.Random;

/**
 * A lightweight layer of slowly drifting dust/motes drawn on one canvas.
 * Gives dark rooms and dialogue scenes depth and movement without loading any assets.
 */
final class AmbientDust extends Pane {
    private final Canvas canvas;
    private final AnimationTimer timer;
    private final int count;
    private final double[] x, y, vx, vy, radius, alpha, phase, sway, twinkle;
    private final int cr, cg, cb;
    private long lastNanos;
    private boolean started;

    AmbientDust(double width, double height, int count, Color color) {
        this.count = count;
        this.cr = (int) Math.round(color.getRed() * 255);
        this.cg = (int) Math.round(color.getGreen() * 255);
        this.cb = (int) Math.round(color.getBlue() * 255);
        this.x = new double[count];
        this.y = new double[count];
        this.vx = new double[count];
        this.vy = new double[count];
        this.radius = new double[count];
        this.alpha = new double[count];
        this.phase = new double[count];
        this.sway = new double[count];
        this.twinkle = new double[count];
        Random r = new Random(4242);
        for (int i = 0; i < count; i++) {
            x[i] = r.nextDouble() * width;
            y[i] = r.nextDouble() * height;
            vx[i] = (r.nextDouble() - 0.5) * 8;
            vy[i] = -(3 + r.nextDouble() * 14);
            radius[i] = 0.7 + r.nextDouble() * 2.1;
            alpha[i] = 0.06 + r.nextDouble() * 0.20;
            phase[i] = r.nextDouble() * Math.PI * 2;
            sway[i] = 0.35 + r.nextDouble() * 0.8;
            twinkle[i] = 0.6 + r.nextDouble() * 1.4;
        }
        canvas = new Canvas(width, height);
        canvas.setMouseTransparent(true);
        getChildren().add(canvas);
        setPrefSize(width, height);
        setMinSize(width, height);
        setMaxSize(width, height);
        setMouseTransparent(true);
        timer = new AnimationTimer() {
            @Override public void handle(long now) {
                long prev = lastNanos;
                lastNanos = now;
                double dt = prev == 0 ? 0.016 : Math.min(0.05, (now - prev) / 1e9);
                draw(width, height, now / 1e9, dt, r);
            }
        };
    }

    void start() {
        if (started) return;
        started = true;
        lastNanos = 0;
        timer.start();
    }

    void stop() {
        if (!started) return;
        started = false;
        timer.stop();
    }

    private void draw(double w, double h, double t, double dt, Random wrap) {
        for (int i = 0; i < count; i++) {
            x[i] += (vx[i] + Math.sin(t * sway[i] + phase[i]) * 5.0) * dt;
            y[i] += vy[i] * dt;
            if (y[i] < -12) {
                y[i] = h + 12;
                x[i] = wrap.nextDouble() * w;
            }
            if (x[i] < -12) x[i] = w + 12;
            else if (x[i] > w + 12) x[i] = -12;
        }
        GraphicsContext gc = canvas.getGraphicsContext2D();
        gc.clearRect(0, 0, w, h);
        for (int i = 0; i < count; i++) {
            double a = alpha[i] * (0.55 + 0.45 * Math.sin(t * twinkle[i] + phase[i]));
            if (a <= 0.005) continue;
            double r = radius[i];
            gc.setFill(Color.rgb(cr, cg, cb, Math.min(1, a * 0.22)));
            gc.fillOval(x[i] - r * 2.4, y[i] - r * 2.4, r * 4.8, r * 4.8);
            gc.setFill(Color.rgb(cr, cg, cb, Math.min(1, a)));
            gc.fillOval(x[i] - r, y[i] - r, r * 2, r * 2);
        }
    }
}
