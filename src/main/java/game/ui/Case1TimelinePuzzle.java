package game.ui;

import game.engine.GameState;
import game.engine.Story;

import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.effect.DropShadow;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Pane;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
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
import java.util.Collections;
import java.util.List;
import java.util.function.Consumer;

/**
 * CASE1_FINAL: order the six events of Kaung Khant Kyaw's afternoon.
 * Unlocks only after the after_deduction dialogue that follows the Detective Board;
 * solving it runs as a movement puzzle before the ending.
 */
public final class Case1TimelinePuzzle extends Pane {
    private static final String[][] EVENTS = {
            {"2:30 PM", "Kaung Khant Kyaw enters the headmaster's office."},
            {"2:45 PM", "Panda messages Phyo Ei Zin while Kaung is in the office."},
            {"2:50 PM", "Phyo Ei Zin calls Kaung Khant Kyaw."},
            {"2:50–3:00 PM", "Kaung's ten-minute window to move before 3:00."},
            {"3:00 PM", "Panda plans to pull Phyo Ei Zin from the festival to the toilet."},
            {"After 3:00 PM", "Kaung Khant Kyaw is not at the festival."}
    };
    /** Deliberately scrambled opening order (indices into EVENTS). */
    private static final int[] START_ORDER = {2, 5, 0, 4, 1, 3};

    private final Consumer<Boolean> finish;
    private final List<Integer> order = new ArrayList<>();
    private final VBox cardsBox = new VBox(7);
    private final Pane contentRoot = new Pane();
    private final Label wrong = new Label(" ");
    private Button closeBtn;
    private boolean solved;
    private boolean finished;

    public Case1TimelinePuzzle(Consumer<Boolean> finish) { this(finish, null, null, () -> { }); }

    public Case1TimelinePuzzle(Consumer<Boolean> finish, Story story, GameState st, Runnable onHintProgress) {
        this(finish, story, st, onHintProgress, null);
    }

    public Case1TimelinePuzzle(Consumer<Boolean> finish, Story story, GameState st, Runnable onHintProgress, String caseId) {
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
        Label subTag = new Label("MOVEMENT TIMELINE  /  FIELD DESK");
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
        Label evTag = new Label("EVIDENCE  //  KAUNG KHANT KYAW'S MOVEMENT");
        evTag.setStyle("-fx-font-family: 'Consolas'; -fx-font-size: 14px; -fx-font-weight: bold; -fx-text-fill: #8e1b1b;");
        evTag.setLayoutX(54);
        evTag.setLayoutY(19);
        Label exhibit = new Label("EXHIBIT 04");
        exhibit.setStyle("-fx-font-family: 'Consolas'; -fx-font-size: 16px; -fx-font-weight: bold; "
                + "-fx-text-fill: #8e1b1b; -fx-border-color: #8e1b1b; -fx-border-width: 1.5; -fx-padding: 2 10 2 10;");
        exhibit.setRotate(-3.5);
        exhibit.setLayoutX(814);
        exhibit.setLayoutY(14);
        Line headRule = new Line(54, 50, 906, 50);
        headRule.setStroke(Color.web("#b3a482"));
        headRule.setStrokeWidth(1.2);
        paper.getChildren().addAll(report, redMargin, headRule, evTag, exhibit);

        contentRoot.setPrefSize(880, 520);
        contentRoot.setLayoutX(40);
        contentRoot.setLayoutY(62);
        contentRoot.setPickOnBounds(false);
        paper.getChildren().add(contentRoot);

        closeBtn = Fx.button("Close", () -> { if (!solved) finishOnce(false); });
        Motion.tactile(closeBtn);
        closeBtn.getStyleClass().add("lp-top-btn");
        closeBtn.setPrefSize(112, 38);
        closeBtn.setMinSize(112, 38);

        HBox controls = new HBox(12);
        controls.setAlignment(Pos.CENTER_RIGHT);
        controls.setPrefWidth(260);
        controls.setLayoutX(App.W - 64 - 260);
        controls.setLayoutY(16);
        controls.getChildren().add(closeBtn);
        if (story != null && st != null) {
            game.content.CaseDefinition def = game.content.CaseRegistry.get().byId(caseId);
            String cid = def != null ? def.id : (game.content.CaseRegistry.defaultCase() == null ? "case1" : game.content.CaseRegistry.defaultCase().id);
            Button hints = HintPanel.embeddedButton(this, "puzzle_timeline", cid, story, st, onHintProgress);
            Motion.tactile(hints);
            hints.getStyleClass().add("lp-top-btn");
            hints.setPrefSize(120, 38);
            hints.setMinSize(120, 38);
            controls.getChildren().add(0, hints);
        }

        getChildren().addAll(desk, dim, lamp, vignette, folder, paper, fileTag, subTag, controls);
        build();
    }

