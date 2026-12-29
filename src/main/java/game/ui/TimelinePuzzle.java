package game.ui;

import game.engine.GameState;
import game.engine.Story;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.image.ImageView;
import javafx.scene.layout.Pane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.text.TextAlignment;

import java.util.function.Consumer;

/** Case 4-6 timeline: put each clue card under the time it belongs to. */
public final class TimelinePuzzle extends Pane {
    private static final String[] TIMES = {"8:50 PM", "9:12 PM", "9:15 PM", "about 9:20", "9:25 PM", "by 9:40 PM"};
    private static final String[][] CLUES = {
            {"Tea shop receipt: tea for two", "items/EV_07_Receipt.png"},
            {"CCTV: a man comes in", "items/EV_05_CCTV_Photograph.png"},
            {"Torn note: the meeting", "items/EV_08_Torn_Note.png"},
            {"Neighbour: voices rise", "chars/c4_face_than.png"},
            {"Watch: the fall", "items/EV_02_Broken_Watch.png"},
            {"Medical report: latest time of death", "items/EV_06_Medical_Report.png"}
    };
    private static final int[] TRAY = {4, 1, 5, 0, 3, 2};
    private static final String[] TIMES_5 = {"5:00 PM", "6:40 PM", "7:35 PM", "8:00 PM", "8:25 PM", "8:42 PM"};
    private static final String[][] CLUES_5 = {
            {"Seal 0418: the frame is sealed", "items/C5_EV_02_Broken_Seal.png"},
            {"Register: the collector goes home", "items/C5_EV_03_Visitor_Register.png"},
            {"Receipt: a small parcel leaves", "items/C5_EV_06_Repair_Receipt.png"},
            {"Guard's round: painting on the wall", "chars/c5_face_guard.png"},
            {"Inventory: F7 is added", "items/C5_EV_05_Inventory_Record.png"},
            {"CCTV: the curator leaves", "items/C5_EV_04_CCTV_Photo.png"}
    };
    private static final String[] TIMES_6 = {"4:00 PM", "4:55 PM", "6:00 PM", "7:30 PM", "7:41 PM", "9:10 PM"};
    private static final String[][] CLUES_6 = {
            {"Register: the secretary arrives", "items/C6_EV_04_Visitor_Register.png"},
            {"Register: Ko Nay Lin signs in", "chars/c6_face_naylin.png"},
            {"Schedule: the speeches", "items/C6_EV_03_Event_Schedule.png"},
            {"Note: reading the house papers", "items/C6_EV_06_Appointment_Note.png"},
            {"Original photograph: three people", "items/C6_EV_05_Original_Photo_Record.png"},
            {"Register: Ko Nay Lin leaves", "items/C6_EV_04_Visitor_Register.png"}
    };

    private final String[] times;
    private final String[][] clues;
    private final int[] tray;
    private final String solvedText;
    private final Consumer<Boolean> finish;
    private final int[] inSlot = {-1, -1, -1, -1, -1, -1};
    private final boolean[] locked = new boolean[6];
    private int picked = -1;
    private boolean done;
    private final Pane board = new Pane();
    private final Label message = new Label();

