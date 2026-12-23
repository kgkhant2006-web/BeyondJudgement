package game;

import javafx.application.Application;

/** Plain main class (JavaFX apps started from a class that extends Application can fail on some setups). */
public final class Launcher {
    public static void main(String[] args) { Application.launch(game.ui.App.class, args); }
}
