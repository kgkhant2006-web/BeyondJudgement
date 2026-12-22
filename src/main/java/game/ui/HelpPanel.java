package game.ui;

import javafx.geometry.Insets;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.Pane;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontPosture;
import javafx.scene.text.FontWeight;

import java.util.List;

/**
 * HELP - the complete player guide, opened from the office main menu.
 * A topic list on the left switches between parchment pages on the right:
 * Basics, Controls, Investigation, Hints &amp; Scores, Career, Save &amp; Settings.
 * The original illustrated How To Play card (HowToPlayPanel) is opened unchanged
 * from the first item in the list and returns here with its "Back" button.
 * Same size as the settings panel (1000 x 560).
 */
public final class HelpPanel {
    private HelpPanel() {}

    private static final String PARCHMENT = "#f6e6c3";
    private static final String INK = "#1d1a14";
    private static final String INK_SOFT = "#3b3426";
    private static final String RED = "#a02020";
    private static final String RULE = "#b9a06a";
    private static final String MUTED = "#8a7b50";

    private record Entry(String heading, String body) { }
    private record Section(String label, String title, String intro, List<Entry> entries) { }

    private static final List<Section> SECTIONS = List.of(
        new Section("BASICS", "GETTING STARTED",
            "Beyond Judgement - The Whisper Path is a detective mystery game. Search each crime scene, "
                + "gather evidence, question suspects and prove what happened. There is no account and no "
                + "internet connection - everything is saved on this computer.",
            List.of(
                new Entry("Your detective",
                    "On your very first start you register your detective: enter a name (up to 20 characters) "
                        + "and choose a portrait, or upload your own photo. You can change both at any time by "
                        + "clicking your ID slip in the top-right corner of the office."),
                new Entry("The office",
                    "START  -  open the case files and choose a case.\n"
                        + "ACHIEVEMENT  -  your detective career: rank, case records and badges.\n"
                        + "SETTINGS  -  fullscreen, sound volumes, language, backup and delete progress.\n"
                        + "HELP  -  this player guide.\n"
                        + "EXIT  -  leave the game."),
                new Entry("Case files",
                    "The case files screen holds 12 folders, one for each case.\n\n"
                        + "OPEN  -  ready to play.      CLOSED  -  you have completed it.\n"
                        + "LOCKED  -  reach a higher rank to open it.\n\n"
                        + "Cases are grouped three per rank: Cases 001-003 belong to Rookie, 004-006 to "
                        + "Detective, 007-009 to Senior Detective and 010-012 to Sergeant. All three cases "
                        + "of your current rank are open at the same time, and the next three open when "
                        + "you reach the next rank. Click a folder to read its description.\n\n"
                        + "If a case has a saved run, choose Continue to resume where you stopped or New game "
                        + "to start over. Otherwise choose Start (or Play again when replaying a closed case)."),
                new Entry("Starting a case",
                    "A short fiction disclaimer appears first - click Continue to go on. Then the case "
                        + "introduction plays: click, or press Space, Enter or Esc, to skip an animated "
                        + "introduction. The Case 1 video can only be skipped with its Skip button.\n\n"
                        + "Your progress is saved automatically as you play, so you can return to the office or "
                        + "quit and use Continue later.")
            )),
        new Section("CONTROLS", "CONTROLS",
            "Keyboard and mouse during an investigation.",
            List.of(
                new Entry("Mouse",
                    "Click objects, people and doors to examine them, talk or move. Hover over a clickable "
                        + "thing to see its name tag and outline. Click an item in the top item bar to view it "
                        + "again."),
                new Entry("H  -  Show clickable spots",
                    "Switch the highlight of every clickable object in the current room on or off. Use it "
                        + "whenever you are not sure what can be clicked."),
                new Entry("N  -  Notebook",
                    "Open your notebook: clues and statements, collected evidence, and your own notes."),
                new Entry("G  -  Hints",
                    "Open the hint menu for the current case and room. Click the X (or press Esc) to close it."),
                new Entry("Esc  -  Pause and back",
                    "During a case, Esc opens the pause menu: Resume, Restart case, Settings, Main menu, "
                        + "Quit game. Esc also closes open panels and returns from most menus."),
                new Entry("Space / Enter  -  Continue",
                    "Advance dialogue text, and close a close-up picture viewer."),
                new Entry("Backspace / Left arrow  -  Dialogue history",
                    "While someone is talking, step back one line to re-read what was said."),
                new Entry("Backspace  -  Step back",
                    "When you are free to act, go back to the previous room (when the story allows it). Rooms "
                        + "without a visible door can also be left through the thin strip at the left edge of the "
                        + "screen - hover over it until Leave appears, then click."),
                new Entry("F11  -  Fullscreen",
                    "Switch between windowed and fullscreen at any time."),
                new Entry("F2  -  Hotspot editor",
                    "A tool for the game's authors: turns the hotspot outline editor on or off. Players never "
                        + "need it."),
                new Entry("Icons at the top right",
                    "The three icons are Hints (G), Notebook (N) and Menu / Settings (Esc). A red number on the "
                        + "notebook icon shows how many new clues you have not read yet.")
            )),
        new Section("INVESTIGATION", "INVESTIGATING A CASE",
            "Every case follows the same simple loop: search, collect, question, then deduce.",
            List.of(
                new Entry("1. Search the scene",
                    "Click highlighted objects, people and doors. Hover over something to see its name tag. "
                        + "Some things stay closed until you have found the right clue or heard the right "
                        + "statement, so come back after you learn more. Use H to reveal what can be clicked."),
                new Entry("2. Collect evidence",
                    "Examined and picked-up evidence appears in the item bar at the top of the screen. Click "
                        + "an item to look at it again. Everything you collect stays in your notebook."),
                new Entry("3. Question people",
                    "Click a person to start a conversation, then choose a topic from the question list. Ask "
                        + "every question you are offered - new topics often appear after another one has been "
                        + "answered. Press Space or Enter to continue the dialogue; Backspace or Left steps "
                        + "back one line."),
                new Entry("4. Close-ups",
                    "Some objects open a close-up picture. Press Space, Enter or Esc to close it."),
                new Entry("5. Check your notebook (N)",
                    "Everything you learn is recorded in three tabs:\n\n"
                        + "• Notebook  -  clues and statements you have discovered. A NEW stamp marks unread "
                        + "entries.\n"
                        + "• Evidence  -  collected items with their picture, name and description.\n"
                        + "• My Notes  -  a free page in your own handwriting for deductions or theories. It is "
                        + "saved automatically when you close the notebook.\n\n"
                        + "When you have collected every key clue, the review button in the Notebook tab becomes "
                        + "available. Click it to begin the review."),
                new Entry("6. The Detective Board",
                    "The review opens the Detective Board. Read the question, then drag note cards from the "
                        + "list into the empty slots - the notes you place must prove your answer.\n\n"
                        + "Notes are checked only when every slot on the board is filled. If all the notes "
                        + "are correct, the deduction is confirmed and you read the connection explanation "
                        + "and the detective's deduction before moving on. If any note is wrong, a small "
                        + "popup tells you how many notes are correct. The notes stay on the board: click "
                        + "a note to take it back, then place a different note and fill the board again. "
                        + "The board is checked again whenever every slot is filled.\n\n"
                        + "Only the first full board attempt at each question affects your deduction score - "
                        + "retries never cost extra. Use Undo to take back the last placed note. A note "
                        + "already on the board is covered in black with a white X in the list until it is freed.\n\n"
                        + "A Hints button on the board offers question hints, and Esc returns you to the "
                        + "investigation. When every question is solved, the case reaches its ending.")
            )),
        new Section("HINTS & SCORES", "HINTS, SCORES & GRADES",
            "How hints work and how your final score and grade are calculated.",
            List.of(
                new Entry("Asking for hints (G)",
                    "Press G during a case to open the hint menu. Each hint is progressive: it starts with a "
                        + "small nudge and reveals more detail only if you ask for the next level. Hints appear "
                        + "only when you have reached the right part of the case, and they never change the "
                        + "story or your investigation.\n\n"
                        + "Only a hint level you actually reveal counts toward your score. Opening the hint menu "
                        + "or seeing a locked hint costs nothing."),
                new Entry("Your final score (out of 100)",
                    "Every completed case is scored out of 100:\n\n"
                        + "• Hint score  -  up to 60 points:  60 x (1 - hints revealed / total hints in the "
                        + "case). No hints revealed gives the full 60.\n\n"
                        + "• Deduction score  -  up to 40 points:  40 x (correct first-try placements / total "
                        + "required placements). A wrong note on a question loses that question's placements. "
                        + "If a case has no Detective Board, the full 40 is awarded."),
                new Entry("Grades",
                    "S  -  100 only, with zero hints and every placement correct on the first try\n"
                        + "A  -  90 to 99\n"
                        + "B  -  70 to 89\n"
                        + "C  -  50 to 69\n"
                        + "D  -  0 to 49\n\n"
                        + "If you reveal a hint or miss a first attempt, the best possible grade is A (the score "
                        + "is capped at 99)."),
                new Entry("The Case Closed screen",
                    "After the last deduction the ending screen reveals the killer and shows your score and "
                        + "grade for this run (and your best score if it was higher). Promotion and achievement "
                        + "notices appear here. Choose Return to Office to continue."),
                new Entry("Replays",
                    "You can replay any closed case from the case files (Play again). Only your best run is "
                        + "kept as the case record: a worse replay never overwrites your best score, grade, "
                        + "hints, accuracy or completion date - it only adds to your completion count and resets "
                        + "your current streak of consecutive S grades. Achievements you have unlocked stay "
                        + "unlocked.")
            )),
        new Section("CAREER", "DETECTIVE CAREER",
            "Choose ACHIEVEMENT in the office to open your career dashboard.",
            List.of(
                new Entry("The career dashboard",
                    "The dashboard has three tabs on one screen:\n\n"
                        + "• RANK  -  your current rank, avatar and emblem, career progress bar and the "
                        + "four-rank ladder.\n"
                        + "• CASE RECORDS  -  12 case slots. Completed cases show your best score, grade, hints "
                        + "used, first-attempt deduction accuracy and completion date. Click a completed card for "
                        + "the full CASE CLOSED report (killer, grade, score, hint and deduction breakdown, "
                        + "first attempts, completion date and completion count). Unfinished cases show LOCKED "
                        + "or NOT COMPLETED - no score is ever invented.\n"
                        + "• BADGES & ACHIEVEMENTS  -  all seven badges. Unlocked badges are in full colour; "
                        + "locked badges are grayscale with their real progress."),
                new Entry("Ranks",
                    "Your rank depends only on how many different cases you have closed. Hints, grades and "
                        + "badges never change it, and replaying a case never counts twice.\n\n"
                        + "ROOKIE  -  0 to 2 cases\n"
                        + "DETECTIVE  -  3 to 5 cases\n"
                        + "SENIOR DETECTIVE  -  6 to 8 cases\n"
                        + "SERGEANT  -  9 to 12 cases (highest rank)\n\n"
                        + "Each rank opens three case files at once, and all three stay open together.\n"
                        + "At Sergeant, closing all 12 case files completes your career."),
                new Entry("Achievements",
                    "FIRST CASE CLOSED  -  Complete your first case.\n"
                        + "FLAWLESS LOGIC  -  Solve one Detective Board with no wrong first placements.\n"
                        + "NO HINT NEEDED  -  Complete one case without revealing any hint.\n"
                        + "MASTER OF DEDUCTION  -  Solve five Detective Boards flawlessly.\n"
                        + "PERFECT INVESTIGATION  -  Earn an S grade in one case.\n"
                        + "UNBREAKABLE MIND  -  Earn an S grade in three consecutive completed cases.\n"
                        + "LEGENDARY DETECTIVE  -  Earn an S grade in all 12 cases."),
                new Entry("Unlock notices",
                    "Every unlocked achievement and every promotion shows a short notice in the top-right "
                        + "corner. Detective Board badges unlock the moment the board is solved; case badges "
                        + "appear on the ending screen (promotion first, then badges).")
            )),
        new Section("SAVE & SETTINGS", "SAVE, BACKUP & SETTINGS",
            "Your game is stored on this computer only - there is no login and no server.",
            List.of(
                new Entry("Automatic saving",
                    "Your progress, notebook, notes, career records and settings are saved automatically.\n\n"
                        + "Windows save file:  %APPDATA%\\BeyondJudgement\\beyond_judgement.db\n"
                        + "Mac / Linux:  ~/.beyond_judgement/beyond_judgement.db\n\n"
                        + "You can change the save folder with the JVM option -Dbj.data=SomeFolder."),
                new Entry("Automatic backups",
                    "At every start the game keeps the last two copies of your save in the backup folder next "
                        + "to the save file, named auto_last.db and auto_prev.db. If the career database cannot "
                        + "be read, the dashboard falls back to a mirrored copy (career_fallback.json) in the "
                        + "save folder."),
                new Entry("Export and import a backup",
                    "Settings > General > Backup your save:\n\n"
                        + "• Export  -  copies your whole save (progress, notebook, notes, career records, "
                        + "settings) to one .db file of your choice.\n"
                        + "• Import  -  loads a backup after checking the file first. Your current save is kept "
                        + "as backup/before_import.db, so nothing is lost."),
                new Entry("Start over (Delete progress)",
                    "Settings > General > Start over > Delete progress erases your detective, every solved "
                        + "case, your notebook, career records, ranks, badges and automatic backups, and "
                        + "restarts the game from the beginning.\n\n"
                        + "This cannot be undone. Export a backup first if you might want your progress back."),
                new Entry("Settings",
                    "GENERAL  -  Fullscreen on/off (same as F11), Backup your save, Start over.\n"
                        + "AUDIO  -  Master, Music and Effects volume sliders.\n"
                        + "LANGUAGE  -  Dialogue language: English, မြန်မာ (Burmese) or 日本語 (Japanese)."),
                new Entry("Profile",
                    "Click your detective ID slip in the top-right corner of the office to open the profile "
                        + "card. There you can change your name, use your rank portrait or upload your own "
                        + "photo, and see your rank and case progress.")
            ))
    );

