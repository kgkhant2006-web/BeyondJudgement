package game.ui;

import game.engine.GameState;
import game.engine.Story;

import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.effect.DropShadow;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Pane;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.paint.CycleMethod;
import javafx.scene.paint.RadialGradient;
import javafx.scene.paint.Stop;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Line;
import javafx.scene.shape.Rectangle;
import javafx.scene.text.FontWeight;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

/** Plan-paper puzzle: fill in what the killer's six coded names really mean. */
public final class PlanPuzzle extends Pane {
    private final Consumer<Boolean> finish;
    private final VBox box = new VBox(14);
    private final List<ComboBox<String>> combos = new ArrayList<>();
    private final Label wrong = new Label(" ");
    private boolean solved;
    /** code tag -> correct answer. */
    private static final String[][] ANSWERS = {
            {"code:1", "Aye Myat Kyi Phyu"},
            {"code:2", "Phyo Ei Zin"},
            {"code:3", "Jue Nadi Lwin"},
            {"code:4", "Nann Khin"},
            {"code:5", "storage room"},
            {"code:6", "toilet"}
    };
    private static final String[] CHOICES = {
            "Aye Myat Kyi Phyu", "Phyo Ei Zin", "Jue Nadi Lwin", "Nann Khin",
            "Kaung Khant Kyaw", "Hein Tay Zar", "Thet Paing Min",
            "storage room", "toilet", "classroom", "office", "locker room"
    };
    private static final String[][] PLAN_LINES = {
            {"အရင်ဆုံး code:1 ကို code:2 နဲ့ လူကွဲအောင်လုပ်ဖို့ code:3 ကို အသုံးချမယ်။",
                    "First, use code:3 to separate code:1 from code:2.",
                    "まず、code:1とcode:2を引き離すためにcode:3を利用する。"},
            {"code:4 ဆီက ဓားကိုခိုးပြီး သူ့ကို ချောက်ချမယ်။",
                    "Steal the knife from code:4 and frame them.",
                    "code:4からナイフを盗み、罪を着せる。"},
            {"code:5 ထဲက ခုံအကျိုးလည်း ရှိတာပဲ။",
                    "There is also a broken chair inside code:5.",
                    "code:5の中には壊れた椅子もある。"},
            {"နှစ်နာရီကျော်ရင် အကပွဲတွေ စပြီမလို့ အဲ့နေရာမှာ လူရှင်းလောက်တယ်။",
                    "After two o'clock, the dance performances start, so that place should be empty.",
                    "2時を過ぎるとダンスの催しが始まるため、あの場所は空いているはずだ。"},
            {"code:2 ကို ခေါ်ပြီး သတ်ဖို့ အခွင့်အရေးရှိရင် အဲ့အခွင့်အရေးကို အသုံးချရမယ်။",
                    "If there is a chance to call code:2 and kill them, take that opportunity.",
                    "code:2を呼び出して殺す機会があれば、その機会を利用しなければならない。"},
            {"code:6 တံခါးကို lock ပိတ်ပြီး အကာကနေ ခုန်တက်ပြီး နောက်တစ်ခန်းကူးပြီး အဲ့ကနေ ထွက်ခဲ့လို့ရတယ်။",
                    "Lock the code:6 door, climb over the partition into the next room, and exit from there.",
                    "code:6のドアに鍵をかけ、仕切りを乗り越えて隣の部屋に移り、そこから出ることができる。"},
            {"နောက်နေ့ကစပြီး ငါတို့အဖွဲ့ထဲမှာ code:2 ဆိုတာ မရှိတော့ဘူး။",
                    "Starting tomorrow, code:2 will no longer exist in our group.",
                    "明日から私たちのグループにcode:2は存在しない。"}
    };

    public PlanPuzzle(Consumer<Boolean> finish) { this(finish, null, null, () -> { }); }

    public PlanPuzzle(Consumer<Boolean> finish, Story story, GameState st, Runnable onHintProgress) {
        this(finish, story, st, onHintProgress, null);
    }

