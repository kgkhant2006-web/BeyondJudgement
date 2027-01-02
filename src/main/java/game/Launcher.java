package game;

import javafx.application.Application;

import java.io.File;
import java.net.URISyntaxException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

/** Plain main class (JavaFX apps started from a class that extends Application can fail on some setups). */
public final class Launcher {
    public static void main(String[] args) {
        // IntelliJ's incremental build can clean target/classes and forget to copy resources (ui.css, story, chars,
        // images). If that happens while running from source, relaunch once with src/main/resources on the classpath.
        if (Launcher.class.getResource("/ui.css") == null) {
            Path resources = devResourcesDir();
            if (resources != null) {
                int code = relaunch(resources, args);
                System.exit(code);
            }
        }
        Application.launch(game.ui.App.class, args);
    }

    private static Path devResourcesDir() {
        List<Path> candidates = new ArrayList<>();
        String projectDir = System.getProperty("idea.directory");
        if (projectDir != null) candidates.add(Path.of(projectDir, "src", "main", "resources"));
        try {
            Path classes = Path.of(Launcher.class.getProtectionDomain().getCodeSource().getLocation().toURI());
            Path root = classes.getParent() == null ? null : classes.getParent().getParent();
            if (root != null) candidates.add(root.resolve("src").resolve("main").resolve("resources"));
        } catch (URISyntaxException | RuntimeException ignored) {
            // Not running from a directory (e.g. a jar): the jar already carries its resources.
        }
        candidates.add(Path.of("src", "main", "resources"));
        for (Path dir : candidates) {
            if (Files.isRegularFile(dir.resolve("ui.css"))) return dir.toAbsolutePath().normalize();
        }
        return null;
    }

    private static int relaunch(Path resources, String[] args) {
        List<String> cmd = new ArrayList<>();
        Path java = Path.of(System.getProperty("java.home"), "bin", "java");
        cmd.add(Files.isExecutable(java) ? java.toString() : "java");
        String data = System.getProperty("bj.data");
        if (data != null) cmd.add("-Dbj.data=" + data);
        cmd.add("-cp");
        cmd.add(resources + File.pathSeparator + System.getProperty("java.class.path"));
        cmd.add("game.Launcher");
        for (String arg : args) cmd.add(arg);
        try {
            Process p = new ProcessBuilder(cmd).inheritIO().start();
            return p.waitFor();
        } catch (Exception e) {
            System.err.println("[Launcher] Could not relaunch with development resources: " + e);
            return 1;
        }
    }
}
