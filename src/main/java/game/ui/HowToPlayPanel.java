package game.ui;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Pane;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;

/**
 * "How to play" card: four pixel-art panels (Look around, Collect and talk, Notebook, Deduce) and one button.
 * The pictures are ui/howto_1..4.png; the words are live text, so they can be edited.
 * Shown the first time a case is started, and always available from Settings (General tab).
 * Same size as the settings panel (1000 x 560), so it can also be laid over it.
 */
public final class HowToPlayPanel {
    private HowToPlayPanel() {}

    private static final String[][] STEPS = {
        {"1", "LOOK AROUND", "Click objects, people and doors to search a room.\n\nPress H to highlight everything you can click.\nBackspace takes you back."},
        {"2", "COLLECT & TALK", "Pick up evidence; it appears in the item bar at the top.\n\nTalk to everyone and ask every question.\nPress Space or Enter to continue a dialogue."},
        {"3", "NOTEBOOK", "Every clue and statement is saved in your Notebook (N).\n\nRead it again and compare what people said.\nStuck? Open the Hints with G."},
        {"4", "DEDUCE", "When your notebook is full, start the review.\n\nUse the Detective Board: drag the notes that prove each answer.\nIf the answer is wrong, think again and try other notes."}
    };
    private static final String PARCHMENT = "#f6e6c3";

    /** @param buttonText label of the one button ("Play" when it starts a case, "Back" from Settings) */
    public static Pane create(String buttonText, Runnable onDone) {
        Pane box = new Pane();
        box.getStyleClass().add("panel");
        box.setPrefSize(1000, 560);
        box.setMinSize(1000, 560);
        box.setMaxSize(1000, 560);

        Label title = new Label(UiText.of("HOW TO PLAY"));
        title.setFont(Fx.serif(32));
        title.setTextFill(Color.web("#f1e8cc"));
        title.setLayoutX(36);
        title.setLayoutY(18);

        HBox row = new HBox(12);
        row.setLayoutX(36);
        row.setLayoutY(72);
        for (int i = 0; i < STEPS.length; i++) row.getChildren().add(card(i + 1, STEPS[i][0], STEPS[i][1], STEPS[i][2]));

        Label keys = Fx.label("Esc  pause      N  notebook      G  hints      H  show clickable spots", 15, Color.web("#a89a76"));
        keys.setLayoutX(36);
        keys.setLayoutY(506);

        Button go = new Button(buttonText);
        go.getStyleClass().addAll("btn", "btn-red");
        go.setFocusTraversable(false);
        Cursors.handButton(go);
        go.setPrefWidth(180);
        go.setLayoutX(1000 - 36 - 180);
        go.setLayoutY(498);
        go.setOnAction(e -> { App.sfx("click"); onDone.run(); });
        Motion.tactile(go);
        Motion.interactive(go, 1.03, 0.97, 120, 170);

        box.getChildren().addAll(title, row, keys, go);
        return box;
    }

    /** One parchment card in the pixel-art style: big red number and heading on one row, the text, then the picture. */
    private static VBox card(int n, String number, String head, String text) {
        Label no = new Label(number);
        no.setStyle("-fx-font-family: 'Palatino Linotype'; -fx-font-weight: bold; -fx-font-size: 34px; -fx-text-fill: #a02020;");
        Label h = new Label(head);
        h.setStyle("-fx-font-family: 'Palatino Linotype'; -fx-font-weight: bold; -fx-font-size: 17px; -fx-text-fill: #1d1a14;");
        h.setMinHeight(Region.USE_PREF_SIZE);
        h.setMinWidth(Region.USE_PREF_SIZE);

        Label t = new Label(text);
        t.setStyle("-fx-font-family: 'Palatino Linotype'; -fx-font-size: 13px; -fx-text-fill: #3b3426;");
        t.setWrapText(true);
        t.setMaxWidth(202);
        t.setMinHeight(Region.USE_PREF_SIZE);

        Region grow = new Region();
        VBox.setVgrow(grow, javafx.scene.layout.Priority.ALWAYS);
        VBox c = new VBox(4, no, h, t, grow);
        if (Fx.exists("ui/howto_" + n + ".png")) {
            ImageView pic = new ImageView(Fx.img("ui/howto_" + n + ".png"));
            pic.setFitWidth(202);
            pic.setPreserveRatio(true);
            pic.setSmooth(false);                   // keep the pixels sharp
            c.getChildren().add(pic);
        }
        c.setAlignment(Pos.TOP_LEFT);
        c.setPadding(new Insets(10, 10, 10, 10));
        c.setPrefSize(222, 414);
        c.setMinSize(222, 414);
        c.setMaxSize(222, 414);
        c.setStyle("-fx-background-color: " + PARCHMENT + "; -fx-border-color: #2a1f16; -fx-border-width: 3; -fx-background-radius: 8; -fx-border-radius: 8; -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.6), 10, 0.2, 3, 4);");
        return c;
    }
}
