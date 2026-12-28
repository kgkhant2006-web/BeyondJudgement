package game.ui;

import game.engine.GameState;
import game.engine.Story;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.image.ImageView;
import javafx.scene.layout.Pane;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;

import java.util.function.Consumer;

/** Spot-the-difference puzzle: compare two story pictures and click each changed spot on the left one. */
public final class SpotPuzzle extends Pane {
    private static final double PW = 560, PH = 420, LX = 50, RX = 670, PY = 170;

    private final Consumer<Boolean> finish;
    private final Story.Puzzle data;
    private final boolean[] found;
    private final Label message = new Label();
    private boolean done;

    public SpotPuzzle(Consumer<Boolean> finish, Story story, GameState st, Runnable onHintProgress, String caseId, String puzzleId) {
        this.finish = finish;
        data = story.puzzles.get(puzzleId);
        found = new boolean[data.spots.size()];
        String lang = Fx.lang();
        setPrefSize(1280, 720);
        setStyle("-fx-background-color: rgba(0,0,0,0.94);");
        setOnMouseClicked(e -> e.consume());
        getChildren().addAll(centred(data.title.get(lang), 30, "#e6dfd0", 50),
                centred(data.help.get(lang), 17, "#c9bc9c", 96));
        picture(data.left, data.leftLabel.get(lang), LX);
        ImageView left = (ImageView) getChildren().get(getChildren().size() - 1);
        picture(data.right, data.rightLabel.get(lang), RX);
        left.setOnMouseClicked(e -> {
            e.consume();
            clickAt(e.getX() * 100.0 / PW, e.getY() * 100.0 / PH);
        });
        Cursors.hand(left);
        message.setFont(Fx.serif(20));
        message.setPrefWidth(1280);
        message.setAlignment(Pos.CENTER);
        message.setLayoutY(612);
        getChildren().add(message);
        addButtons(data.hintScope, story, st, onHintProgress, caseId);
    }

    private void picture(String path, String label, double x) {
        Label l = new Label(label);
        l.setFont(Fx.serif(18));
        l.setTextFill(Color.web("#ffd166"));
        l.setPrefWidth(PW);
        l.setAlignment(Pos.CENTER);
        l.setLayoutX(x);
        l.setLayoutY(136);
        ImageView v = new ImageView(Fx.img(path));
        v.setFitWidth(PW);
        v.setFitHeight(PH);
        v.setLayoutX(x);
        v.setLayoutY(PY);
        getChildren().addAll(l, v);
    }

    public void clickAt(double px, double py) {
        if (done) return;
        String lang = Fx.lang();
        for (int i = 0; i < data.spots.size(); i++) {
            Story.Spot s = data.spots.get(i);
            if (px >= s.x && px <= s.x + s.w && py >= s.y && py <= s.y + s.h) {
                if (!found[i]) {
                    found[i] = true;
                    Rectangle r = new Rectangle(s.w * PW / 100, s.h * PH / 100, Color.TRANSPARENT);
                    r.setStroke(Color.web("#8fd08a"));
                    r.setStrokeWidth(4);
                    r.setLayoutX(LX + s.x * PW / 100);
                    r.setLayoutY(PY + s.y * PH / 100);
                    r.setMouseTransparent(true);
                    getChildren().add(r);
                    App.sfx("evidence");
                }
                int n = 0;
                for (boolean f : found) if (f) n++;
                if (n < found.length) {
                    say(s.label.get(lang) + "  (" + n + " of " + found.length + ")", "#8fd08a");
                } else {
                    done = true;
                    say(data.solved.get(lang), "#8fd08a");
                    Button go = Fx.button("Continue", () -> finish.accept(true));
                    go.setPrefWidth(220);
                    go.setLayoutX(530);
                    go.setLayoutY(660);
                    getChildren().add(go);
                }
                return;
            }
        }
        App.sfx("error");
        say("That part is the same in both pictures.", "#e05a5a");
    }

    private static Label centred(String text, double size, String color, double y) {
        Label l = new Label(text);
        l.setFont(Fx.serif(size));
        l.setTextFill(Color.web(color));
        l.setPrefWidth(1280);
        l.setAlignment(Pos.CENTER);
        l.setLayoutY(y);
        return l;
    }

    private void addButtons(String scope, Story story, GameState st, Runnable onHintProgress, String caseId) {
        Button close = Fx.button("Close", () -> finish.accept(false));
        close.setLayoutX(1150);
        close.setLayoutY(20);
        close.setPrefHeight(34);
        getChildren().add(close);
        if (st != null && scope != null) {
            Button hints = HintPanel.embeddedButton(this, scope, caseId, story, st, onHintProgress);
            hints.setPrefWidth(120);
            hints.setPrefHeight(34);
            hints.setLayoutX(1015);
            hints.setLayoutY(20);
            getChildren().add(hints);
        }
    }

    private void say(String text, String color) {
        message.setText(text);
        message.setTextFill(Color.web(color));
    }

    public boolean solved() { return done; }
}
