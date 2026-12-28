package game.ui;

import game.engine.GameState;
import game.engine.Story;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.Pane;
import javafx.scene.paint.Color;

import java.util.function.Consumer;

/** Case 5 method puzzle: choose one answer per column to explain how the painting disappeared. */
public final class MethodPuzzle extends Pane {
    private static final String[] HEADS = {"How did it leave the frame?", "Did it leave the building?", "So where is it?"};
    private static final String[][] OPTIONS = {
            {"Cut from the frame with a knife", "Lifted out on its stretcher: seal slit, buttons turned", "Carried off, frame and all", "Passed out through a window"},
            {"Yes, in the restorer's parcel", "Yes, in the collector's car at 6:40", "No, it is still inside", "Yes, with the curator at 8:42"},
            {"Rolled up on the storage shelf", "Under the sheet listed as frame F7", "Inside the office filing cabinet", "Behind the reception desk"}
    };
    private static final int[] ANSWER = {1, 2, 1};

    private final Consumer<Boolean> finish;
    private final int[] picked = {-1, -1, -1};
    private final Button[][] buttons = new Button[3][4];
    private final Label message = new Label();
    private final Button check;
    private boolean done;

    public MethodPuzzle(Consumer<Boolean> finish, Story story, GameState st, Runnable onHintProgress, String caseId) {
        this.finish = finish;
        setPrefSize(1280, 720);
        setStyle("-fx-background-color: rgba(0,0,0,0.94);");
        setOnMouseClicked(e -> e.consume());
        getChildren().addAll(centred("THE WAY OUT", 30, "#e6dfd0", 62),
                centred("Choose one answer in each column, using what you have found.", 17, "#c9bc9c", 108));
        for (int c = 0; c < 3; c++) {
            double x = 80 + c * 385;
            Label head = new Label(HEADS[c]);
            head.setFont(Fx.serif(21));
            head.setTextFill(Color.web("#ffd166"));
            head.setPrefWidth(350);
            head.setAlignment(Pos.CENTER);
            head.setLayoutX(x);
            head.setLayoutY(170);
            getChildren().add(head);
            final int colIndex = c;
            for (int o = 0; o < 4; o++) {
                final int optIndex = o;
                Button b = Fx.button(OPTIONS[colIndex][optIndex], () -> pick(colIndex, optIndex));
                b.setPrefSize(350, 78);
                b.setWrapText(true);
                b.setLayoutX(x);
                b.setLayoutY(215 + o * 94);
                buttons[c][o] = b;
                getChildren().add(b);
            }
        }
        message.setFont(Fx.serif(20));
        message.setPrefWidth(1280);
        message.setAlignment(Pos.CENTER);
        message.setLayoutY(612);
        check = Fx.button("Check", this::check);
        check.setPrefWidth(220);
        check.setLayoutX(530);
        check.setLayoutY(660);
        Button close = Fx.button("Close", () -> finish.accept(false));
        close.setLayoutX(1150);
        close.setLayoutY(20);
        close.setPrefHeight(34);
        getChildren().addAll(message, check, close);
        if (story != null && st != null) {
            Button hints = HintPanel.embeddedButton(this, "puzzle_method", caseId, story, st, onHintProgress);
            hints.setPrefWidth(120);
            hints.setPrefHeight(34);
            hints.setLayoutX(1015);
            hints.setLayoutY(20);
            getChildren().add(hints);
        }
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

    public void pick(int col, int row) {
        if (done) return;
        picked[col] = row;
        message.setText("");
        for (int o = 0; o < 4; o++) {
            buttons[col][o].setOpacity(o == row ? 1.0 : 0.5);
            buttons[col][o].setText((o == row ? "◆ " : "") + OPTIONS[col][o]);
        }
    }

    public void check() {
        if (done) {
            finish.accept(true);
            return;
        }
        int right = 0;
        for (int c = 0; c < 3; c++) {
            if (picked[c] < 0) {
                say("Every column needs an answer first.", "#e0c06a");
                return;
            }
            if (picked[c] == ANSWER[c]) right++;
        }
        if (right < 3) {
            App.sfx("error");
            say(right + " of 3 fit the evidence. Think again.", "#e05a5a");
        } else {
            done = true;
            App.sfx("evidence");
            say("It all fits. The painting never left.", "#8fd08a");
            check.setText("Continue");
        }
    }

    public boolean solved() { return done; }

    private void say(String text, String color) {
        message.setText(text);
        message.setTextFill(Color.web(color));
    }
}