    public static Pane create(Runnable onClose) {
        Pane box = new Pane();
        box.setId("help-panel");
        box.getStyleClass().add("panel");
        box.setPrefSize(1000, 560);
        box.setMinSize(1000, 560);
        box.setMaxSize(1000, 560);

        Label title = new Label("HELP");
        title.setFont(Fx.serif(32));
        title.setTextFill(Color.web("#f1e8cc"));
        title.setLayoutX(36);
        title.setLayoutY(16);

        Label sub = new Label("PLAYER GUIDE");
        sub.setFont(Fx.ui(FontWeight.BOLD, 15));
        sub.setTextFill(Color.web("#a89a76"));
        sub.setLayoutX(128);
        sub.setLayoutY(35);

        Button x = new Button("✕");
        x.setStyle("-fx-background-color: transparent; -fx-text-fill: #f1e8cc; -fx-font-size: 28px;");
        x.setFocusTraversable(false);
        Cursors.handButton(x);
        x.setLayoutX(940);
        x.setLayoutY(14);
        x.setOnAction(e -> { App.sfx("click"); onClose.run(); });

        VBox nav = new VBox(7);
        nav.setLayoutX(36);
        nav.setLayoutY(84);
        nav.setPrefWidth(200);

        Pane card = new Pane();
        card.setLayoutX(256);
        card.setLayoutY(84);
        card.setPrefSize(708, 396);
        card.setMinSize(708, 396);
        card.setMaxSize(708, 396);
        card.setStyle(paperStyle());

        ScrollPane scroll = new ScrollPane();
        scroll.getStyleClass().add("help-scroll");
        scroll.setFitToWidth(true);
        scroll.setPannable(true);
        scroll.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        scroll.setVbarPolicy(ScrollPane.ScrollBarPolicy.AS_NEEDED);
        scroll.setPrefSize(682, 370);
        scroll.setLayoutX(13);
        scroll.setLayoutY(13);
        card.getChildren().add(scroll);

        Label footnote = new Label("Pick a topic on the left. The illustrated HOW TO PLAY card is always here too.");
        footnote.setFont(Fx.ui(13));
        footnote.setTextFill(Color.web(MUTED));
        footnote.setWrapText(true);
        footnote.setMaxWidth(200);
        footnote.setLayoutX(38);
        footnote.setLayoutY(412);

        Button back = new Button("Back");
        back.getStyleClass().addAll("btn", "btn-red");
        back.setFocusTraversable(false);
        Cursors.handButton(back);
        back.setPrefWidth(180);
        back.setLayoutX(1000 - 36 - 180);
        back.setLayoutY(498);
        back.setOnAction(e -> { App.sfx("click"); onClose.run(); });

        int[] current = {0};
        Button[] sectionButtons = new Button[SECTIONS.size()];

        Runnable redraw = () -> {
            for (int i = 0; i < sectionButtons.length; i++) {
                sectionButtons[i].getStyleClass().remove("btn-on");
                if (i == current[0]) sectionButtons[i].getStyleClass().add("btn-on");
            }
            scroll.setContent(page(SECTIONS.get(current[0])));
            scroll.setVvalue(0);
        };

        // The original How To Play card, used unchanged and laid over the guide; its Back button returns here.
        final Pane[] howToCard = new Pane[1];
        Button howTo = navButton("HOW TO PLAY");
        howTo.setOnAction(e -> {
            App.sfx("click");
            Pane cover = HowToPlayPanel.create("Back", () -> box.getChildren().remove(howToCard[0]));
            howToCard[0] = cover;
            box.getChildren().add(cover);
        });
        nav.getChildren().add(howTo);

        for (int i = 0; i < SECTIONS.size(); i++) {
            final int idx = i;
            Button b = navButton(SECTIONS.get(i).label());
            b.setOnAction(e -> { App.sfx("click"); current[0] = idx; redraw.run(); });
            sectionButtons[i] = b;
            nav.getChildren().add(b);
        }

        box.getChildren().addAll(title, sub, x, nav, card, footnote, back);
        redraw.run();
        return box;
    }

