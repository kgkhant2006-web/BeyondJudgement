package game.ui;

import game.engine.GameState;
import game.engine.Story;

import javafx.animation.TranslateTransition;
import javafx.application.Platform;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.effect.DropShadow;
import javafx.scene.image.ImageView;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Pane;
import javafx.scene.layout.Region;
import javafx.scene.paint.Color;
import javafx.scene.paint.CycleMethod;
import javafx.scene.paint.RadialGradient;
import javafx.scene.paint.Stop;
import javafx.scene.shape.Arc;
import javafx.scene.shape.ArcType;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Line;
import javafx.scene.shape.Rectangle;
import javafx.scene.text.FontWeight;
import javafx.util.Duration;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

/**
 * CASE1_FINAL: Phyo's locked phone.
 * The lock screen gives the hint "Together since… (DDMM)"; the photo in Phyo's locker
 * reveals the date on the photo (12.4.2024), so the passcode is 1204.
 */
public final class PhoneLockPuzzle extends Pane {
    private static final String PASSCODE = "1204";

    private final Consumer<Boolean> finish;
    private final Story story;
    private final GameState st;

    private final Pane contentRoot = new Pane();
    private final Pane phonePane = new Pane();
    private final List<Circle> dots = new ArrayList<>();
    private final StringBuilder pin = new StringBuilder();
    private final Label errorLabel = new Label(" ");
    private Label attemptHint;
    private Button closeBtn;
    private int attempts;
    private boolean solved;
    private boolean finished;

    public PhoneLockPuzzle(Consumer<Boolean> finish) { this(finish, null, null, () -> { }); }

    public PhoneLockPuzzle(Consumer<Boolean> finish, Story story, GameState st, Runnable onHintProgress) {
        this(finish, story, st, onHintProgress, null);
    }

    public PhoneLockPuzzle(Consumer<Boolean> finish, Story story, GameState st, Runnable onHintProgress, String caseId) {
        this.finish = finish;
        this.story = story;
        this.st = st;
        setPrefSize(App.W, App.H);
        setFocusTraversable(true);
        setStyle("-fx-background-color: #0b0907;");
        setOnMouseClicked(e -> { e.consume(); requestFocus(); });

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
        Label subTag = new Label("LOCKED DEVICE  /  FIELD DESK");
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
        Label evTag = new Label("EVIDENCE  //  LOCKED DEVICE");
        evTag.setStyle("-fx-font-family: 'Consolas'; -fx-font-size: 14px; -fx-font-weight: bold; -fx-text-fill: #8e1b1b;");
        evTag.setLayoutX(54);
        evTag.setLayoutY(19);
        Label exhibit = new Label("DEVICE 01");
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
            Button hints = HintPanel.embeddedButton(this, "puzzle_phonelock", cid, story, st, onHintProgress);
            hints.getStyleClass().add("lp-top-btn");
            hints.setPrefSize(120, 38);
            hints.setMinSize(120, 38);
            controls.getChildren().add(0, hints);
        }

