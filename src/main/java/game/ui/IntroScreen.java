package game.ui;

import javafx.animation.AnimationTimer;
import javafx.animation.KeyFrame;
import javafx.animation.KeyValue;
import javafx.animation.Timeline;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.effect.DropShadow;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.layout.Pane;
import javafx.scene.layout.StackPane;
import javafx.scene.media.Media;
import javafx.scene.media.MediaPlayer;
import javafx.scene.media.MediaView;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Rectangle;
import javafx.scene.text.Font;
import javafx.scene.text.Text;
import javafx.util.Duration;

import java.util.Random;

/**
 * Black intro animation. If a video exists (resources/video/intro.mp4 for the GAME intro, or the
 * case 1 final cut for IntroScreen.CASE) it is played instead.
 * A visible Skip button always skips. Click, Space, Enter or Esc also skip,
 * EXCEPT for the case1 intro video, which can only be skipped early via the Skip button.
 */
public final class IntroScreen extends Screen {
    /** { small line, title, subtitle, video resource } */
    public static final String[] GAME = {"G R O U P - 4   P R O D U C T I O N", "BEYOND JUDGEMENT", "T H E   W H I S P E R   P A T H", "video/intro.mp4"};
    public static final String[] CASE = {"C A S E   0 0 1", "THE WHISPER PATH", "S c h o o l   T o i l e t   C A S E", "video/Case 1 final intro [3DA95E2].mp4"};

    /** Intro videos play at this speed (1.0 = normal, 0.75 = three-quarters speed). */
    private static final double VIDEO_RATE = 0.5;

    private final Runnable next;
    private Timeline timeline;
    private MediaPlayer player;
    private AnimationTimer dust;
    private boolean finished;
    /** case1_intro (IntroScreen.CASE video) can only be skipped via the Skip button. */
    private boolean requireSkipButton;

    public IntroScreen(String[] text, Runnable next) {
        this.next = next;
        Cursors.hand(this);
        Rectangle black = new Rectangle(App.W, App.H, Color.BLACK);
        getChildren().add(black);
        setOnMouseClicked(e -> { if (!requireSkipButton) { App.sfx("click"); finish(); } });

        if (text == GAME) App.AUDIO.playMusic("ambient");

        if (Fx.exists(text[3])) {
            try {
                App.AUDIO.stopMusic();                 // the video carries its own audio
                player = new MediaPlayer(new Media(Fx.fileUri(text[3])));
                player.setRate(VIDEO_RATE);            // slow the video down
                MediaView mv = new MediaView(player);
                mv.setFitWidth(App.W);
                mv.setFitHeight(App.H);
                mv.setPreserveRatio(true);
                getChildren().add(mv);
                if (text == CASE) {
                    // case1_intro can only be skipped early via the Skip button; clicks/keys elsewhere don't skip.
                    requireSkipButton = true;
                    Cursors.arrow(this);
                }
                if (requireSkipButton) addSkipButton();   // only the case video needs it (a click does not skip that one); the BJ intro skips on click
                MediaPlayer p = player;
                p.setOnEndOfMedia(this::finish);
                p.setOnError(() -> {
                    System.err.println("[Intro] video error: " + p.getError());
                    finish();
                });
                p.play();
                return;
            } catch (Throwable t) {
                System.err.println("[Intro] video failed: " + t);
            }
        }
        // animated fallback: a click skips it, no button needed
        buildAnimation(text);
    }



    /** Visible skip control; clicking it ends the intro immediately. */
    private void addSkipButton() {
        Button skip = new Button("Skip");
        skip.getStyleClass().add("btn");
        skip.setFocusTraversable(false);
        skip.setStyle("-fx-font-size: 18px; -fx-padding: 8 22 8 22;");
        Cursors.handButton(skip);
        // finish() is idempotent, so the screen-wide click handler firing too is harmless.
        skip.setOnAction(e -> { App.sfx("click"); finish(); e.consume(); });
        // Top-right corner, above the video.
        skip.setLayoutX(App.W - 150);
        skip.setLayoutY(28);
        getChildren().add(skip);
    }