    private void finishOnce(boolean ok) {
        if (finished) return;
        finished = true;
        finish.accept(ok);
    }

    private void build() {
        contentRoot.getChildren().clear();
        order.clear();
        for (int i : START_ORDER) order.add(i);

        Label title = new Label("Put Kaung Khant Kyaw's movement in order");
        title.getStyleClass().add("lp-title");
        title.setWrapText(true);
        title.setAlignment(Pos.CENTER);
        title.setPrefWidth(880);
        title.setLayoutX(0);
        title.setLayoutY(0);

        Label instruction = new Label("Use ▲ / ▼ to sort Kaung Khant Kyaw's afternoon, then check the timeline.");
        instruction.setPrefWidth(880);
        instruction.setAlignment(Pos.CENTER);
        instruction.setLayoutX(0);
        instruction.setLayoutY(38);
        instruction.setFont(Fx.ui(15));
        instruction.setTextFill(Color.web("#5d4a2c"));

        cardsBox.setLayoutX(30);
        cardsBox.setLayoutY(66);
        cardsBox.setPrefWidth(820);
        cardsBox.setPickOnBounds(false);

        wrong.setLayoutX(30);
        wrong.setLayoutY(454);
        wrong.setPrefWidth(560);
        wrong.setWrapText(true);
        wrong.setFont(Font.font("Consolas", FontWeight.BOLD, 17));
        wrong.setTextFill(Color.web("#9b1c1c"));

        Button check = Fx.button("Check timeline", this::check);
        Motion.tactile(check);
        check.getStyleClass().add("btn-red");
        check.setPrefSize(190, 44);
        check.setMinSize(190, 44);
        check.setLayoutX(660);
        check.setLayoutY(446);

        contentRoot.getChildren().addAll(title, instruction, cardsBox, wrong, check);
        rebuildCards(-1, 0);
    }

    private void rebuildCards(int movedPos, int moveDir) {
        cardsBox.getChildren().clear();
        for (int pos = 0; pos < order.size(); pos++) {
            final int index = pos;
            int eventId = order.get(pos);
            String time = EVENTS[eventId][0];
            String text = EVENTS[eventId][1];

            Label num = new Label(String.valueOf(pos + 1));
            num.setPrefWidth(28);
            num.setMinWidth(28);
            num.setAlignment(Pos.CENTER);
            num.setFont(Font.font("Consolas", FontWeight.BOLD, 18));
            num.setTextFill(Color.web("#8e1b1b"));

            Label timeLabel = new Label(time);
            timeLabel.setStyle("-fx-font-family: 'Consolas'; -fx-font-size: 13px; -fx-font-weight: bold; -fx-text-fill: #7a1f1f;");
            Label eventLabel = new Label(text);
            eventLabel.setFont(Fx.ui(15.5));
            eventLabel.setTextFill(Color.web("#211a12"));
            eventLabel.setMaxWidth(650);
            VBox info = new VBox(1, timeLabel, eventLabel);
            info.setAlignment(Pos.CENTER_LEFT);
            HBox.setHgrow(info, Priority.ALWAYS);
            info.setMaxWidth(Double.MAX_VALUE);

            Button up = smallArrow("▲", pos > 0, () -> move(index, -1));
            Button down = smallArrow("▼", pos < order.size() - 1, () -> move(index, 1));
            HBox arrows = new HBox(4, up, down);
            arrows.setAlignment(Pos.CENTER_RIGHT);

            HBox card = new HBox(10, num, info, arrows);
            card.setAlignment(Pos.CENTER_LEFT);
            card.setPadding(new javafx.geometry.Insets(4, 10, 4, 8));
            card.setPrefSize(820, 56);
            card.setMinSize(820, 56);
            card.setMaxSize(820, 56);
            card.setStyle("-fx-background-color: linear-gradient(to bottom, #f8f1dd, #efe5c8); "
                    + "-fx-border-color: #b3a482; -fx-border-width: 1; -fx-background-radius: 3; -fx-border-radius: 3; "
                    + "-fx-effect: dropshadow(gaussian, rgba(35,24,10,0.22), 6, 0.2, 2, 3);");
            cardsBox.getChildren().add(card);
            if (pos == movedPos) {
                Motion.slideFadeIn(card, 0, moveDir > 0 ? -14 : 14, 190, 0);
            }
        }
    }

