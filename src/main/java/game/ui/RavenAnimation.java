package game.ui;

import javafx.animation.Interpolator;
import javafx.animation.KeyFrame;
import javafx.animation.KeyValue;
import javafx.animation.Timeline;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.Pane;
import javafx.util.Duration;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * Pixel-art office raven perched on the window sill. Most of the time it sits quietly with
 * occasional small head/feather movements and a rare wing ruffle; very rarely it flies away and
 * returns later with a short landing sequence. All frames share the same feet baseline and centre
 * so idle swaps do not jitter. Everything is mouse-transparent and every timeline is stopped by
 * {@link #stop()} when the screen is left.
 */
final class RavenAnimation extends Pane {
    private static final String DIR = "assets/ambient/raven/";
    private static final double CANVAS_W = 240, CANVAS_H = 180;
    private static final Image[] PERCH = frames("perch", 12);
    private static final Image[] RUFFLE = frames("ruffle", 3);
    private static final Image[] FLY = frames("fly", 6);
    private static final Image[] FLY_LEFT = frames("fly_left", 6);
    private static final Image[] LAND = frames("land", 3);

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

    RavenAnimation() {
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
        view.setImage(frame(PERCH, 0));
        getChildren().add(view);
    }

    private static Image[] frames(String prefix, int count) {
        List<Image> out = new ArrayList<>();
        for (int i = 0; i < count; i++) {
            Image img = Fx.img(DIR + String.format("%s_%02d.png", prefix, i));
            if (img != null) out.add(img);
        }
        return out.toArray(new Image[0]);
    }

    private static Image frame(Image[] arr, int index) {
        if (arr == null || arr.length == 0) return null;
        return arr[Math.floorMod(index, arr.length)];
    }

    private void setFrame(Image img) {
        if (img != null) view.setImage(img);
    }

    private void resetPose() {
        view.setVisible(true);
        view.setOpacity(1);
        view.setTranslateX(0);
        view.setTranslateY(0);
        view.setRotate(0);
    }

    void start() {
        if (started) return;
        started = true;
        flying = false;
        away = false;
        idleActions = 0;
        stopTimeline(idleScheduler);
        stopTimeline(actionTimeline);
        stopTimeline(flightTimeline);
        stopTimeline(returnScheduler);
        idleScheduler = actionTimeline = flightTimeline = returnScheduler = null;
        resetPose();
        setFrame(frame(PERCH, 0));
        scheduleIdle(2800 + rnd.nextDouble() * 2200);
    }

    void stop() {
        started = false;
        flying = false;
        away = false;
        stopTimeline(idleScheduler);
        stopTimeline(actionTimeline);
        stopTimeline(flightTimeline);
        stopTimeline(returnScheduler);
        idleScheduler = actionTimeline = flightTimeline = returnScheduler = null;
        resetPose();
        setFrame(frame(PERCH, 0));
    }

    private static void stopTimeline(Timeline t) {
        if (t != null) t.stop();
    }

    private void scheduleIdle(double delayMs) {
        if (!started || flying) return;
        stopTimeline(idleScheduler);
        Timeline t = new Timeline();
        t.getKeyFrames().add(new KeyFrame(Duration.millis(Math.max(120, delayMs)), e -> {
            if (idleScheduler == t) idleScheduler = null;
            if (started && !flying) playIdleAction();
        }));
        idleScheduler = t;
        t.play();
    }

    private void playIdleAction() {
        if (!started || flying) return;
        stopTimeline(actionTimeline);
        int pick = rnd.nextInt(100);
        Timeline t;
        if (pick < 42) {
            // Subtle head movement / glance.
            int a = 1 + rnd.nextInt(3);
            int b = 4 + rnd.nextInt(4);
            t = new Timeline(
                    new KeyFrame(Duration.ZERO, e -> setFrame(frame(PERCH, a))),
                    new KeyFrame(Duration.millis(460), e -> setFrame(frame(PERCH, b))),
                    new KeyFrame(Duration.millis(980), e -> setFrame(frame(PERCH, 0))));
        } else if (pick < 62) {
            // Feathers settle / small hunch.
            t = new Timeline(
                    new KeyFrame(Duration.ZERO, e -> setFrame(frame(PERCH, 8))),
                    new KeyFrame(Duration.millis(420), e -> setFrame(frame(PERCH, 10))),
                    new KeyFrame(Duration.millis(840), e -> setFrame(frame(PERCH, 0))));
        } else if (pick < 76) {
            // Brief, quiet open-beak caw.
            t = new Timeline(
                    new KeyFrame(Duration.ZERO, e -> setFrame(frame(PERCH, 5))),
                    new KeyFrame(Duration.millis(170), e -> setFrame(frame(PERCH, 6))),
                    new KeyFrame(Duration.millis(340), e -> setFrame(frame(PERCH, 5))),
                    new KeyFrame(Duration.millis(560), e -> setFrame(frame(PERCH, 0))));
        } else {
            // Occasional wing / feather ruffle.
            t = new Timeline(
                    new KeyFrame(Duration.ZERO, e -> setFrame(frame(RUFFLE, 2))),
                    new KeyFrame(Duration.millis(230), e -> setFrame(frame(RUFFLE, 0))),
                    new KeyFrame(Duration.millis(470), e -> setFrame(frame(RUFFLE, 1))),
                    new KeyFrame(Duration.millis(700), e -> setFrame(frame(RUFFLE, 0))),
                    new KeyFrame(Duration.millis(890), e -> setFrame(frame(RUFFLE, 2))),
                    new KeyFrame(Duration.millis(1080), e -> setFrame(frame(PERCH, 0))));
        }
        actionTimeline = t;
        t.setOnFinished(e -> {
            if (actionTimeline == t) actionTimeline = null;
            if (!started || flying) return;
            setFrame(frame(PERCH, 0));
            idleActions++;
            if (idleActions >= 2 && rnd.nextDouble() < 0.14) {
                flyAwayNow();
            } else {
                scheduleIdle(4800 + rnd.nextDouble() * 5600);
            }
        });
        t.play();
    }

    /** Starts the rare fly-away sequence (also reachable for previews/checks). */
    void flyAwayNow() {
        if (!started || flying) return;
        stopTimeline(idleScheduler);
        stopTimeline(actionTimeline);
        idleScheduler = actionTimeline = null;
        flying = true;
        away = false;
        resetPose();
        setFrame(frame(FLY, 0));

        List<KeyFrame> kfs = new ArrayList<>();
        kfs.add(new KeyFrame(Duration.ZERO,
                new KeyValue(view.translateXProperty(), 0),
                new KeyValue(view.translateYProperty(), 0),
                new KeyValue(view.opacityProperty(), 1)));
        for (int i = 1; i < 10; i++) {
            final int idx = i;
            kfs.add(new KeyFrame(Duration.millis(90.0 * i), e -> setFrame(frame(FLY, idx))));
        }
        kfs.add(new KeyFrame(Duration.millis(940),
                new KeyValue(view.translateXProperty(), 310, Interpolator.EASE_IN),
                new KeyValue(view.translateYProperty(), -150, Interpolator.EASE_IN),
                new KeyValue(view.opacityProperty(), 0, Interpolator.EASE_IN)));
        Timeline t = new Timeline(kfs.toArray(new KeyFrame[0]));
        flightTimeline = t;
        t.setOnFinished(e -> {
            if (flightTimeline == t) flightTimeline = null;
            if (!started) return;
            view.setVisible(false);
            away = true;
            scheduleReturn(8500 + rnd.nextDouble() * 9000);
        });
        t.play();
    }

    private void scheduleReturn(double delayMs) {
        if (!started || !away) return;
        stopTimeline(returnScheduler);
        Timeline t = new Timeline();
        t.getKeyFrames().add(new KeyFrame(Duration.millis(Math.max(200, delayMs)), e -> {
            if (returnScheduler == t) returnScheduler = null;
            if (started && away) flyReturn();
        }));
        returnScheduler = t;
        t.play();
    }

    private void flyReturn() {
        if (!started) return;
        away = false;
        flying = true;
        view.setVisible(true);
        view.setOpacity(0);
        view.setTranslateX(380);
        view.setTranslateY(-150);
        setFrame(frame(FLY_LEFT, 0));

        List<KeyFrame> kfs = new ArrayList<>();
        kfs.add(new KeyFrame(Duration.ZERO,
                new KeyValue(view.translateXProperty(), 380),
                new KeyValue(view.translateYProperty(), -150),
                new KeyValue(view.opacityProperty(), 0)));
        for (int i = 1; i < 11; i++) {
            final int idx = i;
            kfs.add(new KeyFrame(Duration.millis(90.0 * i), e -> setFrame(frame(FLY_LEFT, idx))));
        }
        kfs.add(new KeyFrame(Duration.millis(280),
                new KeyValue(view.opacityProperty(), 1, Interpolator.EASE_OUT)));
        kfs.add(new KeyFrame(Duration.millis(1050),
                new KeyValue(view.translateXProperty(), 0, Interpolator.EASE_OUT),
                new KeyValue(view.translateYProperty(), 0, Interpolator.EASE_OUT),
                new KeyValue(view.opacityProperty(), 1)));
        kfs.add(new KeyFrame(Duration.millis(1060), e -> setFrame(frame(LAND, 0))));
        kfs.add(new KeyFrame(Duration.millis(1240), e -> setFrame(frame(LAND, 1))));
        kfs.add(new KeyFrame(Duration.millis(1390), e -> setFrame(frame(LAND, 2))));
        kfs.add(new KeyFrame(Duration.millis(1570), e -> setFrame(frame(PERCH, 0))));
        Timeline t = new Timeline(kfs.toArray(new KeyFrame[0]));
        flightTimeline = t;
        t.setOnFinished(e -> {
            if (flightTimeline == t) flightTimeline = null;
            if (!started) return;
            flying = false;
            away = false;
            resetPose();
            setFrame(frame(PERCH, 0));
            idleActions = -6;       // long cooldown before the next rare flight
            scheduleIdle(3800 + rnd.nextDouble() * 3500);
        });
        t.play();
    }
}
