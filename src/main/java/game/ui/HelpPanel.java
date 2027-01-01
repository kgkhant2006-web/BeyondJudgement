package game.ui;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Pane;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Line;
import javafx.scene.shape.Rectangle;

/**
 * HELP - one vertically scrollable parchment guide.
 * Each topic is a large, readable slide-card with a small explanatory graphic.
 */
public final class HelpPanel {
    private HelpPanel() {}

    private static final String PARCHMENT = "#f6e6c3";
    private static final String PAPER_SOFT = "#efe0bc";
    private static final String INK = "#1d1a14";
    private static final String INK_SOFT = "#3b3426";
    private static final String RED = "#a02020";
    private static final String RULE = "#b9a06a";
    private static final String MUTED = "#7a6a4a";
    private static final String KEY_CHIP = "#2b2316";
    private static final String MOUSE_CHIP = "#7a1f24";

    private static final double PANEL_W = 1180, PANEL_H = 700;
    private static final double PAD = 26;
    private static final double SCROLL_Y = 68, SCROLL_W = PANEL_W - PAD * 2, SCROLL_H = 552;
    private static final double KEY_W = 190;

    public static Pane create(Runnable onClose) {
        Pane box = new Pane();
        box.setId("help-panel");
        box.getStyleClass().add("panel");
        box.setPrefSize(PANEL_W, PANEL_H);
        box.setMinSize(PANEL_W, PANEL_H);
        box.setMaxSize(PANEL_W, PANEL_H);

        Label title = new Label("HELP");
        title.setFont(Fx.serif(32));
        title.setTextFill(Color.web("#f1e8cc"));
        title.setLayoutX(PAD);
        title.setLayoutY(13);

        Label sub = new Label("QUICK GUIDE  ·  SCROLL DOWN FOR MORE TOPICS");
        sub.setFont(Fx.ui(javafx.scene.text.FontWeight.BOLD, 14));
        sub.setTextFill(Color.web("#a89a76"));
        sub.setLayoutX(132);
        sub.setLayoutY(31);

        Button x = new Button("✕");
        x.setStyle("-fx-background-color: transparent; -fx-text-fill: #f1e8cc; -fx-font-size: 28px;");
        x.setFocusTraversable(false);
        Cursors.handButton(x);
        x.setLayoutX(PANEL_W - 58);
        x.setLayoutY(12);
        x.setOnAction(e -> { App.sfx("click"); onClose.run(); });
        Motion.tactile(x);
        Motion.interactive(x, 1.12, 0.92, 120, 170);

        VBox content = new VBox(16);
        content.setFillWidth(true);
        content.setPadding(new Insets(0, 6, 12, 0));
        content.getChildren().addAll(
                scrollBanner(),
                stepSlide("1", "SEARCH THE SCENE",
                        "Click objects, people and doors to search a room. Hover shows what they are. "
                                + "Some spots only open after you find the right clue first.\n\n"
                                + "Press H to highlight everything you can click. Backspace leaves the room when you are free to go.",
                        "ui/howto_1.png"),
                stepSlide("2", "COLLECT & QUESTION",
                        "Collected items appear in the bar at the top. Click an item to inspect it, or drag it onto "
                                + "a person, object or another item to use it.\n\n"
                                + "Click people to talk and ask every question. Press Space or Enter to continue dialogue; "
                                + "the Back arrow returns to the previous line.",
                        "ui/howto_2.png"),
                stepSlide("3", "NOTEBOOK & HINTS",
                        "Press N for your Notebook: every clue, statement and note is saved there. Compare what people "
                                + "said and read the details again.\n\n"
                                + "When all key clues are found, click REVIEW to start the case deduction. "
                                + "Stuck? Press G for progressive hints. Hints lower your score.",
                        "ui/howto_3.png"),
                stepSlide("4", "DETECTIVE BOARD",
                        "Drag notes into every slot to answer the current question. When every slot is filled, click "
                                + "PRESENT DEDUCTION. One complete presentation counts as one attempt.\n\n"
                                + "If a presentation is wrong, supported notes stay on the board and unsupported notes "
                                + "move to Ruled out for this question. Fill the empty slots and present again.\n\n"
                                + "Click a placed note or Undo to take it back. Order does not matter.",
                        "ui/howto_4.png"),
                stepSlide("5", "CLOSE THE CASE",
                        "Solve all four board questions to reveal the truth, your score and your grade. "
                                + "You can replay a case to improve your best record and unlock achievements.\n\n"
                                + "An S grade needs zero hints and every question correct on its first presentation.",
                        null, gradeArt()),

                menuSlide(),
                inGameSlide(),
                keyboardSlide(),
                mouseSlide());

        ScrollPane scroll = new ScrollPane(content);
        scroll.getStyleClass().add("help-scroll");
        scroll.setFitToWidth(true);
        scroll.setPannable(false);
        scroll.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        scroll.setVbarPolicy(ScrollPane.ScrollBarPolicy.AS_NEEDED);
        scroll.setPrefSize(SCROLL_W, SCROLL_H);
        scroll.setMinSize(SCROLL_W, SCROLL_H);
        scroll.setMaxSize(SCROLL_W, SCROLL_H);
        scroll.setLayoutX(PAD);
        scroll.setLayoutY(SCROLL_Y);

        Label escHint = new Label("Esc  close this page   ·   Mouse wheel or scroll bar to move down");
        escHint.setFont(Fx.ui(13));
        escHint.setTextFill(Color.web("#a89a76"));
        escHint.setLayoutX(PAD);
        escHint.setLayoutY(662);

        Button back = new Button("Back");
        back.getStyleClass().addAll("btn", "btn-red");
        back.setFocusTraversable(false);
        Cursors.handButton(back);
        back.setPrefWidth(180);
        back.setLayoutX(PANEL_W - PAD - 180);
        back.setLayoutY(642);
        back.setOnAction(e -> { App.sfx("click"); onClose.run(); });
        Motion.tactile(back);
        Motion.interactive(back, 1.03, 0.97, 120, 170);

        box.getChildren().addAll(title, sub, x, scroll, escHint, back);
        return box;
    }

