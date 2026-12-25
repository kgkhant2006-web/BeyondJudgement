package game.ui;

import game.engine.GameState;
import game.engine.Story;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.effect.DropShadow;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Pane;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.paint.CycleMethod;
import javafx.scene.paint.RadialGradient;
import javafx.scene.paint.Stop;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Line;
import javafx.scene.shape.Rectangle;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

import java.util.function.Consumer;

/** "I love you" puzzle: 1) which language is the text message? (German)  2) match Ich / liebe / dich to I / love / you. */
public final class LanguagePuzzle extends Pane {
    private final Consumer<Boolean> finish;
    private final VBox box = new VBox(16);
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
        setStyle("-fx-background-color: #0b0907;");
        setOnMouseClicked(e -> e.consume());

        // Dark wooden desk surface, warm desk-lamp pool and a soft vignette around the evidence file.
        ImageView desk = new ImageView(Fx.img("assets/achievement/theme/desk_wood.png"));
        desk.setFitWidth(App.W);
        desk.setFitHeight(App.H);
        desk.setPreserveRatio(false);
        Rectangle dim = new Rectangle(App.W, App.H, Color.rgb(3, 5, 12, 0.38));
        Circle lamp = new Circle(App.W * 0.5, App.H * 0.48, 540);
        lamp.setFill(new RadialGradient(0, 0, 0.5, 0.5, 0.5, true, CycleMethod.NO_CYCLE,
                new Stop(0, Color.rgb(255, 206, 130, 0.22)),
                new Stop(0.65, Color.rgb(255, 180, 90, 0.05)),
                new Stop(1, Color.rgb(0, 0, 0, 0))));
        lamp.setMouseTransparent(true);
        Rectangle vignette = new Rectangle(App.W, App.H);
        vignette.setFill(new RadialGradient(0, 0, 0.5, 0.46, 0.74, true, CycleMethod.NO_CYCLE,
                new Stop(0.32, Color.rgb(0, 0, 0, 0)),
                new Stop(1, Color.rgb(0, 0, 0, 0.72))));
        vignette.setMouseTransparent(true);

        Label fileTag = new Label("CASE FILE  //  EVIDENCE ANALYSIS");
        fileTag.setStyle("-fx-font-family: 'Consolas'; -fx-font-size: 17px; -fx-font-weight: bold; "
                + "-fx-text-fill: #e6d6b0; -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.8), 6, 0.3, 1, 2);");
        fileTag.setLayoutX(64);
        fileTag.setLayoutY(18);
        Label subTag = new Label("LINGUISTIC EXAMINATION  /  FIELD DESK");
        subTag.setStyle("-fx-font-family: 'Consolas'; -fx-font-size: 12px; -fx-text-fill: #a8976f;");
        subTag.setLayoutX(65);
        subTag.setLayoutY(43);

        // Manila case folder sitting slightly askew underneath the report sheet.
        Pane folder = new Pane();
        folder.setLayoutX(145);
        folder.setLayoutY(88);
        folder.setPrefSize(990, 614);
        folder.setStyle("-fx-background-color: linear-gradient(to bottom, #b99c63, #a4854c); "
                + "-fx-border-color: #7c6236; -fx-border-width: 1; -fx-background-radius: 3; -fx-border-radius: 3; "
                + "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.72), 24, 0.25, 6, 10);");
        folder.setRotate(-1.1);
        Rectangle tab = new Rectangle(230, 25, Color.web("#b99c63"));
        tab.setX(250);
        tab.setY(-33);
        tab.setArcWidth(10);
        tab.setArcHeight(10);
        Label tabText = new Label("CASE NOTES");
        tabText.setStyle("-fx-font-family: 'Consolas'; -fx-font-size: 12px; -fx-font-weight: bold; -fx-text-fill: #6a5632;");
        tabText.setLayoutX(287);
        tabText.setLayoutY(-31);
        folder.getChildren().addAll(tab, tabText);

