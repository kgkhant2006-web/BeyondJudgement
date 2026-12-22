package game.ui;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Pane;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontPosture;
import javafx.scene.text.FontWeight;

/**
 * HELP - one simple page opened from the "?" button in the office.
 * Three columns on a single parchment page: BASICS, GAME MENU and KEYS &amp; MOUSE.
 * Everything a player needs at a glance; the columns only scroll if a system font runs large.
 */
public final class HelpPanel {
    private HelpPanel() {}

    private static final String PARCHMENT = "#f6e6c3";
    private static final String INK = "#1d1a14";
    private static final String INK_SOFT = "#3b3426";
    private static final String RED = "#a02020";
    private static final String RULE = "#b9a06a";
    private static final String MUTED = "#8a7b50";
    private static final String KEY_CHIP = "#2b2316";
    private static final String MOUSE_CHIP = "#7a1f24";

    private static final double PANEL_W = 1160, PANEL_H = 700;
    private static final double PAD = 28, TOP = 68, CARD_H = 570, GAP = 18;
    private static final double COL_BASICS = 342, COL_MENU = 356, COL_INPUT = 370;
    private static final double KEY_W = 108;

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

        Label sub = new Label("QUICK GUIDE");
        sub.setFont(Fx.ui(FontWeight.BOLD, 14));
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

        double x2 = PAD + COL_BASICS + GAP;
        double x3 = x2 + COL_MENU + GAP;
        Pane basics = card(PAD, TOP, COL_BASICS, CARD_H, basicsContent(COL_BASICS - 36));
        Pane menu = card(x2, TOP, COL_MENU, CARD_H, menuContent(COL_MENU - 36));
        Pane input = card(x3, TOP, COL_INPUT, CARD_H, inputContent(COL_INPUT - 36));

        Label escHint = new Label("Esc  close this page");
        escHint.setFont(Fx.ui(13));
        escHint.setTextFill(Color.web(MUTED));
        escHint.setLayoutX(PAD);
        escHint.setLayoutY(665);

        Button back = new Button("Back");
        back.getStyleClass().addAll("btn", "btn-red");
        back.setFocusTraversable(false);
        Cursors.handButton(back);
        back.setPrefWidth(180);
        back.setLayoutX(PANEL_W - PAD - 180);
        back.setLayoutY(648);
        back.setOnAction(e -> { App.sfx("click"); onClose.run(); });

