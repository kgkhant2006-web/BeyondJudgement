
package game.ui;

import game.engine.GameState;
import game.engine.Story;

import javafx.animation.FadeTransition;
import javafx.animation.PauseTransition;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.image.ImageView;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.Pane;
import javafx.scene.paint.Color;
import javafx.util.Duration;

import java.util.function.Consumer;

public final class KeyPuzzle extends Pane {

    private final ImageView view = new ImageView();

    private final Label hint = Fx.label(
            "Click the key to insert it into the lock.",
            20,
            Color.web("#d8cfb8")
    );

    private final Consumer<Boolean> finish;

    private int phase = 0;
    // 0 = Waiting
    // 1 = Inserting
    // 2 = Turning
    // 3 = Completed
    // Pictures (items/keyanim): k00 = key hanging in front of the lock, k01 + k02 = key goes in,
    // k03 ... k10 = key turns, k10 = unlocked (click). Every close-up frame has the same size and place, so nothing jumps.
    private static final int WAIT = 0, IN1 = 1, IN2 = 2, LAST = 10;
    private static final double PIXELS_PER_FRAME = 40;

    private int frame = 0;

    private double startX;
    private int startFrame;

    private boolean completed = false;

    private FadeTransition fadeOut;
    private PauseTransition insertDelay;
    private PauseTransition successDelay;

    public KeyPuzzle(Consumer<Boolean> finish) { this(finish, null, null, () -> { }); }

    public KeyPuzzle(Consumer<Boolean> finish, Story story, GameState st, Runnable onHintProgress) {
        this(finish, story, st, onHintProgress, null);
    }

    public KeyPuzzle(Consumer<Boolean> finish, Story story, GameState st, Runnable onHintProgress, String caseId) {

        this.finish = finish;

        setPrefSize(App.W, App.H);
        setStyle("-fx-background-color: rgba(0,0,0,0.9);");

        view.setPreserveRatio(true);
        view.setSmooth(false);
        view.setFitHeight(520);

        // Initial frame: existing k00
        show(WAIT);

        view.setLayoutY(70);
        Cursors.magnifier(view);

        hint.setLayoutY(620);
        hint.setPrefWidth(App.W);
        hint.setAlignment(Pos.CENTER);

        Label title = new Label("LOCKER KEY");
        title.setFont(Fx.serif(30));
        title.setTextFill(Color.web("#e6dfd0"));
        title.setLayoutX(40);
        title.setLayoutY(22);

        Button close = Fx.button("Close", () -> {
            if (!completed) {
                stop();
                completed = true;
                finish.accept(false);
            }
        });

        close.setLayoutX(App.W - 130);
        close.setLayoutY(20);
        Motion.tactile(close);

        getChildren().addAll(view, hint, close, title);
        if (story != null && st != null) {
            String cid = caseId;
            if (cid == null || cid.isBlank()) {
                game.content.CaseDefinition def = game.content.CaseRegistry.defaultCase();
                cid = def == null ? "case1" : def.id;
            }
            Button hints = HintPanel.embeddedButton(this, "puzzle_key", cid, story, st, onHintProgress);
            hints.setPrefWidth(120); hints.setPrefHeight(34);
            hints.setLayoutX(App.W - 265); hints.setLayoutY(20);
            Motion.tactile(hints);
            getChildren().add(hints);
        }

        // Click to insert the key
        view.setOnMouseClicked(e -> {
            e.consume();

            if (phase == 0) {
                insert();
            }
        });

        // Remember starting position when dragging
        view.setOnMousePressed(e -> {
            if (phase == 2 && !completed) {
                startX = e.getSceneX();
                startFrame = frame;
            }
        });

        view.setOnMouseDragged(this::drag);
    }

    // Load animation frame
    private void show(int f) {

        if (f < 0 || f > LAST) {
            return;
        }

        frame = f;

        String path = String.format(
                "items/keyanim/k%02d.png",
                f
        );

        view.setImage(Fx.img(path));

        if (view.getImage() != null) {

            double width =
                    view.getImage().getWidth()
                            * view.getFitHeight()
                            / view.getImage().getHeight();

            view.setLayoutX((App.W - width) / 2);
        }
    }

    // Insert animation
    private void insert() {

        phase = 1;

        App.sfx("click");

        hint.setText("Inserting key...");

        // the hanging key fades into the close-up of the key in the lock
        FadeTransition out = new FadeTransition(Duration.millis(140), view);
        out.setToValue(0);
        out.setOnFinished(e -> {
            if (completed) return;
            show(IN1);
            FadeTransition in = new FadeTransition(Duration.millis(140), view);
            in.setToValue(1);
            in.play();
        });
        out.play();
        fadeOut = out;

        insertDelay = new PauseTransition(
                Duration.millis(520)
        );

        insertDelay.setOnFinished(e -> {

            if (completed) return;

            // key is in the lock, ready to turn
            show(IN2);

            phase = 2;

            hint.setText(
                    "Drag to the RIGHT to turn the key."
            );
            Motion.slideFadeIn(hint, 0, 5, 180, 0);
        });

        insertDelay.play();
    }

    // Key rotation using mouse movement
    private void drag(MouseEvent e) {

        if (phase != 2 || completed) {
            return;
        }

        double dx = Math.max(
                0,
                e.getSceneX() - startX
        );

        // Each 55 pixels advances one frame (k07 -> k12)
        int steps = (int) (dx / PIXELS_PER_FRAME);

        int newFrame = Math.min(
                LAST,
                startFrame + steps
        );

        newFrame = Math.max(IN2, newFrame);

        if (newFrame != frame) {

            show(newFrame);

            App.sfx("click");
        }

        // Final frame reached
        if (newFrame >= LAST) {
            completePuzzle();
        }
    }

    // Success
    private void completePuzzle() {

        if (completed) {
            return;
        }

        completed = true;
        phase = 3;

        show(LAST);

        hint.setText("Locker unlocked!");
        Motion.popIn(hint, 240, 1.07);
        Motion.pulse(view, 1.03, 360);

        App.sfx("evidence");

        successDelay = new PauseTransition(
                Duration.millis(700)
        );

        successDelay.setOnFinished(e -> {
            finish.accept(true);
        });

        successDelay.play();
    }

    // Stop animations
    private void stop() {

        if (fadeOut != null) {
            fadeOut.stop();
        }

        if (insertDelay != null) {
            insertDelay.stop();
        }

        if (successDelay != null) {
            successDelay.stop();
        }
    }
}