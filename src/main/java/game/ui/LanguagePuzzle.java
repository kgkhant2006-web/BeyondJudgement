package game.ui;

import game.engine.GameState;
import game.engine.Story;

import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Pane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;

import java.util.function.Consumer;

/** "I love you" puzzle: 1) which language is the text message? (German)  2) match Ich / liebe / dich to I / love / you. */
public final class LanguagePuzzle extends Pane {
    private final Consumer<Boolean> finish;
    private final VBox box = new VBox(18);
    private String picked;           // word waiting for a slot
    private Button pickedBtn;
    private int matched;
    /** Red message under the puzzle. Shows "Wrong choice" after a mistake and stays until the player clicks something else. */
    private final Label wrong = new Label(" ");

    public LanguagePuzzle(Consumer<Boolean> finish) { this(finish, null, null, () -> { }); }

    public LanguagePuzzle(Consumer<Boolean> finish, Story story, GameState st, Runnable onHintProgress) {
        this(finish, story, st, onHintProgress, null);
    }

    public LanguagePuzzle(Consumer<Boolean> finish, Story story, GameState st, Runnable onHintProgress, String caseId) {
        this.finish = finish;
        setPrefSize(App.W, App.H);
        setStyle("-fx-background-color: rgba(0,0,0,0.92);");
        setOnMouseClicked(e -> e.consume());
        box.setAlignment(Pos.CENTER);
        box.setPrefWidth(App.W);
        box.setLayoutY(70);
        wrong.setFont(Fx.serif(28));
        wrong.setTextFill(Color.web("#e05a5a"));
        wrong.setMinHeight(40);
        Button close = Fx.button("Close", () -> finish.accept(false));
        close.setLayoutX(App.W - 130); close.setLayoutY(20); close.setPrefHeight(34);
        getChildren().addAll(box, close);
        if (story != null && st != null) {
            game.content.CaseDefinition def = game.content.CaseRegistry.get().byId(caseId);
            String cid = def != null ? def.id : (game.content.CaseRegistry.defaultCase() == null ? "case1" : game.content.CaseRegistry.defaultCase().id);
            Button hints = HintPanel.embeddedButton(this, "puzzle_language", cid, story, st, onHintProgress);
            hints.setPrefWidth(120); hints.setPrefHeight(34);
            hints.setLayoutX(App.W - 265); hints.setLayoutY(20);
            getChildren().add(hints);
        }
        stepOne();
    }

    private Label title(String t) { Label l = new Label(t); l.setFont(Fx.serif(32)); l.setTextFill(Color.web("#e6dfd0")); return l; }

    private void stepOne() {
        box.getChildren().clear();
        clearMistake();
        box.getChildren().add(title("Which language is this?"));
        if (Fx.exists("items/phone_message.png")) {
            ImageView v = new ImageView(Fx.img("items/phone_message.png"));
            v.setPreserveRatio(true); v.setFitHeight(300);
            box.getChildren().add(v);
        }
        Label note = Fx.label("\"Ich liebe dich\"", 26, Color.web("#d8cfb8"));
        HBox row = new HBox(14);
        row.setAlignment(Pos.CENTER);
        String[] langs = {"Dutch", "German", "Swedish", "Danish"};
        for (String l : langs) {
            Button b = Fx.button(l, () -> {});
            b.setPrefWidth(150);
            b.setOnAction(e -> {
                clearMistake();                                  // the old message goes away on the next click
                if (l.equals("German")) { App.sfx("evidence"); stepTwo(); }
                else { mistake(); b.setDisable(true); }
            });
            row.getChildren().add(b);
        }
        box.getChildren().addAll(note, row, wrong);
    }

    private void mistake() {
        App.sfx("error");
        wrong.setText("Wrong choice");
    }
    private void clearMistake() { wrong.setText(" "); }

    private void stepTwo() {
        box.getChildren().clear();
        matched = 0; picked = null; pickedBtn = null;
        clearMistake();
        box.getChildren().add(title("Translate it: pick a German word, then its meaning"));
        HBox words = new HBox(18);
        words.setAlignment(Pos.CENTER);
        String[][] pairs = {{"Ich", "I"}, {"liebe", "love"}, {"dich", "you"}};
        // Three German words, but more English choices: matching by elimination is not enough anymore.
        String[] shuffledMeanings = {"love", "we", "you", "hate", "I", "see"};
        for (String[] p : pairs) {
            Button b = Fx.button(p[0], () -> {});
            b.setStyle("-fx-font-size: 24px;");
            b.setOnAction(e -> { App.sfx("click"); clearMistake(); if (pickedBtn != null) pickedBtn.getStyleClass().remove("btn-on"); picked = p[0]; pickedBtn = b; b.getStyleClass().add("btn-on"); });
            words.getChildren().add(b);
        }
        HBox slots = new HBox(18);
        slots.setAlignment(Pos.CENTER);
        for (String m : shuffledMeanings) {
            Button s = Fx.button(m, () -> {});
            s.setStyle("-fx-font-size: 24px;");
            s.setOnAction(e -> {
                clearMistake();
                if (picked == null) return;
                String correct = null;
                for (String[] p : pairs) if (p[0].equals(picked)) correct = p[1];
                if (m.equals(correct)) {
                    App.sfx("evidence");
                    s.setText(picked + "  =  " + m); s.setDisable(true); pickedBtn.setDisable(true);
                    picked = null; pickedBtn = null;
                    if (++matched == 3) done();
                } else { mistake(); }
            });
            slots.getChildren().add(s);
        }
        box.getChildren().addAll(words, slots, wrong);
    }

    private void done() {
        Label l = Fx.label("\"I love you\"", 34, Color.web("#d8cfb8"));
        box.getChildren().add(l);
        Button ok = Fx.button("Continue", () -> finish.accept(true));
        ok.getStyleClass().add("btn-red");
        box.getChildren().add(ok);
    }
}