    private void buildAnimation(String[] text) {
        // drifting dust / "whispers"
        Random rnd = new Random(7);
        Circle[] specks = new Circle[46];
        double[] speed = new double[specks.length];
        for (int i = 0; i < specks.length; i++) {
            Circle c = new Circle(1 + rnd.nextDouble() * 2.2, Color.rgb(200, 190, 170, 0.05 + rnd.nextDouble() * 0.18));
            c.setLayoutX(rnd.nextDouble() * App.W);
            c.setLayoutY(rnd.nextDouble() * App.H);
            speed[i] = 4 + rnd.nextDouble() * 14;
            specks[i] = c;
            getChildren().add(c);
        }
        dust = new AnimationTimer() {
            private long last;
            @Override public void handle(long now) {
                if (last == 0) { last = now; return; }
                double dt = (now - last) / 1e9;
                last = now;
                for (int i = 0; i < specks.length; i++) {
                    double y = specks[i].getLayoutY() - speed[i] * dt;
                    if (y < -5) { y = App.H + 5; specks[i].setLayoutX(rnd.nextDouble() * App.W); }
                    specks[i].setLayoutY(y);
                }
            }
        };
        dust.start();

        Label small = centered(text[0], Fx.ui(18), Color.web("#9a9382"), 318);
        Label title = centered(text[1], Fx.ui(86), Color.web("#e8e0cc"), 290);
        title.setEffect(new DropShadow(28, Color.web("#8e1b1b")));
        Label sub = centered(text[2], Fx.ui(26), Color.web("#b52222"), 400);
        Rectangle line = new Rectangle(0, 2, Color.web("#8e1b1b"));
        line.setLayoutY(386);
        line.xProperty().bind(line.widthProperty().multiply(-0.5).add(App.W / 2));
        Label hint = centered("click to skip", Fx.ui(13), Color.web("#555555"), 680);
        getChildren().addAll(small, title, sub, line, hint);
        small.setOpacity(0); title.setOpacity(0); sub.setOpacity(0);

        KeyFrame start = new KeyFrame(Duration.ZERO, new KeyValue(small.opacityProperty(), 0), new KeyValue(title.opacityProperty(), 0),
                new KeyValue(sub.opacityProperty(), 0), new KeyValue(line.widthProperty(), 0), new KeyValue(opacityProperty(), 1));
        timeline = new Timeline(start,
                new KeyFrame(Duration.seconds(1.3), new KeyValue(small.opacityProperty(), 1)),
                new KeyFrame(Duration.seconds(3.0), new KeyValue(small.opacityProperty(), 1)),
                new KeyFrame(Duration.seconds(3.8), new KeyValue(small.opacityProperty(), 0)),
                // the title flickers on, like a bad light bulb
                new KeyFrame(Duration.seconds(4.4), new KeyValue(title.opacityProperty(), 0)),
                new KeyFrame(Duration.seconds(4.5), new KeyValue(title.opacityProperty(), 0.9)),
                new KeyFrame(Duration.seconds(4.6), new KeyValue(title.opacityProperty(), 0.1)),
                new KeyFrame(Duration.seconds(4.75), new KeyValue(title.opacityProperty(), 0.7)),
                new KeyFrame(Duration.seconds(4.85), new KeyValue(title.opacityProperty(), 0)),
                new KeyFrame(Duration.seconds(5.1), new KeyValue(title.opacityProperty(), 0.5)),
                new KeyFrame(Duration.seconds(5.25), new KeyValue(title.opacityProperty(), 0.15)),
                new KeyFrame(Duration.seconds(5.9), new KeyValue(title.opacityProperty(), 1)),
                new KeyFrame(Duration.seconds(5.9), new KeyValue(line.widthProperty(), 0)),
                new KeyFrame(Duration.seconds(7.2), new KeyValue(line.widthProperty(), 560)),
                new KeyFrame(Duration.seconds(6.3), new KeyValue(sub.opacityProperty(), 0)),
                new KeyFrame(Duration.seconds(7.4), new KeyValue(sub.opacityProperty(), 1)),
                new KeyFrame(Duration.seconds(9.4), new KeyValue(opacityProperty(), 1)),
                new KeyFrame(Duration.seconds(10.4), new KeyValue(opacityProperty(), 0)));
        timeline.setOnFinished(e -> finish());
        timeline.play();
    }

    private static Label centered(String text, Font font, Color color, double y) {
        Label l = new Label(text);
        l.setFont(font);
        l.setTextFill(color);
        l.setPrefWidth(App.W);
        l.setAlignment(Pos.CENTER);
        l.setLayoutY(y);
        return l;
    }

    private void finish() {
        if (finished) return;
        finished = true;
        stop();
        next.run();
    }

    private void stop() {
        if (timeline != null) timeline.stop();
        if (dust != null) dust.stop();
        if (player != null) { player.stop(); player.dispose(); player = null; }
    }

    @Override public void key(KeyEvent e) {
        if (requireSkipButton) return; // case1_intro: only the Skip button skips
        if (e.getCode() == KeyCode.SPACE || e.getCode() == KeyCode.ENTER || e.getCode() == KeyCode.ESCAPE) { App.sfx("click"); finish(); e.consume(); }
    }

    @Override public void leave() { stop(); }
}
