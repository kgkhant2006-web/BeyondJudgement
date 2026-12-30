package game.ui;

import game.engine.GameState;
import game.engine.Story;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.control.TextFormatter;
import javafx.scene.effect.DropShadow;
import javafx.scene.image.ImageView;
import javafx.scene.input.KeyCode;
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

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

/** ASCII decode puzzle: the cheat sheet's hex "49 20 6c 6f 76 65 20 79 6f 75" becomes "I love you". */
public final class AsciiPuzzle extends Pane {
    private final Consumer<Boolean> finish;
    private final VBox box = new VBox(16);
    private final List<TextField> slots = new ArrayList<>();
    private final Label wrong = new Label(" ");
    /** hex token -> required character ("20" is a fixed space slot). */
    private static final String[][] CODES = {
            {"49", "I"}, {"20", " "}, {"6c", "L"}, {"6f", "O"}, {"76", "V"}, {"65", "E"},
            {"20", " "}, {"79", "Y"}, {"6f", "O"}, {"75", "U"}
    };

    public AsciiPuzzle(Consumer<Boolean> finish) { this(finish, null, null, () -> { }); }

    public AsciiPuzzle(Consumer<Boolean> finish, Story story, GameState st, Runnable onHintProgress) {
        this(finish, story, st, onHintProgress, null);
    }

    public AsciiPuzzle(Consumer<Boolean> finish, Story story, GameState st, Runnable onHintProgress, String caseId) {
        this.finish = finish;
        setPrefSize(App.W, App.H);
        setStyle("-fx-background-color: #0b0907;");
        setOnMouseClicked(e -> e.consume());

        // Same field-desk look as the other evidence puzzles.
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
        Label subTag = new Label("ASCII / HEXADECIMAL EXAMINATION  /  FIELD DESK");
        subTag.setStyle("-fx-font-family: 'Consolas'; -fx-font-size: 12px; -fx-text-fill: #a8976f;");
        subTag.setLayoutX(65);
        subTag.setLayoutY(43);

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
        Label evTag = new Label("EVIDENCE  //  ASCII CODE BREAKDOWN");
        evTag.setStyle("-fx-font-family: 'Consolas'; -fx-font-size: 14px; -fx-font-weight: bold; -fx-text-fill: #8e1b1b;");
        evTag.setLayoutX(54);
        evTag.setLayoutY(19);
        Label exhibit = new Label("EXHIBIT 02");
        exhibit.setStyle("-fx-font-family: 'Consolas'; -fx-font-size: 16px; -fx-font-weight: bold; "
                + "-fx-text-fill: #8e1b1b; -fx-border-color: #8e1b1b; -fx-border-width: 1.5; -fx-padding: 2 10 2 10;");
        exhibit.setRotate(-3.5);
        exhibit.setLayoutX(814);
        exhibit.setLayoutY(14);
        Line headRule = new Line(54, 50, 906, 50);
        headRule.setStroke(Color.web("#b3a482"));
        headRule.setStrokeWidth(1.2);
        paper.getChildren().addAll(report, redMargin, headRule, evTag, exhibit);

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

        wrong.setFont(Fx.text(Fx.lang(), 15));
        wrong.setStyle(Fx.cssFont(Fx.lang()) + "-fx-font-weight: bold;");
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
            Button hints = HintPanel.embeddedButton(this, "puzzle_ascii", cid, story, st, onHintProgress);
            hints.getStyleClass().add("lp-top-btn");
            hints.setPrefSize(120, 38);
            hints.setMinSize(120, 38);
            controls.getChildren().add(0, hints);
        }