    // ------------------------------------------------------------------ slides

    private static Label scrollBanner() {
        Label l = new Label("QUICK GUIDE  ·  SCROLL DOWN TO SEE EVERY TOPIC");
        l.setFont(Fx.ui(javafx.scene.text.FontWeight.BOLD, 16));
        l.setTextFill(Color.web("#a89a76"));
        l.setPadding(new Insets(4, 10, 4, 10));
        VBox.setMargin(l, new Insets(0, 0, 2, 0));
        return l;
    }

    private static VBox stepSlide(String badge, String title, String body, String imagePath) {
        return stepSlide(badge, title, body, imagePath, null);
    }

    private static VBox stepSlide(String badge, String title, String body, String imagePath, Node customArt) {
        VBox text = new VBox(10, slideHeader(badge, title), paragraph(body, 18.5, 700));
        text.setMinWidth(0);
        HBox.setHgrow(text, Priority.ALWAYS);
        Node art = customArt != null ? customArt : imageArt(imagePath);
        HBox row = new HBox(24, text, art);
        row.setAlignment(Pos.CENTER_LEFT);
        return card(row);
    }

    private static VBox menuSlide() {
        VBox body = new VBox(3);
        body.getChildren().add(paragraph("The office is your main menu.", 18, 680));

        body.getChildren().add(sub("OFFICE MENU"));
        body.getChildren().add(entry("START", "Open the case files and play."));
        body.getChildren().add(entry("ACHIEVEMENT", "Rank, case records and badges."));
        body.getChildren().add(entry("SETTINGS", "Display, audio, language and saves."));
        body.getChildren().add(entry("EXIT", "Leave the game."));
        body.getChildren().add(entry("?", "Help - bottom-right corner of the office."));
        body.getChildren().add(entry("ID SLIP", "Your detective profile - top-right corner."));

        body.getChildren().add(sub("CASE FILES"));
        body.getChildren().add(paragraph("Click a folder to see that case and choose an action: Continue · New game · Start / Play again · Close.", 17.5, 680));
        body.getChildren().add(paragraph("States: OPEN = ready · CLOSED = finished · LOCKED = needs the next rank.", 17.5, 680));
        body.getChildren().add(paragraph("Three cases open per rank: 1-3 Rookie · 4-6 Detective · 7-9 Senior · 10-12 Sergeant.", 17.5, 680));

        return infoSlide("MENU", "OFFICE MENU & CASE FILES", body, officeArt());
    }