    private Button smallArrow(String text, boolean enabled, Runnable action) {
        Button b = new Button(text);
        b.setPrefSize(34, 34);
        b.setMinSize(34, 34);
        b.setMaxSize(34, 34);
        b.setFocusTraversable(false);
        b.setDisable(!enabled);
        b.setOpacity(enabled ? 1.0 : 0.28);
        b.setStyle("-fx-background-color: #f1e8cc; -fx-text-fill: #211a12; -fx-border-color: #b3a482; -fx-border-width: 1; "
                + "-fx-font-family: 'Consolas'; -fx-font-size: 12px; -fx-font-weight: bold; "
                + "-fx-background-radius: 4; -fx-border-radius: 4; -fx-padding: 0; -fx-cursor: hand;");
        b.setOnAction(e -> { if (!solved) { App.sfx("click"); action.run(); } });
        Motion.tactile(b);
        return b;
    }

    private void move(int pos, int delta) {
        if (solved) return;
        int to = pos + delta;
        if (to < 0 || to >= order.size()) return;
        Collections.swap(order, pos, to);
        wrong.setText(" ");
        rebuildCards(to, delta);
    }

    private void check() {
        if (solved) return;
        int right = 0;
        boolean all = true;
        for (int pos = 0; pos < order.size(); pos++) {
            if (order.get(pos) == pos) right++;
            else all = false;
        }
        if (all) {
            App.sfx("evidence");
            done();
        } else {
            App.sfx("error");
            wrong.setText(right + " of 6 events are in the right position. Recheck the times and the 2:50 call.");
            Motion.shakeX(wrong, 6, 320);
        }
    }

    private void done() {
        if (solved) return;
        solved = true;
        if (closeBtn != null) closeBtn.setDisable(true);
        contentRoot.getChildren().clear();

        Label title = new Label("The movement timeline is clear");
        title.getStyleClass().add("lp-title");
        title.setAlignment(Pos.CENTER);
        title.setPrefWidth(880);
        title.setLayoutX(0);
        title.setLayoutY(12);

        Label sub = new Label("Kaung Khant Kyaw's afternoon, minute by minute:");
        sub.setPrefWidth(880);
        sub.setAlignment(Pos.CENTER);
        sub.setLayoutX(0);
        sub.setLayoutY(52);
        sub.setFont(Fx.ui(17));
        sub.setTextFill(Color.web("#5d4a2c"));

        VBox list = new VBox(6);
        list.setLayoutX(90);
        list.setLayoutY(88);
        list.setPrefWidth(700);
        list.setStyle("-fx-background-color: rgba(142,27,27,0.06); -fx-border-color: #8e1b1b; -fx-border-width: 1.5; "
                + "-fx-border-radius: 3; -fx-background-radius: 3; -fx-padding: 12 18 12 18;");
        for (int i = 0; i < EVENTS.length; i++) {
            Label row = new Label(EVENTS[i][0] + "  —  " + EVENTS[i][1]);
            row.setWrapText(true);
            row.setMaxWidth(660);
            row.setFont(Fx.ui(16.5));
            row.setTextFill(Color.web("#211a12"));
            list.getChildren().add(row);
        }

        Button ok = Fx.button("Continue", () -> finishOnce(true));
        Motion.tactile(ok);
        ok.getStyleClass().add("btn-red");
        ok.setPrefWidth(210);
        ok.setPrefHeight(46);
        ok.setLayoutX(335);
        ok.setLayoutY(330);

        Label note = new Label("Kaung is in the office at 2:45, on Phyo's call at 2:50, and not at the festival after 3:00 — a ten-minute window to move.");
        note.setPrefWidth(760);
        note.setWrapText(true);
        note.setAlignment(Pos.CENTER);
        note.setLayoutX(60);
        note.setLayoutY(396);
        note.setFont(Fx.ui(17));
        note.setTextFill(Color.web("#7a1f1f"));

        contentRoot.getChildren().addAll(title, sub, list, note, ok);
        Motion.slideFadeIn(title, 0, -8, 220, 0);
        Motion.slideFadeIn(sub, 0, -4, 200, 40);
        Motion.popIn(list, 250, 0.97);
        int rowDelay = 90;
        for (javafx.scene.Node row : list.getChildren()) {
            Motion.slideFadeIn(row, 14, 0, 190, rowDelay);
            rowDelay += 35;
        }
        Motion.slideFadeIn(note, 0, 8, 220, 170);
        Motion.popIn(ok, 220, 0.92);
    }
}
