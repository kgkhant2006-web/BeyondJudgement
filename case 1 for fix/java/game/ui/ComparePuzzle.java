package game.ui;

import game.engine.GameState;
import game.engine.Story;
import game.engine.Text;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.Pane;
import javafx.scene.paint.Color;

import java.util.Arrays;
import java.util.function.Consumer;

/** Story-defined multiple-choice puzzle (a set of columns with one correct option each). */
public final class ComparePuzzle extends Pane {
    private final Consumer<Boolean> finish;
    private final Story.Puzzle data;
    private final int[] picked;
    private final Button[][] buttons;
    private final Label message = new Label();
    private final Button check;
    private boolean done;

    public ComparePuzzle(Consumer<Boolean> finish, Story story, GameState st, Runnable onHintProgress, String caseId, String puzzleId) {
        this.finish = finish;
        data = story.puzzles.get(puzzleId);
        int cols = data.columns.size();
        picked = new int[cols];
        Arrays.fill(picked, -1);
        buttons = new Button[cols][];
        String lang = Fx.lang();
        setPrefSize(1280, 720);
        setStyle("-fx-background-color: rgba(0,0,0,0.94);");
        setOnMouseClicked(e -> e.consume());
        getChildren().addAll(centred(data.title.get(lang), 30, "#e6dfd0", 62),
                centred(data.help.get(lang), 17, "#c9bc9c", 108));
        double step = 1232.0 / cols;
        double width = step - 16;
        for (int c = 0; c < cols; c++) {
            Story.Column column = data.columns.get(c);
            double x = 32 + c * step;
            Label head = new Label(column.head.get(lang));
            head.setFont(Fx.serif(17));
            head.setTextFill(Color.web("#ffd166"));
            head.setPrefWidth(width);
            head.setWrapText(true);
            head.setAlignment(Pos.CENTER);
            head.setLayoutX(x);
            head.setLayoutY(160);
            getChildren().add(head);
            buttons[c] = new Button[column.options.size()];
            final int colIndex = c;
            for (int o = 0; o < column.options.size(); o++) {
                final int optIndex = o;
                Button b = Fx.button(((Text) column.options.get(optIndex)).get(lang), () -> pick(colIndex, optIndex));
                b.setPrefSize(width, 78);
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
        getChildren().addAll(message, check);
        addButtons(data.hintScope, story, st, onHintProgress, caseId);
    }

    public void pick(int col, int row) {
        if (done) return;
        picked[col] = row;
        message.setText("");
        for (int o = 0; o < buttons[col].length; o++) {
            buttons[col][o].setOpacity(o == row ? 1.0 : 0.5);
            buttons[col][o].setText((o == row ? "◆ " : "") + ((Text) data.columns.get(col).options.get(o)).get(Fx.lang()));
        }
    }

    public void check() {
        if (done) {
            finish.accept(true);
            return;
        }
        int right = 0;
        for (int c = 0; c < picked.length; c++) {
            if (picked[c] < 0) {
                say("Every column needs an answer first.", "#e0c06a");
                return;
            }
            if (picked[c] == data.columns.get(c).answer) right++;
        }
        if (right < picked.length) {
            App.sfx("error");
            say(right + " of " + picked.length + " agree with the records. Look again at the originals.", "#e05a5a");
        } else {
            done = true;
            App.sfx("evidence");
            say(data.solved.get(Fx.lang()), "#8fd08a");
            check.setText("Continue");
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