    private static VBox inGameSlide() {
        VBox body = new VBox(4);
        body.getChildren().add(sub("IN-GAME MENU"));
        body.getChildren().add(paragraph("Top-right buttons: Hints (G) · Notebook (N) · Menu (Esc).", 18, 660));
        body.getChildren().add(paragraph("Pause menu (Esc): Resume · Restart Case · Settings · Main Menu · Quit Game.", 18, 660));

        body.getChildren().add(sub("RANKS"));
        body.getChildren().add(paragraph("Your rank grows as you close more cases:", 18, 660));
        body.getChildren().add(rankLine("Rookie", "0-2 closed cases"));
        body.getChildren().add(rankLine("Detective", "3-5 closed cases"));
        body.getChildren().add(rankLine("Senior Detective", "6-8 closed cases"));
        body.getChildren().add(rankLine("Sergeant", "9-12 closed cases - highest rank"));

        return infoSlide("INFO", "IN-GAME MENU & RANKS", body, rankArt());
    }

    private static VBox keyboardSlide() {
        VBox body = new VBox(6);
        body.getChildren().add(sub("KEYBOARD"));
        addRow(body, "H", "Show / hide clickable spots", KEY_CHIP);
        addRow(body, "N", "Notebook", KEY_CHIP);
        addRow(body, "G", "Hints", KEY_CHIP);
        addRow(body, "Space / Enter", "Continue dialogue · skip intro · close close-up", KEY_CHIP);
        addRow(body, "← / Backspace", "Previous dialogue line", KEY_CHIP);
        addRow(body, "Backspace", "Leave the room (when free)", KEY_CHIP);
        addRow(body, "Esc", "Pause menu · close panel · go back", KEY_CHIP);
        addRow(body, "F11", "Fullscreen", KEY_CHIP);
        return infoSlide("KEYS", "KEYBOARD", body, keyboardArt());
    }

    private static VBox mouseSlide() {
        VBox body = new VBox(6);
        body.getChildren().add(sub("MOUSE"));
        addRow(body, "Click", "Objects, people, doors, buttons", MOUSE_CHIP);
        addRow(body, "Hover", "Name tag and highlight", MOUSE_CHIP);
        addRow(body, "Drag item", "Use it on a person, object or item", MOUSE_CHIP);
        addRow(body, "Item", "Click to inspect it from the top bar", MOUSE_CHIP);
        addRow(body, "Dialogue", "Click continues · ◀ Back = previous line", MOUSE_CHIP);
        addRow(body, "Board", "Drag notes to slots; Present Deduction; click to remove", MOUSE_CHIP);
        addRow(body, "Puzzle", "Follow the on-screen steps and buttons", MOUSE_CHIP);
        addRow(body, "Edge", "Hover the left edge, then click ◀ Leave", MOUSE_CHIP);
        return infoSlide("MOUSE", "MOUSE CONTROLS", body, mouseArt());
    }

    // ------------------------------------------------------------------ slide building blocks

    private static VBox infoSlide(String badge, String title, Node body, Node art) {
        VBox text = new VBox(10, slideHeader(badge, title), body);
        text.setMinWidth(0);
        HBox.setHgrow(text, Priority.ALWAYS);
        HBox row = new HBox(24, text, art);
        row.setAlignment(Pos.TOP_LEFT);
        return card(row);
    }