        // Aged paper report sheet holding the actual puzzle controls.
        Pane paper = new Pane();
        paper.setLayoutX(160);
        paper.setLayoutY(78);
        paper.setPrefSize(960, 610);
        paper.setPickOnBounds(false);
        ImageView report = new ImageView(Fx.img("assets/achievement/theme/paper_report.png"));
        report.setFitWidth(960);
        report.setFitHeight(610);
        report.setPreserveRatio(false);
        report.setEffect(new DropShadow(26, 0, 12, Color.rgb(0, 0, 0, 0.62)));

        Line redMargin = new Line(42, 62, 42, 566);
        redMargin.setStroke(Color.rgb(160, 52, 40, 0.24));
        redMargin.setStrokeWidth(1.5);
        Label evTag = new Label("EVIDENCE  //  LINGUISTIC ANALYSIS");
        evTag.setStyle("-fx-font-family: 'Consolas'; -fx-font-size: 14px; -fx-font-weight: bold; -fx-text-fill: #8e1b1b;");
        evTag.setLayoutX(54);
        evTag.setLayoutY(19);
        Label exhibit = new Label("EXHIBIT 01");
        exhibit.setStyle("-fx-font-family: 'Consolas'; -fx-font-size: 16px; -fx-font-weight: bold; "
                + "-fx-text-fill: #8e1b1b; -fx-border-color: #8e1b1b; -fx-border-width: 1.5; -fx-padding: 2 10 2 10;");
        exhibit.setRotate(-3.5);
        exhibit.setLayoutX(814);
        exhibit.setLayoutY(14);
        Line headRule = new Line(54, 50, 906, 50);
        headRule.setStroke(Color.web("#b3a482"));
        headRule.setStrokeWidth(1.2);

        paper.getChildren().addAll(report, redMargin, headRule, evTag, exhibit);
        if (Fx.exists("assets/achievement/theme/paperclip.png")) {
            ImageView clip = new ImageView(Fx.img("assets/achievement/theme/paperclip.png"));
            clip.setFitWidth(24);
            clip.setFitHeight(52);
            clip.setPreserveRatio(true);
            clip.setLayoutX(25);
            clip.setLayoutY(-10);
            clip.setRotate(14);
            clip.setEffect(new DropShadow(4, 1, 2, Color.rgb(0, 0, 0, 0.4)));
            paper.getChildren().add(clip);
        }

        box.setAlignment(Pos.CENTER);
        box.setPrefWidth(860);
        box.setMaxWidth(860);
        StackPane content = new StackPane(box);
        content.setAlignment(Pos.CENTER);
        content.setPrefSize(880, 520);
        content.setLayoutX(40);
        content.setLayoutY(62);
        content.setPickOnBounds(false);
        paper.getChildren().add(content);

        wrong.setFont(Font.font("Consolas", FontWeight.BOLD, 20));
        wrong.setTextFill(Color.web("#9b1c1c"));
        wrong.setMinHeight(32);
        wrong.setAlignment(Pos.CENTER);

        Button close = Fx.button("Close", () -> finish.accept(false));
        close.getStyleClass().add("lp-top-btn");
        close.setPrefSize(112, 38);
        close.setMinSize(112, 38);

        HBox controls = new HBox(12);
        controls.setAlignment(Pos.CENTER_RIGHT);
        controls.setPrefWidth(260);
        controls.setLayoutX(App.W - 64 - 260);
        controls.setLayoutY(16);
        controls.getChildren().add(close);
        if (story != null && st != null) {
            game.content.CaseDefinition def = game.content.CaseRegistry.get().byId(caseId);
            String cid = def != null ? def.id : (game.content.CaseRegistry.defaultCase() == null ? "case1" : game.content.CaseRegistry.defaultCase().id);
            Button hints = HintPanel.embeddedButton(this, "puzzle_language", cid, story, st, onHintProgress);
            hints.getStyleClass().add("lp-top-btn");
            hints.setPrefSize(120, 38);
            hints.setMinSize(120, 38);
            controls.getChildren().add(0, hints);
        }

