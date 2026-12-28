package game.ui;

import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.Pane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;

/** Pause menu: Resume / Restart / Settings / Main Menu / Quit. Dark panel with card buttons. */
public final class PausePanel {
    private PausePanel() {}

    public static Pane create(Runnable resume, Runnable restart, Runnable settings, Runnable menu, Runnable quit) {
        Label title = new Label(UiText.of("PAUSED"));
        title.setFont(Fx.serif(46));
        title.setTextFill(Color.web("#f1e8cc"));
        Label line = new Label("\u2500\u2500\u2500\u2500  \u25C6  \u2500\u2500\u2500\u2500");
        line.setTextFill(Color.web("#a89a76"));
        VBox box = new VBox(12, title, line,
                wide(Fx.menuItem(UiText.of("RESUME"), resume)), wide(Fx.menuItem(UiText.of("RESTART CASE"), restart)), wide(Fx.menuItem(UiText.of("SETTINGS"), settings)),
                wide(Fx.menuItem(UiText.of("MAIN MENU"), menu)), wide(Fx.menuItem(UiText.of("QUIT GAME"), quit)));
        box.setAlignment(Pos.CENTER);
        box.setPrefSize(480, 560);
        box.setMinSize(480, 560);
        box.setMaxSize(480, 560);
        box.getStyleClass().add("panel");
        box.setStyle("-fx-padding: 26 40 26 40;");
        Label keys = Fx.label("Esc  resume", 13, Color.web("#8a7b50"));
        box.getChildren().add(keys);
        return box;
    }

    private static Button wide(Button b) {
        b.setPrefWidth(380);
        b.setAlignment(Pos.CENTER);
        return b;
    }
}