    private static VBox card(Node content) {
        VBox card = new VBox(content);
        card.setPadding(new Insets(22, 26, 22, 26));
        card.setMaxWidth(Double.MAX_VALUE);
        card.setStyle("-fx-background-color: " + PARCHMENT + "; -fx-border-color: #2a1f16; "
                + "-fx-border-width: 3; -fx-background-radius: 10; -fx-border-radius: 10; "
                + "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.6), 10, 0.2, 3, 4);");
        return card;
    }

    private static HBox slideHeader(String badge, String title) {
        Label b = new Label(badge);
        b.setFont(Fx.ui(javafx.scene.text.FontWeight.BOLD, badge.length() > 1 ? 14 : 18));
        b.setTextFill(Color.web("#fff4d8"));
        b.setAlignment(Pos.CENTER);
        b.setPadding(new Insets(6, 12, 6, 12));
        b.setMinWidth(Region.USE_PREF_SIZE);
        b.setStyle("-fx-background-color: " + RED + "; -fx-background-radius: 18; -fx-border-radius: 18; "
                + "-fx-border-color: #6e1414; -fx-border-width: 1;");

        Label t = new Label(title);
        t.setFont(Fx.ui(javafx.scene.text.FontWeight.BOLD, 26));
        t.setTextFill(Color.web(INK));
        t.setWrapText(true);
        HBox.setHgrow(t, Priority.ALWAYS);

        HBox row = new HBox(12, b, t);
        row.setAlignment(Pos.CENTER_LEFT);
        return row;
    }

    private static Label sub(String text) {
        Label l = new Label(text);
        l.setFont(Fx.ui(javafx.scene.text.FontWeight.BOLD, 14.5));
        l.setTextFill(Color.web(MUTED));
        VBox.setMargin(l, new Insets(10, 0, 2, 0));
        return l;
    }

    private static Label paragraph(String text, double size, double width) {
        Label l = new Label(text);
        l.setFont(Fx.ui(size));
        l.setTextFill(Color.web(INK_SOFT));
        l.setWrapText(true);
        l.setLineSpacing(3.2);
        l.setPrefWidth(width);
        l.setMaxWidth(width);
        l.setMinHeight(Region.USE_PREF_SIZE);
        return l;
    }

    private static HBox entry(String name, String desc) {
        Label n = new Label(name);
        n.setFont(Fx.ui(javafx.scene.text.FontWeight.BOLD, 16));
        n.setTextFill(Color.web(INK));
        n.setMinWidth(134);
        n.setPrefWidth(134);
        Label d = paragraph(desc, 17.5, 530);
        HBox row = new HBox(10, n, d);
        row.setAlignment(Pos.TOP_LEFT);
        VBox.setMargin(row, new Insets(0, 0, 2, 0));
        return row;
    }

    private static HBox rankLine(String rank, String desc) {
        Label n = new Label(rank);
        n.setFont(Fx.ui(javafx.scene.text.FontWeight.BOLD, 17));
        n.setTextFill(Color.web(RED));
        n.setMinWidth(164);
        n.setPrefWidth(164);
        Label d = new Label(desc);
        d.setFont(Fx.ui(17));
        d.setTextFill(Color.web(INK_SOFT));
        HBox row = new HBox(8, n, d);
        row.setAlignment(Pos.CENTER_LEFT);
        VBox.setMargin(row, new Insets(0, 0, 1, 0));
        return row;
    }

