package game.ui;

import javafx.animation.AnimationTimer;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;

import java.util.Random;

/** Lightweight ambient weather drawn behind the room objects: rain, dust motes or fireflies. */
final class CaseWeather extends Canvas {
    private static final int RAIN = 260;
    private static final int DUST = 45;
    private static final int FLIES = 26;

    private final Random rnd = new Random();
    private final double[] x = new double[RAIN];
    private final double[] y = new double[RAIN];
    private final double[] z = new double[RAIN];
    private String kind = "";
    private long last;
    private double time;

    private final AnimationTimer timer = new AnimationTimer() {
        @Override public void handle(long now) {
            double dt = last == 0L ? 0.016 : Math.min(0.05, (now - last) / 1_000_000_000.0);
            last = now;
            time += dt;
            draw(dt);
        }
    };

    CaseWeather(double w, double h) {
        super(w, h);
        setMouseTransparent(true);
        setVisible(false);
    }

    void show(String next) {
        String k = next == null ? "" : next;
        if (k.equals(kind)) return;
        kind = k;
        timer.stop();
        last = 0L;
        getGraphicsContext2D().clearRect(0, 0, getWidth(), getHeight());
        setVisible(!k.isEmpty());
        if (!k.isEmpty()) {
            for (int i = 0; i < RAIN; i++) {
                x[i] = rnd.nextDouble() * getWidth();
                y[i] = rnd.nextDouble() * getHeight();
                z[i] = 0.35 + rnd.nextDouble() * 0.65;
            }
            timer.start();
        }
    }

    private void draw(double dt) {
        GraphicsContext g = getGraphicsContext2D();
        double w = getWidth(), h = getHeight();
        g.clearRect(0, 0, w, h);
        switch (kind) {
            case "rain" -> {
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
            case "dust" -> {
                for (int i = 0; i < DUST; i++) {
                    y[i] += 9 * z[i] * dt;
                    x[i] += Math.sin(time * 0.6 + i) * 7 * dt;
                    if (y[i] > h) y[i] = 0;
                    g.setFill(Color.rgb(255, 226, 170, 0.1 + 0.22 * z[i] * (0.5 + 0.5 * Math.sin(time + i))));
                    g.fillOval(x[i], y[i], 1 + 2 * z[i], 1 + 2 * z[i]);
                }
            }
            case "fireflies" -> {
                for (int i = 0; i < FLIES; i++) {
                    double fx = x[i] + Math.sin(time * 0.5 * z[i] + i) * 30;
                    double fy = h * 0.45 + y[i] * 0.45 + Math.cos(time * 0.7 * z[i] + i * 2) * 18;
                    double a = Math.max(0, Math.sin(time * 1.4 * z[i] + i * 1.7));
                    g.setFill(Color.rgb(255, 214, 110, 0.18 * a));
                    g.fillOval(fx - 6, fy - 6, 12, 12);
                    g.setFill(Color.rgb(255, 240, 180, 0.9 * a));
                    g.fillOval(fx - 1.5, fy - 1.5, 3, 3);
                }
            }
        }
    }
}