    private static Button navButton(String text) {
        Button b = new Button(text);
        b.getStyleClass().add("btn");
        b.setStyle("-fx-font-size: 17px; -fx-padding: 4 12 4 12;");
        b.setPrefSize(200, 38);
        b.setMinSize(200, 38);
        b.setMaxSize(200, 38);
        b.setFocusTraversable(false);
        Cursors.handButton(b);
        return b;
    }

    private static String paperStyle() {
        return "-fx-background-color: " + PARCHMENT + "; -fx-border-color: #2a1f16; -fx-border-width: 3; "
            + "-fx-background-radius: 8; -fx-border-radius: 8; "
            + "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.6), 10, 0.2, 3, 4);";
    }

    /** One parchment page: red title, thin rule, optional italic intro, then heading + text entries. */
    private static VBox page(Section s) {
        VBox page = new VBox();
        page.setFillWidth(true);
        page.setPadding(new Insets(2, 14, 14, 8));
        page.setSpacing(0);

        Label heading = new Label(s.title);
        heading.setFont(Fx.ui(FontWeight.BOLD, 24));
        heading.setTextFill(Color.web(RED));
        heading.setWrapText(true);
        heading.setMaxWidth(640);

        Region rule = new Region();
        rule.setPrefHeight(2);
        rule.setMinHeight(2);
        rule.setMaxWidth(640);
        rule.setStyle("-fx-background-color: " + RULE + ";");
        VBox.setMargin(rule, new Insets(5, 0, 10, 0));

        page.getChildren().addAll(heading, rule);
        if (s.intro != null && !s.intro.isBlank()) {
            Label intro = new Label(s.intro);
            intro.setFont(Font.font(Fx.uiFamily(), FontPosture.ITALIC, 15.5));
            intro.setTextFill(Color.web("#4a3f2c"));
            intro.setWrapText(true);
            intro.setMaxWidth(640);
            intro.setLineSpacing(3);
            VBox.setMargin(intro, new Insets(0, 0, 12, 0));
            page.getChildren().add(intro);
        }
        for (Entry e : s.entries) {
            if (e.heading != null && !e.heading.isBlank()) {
                Label h = new Label(e.heading);
                h.setFont(Fx.ui(FontWeight.BOLD, 17));
                h.setTextFill(Color.web(INK));
                h.setWrapText(true);
                h.setMaxWidth(640);
                VBox.setMargin(h, new Insets(8, 0, 2, 0));
                page.getChildren().add(h);
            }
            if (e.body != null && !e.body.isBlank()) {
                Label b = new Label(e.body);
                b.setFont(Fx.ui(15.5));
                b.setTextFill(Color.web(INK_SOFT));
                b.setWrapText(true);
                b.setMaxWidth(640);
                b.setLineSpacing(3);
                VBox.setMargin(b, new Insets(0, 0, 4, 0));
                page.getChildren().add(b);
            }
        }
        return page;
    }
}