    public TimelinePuzzle(Consumer<Boolean> finish, Story story, GameState st, Runnable onHintProgress, String caseId) {
        this.finish = finish;
        boolean five = "case5".equals(caseId);
        boolean six = "case6".equals(caseId);
        // A story file may bring its own cards (case 7); cases 4-6 use the tables above.
        Story.Puzzle data = story == null || story.puzzles == null ? null : story.puzzles.get("timeline");
        if (data != null && data.cards != null) {
            String lang = Fx.lang();
            times = new String[data.cards.size()];
            clues = new String[data.cards.size()][];
            for (int i = 0; i < times.length; i++) {
                Story.Card c = data.cards.get(i);
                times[i] = c.time;
                clues[i] = new String[]{c.text.get(lang), c.img};
            }
            tray = data.tray;
            solvedText = data.solved.get(lang);
        } else {
            times = six ? TIMES_6 : five ? TIMES_5 : TIMES;
            clues = six ? CLUES_6 : five ? CLUES_5 : CLUES;
            tray = TRAY;
            solvedText = five || six ? "Every clue agrees. The evening makes sense." : "Every clue agrees. The night makes sense.";
        }
        String titleText = data != null && data.cards != null ? data.title.get(Fx.lang())
                : five || six ? "THE EVENING IN ORDER" : "THE NIGHT IN ORDER";
        String helpText = data != null && data.cards != null ? data.help.get(Fx.lang())
                : "Click a clue, then click its time. Click a placed clue to take it back.";
        setPrefSize(1280, 720);
        setStyle("-fx-background-color: rgba(0,0,0,0.94);");
        setOnMouseClicked(e -> e.consume());
        Label title = centred(titleText, 30, "#e6dfd0", 62);
        Label help = centred(helpText, 17, "#c9bc9c", 108);
        message.setFont(Fx.serif(20));
        message.setPrefWidth(1280);
        message.setAlignment(Pos.CENTER);
        message.setLayoutY(620);
        Button check = Fx.button("Check the order", this::check);
        check.setPrefWidth(220);
        check.setLayoutX(530);
        check.setLayoutY(660);
        Button close = Fx.button("Close", () -> finish.accept(false));
        close.setLayoutX(1150);
        close.setLayoutY(20);
        close.setPrefHeight(34);
        getChildren().addAll(title, help, board, message, check, close);
        if (story != null && st != null) {
            Button hints = HintPanel.embeddedButton(this, "puzzle_timeline", caseId, story, st, onHintProgress);
            hints.setPrefWidth(120);
            hints.setPrefHeight(34);
            hints.setLayoutX(1015);
            hints.setLayoutY(20);
            getChildren().add(hints);
        }
        render();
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

    public void pick(int clue) {
        if (done) return;
        picked = picked == clue ? -1 : clue;
        message.setText("");
        render();
    }

    public void slot(int slot) {
        if (done || locked[slot]) return;
        if (picked < 0) {
            inSlot[slot] = -1;
        } else {
            for (int i = 0; i < 6; i++) if (inSlot[i] == picked) inSlot[i] = -1;
            inSlot[slot] = picked;
            picked = -1;
        }
        App.sfx("click");
        message.setText("");
        render();
    }

    public void check() {
        if (done) return;
        for (int c : inSlot) {
            if (c < 0) {
                say("Every time needs a clue first.", "#e0c06a");
                return;
            }
        }
        int right = 0;
        for (int i = 0; i < 6; i++) {
            if (inSlot[i] == i) {
                locked[i] = true;
                right++;
            } else {
                inSlot[i] = -1;
            }
        }
        picked = -1;
        render();
        if (right < 6) {
            App.sfx("error");
            say(right + " of 6 are in the right place. The others do not fit there.", "#e05a5a");
        } else {
            done = true;
            App.sfx("evidence");
            say(solvedText, "#8fd08a");
            getChildren().stream()
                    .filter(n -> n instanceof Button b && "Check the order".equals(b.getText()))
                    .findFirst()
                    .ifPresent(n -> {
                        Button b = (Button) n;
                        b.setText("Continue");
                        b.setOnAction(e -> {
                            App.sfx("click");
                            finish.accept(true);
                        });
                    });
        }
    }

    public boolean solved() { return done; }

    private void say(String text, String color) {
        message.setText(text);
        message.setTextFill(Color.web(color));
    }

    private void render() {
        board.getChildren().clear();
        for (int i = 0; i < 6; i++) {
            double x = 60 + i * 196;
            Label time = new Label(times[i]);
            time.setFont(Fx.serif(22));
            time.setTextFill(Color.web("#ffd166"));
            time.setPrefWidth(180);
            time.setAlignment(Pos.CENTER);
            time.setLayoutX(x);
            time.setLayoutY(150);
            Pane p = inSlot[i] < 0 ? empty() : card(inSlot[i], locked[i] ? "#8fd08a" : "#c9a24a");
            p.setLayoutX(x);
            p.setLayoutY(188);
            final int slotIndex = i;
            p.setOnMouseClicked(e -> { slot(slotIndex); e.consume(); });
            Cursors.hand(p);
            board.getChildren().addAll(time, p);
        }
        for (int pos = 0; pos < 6; pos++) {
            int clue = tray[pos];
            boolean used = false;
            for (int c : inSlot) used |= c == clue;
            if (!used) {
                Pane p = card(clue, picked == clue ? "#ffffff" : "#6b5a40");
                p.setLayoutX(60 + pos * 196);
                p.setLayoutY(415);
                p.setOnMouseClicked(e -> { App.sfx("click"); pick(clue); e.consume(); });
                Cursors.hand(p);
                board.getChildren().add(p);
            }
        }
    }

    private static Pane empty() {
        Pane p = new Pane();
        p.setPrefSize(180, 195);
        p.setStyle("-fx-background-color: rgba(255,255,255,0.04); -fx-border-color: rgba(255,255,255,0.4); -fx-border-style: dashed; -fx-border-width: 2; -fx-border-radius: 8;");
        return p;
    }

    private Pane card(int clue, String border) {
        ImageView v = new ImageView(Fx.img(clues[clue][1]));
        v.setPreserveRatio(true);
        v.setFitWidth(120);
        v.setFitHeight(120);
        Label text = new Label(clues[clue][0]);
        text.setFont(Fx.serif(15));
        text.setTextFill(Color.web("#f1e8cc"));
        text.setWrapText(true);
        text.setMaxWidth(164);
        text.setMinHeight(44);
        text.setTextAlignment(TextAlignment.CENTER);
        text.setAlignment(Pos.CENTER);
        VBox box = new VBox(8, v, text);
        box.setAlignment(Pos.CENTER);
        box.setPrefSize(180, 195);
        box.setStyle("-fx-background-color: rgba(30,23,17,0.98); -fx-border-color: " + border + "; -fx-border-width: 2; -fx-background-radius: 8; -fx-border-radius: 8;");
        return new Pane(box);
    }
}