        getChildren().addAll(desk, dim, lamp, vignette, folder, paper, fileTag, subTag, controls);
        addEventFilter(KeyEvent.KEY_PRESSED, this::onKey);
        buildLockScreen();
        Platform.runLater(this::requestFocus);
    }

    private void finishOnce(boolean ok) {
        if (finished) return;
        finished = true;
        finish.accept(ok);
    }

    // ------------------------------------------------------------------ lock screen
    private void buildLockScreen() {
        contentRoot.getChildren().clear();
        dots.clear();
        pin.setLength(0);

        // Phone frame (left side).
        phonePane.setLayoutX(64);
        phonePane.setLayoutY(6);
        phonePane.setPrefSize(336, 500);
        phonePane.setStyle("-fx-background-color: linear-gradient(to bottom, #1b1830, #131123); "
                + "-fx-background-radius: 38; -fx-border-radius: 38; -fx-border-color: #e86aa6; -fx-border-width: 3; "
                + "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.65), 26, 0.2, 4, 10);");

        Region notch = new Region();
        notch.setLayoutX(120);
        notch.setLayoutY(12);
        notch.setPrefSize(96, 22);
        notch.setStyle("-fx-background-color: #0a0915; -fx-background-radius: 12;");

        Label time = new Label("3:22");
        time.setLayoutX(32);
        time.setLayoutY(14);
        time.setStyle("-fx-font-family: 'Consolas'; -fx-font-size: 15px; -fx-font-weight: bold; -fx-text-fill: #d9d3ff;");

        Label signal = new Label("LTE  ▮▮▮");
        signal.setLayoutX(238);
        signal.setLayoutY(14);
        signal.setStyle("-fx-font-family: 'Consolas'; -fx-font-size: 12px; -fx-text-fill: #d9d3ff;");

        // Small padlock icon.
        Arc shackle = new Arc(0, 0, 12, 14, 0, 180);
        shackle.setType(ArcType.OPEN);
        shackle.setFill(Color.TRANSPARENT);
        shackle.setStroke(Color.web("#f2a7c6"));
        shackle.setStrokeWidth(3.5);
        shackle.setLayoutX(168);
        shackle.setLayoutY(76);
        Rectangle lockBody = new Rectangle(26, 21);
        lockBody.setArcWidth(5);
        lockBody.setArcHeight(5);
        lockBody.setFill(Color.web("#f2a7c6"));
        lockBody.setLayoutX(155);
        lockBody.setLayoutY(76);
        Circle keyhole = new Circle(168, 86, 3.5, Color.web("#17152a"));

        Label title = new Label("Enter Passcode");
        title.setPrefWidth(336);
        title.setAlignment(Pos.CENTER);
        title.setLayoutY(112);
        title.setFont(Fx.ui(FontWeight.BOLD, 23));
        title.setTextFill(Color.web("#f6effb"));

        Label hintLine = new Label("Hint: Together since… (DDMM)");
        hintLine.setPrefWidth(336);
        hintLine.setAlignment(Pos.CENTER);
        hintLine.setLayoutY(146);
        hintLine.setStyle("-fx-font-family: 'Consolas'; -fx-font-size: 14px; -fx-text-fill: #f2a7c6;");

        HBox dotRow = new HBox(18);
        dotRow.setAlignment(Pos.CENTER);
        dotRow.setPrefWidth(336);
        dotRow.setLayoutY(184);
        for (int i = 0; i < 4; i++) {
            Circle c = new Circle(10);
            c.setFill(Color.TRANSPARENT);
            c.setStroke(Color.web("#f2a7c6"));
            c.setStrokeWidth(2.5);
            dots.add(c);
            dotRow.getChildren().add(c);
        }

        errorLabel.setPrefWidth(310);
        errorLabel.setMaxWidth(310);
        errorLabel.setWrapText(true);
        errorLabel.setAlignment(Pos.CENTER);
        errorLabel.setLayoutX(13);
        errorLabel.setLayoutY(214);
        errorLabel.setMinHeight(30);
        errorLabel.setStyle("-fx-font-family: 'Consolas'; -fx-font-size: 12px; -fx-text-fill: #ff8a8a;");

        GridPane pad = new GridPane();
        pad.setHgap(12);
        pad.setVgap(9);
        pad.setLayoutX(36);
        pad.setLayoutY(252);
        String[] keys = {"1", "2", "3", "4", "5", "6", "7", "8", "9"};
        for (int i = 0; i < keys.length; i++) {
            String d = keys[i];
            pad.add(keyButton(d, 76, 50, false, () -> appendDigit(d)), i % 3, i / 3);
        }
        pad.add(keyButton("Clear", 76, 50, false, this::clearPin), 0, 3);
        pad.add(keyButton("0", 76, 50, false, () -> appendDigit("0")), 1, 3);
        pad.add(keyButton("OK", 76, 50, true, this::submit), 2, 3);

        phonePane.getChildren().addAll(notch, time, signal, shackle, lockBody, keyhole,
                title, hintLine, dotRow, errorLabel, pad);
        contentRoot.getChildren().add(phonePane);

        // Clue panel (right side).
        Pane note = new Pane();
        note.setLayoutX(448);
        note.setLayoutY(18);
        note.setPrefSize(400, 484);
        note.setStyle("-fx-background-color: rgba(255, 250, 236, 0.62); -fx-border-color: #b3a482; -fx-border-width: 1; "
                + "-fx-background-radius: 3; -fx-border-radius: 3; -fx-effect: dropshadow(gaussian, rgba(35,24,10,0.25), 10, 0.2, 3, 5);");
        Line red = new Line(18, 18, 18, 466);
        red.setStroke(Color.rgb(160, 52, 40, 0.25));
        red.setStrokeWidth(1.5);

        Label k = new Label("LOCK SCREEN CLUE");
        k.setLayoutX(36);
        k.setLayoutY(24);
        k.setStyle("-fx-font-family: 'Consolas'; -fx-font-size: 14px; -fx-font-weight: bold; -fx-text-fill: #8e1b1b;");

        Label quote = new Label("\"Together since… (DDMM)\"");
        quote.setLayoutX(36);
        quote.setLayoutY(50);
        quote.setWrapText(true);
        quote.setMaxWidth(340);
        quote.setFont(Fx.ui(FontWeight.BOLD, 25));
        quote.setTextFill(Color.web("#211a12"));

        Label explain = new Label("A 4-digit passcode: two digits for the day, then two digits for the month.");
        explain.setLayoutX(36);
        explain.setLayoutY(94);
        explain.setWrapText(true);
        explain.setMaxWidth(336);
        explain.setFont(Fx.ui(17));
        explain.setTextFill(Color.web("#3a2d1c"));

        Line rule = new Line(36, 150, 372, 150);
        rule.setStroke(Color.web("#b3a482"));
        rule.setStrokeWidth(1);

        boolean hasPhoto = st != null && (st.eval("has:EV_PHOTO") || st.eval("photo_found"));
        Label section = new Label(hasPhoto ? "PHOTO BACK  //  PHYO'S HANDWRITING" : "MISSING CONTEXT");
        section.setLayoutX(36);
        section.setLayoutY(168);
        section.setStyle("-fx-font-family: 'Consolas'; -fx-font-size: 13px; -fx-font-weight: bold; -fx-text-fill: #8e1b1b;");

        Label evidence = new Label(hasPhoto
                ? "\"Together since - 12.4.2024\"\n\nThe photo links Phyo and Kaung."
                : "When did they become \"together\"?\n\nSearch Phyo's locker for a personal clue, or ask someone close to Phyo.");
        evidence.setLayoutX(36);
        evidence.setLayoutY(196);
        evidence.setWrapText(true);
        evidence.setMaxWidth(334);
        evidence.setFont(Fx.ui(18));
        evidence.setTextFill(Color.web("#211a12"));

        attemptHint = new Label("Wrong codes will add a small hint here.");
        attemptHint.setLayoutX(36);
        attemptHint.setLayoutY(388);
        attemptHint.setWrapText(true);
        attemptHint.setMaxWidth(334);
        attemptHint.setStyle("-fx-font-family: 'Consolas'; -fx-font-size: 13px; -fx-text-fill: #7a1f1f;");

        note.getChildren().addAll(red, k, quote, explain, rule, section, evidence, attemptHint);
        contentRoot.getChildren().add(note);
    }

    private Button keyButton(String text, double w, double h, boolean primary, Runnable action) {
        Button b = new Button(text);
        b.setPrefSize(w, h);
        b.setMinSize(w, h);
        b.setMaxSize(w, h);
        b.setFocusTraversable(false);
        String base = primary
                ? "-fx-background-color: #e86aa6; -fx-text-fill: #1a1322; -fx-border-color: #ffc0dd; -fx-border-width: 1; "
                : "-fx-background-color: rgba(48, 43, 78, 0.9); -fx-text-fill: #f4edf8; -fx-border-color: #5b4b7a; -fx-border-width: 1; ";
        String font = text.length() > 1
                ? "-fx-font-family: 'Consolas'; -fx-font-size: 13px; -fx-font-weight: bold;"
                : "-fx-font-family: 'Consolas'; -fx-font-size: 20px; -fx-font-weight: bold;";
        b.setStyle(base + font + " -fx-background-radius: 12; -fx-border-radius: 12; -fx-cursor: hand;");
        b.setOnAction(e -> { App.sfx("click"); action.run(); });
        Motion.tactile(b);
        return b;
    }

    private void appendDigit(String d) {
        if (solved || pin.length() >= 4) return;
        pin.append(d);
        errorLabel.setText(" ");
        updateDots();
        bumpDot(pin.length() - 1, 1.45, 190);
    }

    private void clearPin() {
        if (solved) return;
        pin.setLength(0);
        errorLabel.setText(" ");
        updateDots();
    }

    private void backspace() {
        if (solved || pin.length() == 0) return;
        pin.setLength(pin.length() - 1);
        errorLabel.setText(" ");
        updateDots();
        bumpDot(pin.length(), 1.28, 170);
    }

    private void updateDots() {
        for (int i = 0; i < dots.size(); i++) {
            Circle c = dots.get(i);
            c.setFill(i < pin.length() ? Color.web("#f2a7c6") : Color.TRANSPARENT);
        }
    }

    private void bumpDot(int index, double scale, double millis) {
        if (index >= 0 && index < dots.size()) Motion.pulse(dots.get(index), scale, millis);
    }

    private void submit() {
        if (solved) return;
        if (pin.length() < 4) {
            App.sfx("error");
            errorLabel.setText("Enter all 4 digits.");
            Motion.shakeX(errorLabel, 5, 280);
            shake();
            return;
        }
        if (PASSCODE.contentEquals(pin)) {
            unlock();
            return;
        }
        attempts++;
        App.sfx("error");
        errorLabel.setText("Incorrect passcode.");
        Motion.shakeX(errorLabel, 5, 280);
        if (attempts == 1) {
            attemptHint.setText("Hint: inspect the photo from Phyo's locker and read the writing on its back.");
        } else {
            attemptHint.setText("Use the day they became 'together': day first, then month.");
        }
        pin.setLength(0);
        updateDots();
        shake();
    }

    private void shake() {
        TranslateTransition t = new TranslateTransition(Duration.millis(45), phonePane);
        t.setFromX(-7);
        t.setToX(7);
        t.setAutoReverse(true);
        t.setCycleCount(6);
        t.setOnFinished(e -> phonePane.setTranslateX(0));
        t.playFromStart();
    }

    private void unlock() {
        if (solved) return;
        solved = true;
        App.sfx("evidence");
        if (closeBtn != null) closeBtn.setDisable(true);
        buildResult();
    }

    private void buildResult() {
        contentRoot.getChildren().clear();

        Pane callPanel = recoveredPanel(0, "CALL LOG", "Call History");
        Pane messagePanel = recoveredPanel(442, "UNKNOWN MESSAGES", "Telegram Chat");

        // Keep the two recovered phone screens visible together with their summaries.
        if (Fx.exists("items/last_call.png")) {
            ImageView callImage = recoveredPhoneImage("items/last_call.png");
            callImage.setLayoutX(12);
            callImage.setLayoutY(82);
            callPanel.getChildren().add(callImage);
        }
        if (Fx.exists("items/unknown_message.png")) {
            ImageView messageImage = recoveredPhoneImage("items/unknown_message.png");
            messageImage.setLayoutX(12);
            messageImage.setLayoutY(82);
            messagePanel.getChildren().add(messageImage);
        }

        Label callContactTag = recoveredLabel("CONTACT", 13, true, "#8e1b1b");
        callContactTag.setLayoutX(224);
        callContactTag.setLayoutY(92);
        Label callContact = recoveredLabel("Kaung Khant Kyaw", 18, true, "#211a12");
        callContact.setLayoutX(224);
        callContact.setLayoutY(116);
        callContact.setWrapText(true);
        callContact.setMaxWidth(190);

        Label call = recoveredLabel("Outgoing call\nToday · 2:50 AM · 1:24", 15, true, "#8e1b1b");
        call.setLayoutX(224);
        call.setLayoutY(166);
        call.setWrapText(true);
        call.setMaxWidth(190);
        call.setStyle(call.getStyle() + " -fx-background-color: rgba(142,27,27,0.08); -fx-border-color: #8e1b1b; "
                + "-fx-border-width: 1; -fx-border-radius: 3; -fx-background-radius: 3; -fx-padding: 7 8 7 8;");

        Label callDetail = recoveredLabel("The recovered call log shows Phyo placed a call to Kaung Khant Kyaw.", 15, false, "#2a2118");
        callDetail.setLayoutX(224);
        callDetail.setLayoutY(226);
        callDetail.setWrapText(true);
        callDetail.setMaxWidth(190);

        Label senderTag = recoveredLabel("SENDER", 13, true, "#8e1b1b");
        senderTag.setLayoutX(224);
        senderTag.setLayoutY(92);
        Label sender = recoveredLabel("Unknown Account", 18, true, "#211a12");
        sender.setLayoutX(224);
        sender.setLayoutY(116);

        Label encodedMessage = recoveredLabel("49 20 6C 6F 76 65 ...", 15, true, "#3a2d1c");
        encodedMessage.setLayoutX(224);
        encodedMessage.setLayoutY(154);
        encodedMessage.setWrapText(true);
        encodedMessage.setMaxWidth(190);
        encodedMessage.setStyle(encodedMessage.getStyle() + " -fx-background-color: rgba(80,62,120,0.10); "
                + "-fx-border-color: #89749d; -fx-border-width: 1; -fx-border-radius: 3; "
                + "-fx-background-radius: 3; -fx-padding: 7 8 7 8;");

        Label replyTag = recoveredLabel("PHYO'S REPLY", 13, true, "#8e1b1b");
        replyTag.setLayoutX(224);
        replyTag.setLayoutY(212);
        Label reply = recoveredLabel("Who are you? I think you are Panda, right?", 15, false, "#2a2118");
        reply.setLayoutX(224);
        reply.setLayoutY(236);
        reply.setWrapText(true);
        reply.setMaxWidth(190);
        reply.setStyle(reply.getStyle() + " -fx-background-color: rgba(80,62,120,0.10); -fx-border-color: #89749d; "
                + "-fx-border-width: 1; -fx-border-radius: 3; -fx-background-radius: 3; -fx-padding: 7 8 7 8;");

        messagePanel.getChildren().addAll(senderTag, sender, encodedMessage, replyTag, reply);
        callPanel.getChildren().addAll(callContactTag, callContact, call, callDetail);
        contentRoot.getChildren().addAll(callPanel, messagePanel);

        Button ok = Fx.button("Continue", () -> finishOnce(true));
        ok.getStyleClass().add("btn-red");
        ok.setPrefWidth(210);
        ok.setPrefHeight(46);
        ok.setLayoutX((880 - 210) / 2.0);
        ok.setLayoutY(452);
        contentRoot.getChildren().add(ok);
        Motion.slideFadeIn(callPanel, -16, 0, 240, 0);
        Motion.slideFadeIn(messagePanel, 16, 0, 240, 70);
        Motion.slideFadeIn(ok, 0, 10, 220, 150);
    }

    private Pane recoveredPanel(double x, String tagText, String titleText) {
        Pane panel = new Pane();
        panel.setLayoutX(x);
        panel.setLayoutY(0);
        panel.setPrefSize(430, 438);
        panel.setStyle("-fx-background-color: rgba(255,250,236,0.42); -fx-border-color: #b3a482; "
                + "-fx-border-width: 1; -fx-background-radius: 3; -fx-border-radius: 3;");

        Label tag = recoveredLabel(tagText, 13, true, "#8e1b1b");
        tag.setLayoutX(12);
        tag.setLayoutY(10);
        Label title = recoveredLabel(titleText, 24, true, "#211a12");
        title.setLayoutX(12);
        title.setLayoutY(32);
        Line rule = new Line(12, 70, 418, 70);
        rule.setStroke(Color.web("#b3a482"));
        rule.setStrokeWidth(1.1);
        panel.getChildren().addAll(tag, title, rule);
        return panel;
    }

    private ImageView recoveredPhoneImage(String path) {
        ImageView image = new ImageView(Fx.img(path));
        image.setFitWidth(198);
        image.setFitHeight(338);
        image.setPreserveRatio(true);
        image.setEffect(new DropShadow(16, 0, 7, Color.rgb(0, 0, 0, 0.34)));
        return image;
    }

    private Label recoveredLabel(String text, int size, boolean bold, String color) {
        Label label = new Label(text);
        label.setFont(Fx.ui(bold ? FontWeight.BOLD : FontWeight.NORMAL, size));
        label.setTextFill(Color.web(color));
        return label;
    }

    private void onKey(KeyEvent e) {
        if (solved) {
            if (e.getCode() == KeyCode.ENTER || e.getCode() == KeyCode.SPACE) {
                e.consume();
                finishOnce(true);
            }
            return;
        }
        KeyCode k = e.getCode();
        if (k == KeyCode.ENTER || k == KeyCode.SPACE) {
            e.consume();
            submit();
        } else if (k == KeyCode.BACK_SPACE) {
            e.consume();
            backspace();
        } else if (k == KeyCode.DIGIT0 || k == KeyCode.NUMPAD0) { e.consume(); appendDigit("0"); }
        else if (k == KeyCode.DIGIT1 || k == KeyCode.NUMPAD1) { e.consume(); appendDigit("1"); }
        else if (k == KeyCode.DIGIT2 || k == KeyCode.NUMPAD2) { e.consume(); appendDigit("2"); }
        else if (k == KeyCode.DIGIT3 || k == KeyCode.NUMPAD3) { e.consume(); appendDigit("3"); }
        else if (k == KeyCode.DIGIT4 || k == KeyCode.NUMPAD4) { e.consume(); appendDigit("4"); }
        else if (k == KeyCode.DIGIT5 || k == KeyCode.NUMPAD5) { e.consume(); appendDigit("5"); }
        else if (k == KeyCode.DIGIT6 || k == KeyCode.NUMPAD6) { e.consume(); appendDigit("6"); }
        else if (k == KeyCode.DIGIT7 || k == KeyCode.NUMPAD7) { e.consume(); appendDigit("7"); }
        else if (k == KeyCode.DIGIT8 || k == KeyCode.NUMPAD8) { e.consume(); appendDigit("8"); }
        else if (k == KeyCode.DIGIT9 || k == KeyCode.NUMPAD9) { e.consume(); appendDigit("9"); }
    }
}