    private static void addRow(VBox page, String chip, String desc, String chipColor) {
        Label k = new Label(chip);
        k.setFont(Fx.ui(javafx.scene.text.FontWeight.BOLD, 15));
        k.setTextFill(Color.web("#f6e6c3"));
        k.setAlignment(Pos.CENTER);
        k.setMinWidth(KEY_W);
        k.setPrefWidth(KEY_W);
        k.setMaxWidth(KEY_W);
        k.setPadding(new Insets(5, 6, 5, 6));
        k.setStyle("-fx-background-color: " + chipColor + "; -fx-background-radius: 5; -fx-border-radius: 5; "
                + "-fx-border-color: #1a130b; -fx-border-width: 1;");
        Label d = paragraph(desc, 17.5, 500);
        HBox row = new HBox(12, k, d);
        row.setAlignment(Pos.CENTER_LEFT);
        VBox.setMargin(row, new Insets(0, 0, 1, 0));
        page.getChildren().add(row);
    }

    private static StackPane imageArt(String path) {
        ImageView pic = new ImageView(Fx.img(path));
        pic.setFitWidth(270);
        pic.setPreserveRatio(true);
        pic.setSmooth(false);

        StackPane frame = new StackPane(pic);
        frame.setPadding(new Insets(6));
        frame.setMinSize(Region.USE_PREF_SIZE, Region.USE_PREF_SIZE);
        frame.setStyle("-fx-background-color: " + PAPER_SOFT + "; -fx-border-color: #2a1f16; "
                + "-fx-border-width: 2; -fx-background-radius: 6; -fx-border-radius: 6;");
        return frame;
    }

    // ------------------------------------------------------------------ small explanatory graphics

    private static Pane gradeArt() {
        Pane art = new Pane();
        art.setPrefSize(270, 183);
        art.setMinSize(270, 183);
        art.setMaxSize(270, 183);
        art.setStyle("-fx-background-color: " + PAPER_SOFT + "; -fx-border-color: #2a1f16; "
                + "-fx-border-width: 2; -fx-background-radius: 6; -fx-border-radius: 6;");

        Circle stamp = new Circle(78, 88, 40);
        stamp.setFill(Color.web("#a02020", 0.08));
        stamp.setStroke(Color.web(RED));
        stamp.setStrokeWidth(4);

        Label grade = new Label("S");
        grade.setFont(Fx.serif(48));
        grade.setTextFill(Color.web(RED));
        grade.setAlignment(Pos.CENTER);
        grade.setPrefWidth(60);
        grade.setLayoutX(48);
        grade.setLayoutY(50);

        Label closed = new Label("CASE CLOSED");
        closed.setFont(Fx.ui(javafx.scene.text.FontWeight.BOLD, 17));
        closed.setTextFill(Color.web(INK));
        closed.setLayoutX(132);
        closed.setLayoutY(46);

        Label score = new Label("Score 100 · Grade S");
        score.setFont(Fx.ui(14));
        score.setTextFill(Color.web(INK_SOFT));
        score.setLayoutX(132);
        score.setLayoutY(74);

        Label note = new Label("No hints · all first tries correct");
        note.setFont(Fx.ui(12.5));
        note.setTextFill(Color.web(RED));
        note.setLayoutX(132);
        note.setLayoutY(100);
        note.setMaxWidth(126);
        note.setWrapText(true);

        Label replay = new Label("Replay to improve your best record");
        replay.setFont(Fx.ui(12.5));
        replay.setTextFill(Color.web(INK_SOFT));
        replay.setLayoutX(20);
        replay.setLayoutY(146);
        art.getChildren().addAll(stamp, grade, closed, score, note, replay);
        return art;
    }

    private static VBox officeArt() {
        VBox art = new VBox(8);
        art.setAlignment(Pos.TOP_CENTER);
        art.setPadding(new Insets(14));
        art.setPrefSize(270, 310);
        art.setMinSize(270, 310);
        art.setMaxSize(270, 310);
        art.setStyle("-fx-background-color: #2b2316; -fx-border-color: #4a3d2c; -fx-border-width: 1; "
                + "-fx-background-radius: 10; -fx-border-radius: 10;");

        Label heading = new Label("OFFICE MENU");
        heading.setFont(Fx.ui(javafx.scene.text.FontWeight.BOLD, 14));
        heading.setTextFill(Color.web("#ffd166"));
        art.getChildren().addAll(heading,
                mockMenuRow("START", true),
                mockMenuRow("ACHIEVEMENT", false),
                mockMenuRow("SETTINGS", false),
                mockMenuRow("EXIT", false));

        Label note = new Label("? Help = bottom-right\nID slip = top-right\nCase folders = START");
        note.setFont(Fx.ui(13));
        note.setTextFill(Color.web("#d9c9a3"));
        note.setWrapText(true);
        note.setMaxWidth(225);
        art.getChildren().add(note);
        return art;
    }