        getChildren().addAll(desk, dim, lamp, vignette, folder, paper, fileTag, subTag, controls);
        build();
    }

    private Label title(String t) {
        Label l = new Label(t);
        l.getStyleClass().add("lp-title");
        l.setWrapText(true);
        l.setAlignment(Pos.CENTER);
        l.setMaxWidth(800);
        return l;
    }

    private void build() {
        box.getChildren().clear();
        slots.clear();
        box.getChildren().add(title("Decode the message with the ASCII table"));
        wrong.setText(localized(
                "အကွက်တစ်ခုကိုနှိပ်ပြီး ပြင်နိုင်ပါတယ်။ Backspace နဲ့ ဖျက်နိုင်ပါတယ်။",
                "Click any box to edit; press Backspace to clear it.",
                "入力欄をクリックして編集できます。Backspaceで消去できます。"));

        // The cheat sheet itself, as the lookup reference.
        if (Fx.exists("items/EV_ASCII_SHEET.jpg")) {
            ImageView v = new ImageView(Fx.img("items/EV_ASCII_SHEET.jpg"));
            v.setPreserveRatio(true);
            v.setFitHeight(250);
            StackPane photo = new StackPane(v);
            photo.setPadding(new Insets(7));
            photo.setStyle("-fx-background-color: #f8f1dd; -fx-border-color: #b3a482; -fx-border-width: 1; "
                    + "-fx-effect: dropshadow(gaussian, rgba(35,24,10,0.38), 12, 0.2, 3, 5);");
            photo.setRotate(1.6);
            photo.setMaxSize(Region.USE_PREF_SIZE, Region.USE_PREF_SIZE);
            box.getChildren().add(photo);
        }

        Label hexLine = Fx.label("49 20 6c 6f 76 65 20 79 6f 75", 24, Color.web("#7a1f1f"));
        hexLine.setFont(Font.font("Consolas", FontWeight.BOLD, 24));
        box.getChildren().add(hexLine);

        // One slot per hex code: "20" is shown as a fixed space, the rest take one letter each.
        HBox row = new HBox(10);
        row.setAlignment(Pos.CENTER);
        for (int i = 0; i < CODES.length; i++) {
            String hex = CODES[i][0];
            String ch = CODES[i][1];
            Label hexTag = new Label(hex);
            hexTag.setStyle("-fx-font-family: 'Consolas'; -fx-font-size: 13px; -fx-text-fill: #8a7652;");
            hexTag.setAlignment(Pos.CENTER);
            hexTag.setPrefWidth(52);
            VBox cell = new VBox(4, hexTag);
            cell.setAlignment(Pos.CENTER);
            if (ch.equals(" ")) {
                Label space = new Label("space");
                space.setStyle("-fx-font-family: 'Consolas'; -fx-font-size: 12px; -fx-text-fill: #8a7652; "
                        + "-fx-background-color: rgba(138,118,82,0.12); -fx-border-color: #b3a482; -fx-border-width: 1;");
                space.setAlignment(Pos.CENTER);
                space.setPrefSize(52, 48);
                space.setMaxSize(Region.USE_PREF_SIZE, Region.USE_PREF_SIZE);
                cell.getChildren().add(space);
            } else {
                TextField tf = new TextField();
                tf.setPrefSize(52, 48);
                tf.setMaxSize(52, 48);
                tf.setStyle("-fx-background-color: #f8f1dd; -fx-text-fill: #211a12; -fx-border-color: #b3a482; "
                        + "-fx-border-width: 1.5; -fx-font-family: 'Consolas'; -fx-font-size: 24px; "
                        + "-fx-alignment: center;");
                tf.setTextFormatter(new TextFormatter<>(change -> {
                    String newText = change.getControlNewText();
                    if (newText.isEmpty()) return change; // Allow Backspace/Delete to clear the cell.
                    if (newText.length() == 1 && Character.isLetter(newText.charAt(0))) {
                        change.setText(change.getText().toUpperCase(java.util.Locale.ROOT));
                        return change;
                    }
                    return null;
                }));
                final int idx = slots.size();
                tf.textProperty().addListener((obs, oldV, newV) -> {
                    boolean firstEntry = (oldV == null || oldV.isEmpty()) && newV != null && !newV.isEmpty();
                    if (firstEntry) {
                        Motion.pulse(tf, 1.08, 160);
                        if (idx + 1 < slots.size()) slots.get(idx + 1).requestFocus();
                    }
                });
                tf.focusedProperty().addListener((obs, wasFocused, focused) -> {
                    if (focused && !tf.getText().isEmpty()) tf.selectAll();
                });
                tf.setOnKeyPressed(e -> {
                    if (e.getCode() == KeyCode.BACK_SPACE && tf.getText().isEmpty() && idx > 0) {
                        TextField previous = slots.get(idx - 1);
                        previous.clear();
                        previous.requestFocus();
                        e.consume();
                    }
                });
                slots.add(tf);
                cell.getChildren().add(tf);
            }
            row.getChildren().add(cell);
        }
        box.getChildren().add(row);
        box.getChildren().add(wrong);

        Button clear = Fx.button(localized("ဖျက်မယ်", "Clear inputs", "入力を消去"), this::clearInputs);
        clear.setPrefWidth(160);
        clear.setPrefHeight(46);
        Motion.tactile(clear);
        Button decode = Fx.button(localized("အဖြေစစ်မယ်", "Decode", "解読する"), () -> check());
        decode.getStyleClass().add("btn-red");
        decode.setPrefWidth(180);
        decode.setPrefHeight(46);
        Motion.tactile(decode);
        HBox actions = new HBox(12, clear, decode);
        actions.setAlignment(Pos.CENTER);
        box.getChildren().add(actions);
    }

    private String localized(String my, String en, String ja) {
        return "my".equals(Fx.lang()) ? my : "ja".equals(Fx.lang()) ? ja : en;
    }

    private void clearInputs() {
        for (TextField slot : slots) slot.clear();
        if (!slots.isEmpty()) slots.get(0).requestFocus();
        wrong.setText(localized(
                "အဖြေတွေကို ဖျက်ပြီးပါပြီ။ ပြန်ဖြည့်နိုင်ပါတယ်။",
                "Inputs cleared. Enter your answers again.",
                "入力を消去しました。もう一度入力してください。"));
    }

    private void check() {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < CODES.length; i++) {
            String want = CODES[i][1];
            if (want.equals(" ")) { sb.append(' '); continue; }
            TextField tf = slots.get(indexOfSlot(i));
            String t = tf.getText() == null ? "" : tf.getText().trim();
            sb.append(t.isEmpty() ? '?' : Character.toUpperCase(t.charAt(0)));
        }
        if (sb.toString().replaceAll("\\s+", " ").trim().equalsIgnoreCase("I love you")) {
            App.sfx("evidence");
            done();
        } else {
            App.sfx("error");
            wrong.setText(localized(
                    "မမှန်သေးပါ။ ASCII ဇယားကိုကြည့်ပြီး hex code တစ်ခုချင်းစီကို စစ်ပါ။",
                    "Not quite - check each hex code in the ASCII table.",
                    "まだ正解ではありません。ASCII表で各16進コードを確認してください。"));
            Motion.shakeX(wrong, 5, 300);
        }
    }

    /** Index of the i-th CODES entry among the editable (non-space) slots. */
    private int indexOfSlot(int codeIndex) {
        int n = 0;
        for (int i = 0; i < codeIndex; i++) if (!CODES[i][1].equals(" ")) n++;
        return n;
    }

    private void done() {
        box.getChildren().removeIf(n -> !(n instanceof Label) || !getStyleClass(n).contains("lp-title"));
        Label l = Fx.label("\"I love you\"", 34, Color.web("#211a12"));
        l.setFont(Fx.ui(FontWeight.BOLD, 34));
        l.setStyle("-fx-background-color: rgba(142,27,27,0.08); -fx-border-color: #8e1b1b; -fx-border-width: 2; "
                + "-fx-border-radius: 3; -fx-background-radius: 3; -fx-padding: 8 20 8 20;");
        box.getChildren().add(l);
        Button ok = Fx.button("Continue", () -> finish.accept(true));
        ok.getStyleClass().add("btn-red");
        Motion.tactile(ok);
        box.getChildren().add(ok);
        Motion.popIn(l, 260, 0.9);
        Motion.slideFadeIn(ok, 0, 8, 220, 120);
    }

    private static List<String> getStyleClass(javafx.scene.Node n) {
        return n == null || n.getStyleClass() == null ? java.util.List.of() : n.getStyleClass();
    }
}