    public PlanPuzzle(Consumer<Boolean> finish, Story story, GameState st, Runnable onHintProgress, String caseId) {
        this.finish = finish;
        setPrefSize(App.W, App.H);
        setStyle("-fx-background-color: #0b0907;");
        setOnMouseClicked(e -> e.consume());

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
        Label subTag = new Label("CODED PLAN PAPER  /  FIELD DESK");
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
        Label evTag = new Label("EVIDENCE  //  THE KILLER'S PLAN");
        evTag.setStyle("-fx-font-family: 'Consolas'; -fx-font-size: 14px; -fx-font-weight: bold; -fx-text-fill: #8e1b1b;");
        evTag.setLayoutX(54);
        evTag.setLayoutY(19);
        Label exhibit = new Label("EXHIBIT 03");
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
        wrong.setMinHeight(30);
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
            Button hints = HintPanel.embeddedButton(this, "puzzle_plan", cid, story, st, onHintProgress);
            hints.getStyleClass().add("lp-top-btn");
            hints.setPrefSize(120, 38);
            hints.setMinSize(120, 38);
            controls.getChildren().add(0, hints);
        }

        getChildren().addAll(desk, dim, lamp, vignette, folder, paper, fileTag, subTag, controls);
        build();
    }

    private String localized(String my, String en, String ja) {
        return "my".equals(Fx.lang()) ? my : "ja".equals(Fx.lang()) ? ja : en;
    }

    private Label title(String t) {
        Label l = new Label(t);
        l.getStyleClass().add("lp-title");
        l.setStyle(Fx.cssFont(Fx.lang()));
        l.setFont(Fx.text(Fx.lang(), 22));
        l.setWrapText(true);
        l.setAlignment(Pos.CENTER);
        l.setMaxWidth(800);
        return l;
    }

    private void build() {
        box.getChildren().clear();
        combos.clear();
        String lang = Fx.lang();
        box.getChildren().add(title(localized(
                "လူသတ်သမားရဲ့ အစီအစဉ်ထဲက code တွေက ဘယ်သူ/ဘာကို ဆိုလိုတာလဲ?",
                "Who is who in the killer's plan?",
                "犯人の計画に出てくるコードは誰／何を指す？")));

        // Show the coded plan as readable instructions instead of a large paper image.
        HBox split = new HBox(26);
        split.setAlignment(Pos.CENTER);
        VBox planText = new VBox(7);
        planText.setPrefWidth(470);
        planText.setMinWidth(470);
        planText.setMaxWidth(470);
        planText.setPadding(new Insets(13, 15, 13, 15));
        planText.setStyle("-fx-background-color: rgba(255,250,236,0.76); -fx-border-color: #b3a482; "
                + "-fx-border-width: 1; -fx-background-radius: 3; -fx-border-radius: 3;");
        Label planHeading = new Label(localized("လူသတ်သမားရဲ့ အစီအစဉ်", "KILLER'S PLAN", "犯人の計画"));
        planHeading.setFont(Fx.text(lang, 16));
        planHeading.setStyle(Fx.cssFont(lang) + "-fx-font-weight: bold; -fx-text-fill: #8e1b1b;");
        planText.getChildren().add(planHeading);
        for (String[] line : PLAN_LINES) {
            Label instruction = new Label("• " + localized(line[0], line[1], line[2]));
            instruction.setWrapText(true);
            instruction.setMaxWidth(438);
            instruction.setFont(Fx.text(lang, 14));
            instruction.setStyle(Fx.cssFont(lang) + "-fx-text-fill: #2a2118;");
            planText.getChildren().add(instruction);
        }
        split.getChildren().add(planText);

        VBox rows = new VBox(9);
        rows.setAlignment(Pos.CENTER_LEFT);
        for (String[] a : ANSWERS) {
            Label code = new Label(a[0]);
            code.setStyle("-fx-font-family: 'Consolas'; -fx-font-size: 17px; -fx-font-weight: bold; -fx-text-fill: #7a1f1f;");
            code.setPrefWidth(86);
            code.setAlignment(Pos.CENTER_RIGHT);
            ComboBox<String> cb = new ComboBox<>(FXCollections.observableArrayList(CHOICES));
            cb.setPrefWidth(250);
            cb.setButtonCell(new PlanCell());
            cb.setCellFactory(param -> new PlanCell());
            cb.setPromptText("?");
            cb.setStyle("-fx-background-color: #f8f1dd; -fx-border-color: #b3a482; -fx-border-width: 1.5; "
                    + "-fx-font-family: 'Consolas'; -fx-font-size: 15px;");
            HBox row = new HBox(10, code, cb);
            row.setAlignment(Pos.CENTER_LEFT);
            rows.getChildren().add(row);
            combos.add(cb);
        }
        split.getChildren().add(rows);
        box.getChildren().add(split);
        box.getChildren().add(wrong);

        Button reveal = Fx.button(localized("အဖြေတွေကို စစ်ဆေးမယ်", "Reveal the plan", "答えを確認する"), () -> check());
        reveal.getStyleClass().add("btn-red");
        reveal.setPrefWidth(200);
        reveal.setPrefHeight(46);
        Motion.tactile(reveal);
        box.getChildren().add(reveal);
    }

    private void check() {
        if (solved) return;
        int right = 0;
        for (int i = 0; i < ANSWERS.length; i++) {
            String v = combos.get(i).getValue();
            if (v != null && v.trim().equals(ANSWERS[i][1])) right++;
        }
        if (right == ANSWERS.length) {
            App.sfx("evidence");
            done();
        } else {
            App.sfx("error");
            wrong.setText(localized(
                    "code " + ANSWERS.length + " ခုထဲက " + right + " ခု မှန်တယ်။ ကျန်တာတွေ မကိုက်ညီသေးဘူး။",
                    right + " of " + ANSWERS.length + " codes fit. The rest do not match the plan.",
                    ANSWERS.length + "個中" + right + "個が一致しました。ほかは計画と一致しません。"));
            Motion.shakeX(wrong, 5, 300);
        }
    }

    private void done() {
        if (solved) return;
        solved = true;
        // Replace the whole form with a compact result view so the Continue button
        // always stays inside the paper (it used to overflow past the bottom of the window).
        box.getChildren().clear();
        Label heading = title(localized("အစီအစဉ်ကို ဖော်ထုတ်နိုင်ပြီ", "The plan is decoded", "計画の暗号を解いた"));
        Label l = Fx.label(localized(
                "မနက်ဖြန်ကစပြီး Phyo Ei Zin က ငါတို့အဖွဲ့ထဲမှာ မရှိတော့ဘူး။",
                "From tomorrow, Phyo Ei Zin is no longer in our group.",
                "明日からPhyo Ei Zinはもう私たちのグループにはいない。"), 22, Color.web("#211a12"));
        l.setFont(Fx.ui(FontWeight.BOLD, 22));
        l.setWrapText(true);
        l.setMaxWidth(700);
        l.setAlignment(Pos.CENTER);
        l.setStyle("-fx-background-color: rgba(142,27,27,0.08); -fx-border-color: #8e1b1b; -fx-border-width: 2; "
                + "-fx-border-radius: 3; -fx-background-radius: 3; -fx-padding: 8 20 8 20;");
        Button ok = Fx.button("Continue", () -> finish.accept(true));
        ok.getStyleClass().add("btn-red");
        ok.setPrefWidth(200);
        ok.setPrefHeight(46);
        Motion.tactile(ok);
        box.getChildren().addAll(heading, l, ok);
        Motion.slideFadeIn(heading, 0, -8, 220, 0);
        Motion.popIn(l, 260, 0.92);
        Motion.slideFadeIn(ok, 0, 8, 220, 130);
    }

    /** List-cell that keeps the combo readable on the pale paper. */
    private static final class PlanCell extends javafx.scene.control.ListCell<String> {
        PlanCell() {
            setStyle("-fx-font-family: 'Consolas'; -fx-font-size: 15px; -fx-text-fill: #211a12; -fx-background-color: #f8f1dd;");
        }
        @Override protected void updateItem(String item, boolean empty) {
            super.updateItem(item, empty);
            setText(empty || item == null ? null : item);
        }
    }
}
