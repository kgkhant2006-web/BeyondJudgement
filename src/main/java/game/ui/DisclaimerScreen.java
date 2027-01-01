package game.ui;

import javafx.animation.AnimationTimer;
import javafx.animation.KeyFrame;
import javafx.animation.KeyValue;
import javafx.animation.Timeline;
import javafx.geometry.Pos;
import javafx.scene.shape.Circle;
import javafx.util.Duration;
import java.util.Random;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;

/** Fiction disclaimer shown before a case starts. */
public final class DisclaimerScreen extends Screen {
    private static final String TEXT =
            "This game is a work of fiction.\n\n"
          + "All characters, names, places and events are imaginary. Any resemblance to real people, schools "
          + "or incidents is purely coincidental. The story deals with a death and with violence, and it is "
          + "meant for entertainment only.";

    private final Runnable start;

    public DisclaimerScreen(Runnable start) {
        this.start = start;
        setStyle("-fx-background-color: black;");
        Label title = new Label("DISCLAIMER");
        title.setFont(Fx.serif(44));
        title.setTextFill(Color.web("#b52222"));
        Label body = new Label(TEXT);
        body.setWrapText(true);
        body.setMaxWidth(860);
        body.setFont(Fx.serif(24));
        body.setTextFill(Color.web("#e6dfd0"));
        body.setAlignment(Pos.CENTER);
        body.setStyle("-fx-text-alignment: center;");
        Button go = Fx.button("Continue", this::go);
        go.getStyleClass().add("btn-red");
        Motion.tactile(go);
        Motion.interactive(go, 1.035, 0.97, 120, 170);
        HBox row = new HBox(18, go);
        row.setAlignment(Pos.CENTER);
        VBox box = new VBox(26, title, body, row);
        box.setAlignment(Pos.CENTER);
        box.setPrefSize(App.W, App.H);
        // drifting dust, like the intro
        Random rnd = new Random(11);
        Circle[] specks = new Circle[40];
        double[] speed = new double[specks.length];
        for (int i = 0; i < specks.length; i++) {
            Circle c = new Circle(1 + rnd.nextDouble() * 2.2, Color.rgb(200, 190, 170, 0.05 + rnd.nextDouble() * 0.16));
            c.setLayoutX(rnd.nextDouble() * App.W);
            c.setLayoutY(rnd.nextDouble() * App.H);
            c.setMouseTransparent(true);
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
        getChildren().add(OuterAtmosphere.vignette());
        getChildren().add(box);
        grain = FilmGrain.screen(App.W, App.H, 0.34);
        grain.start();
        getChildren().add(grain);
        // the title flickers on like a bad bulb, then the text and the button fade in one by one
        title.setOpacity(0); body.setOpacity(0); row.setOpacity(0);
        title.setEffect(new javafx.scene.effect.DropShadow(24, Color.web("#8e1b1b")));
        timeline = new Timeline(
                new KeyFrame(Duration.seconds(0.3), new KeyValue(title.opacityProperty(), 0)),
                new KeyFrame(Duration.seconds(0.4), new KeyValue(title.opacityProperty(), 0.9)),
                new KeyFrame(Duration.seconds(0.5), new KeyValue(title.opacityProperty(), 0.1)),
                new KeyFrame(Duration.seconds(0.65), new KeyValue(title.opacityProperty(), 0.7)),
                new KeyFrame(Duration.seconds(0.75), new KeyValue(title.opacityProperty(), 0)),
                new KeyFrame(Duration.seconds(1.0), new KeyValue(title.opacityProperty(), 1)),
                new KeyFrame(Duration.seconds(1.4), new KeyValue(body.opacityProperty(), 0)),
                new KeyFrame(Duration.seconds(2.6), new KeyValue(body.opacityProperty(), 1)),
                new KeyFrame(Duration.seconds(3.6), new KeyValue(row.opacityProperty(), 0)),
                new KeyFrame(Duration.seconds(4.4), new KeyValue(row.opacityProperty(), 1)));
        timeline.play();
    }

    private AnimationTimer dust;
    private FilmGrain grain;
    private Timeline timeline;

    @Override public void leave() {
        if (dust != null) dust.stop();
        if (grain != null) grain.stop();
        if (timeline != null) timeline.stop();
    }

    private void go() {
        start.run();
    }

    @Override public void key(KeyEvent e) {
        if (e.getCode() == KeyCode.ESCAPE) App.show(new CaseScreen());
    }
}
