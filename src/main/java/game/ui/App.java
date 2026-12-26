package game.ui;

import game.db.Db;
import game.db.SaveStore;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.animation.Interpolator;
import javafx.animation.KeyFrame;
import javafx.animation.KeyValue;
import javafx.animation.Timeline;
import javafx.scene.Group;
import javafx.scene.Scene;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.layout.Pane;
import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;
import javafx.stage.Stage;
import javafx.util.Duration;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/** The window. Every screen is built for 1280x720 and scaled to fit (black bars keep the 16:9 shape). */
public final class App extends Application {
    public static final double W = 1280, H = 720;
    /** One background thread for all database work, so the game never freezes on a slow query. */
    public static final ExecutorService BG = Executors.newSingleThreadExecutor(r -> {
        Thread t = new Thread(r, "bj-background");
        t.setDaemon(true);
        return t;
    });
    public static final Audio AUDIO = new Audio();

    private static Stage stage;
    private static Pane view;
    private static Screen current;
    /** The screen actually placed in the view (leave() is only called on this one). */
    private static Screen entered;
    /** Full-window black veil used for a short fade-out/fade-in between screens. */
    private static Pane veil;
    private static Timeline veilAnim;

    @Override
    public void start(Stage primary) {
        stage = primary;
        Fx.loadFonts();
        view = new Pane();
        view.setPrefSize(W, H);
        view.setMinSize(W, H);
        view.setMaxSize(W, H);
        // Cut everything outside the 1280x720 screen. Without this, a glow or picture that sticks out of the top
        // (like the ceiling light in the office) makes the Group bigger, and the whole screen is pushed down.
        view.setClip(new javafx.scene.shape.Rectangle(W, H));
        StackPane shell = new StackPane(new Group(view));
        shell.setStyle("-fx-background-color: black;");
        // Soft dip-to-black between screens: a short fade-out/fade-in everywhere the player goes.
        veil = new Pane();
        veil.setStyle("-fx-background-color: black;");
        veil.setOpacity(0);
        veil.setMouseTransparent(true);
        shell.getChildren().add(veil);
        Scene scene = new Scene(shell, 1280, 720, Color.BLACK);
        scene.setCursor(Cursors.arrow());
        scene.getStylesheets().add(App.class.getResource("/ui.css").toExternalForm());
        Runnable fit = () -> {
            double s = Math.min(shell.getWidth() / W, shell.getHeight() / H);
            if (s > 0) { view.setScaleX(s); view.setScaleY(s); }
        };
        shell.widthProperty().addListener((o, a, b) -> fit.run());
        shell.heightProperty().addListener((o, a, b) -> fit.run());
        scene.addEventFilter(KeyEvent.KEY_PRESSED, e -> {
            if (e.getCode() == KeyCode.F11) { setFullscreen(!stage.isFullScreen()); Session.settings.full = stage.isFullScreen(); e.consume(); return; }
            if (current != null) current.key(e);
        });
        stage.setTitle("Beyond Judgement - The Whisper Path");
        // Window and taskbar icon: several sizes so Windows can pick a crisp one.
        for (int size : new int[]{16, 24, 32, 48, 64, 128, 256}) {
            String icon = "img/icon-" + size + ".png";
            if (Fx.exists(icon)) stage.getIcons().add(Fx.img(icon));
        }
        stage.setScene(scene);
        stage.setMinWidth(640);
        stage.setMinHeight(360);
        stage.setFullScreenExitHint("");
        stage.setOnCloseRequest(e -> shutdown());
        stage.show();
        fit.run();
        BG.execute(Db::init);                       // open (or create) the local save file while the intro plays
        String testCase = System.getProperty("bj.testCase");     // set only by a test launcher (Case4TestLauncher)
        if (testCase != null) openTestCase(testCase);
        else show(new IntroScreen(IntroScreen.GAME, App::enterGame));
    }