    private static Label mockMenuRow(String text, boolean active) {
        Label l = new Label(text);
        l.setFont(Fx.ui(javafx.scene.text.FontWeight.BOLD, 15));
        l.setTextFill(Color.web(active ? "#fff6d8" : INK));
        l.setAlignment(Pos.CENTER_LEFT);
        l.setMinWidth(228);
        l.setPrefWidth(228);
        l.setPadding(new Insets(6, 14, 6, 14));
        l.setStyle("-fx-background-color: " + (active ? "#8e1b1b" : "#f1e8cc") + "; "
                + "-fx-background-radius: 6; -fx-border-radius: 6; -fx-border-color: #c9bb93; -fx-border-width: 1;");
        return l;
    }

    private static VBox rankArt() {
        VBox art = new VBox(8);
        art.setAlignment(Pos.TOP_LEFT);
        art.setPadding(new Insets(16));
        art.setPrefSize(270, 230);
        art.setMinSize(270, 230);
        art.setMaxSize(270, 230);
        art.setStyle("-fx-background-color: " + PAPER_SOFT + "; -fx-border-color: #b9a06a; "
                + "-fx-border-width: 1; -fx-background-radius: 8; -fx-border-radius: 8;");

        Label heading = new Label("RANKS · CLOSED CASES");
        heading.setFont(Fx.ui(javafx.scene.text.FontWeight.BOLD, 13));
        heading.setTextFill(Color.web(MUTED));
        art.getChildren().add(heading);

        String[][] ranks = {
                {"0-2", "ROOKIE", "18%"},
                {"3-5", "DETECTIVE", "38%"},
                {"6-8", "SENIOR", "58%"},
                {"9-12", "SERGEANT", "78%"}
        };
        for (String[] rank : ranks) {
            Label cases = new Label(rank[0]);
            cases.setFont(Fx.ui(javafx.scene.text.FontWeight.BOLD, 13));
            cases.setTextFill(Color.web(RED));
            cases.setMinWidth(44);
            Label name = new Label(rank[1]);
            name.setFont(Fx.ui(javafx.scene.text.FontWeight.BOLD, 14));
            name.setTextFill(Color.web(INK));
            name.setMinWidth(82);
            Region bar = new Region();
            bar.setPrefSize(90, 12);
            bar.setMinSize(90, 12);
            bar.setMaxSize(90, 12);
            bar.setStyle("-fx-background-color: " + RED + "; -fx-background-radius: 6; -fx-opacity: " + rank[2] + ";");
            HBox row = new HBox(8, cases, name, bar);
            row.setAlignment(Pos.CENTER_LEFT);
            art.getChildren().add(row);
        }
        return art;
    }