        getChildren().addAll(desk, dim, lamp, vignette, folder, paper, fileTag, subTag, controls);
        stepOne();
    }

    private Label title(String t) {
        Label l = new Label(t);
        l.getStyleClass().add("lp-title");
        l.setWrapText(true);
        l.setAlignment(Pos.CENTER);
        l.setMaxWidth(800);
        return l;
    }

    private static Label typedTag(String t, String color) {
        Label l = new Label(t);
        l.setStyle("-fx-font-family: 'Consolas'; -fx-font-size: 13px; -fx-font-weight: bold; -fx-text-fill: " + color + ";");
        return l;
    }

    private void stepOne() {
        box.getChildren().clear();
        clearMistake();
        box.getChildren().add(title("Which language is this?"));
        if (Fx.exists("items/phone_message.png")) {
            ImageView v = new ImageView(Fx.img("items/phone_message.png"));
            v.setPreserveRatio(true);
            v.setFitHeight(256);
            StackPane photo = new StackPane(v);
            photo.setPadding(new Insets(7));
            photo.setStyle("-fx-background-color: #f8f1dd; -fx-border-color: #b3a482; -fx-border-width: 1; "
                    + "-fx-effect: dropshadow(gaussian, rgba(35,24,10,0.38), 12, 0.2, 3, 5);");
            photo.setRotate(-2.2);
            photo.setMaxSize(Region.USE_PREF_SIZE, Region.USE_PREF_SIZE);
            box.getChildren().add(photo);
        }
        Label note = Fx.label("\"Ich liebe dich\"", 25, Color.web("#7a1f1f"));
        note.setFont(Font.font("Consolas", FontWeight.BOLD, 25));
        HBox row = new HBox(14);
        row.setAlignment(Pos.CENTER);
        String[] langs = {"Dutch", "German", "Swedish", "Danish"};
        for (String l : langs) {
            Button b = Fx.button(l, () -> {});
            b.getStyleClass().add("lp-option");
            b.setPrefWidth(158);
            b.setPrefHeight(46);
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
            b.getStyleClass().add("lp-word");
            b.setMinWidth(112);
            b.setPrefHeight(48);
            b.setOnAction(e -> { App.sfx("click"); clearMistake(); if (pickedBtn != null) pickedBtn.getStyleClass().remove("btn-on"); picked = p[0]; pickedBtn = b; b.getStyleClass().add("btn-on"); });
            words.getChildren().add(b);
        }
        VBox source = new VBox(6, typedTag("GERMAN WORD  //  SELECT", "#8a7652"), words);
        source.setAlignment(Pos.CENTER);
        HBox slots = new HBox(14);
        slots.setAlignment(Pos.CENTER);
        for (String m : shuffledMeanings) {
            Button s = Fx.button(m, () -> {});
            s.getStyleClass().add("lp-answer");
            s.setPrefHeight(44);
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
        VBox target = new VBox(6, typedTag("ENGLISH MEANING  //  MATCH", "#8a7652"), slots);
        target.setAlignment(Pos.CENTER);
        box.getChildren().addAll(source, target, wrong);
    }

    private void done() {
        Label l = Fx.label("\"I love you\"", 34, Color.web("#211a12"));
        l.setFont(Fx.ui(FontWeight.BOLD, 34));
        l.setStyle("-fx-background-color: rgba(142,27,27,0.08); -fx-border-color: #8e1b1b; -fx-border-width: 2; "
                + "-fx-border-radius: 3; -fx-background-radius: 3; -fx-padding: 8 20 8 20;");
        box.getChildren().add(l);
        Button ok = Fx.button("Continue", () -> finish.accept(true));
        ok.getStyleClass().add("btn-red");
        box.getChildren().add(ok);
    }
}