    /** Opens one case straight away, continuing the test save unless a new run was asked for. */
    private static void openTestCase(String caseId) {
        BG.execute(() -> {
            if (Boolean.getBoolean("bj.testNew")) SaveStore.clear(Session.pid, caseId);
            SaveStore.Progress saved = SaveStore.load(Session.pid, caseId);
            Settings loaded = Settings.fromJson(SaveStore.getSettings(Session.pid));
            Platform.runLater(() -> {
                Session.settings = loaded;
                applySettings();
                game.engine.GameState st = saved.saveJson == null ? null : game.engine.GameState.fromJson(saved.saveJson);
                boolean resume = st != null && !st.flags.contains("case_done");
                show(new GameScreen(caseId, resume ? st : new game.engine.GameState(), resume));
            });
        });
    }

    public static void show(Screen s) {
        current = s;
        // Short fade-out of the old screen to black, swap, then fade-in of the new one (~0.4s total).
        if (veil == null) { swapIn(s); return; }
        if (veilAnim != null) veilAnim.stop();
        veil.setMouseTransparent(false);            // no clicks mid-transition
        veilAnim = new Timeline(
                new KeyFrame(Duration.millis(150), new KeyValue(veil.opacityProperty(), 1, Interpolator.EASE_IN)),
                new KeyFrame(Duration.millis(150), e -> swapIn(s)));
        veilAnim.play();
    }

    /** Puts the screen in the view behind the black veil, then lets the veil fade away. */
    private static void swapIn(Screen s) {
        if (entered != null) entered.leave();
        entered = s;
        view.getChildren().setAll(s);
        // No scale/fade entrance: the box must appear at its full size immediately.
        s.setOpacity(1);
        s.setScaleX(1);
        s.setScaleY(1);
        if (veil == null) return;
        if (veilAnim != null) veilAnim.stop();
        veil.setMouseTransparent(true);
        veilAnim = new Timeline(new KeyFrame(Duration.millis(240),
                new KeyValue(veil.opacityProperty(), 0, Interpolator.EASE_OUT)));
        veilAnim.play();
    }

    public static Screen current() { return current; }

    public static void setFullscreen(boolean on) { stage.setFullScreen(on); }

    public static void sfx(String name) { AUDIO.sfx(name); }

    /** Apply volume + fullscreen from Session.settings. */
    public static void applySettings() {
        Settings s = Session.settings;
        AUDIO.setVolumes(s.master / 100.0, s.music / 100.0, s.sfx / 100.0);
        if (stage != null && stage.isFullScreen() != s.full) stage.setFullScreen(s.full);
    }

    public static void saveSettings() {
        final String json = Session.settings.toJson();
        BG.execute(() -> SaveStore.setSettings(Session.pid, json));
    }

    /** After the intro: load the saved settings, name and avatar. A new player registers a name first; then comes the office (no login). */
    public static void enterGame() {
        BG.execute(() -> {
            Settings loaded = Settings.fromJson(SaveStore.getSettings(Session.pid));
            String saved = SaveStore.getName(Session.pid);
            String savedAvatar = SaveStore.getAvatar(Session.pid);
            Platform.runLater(() -> {
                Session.settings = loaded;
                Session.name = saved;
                Session.avatar = savedAvatar;
                PlayerAvatar.rememberLatest(savedAvatar);
                applySettings();
                // first start (no name saved yet): ask for it once, then go to the office
                if (saved.isBlank()) show(new NameScreen(() -> show(new OfficeScreen())));
                else show(new OfficeScreen());
            });
        });
    }

    /** Called after a backup was imported: read everything again and return to the office. */
    public static void reloadAfterImport() {
        BG.execute(() -> { Db.init(); enterGame(); });
    }

    /** Called after the whole save was deleted: build an empty save and play the game from the very beginning. */
    public static void startFresh() {
        Session.settings = new Settings();
        Session.name = "";
        Session.avatar = "";
        BG.execute(() -> {
            Db.init();
            Platform.runLater(() -> {
                applySettings();
                show(new IntroScreen(IntroScreen.GAME, App::enterGame));
            });
        });
    }

    public static Stage stage() { return stage; }

    public static void exit() { shutdown(); Platform.exit(); }

    private static void shutdown() {
        AUDIO.shutdown();
        BG.shutdown();
        try { BG.awaitTermination(3, java.util.concurrent.TimeUnit.SECONDS); } catch (InterruptedException ignored) { }
    }

    public static void main(String[] args) { launch(args); }
}
