package game;

import javafx.application.Application;

import java.nio.file.Path;

/**
 * Test entry point for Case 07 only: skips the intro and the office and opens "The Price of a Lie" directly,
 * even while the case is switched off in cases.json. It uses its own save folder (case7-test-save/ in the
 * working directory), so your real save is never touched. The test run continues where you left off;
 * add the program argument  new  to start the case from the beginning.
 */
public final class Case7TestLauncher {
    public static void main(String[] args) {
        System.setProperty("bj.data", Path.of("case7-test-save").toAbsolutePath().toString());
        System.setProperty("bj.testCase", "case7");
        if (args.length > 0 && "new".equalsIgnoreCase(args[0])) System.setProperty("bj.testNew", "true");
        Application.launch(game.ui.App.class, args);
    }
}