    private static VBox keyboardArt() {
        VBox art = new VBox(8);
        art.setAlignment(Pos.TOP_CENTER);
        art.setPadding(new Insets(14));
        art.setPrefSize(270, 230);
        art.setMinSize(270, 230);
        art.setMaxSize(270, 230);
        art.setStyle("-fx-background-color: #2b2316; -fx-border-color: #4a3d2c; -fx-border-width: 1; "
                + "-fx-background-radius: 10; -fx-border-radius: 10;");

        Label heading = new Label("KEYBOARD");
        heading.setFont(Fx.ui(javafx.scene.text.FontWeight.BOLD, 14));
        heading.setTextFill(Color.web("#ffd166"));
        art.getChildren().addAll(heading,
                new HBox(6, mockKey("H"), mockKey("N"), mockKey("G"), mockKey("Esc")),
                new HBox(6, mockKey("←"), mockKey("Space"), mockKey("Enter")),
                new HBox(6, mockKey("Backspace"), mockKey("F11")));
        for (Node n : art.getChildren()) {
            if (n instanceof HBox row) row.setAlignment(Pos.CENTER);
        }
        Label note = new Label("Space / Enter = continue\nEsc = pause or close");
        note.setFont(Fx.ui(13));
        note.setTextFill(Color.web("#d9c9a3"));
        note.setWrapText(true);
        note.setMaxWidth(210);
        art.getChildren().add(note);
        return art;
    }

    private static Label mockKey(String text) {
        Label k = new Label(text);
        k.setFont(Fx.ui(javafx.scene.text.FontWeight.BOLD, 13));
        k.setTextFill(Color.web("#1d1a14"));
        k.setPadding(new Insets(4, 8, 4, 8));
        k.setStyle("-fx-background-color: #f1e8cc; -fx-background-radius: 4; -fx-border-radius: 4; "
                + "-fx-border-color: #b9a06a; -fx-border-width: 1;");
        return k;
    }

    private static Pane mouseArt() {
        Pane art = new Pane();
        art.setPrefSize(270, 210);
        art.setMinSize(270, 210);
        art.setMaxSize(270, 210);
        art.setStyle("-fx-background-color: #2b2316; -fx-border-color: #4a3d2c; -fx-border-width: 1; "
                + "-fx-background-radius: 10; -fx-border-radius: 10;");

        Rectangle body = new Rectangle(100, 18, 70, 124);
        body.setArcWidth(64);
        body.setArcHeight(78);
        body.setFill(Color.web("#f1e8cc"));
        body.setStroke(Color.web("#1a130b"));
        body.setStrokeWidth(3);

        Line split = new Line(100, 62, 170, 62);
        split.setStroke(Color.web("#1a130b"));
        split.setStrokeWidth(2);

        Line middle = new Line(135, 62, 135, 142);
        middle.setStroke(Color.web("#1a130b"));
        middle.setStrokeWidth(2);

        Rectangle wheel = new Rectangle(131, 31, 8, 22);
        wheel.setArcWidth(8);
        wheel.setArcHeight(8);
        wheel.setFill(Color.web(MOUSE_CHIP));
        wheel.setStroke(Color.web("#1a130b"));
        wheel.setStrokeWidth(1);

        Label click = new Label("CLICK");
        click.setFont(Fx.ui(javafx.scene.text.FontWeight.BOLD, 13));
        click.setTextFill(Color.web("#ffd166"));
        click.setPrefWidth(78);
        click.setAlignment(Pos.CENTER_RIGHT);
        click.setLayoutX(10);
        click.setLayoutY(76);

        Label hover = new Label("HOVER");
        hover.setFont(Fx.ui(javafx.scene.text.FontWeight.BOLD, 13));
        hover.setTextFill(Color.web("#ffd166"));
        hover.setLayoutX(182);
        hover.setLayoutY(76);

        Label drag = new Label("DRAG ITEMS");
        drag.setFont(Fx.ui(javafx.scene.text.FontWeight.BOLD, 13));
        drag.setTextFill(Color.web("#ffd166"));
        drag.setPrefWidth(190);
        drag.setAlignment(Pos.CENTER);
        drag.setLayoutX(40);
        drag.setLayoutY(164);

        Label note = new Label("Hover shows the name tag");
        note.setFont(Fx.ui(12.5));
        note.setTextFill(Color.web("#d9c9a3"));
        note.setPrefWidth(230);
        note.setAlignment(Pos.CENTER);
        note.setLayoutX(20);
        note.setLayoutY(184);

        art.getChildren().addAll(body, split, middle, wheel, click, hover, drag, note);
        return art;
    }
}
