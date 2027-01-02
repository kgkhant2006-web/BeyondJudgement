package game.ui;

import javafx.animation.Interpolator;
import javafx.animation.KeyFrame;
import javafx.animation.KeyValue;
import javafx.animation.Timeline;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.effect.DropShadow;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.media.Media;
import javafx.scene.media.MediaPlayer;
import javafx.scene.media.MediaView;
import javafx.scene.paint.Color;
import javafx.scene.paint.CycleMethod;
import javafx.scene.paint.LinearGradient;
import javafx.scene.paint.Stop;
import javafx.scene.shape.Rectangle;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.util.Duration;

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
    private ParticleSystem dust;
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
        Motion.tactile(skip);
        // finish() is idempotent, so the screen-wide click handler firing too is harmless.
        skip.setOnAction(e -> { App.sfx("click"); finish(); e.consume(); });
        // Top-right corner, above the video.
        skip.setLayoutX(App.W - 150);
        skip.setLayoutY(28);
        getChildren().add(skip);
    }

    private void buildAnimation(String[] text) {
        // warm dust drifting up through the title card
        dust = new ParticleSystem(App.W, App.H, 0x1470L);
        dust.addDust(22, 0, 0, App.W, App.H, 0.90);
        dust.setOpacity(0.55);
        dust.start();
        getChildren().add(dust);

        // title card: brass archive kicker, ivory serif title, burgundy rule + subtitle
        Label small = centered(text[0], ArchiveTheme.typeFont(16, true), ArchiveTheme.BRASS, 262);
        Label title = centered(text[1], Fx.ui(FontWeight.BOLD, 82), ArchiveTheme.PAPER_LIGHT, 292);
        title.setEffect(new DropShadow(22, 0, 4, Color.rgb(0, 0, 0, 0.72)));
        Rectangle line = new Rectangle(0, 2);
        line.setFill(new LinearGradient(0, 0, 1, 0, true, CycleMethod.NO_CYCLE,
                new Stop(0, Color.rgb(201, 162, 74, 0)),
                new Stop(0.2, ArchiveTheme.BRASS),
                new Stop(0.8, ArchiveTheme.BRASS),
                new Stop(1, Color.rgb(201, 162, 74, 0))));
        line.setLayoutY(420);
        line.xProperty().bind(line.widthProperty().multiply(-0.5).add(App.W / 2));
        Label sub = centered(text[2], Fx.ui(FontWeight.BOLD, 23), ArchiveTheme.BURGUNDY_LIGHT, 442);
        Label hint = centered("click to skip", ArchiveTheme.typeFont(11.5, false), Color.web("#7d7464"), 682);
        getChildren().addAll(small, title, line, sub, hint);

        small.setOpacity(0);
        title.setOpacity(0);
        sub.setOpacity(0);
        hint.setOpacity(0);
        line.setWidth(0);
        timeline = new Timeline(
                new KeyFrame(Duration.ZERO,
                        new KeyValue(small.opacityProperty(), 0),
                        new KeyValue(title.opacityProperty(), 0),
                        new KeyValue(sub.opacityProperty(), 0),
                        new KeyValue(hint.opacityProperty(), 0),
                        new KeyValue(line.widthProperty(), 0),
                        new KeyValue(opacityProperty(), 1)),
                new KeyFrame(Duration.millis(650), new KeyValue(small.opacityProperty(), 1, Interpolator.EASE_OUT)),
                new KeyFrame(Duration.millis(1100), new KeyValue(small.opacityProperty(), 1)),
                new KeyFrame(Duration.millis(1450), new KeyValue(small.opacityProperty(), 0),
                        new KeyValue(title.opacityProperty(), 0)),
                new KeyFrame(Duration.millis(2250), new KeyValue(title.opacityProperty(), 1, Interpolator.EASE_OUT)),
                new KeyFrame(Duration.millis(1900), new KeyValue(line.widthProperty(), 0)),
                new KeyFrame(Duration.millis(2750), new KeyValue(line.widthProperty(), 540, Interpolator.EASE_OUT)),
                new KeyFrame(Duration.millis(2200), new KeyValue(sub.opacityProperty(), 0)),
                new KeyFrame(Duration.millis(2900), new KeyValue(sub.opacityProperty(), 1, Interpolator.EASE_OUT)),
                new KeyFrame(Duration.millis(3300), new KeyValue(hint.opacityProperty(), 0)),
                new KeyFrame(Duration.millis(3900), new KeyValue(hint.opacityProperty(), 0.85, Interpolator.EASE_OUT)),
                new KeyFrame(Duration.millis(6800), new KeyValue(opacityProperty(), 1)),
                new KeyFrame(Duration.millis(7600), new KeyValue(opacityProperty(), 0)));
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