        box.getChildren().addAll(title, sub, x, basics, menu, input, escHint, back);
        return box;
    }

    // ------------------------------------------------------------------ column contents

    /** Column 1: the whole game in five short steps. */
    private static VBox basicsContent(double w) {
        VBox page = page();
        page.getChildren().addAll(header("BASICS"), rule());
        page.getChildren().add(intro("You are a detective: search each scene, gather evidence, "
                + "question suspects and prove the truth.", w));
        addStep(page, "1  SEARCH THE SCENE",
                "Click objects, people and doors. Hover shows what they are. Some need a clue first.", w);
        addStep(page, "2  COLLECT & QUESTION",
                "Items go to the top bar. Click one to inspect it, or drag it onto a person, object or "
                        + "another item to use it. Click people to talk.", w);
        addStep(page, "3  CHECK YOUR NOTEBOOK",
                "Press N for clues, evidence and notes. When all key clues are found, click REVIEW.", w);
        addStep(page, "4  PROVE YOUR DEDUCTION",
                "On the Detective Board, drag notes into the slots to answer each question. Fill all "
                        + "slots to check; click a placed note or Undo to take it back.", w);
        addStep(page, "5  CLOSE THE CASE",
                "Solve every question to see the killer, your score and grade. Replays can improve your "
                        + "best record.", w);
        addTip(page, "Hints lower your score. An S grade needs zero hints and all first tries correct.", w);
        return page;
    }

    /** Column 2: every menu and what it does. */
    private static VBox menuContent(double w) {
        VBox page = page();
        page.getChildren().addAll(header("GAME MENU"), rule());
        page.getChildren().add(intro("The office is your main menu.", w));

        page.getChildren().add(sub("OFFICE MENU"));
        addEntry(page, "START", "Open the case files and play.", w);
        addEntry(page, "ACHIEVEMENT", "Rank, case records & badges.", w);
        addEntry(page, "SETTINGS", "Display, audio, language, saves.", w);
        addEntry(page, "EXIT", "Leave the game.", w);
        addEntry(page, "?", "Help - bottom-right corner.", w);
        addEntry(page, "ID SLIP", "Your profile - top-right corner.", w);

        page.getChildren().add(sub("CASE FILES"));
        page.getChildren().add(para("Click a folder to see the case and choose an action.", w));
        page.getChildren().add(para("States: OPEN = ready · CLOSED = finished · LOCKED = next rank.", w));
        page.getChildren().add(para("Three cases open per rank: 1-3 Rookie · 4-6 Detective · "
                + "7-9 Senior · 10-12 Sergeant.", w));
        page.getChildren().add(para("Continue · New game · Start / Play again · Close", w));

        page.getChildren().add(sub("IN-GAME MENU"));
        page.getChildren().add(para("Top-right: Hints (G) · Notebook (N) · Menu (Esc).", w));
        page.getChildren().add(para("Pause menu (Esc): Resume · Restart Case · Settings · Main Menu · "
                + "Quit Game.", w));

        page.getChildren().add(sub("RANKS"));
        page.getChildren().add(para("Rookie 0-2 · Detective 3-5 · Senior Detective 6-8 · Sergeant 9-12 "
                + "closed cases.", w));
        return page;
    }

    /** Column 3: keyboard keys and mouse bindings. */
    private static VBox inputContent(double w) {
        VBox page = page();
        page.getChildren().addAll(header("KEYS & MOUSE"), rule());

        page.getChildren().add(sub("KEYBOARD"));
        addRow(page, "H", "Show / hide clickable spots", w, KEY_CHIP);
        addRow(page, "N", "Notebook", w, KEY_CHIP);
        addRow(page, "G", "Hints", w, KEY_CHIP);
        addRow(page, "Space / Enter", "Continue dialogue · skip intro · close close-up", w, KEY_CHIP);
        addRow(page, "← / Backspace", "Previous dialogue line", w, KEY_CHIP);
        addRow(page, "Backspace", "Leave the room (when free)", w, KEY_CHIP);
        addRow(page, "Esc", "Pause menu · close panel · go back", w, KEY_CHIP);
        addRow(page, "F11", "Fullscreen", w, KEY_CHIP);

        page.getChildren().add(sub("MOUSE"));
        addRow(page, "Click", "Objects, people, doors, buttons", w, MOUSE_CHIP);
        addRow(page, "Hover", "Name tag and highlight", w, MOUSE_CHIP);
        addRow(page, "Drag item", "Use it on a person, object or item", w, MOUSE_CHIP);
        addRow(page, "Item", "Click to inspect it from the top bar", w, MOUSE_CHIP);
        addRow(page, "Dialogue", "Click continues · ◀ Back = previous line", w, MOUSE_CHIP);
        addRow(page, "Board", "Drag notes to slots; click to remove", w, MOUSE_CHIP);
        addRow(page, "Puzzle", "Follow the on-screen steps and buttons", w, MOUSE_CHIP);
        addRow(page, "Edge", "Hover left edge, click ◀ Leave", w, MOUSE_CHIP);
        return page;
    }

    // ------------------------------------------------------------------ layout helpers

    private static Pane card(double x, double y, double w, double h, VBox content) {
        Pane card = new Pane();
        card.setLayoutX(x);
        card.setLayoutY(y);
        card.setPrefSize(w, h);
        card.setMinSize(w, h);
        card.setMaxSize(w, h);
        card.setStyle(paperStyle());

        ScrollPane scroll = new ScrollPane(content);
        scroll.getStyleClass().add("help-scroll");
        scroll.setFitToWidth(true);
        scroll.setPannable(false);
        scroll.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        scroll.setVbarPolicy(ScrollPane.ScrollBarPolicy.AS_NEEDED);
        scroll.setPrefSize(w, h);
        scroll.setMinSize(w, h);
        scroll.setMaxSize(w, h);
        scroll.setLayoutX(0);
        scroll.setLayoutY(0);
        card.getChildren().add(scroll);
        return card;
    }

    private static VBox page() {
        VBox page = new VBox();
        page.setFillWidth(true);
        page.setPadding(new Insets(12, 18, 12, 18));
        page.setSpacing(0);
        return page;
    }

    private static Label header(String text) {
        Label l = new Label(text);
        l.setFont(Fx.ui(FontWeight.BOLD, 21));
        l.setTextFill(Color.web(RED));
        return l;
    }

    private static Region rule() {
        Region r = new Region();
        r.setPrefHeight(2);
        r.setMinHeight(2);
        r.setMaxHeight(2);
        r.setMaxWidth(Double.MAX_VALUE);
        r.setStyle("-fx-background-color: " + RULE + ";");
        VBox.setMargin(r, new Insets(3, 0, 7, 0));
        return r;
    }

    private static Label intro(String text, double w) {
        Label l = new Label(text);
        l.setFont(Font.font(Fx.uiFamily(), FontPosture.ITALIC, 13.2));
        l.setTextFill(Color.web("#4a3f2c"));
        l.setWrapText(true);
        l.setLineSpacing(2);
        l.setPrefWidth(w);
        l.setMaxWidth(w);
        VBox.setMargin(l, new Insets(0, 0, 5, 0));
        return l;
    }

    private static Label sub(String text) {
        Label l = new Label(text);
        l.setFont(Fx.ui(FontWeight.BOLD, 11.5));
        l.setTextFill(Color.web(MUTED));
        VBox.setMargin(l, new Insets(5, 0, 2, 0));
        return l;
    }

    private static Label para(String text, double w) {
        Label l = new Label(text);
        l.setFont(Fx.ui(13));
        l.setTextFill(Color.web(INK_SOFT));
        l.setWrapText(true);
        l.setLineSpacing(1.5);
        l.setPrefWidth(w);
        l.setMaxWidth(w);
        VBox.setMargin(l, new Insets(0, 0, 2, 0));
        return l;
    }

    private static void addStep(VBox page, String title, String body, double w) {
        Label h = new Label(title);
        h.setFont(Fx.ui(FontWeight.BOLD, 13.5));
        h.setTextFill(Color.web(INK));
        VBox.setMargin(h, new Insets(4, 0, 0, 0));
        Label b = new Label(body);
        b.setFont(Fx.ui(13));
        b.setTextFill(Color.web(INK_SOFT));
        b.setWrapText(true);
        b.setLineSpacing(1.5);
        b.setPrefWidth(w);
        b.setMaxWidth(w);
        VBox.setMargin(b, new Insets(1, 0, 2, 0));
        page.getChildren().addAll(h, b);
    }

    private static void addEntry(VBox page, String name, String desc, double w) {
        Label n = new Label(name);
        n.setFont(Fx.ui(FontWeight.BOLD, 12.5));
        n.setTextFill(Color.web(INK));
        n.setMinWidth(100);
        n.setPrefWidth(100);
        double dw = w - 100 - 8;
        Label d = new Label(desc);
        d.setFont(Fx.ui(13));
        d.setTextFill(Color.web(INK_SOFT));
        d.setWrapText(true);
        d.setPrefWidth(dw);
        d.setMaxWidth(dw);
        HBox row = new HBox(8, n, d);
        row.setAlignment(Pos.TOP_LEFT);
        VBox.setMargin(row, new Insets(0, 0, 1, 0));
        page.getChildren().add(row);
    }

    private static void addRow(VBox page, String chip, String desc, double w, String chipColor) {
        Label k = new Label(chip);
        k.setFont(Fx.ui(FontWeight.BOLD, 11));
        k.setTextFill(Color.web("#f6e6c3"));
        k.setAlignment(Pos.CENTER);
        k.setMinWidth(KEY_W);
        k.setPrefWidth(KEY_W);
        k.setMaxWidth(KEY_W);
        k.setStyle("-fx-background-color: " + chipColor + "; -fx-background-radius: 4; -fx-border-radius: 4; "
                + "-fx-border-color: #1a130b; -fx-border-width: 1; -fx-padding: 3 4 3 4;");
        double dw = w - KEY_W - 8;
        Label d = new Label(desc);
        d.setFont(Fx.ui(13));
        d.setTextFill(Color.web(INK_SOFT));
        d.setWrapText(true);
        d.setPrefWidth(dw);
        d.setMaxWidth(dw);
        HBox row = new HBox(8, k, d);
        row.setAlignment(Pos.TOP_LEFT);
        VBox.setMargin(row, new Insets(0, 0, 1, 0));
        page.getChildren().add(row);
    }

    private static void addTip(VBox page, String text, double w) {
        Label tip = new Label(text);
        tip.setFont(Fx.ui(12.3));
        tip.setTextFill(Color.web("#5c4a24"));
        tip.setWrapText(true);
        tip.setPrefWidth(w);
        tip.setMaxWidth(w);
        tip.setPadding(new Insets(7, 10, 7, 10));
        tip.setStyle("-fx-background-color: #efe0bc; -fx-background-radius: 5; -fx-border-radius: 5; "
                + "-fx-border-color: #c9b07a; -fx-border-width: 1;");
        VBox.setMargin(tip, new Insets(6, 0, 0, 0));
        page.getChildren().add(tip);
    }

    private static String paperStyle() {
        return "-fx-background-color: " + PARCHMENT + "; -fx-border-color: #2a1f16; -fx-border-width: 3; "
                + "-fx-background-radius: 8; -fx-border-radius: 8; "
                + "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.6), 10, 0.2, 3, 4);";
    }
}
