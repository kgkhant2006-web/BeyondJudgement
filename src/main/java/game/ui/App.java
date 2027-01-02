package game.ui;

import game.db.Db;
import game.db.SaveStore;
import game.engine.GameState;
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
    /** Generation token: stale transition callbacks from superseded shows are ignored. */
    private static int transitionSeq;
    /** The screen currently being faded to (or already shown). */
    private static Screen pending;
    private static boolean shuttingDown;

    // Short cinematic transition styles for the outer shell (gameplay keeps the plain fade).
    private static final int T_FADE = 0;
    private static final int T_ZOOM = 1;
    private static final int T_SLIDE_RIGHT = 2;
    private static final int T_SLIDE_LEFT = 3;
    private static final int T_DOC_OPEN = 4;

    @Override
    public void start(Stage primary) {
        stage = primary;
        Fx.loadFonts();
        AUDIO.preload("click", "page", "evidence", "error", "ding");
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
        final String testCase = System.getProperty("bj.testCase");
        if (testCase != null && !testCase.isBlank()) {
            // Case test launchers open their case directly, skipping intro/office and using their own save folder.
            BG.execute(() -> {
                Db.init();
                Platform.runLater(() -> openTestCase(testCase));
            });
        } else {
            BG.execute(Db::init);                   // open (or create) the local save file while the intro plays
            show(new IntroScreen(IntroScreen.GAME, App::enterGame));
        }
    }

    /** Direct entry used by the case test launchers ({@code -Dbj.testCase=case7}; {@code -Dbj.testNew=true} starts over). */
    private static void openTestCase(String caseId) {
        if (!Db.isReady()) { showDbError(Db.lastError()); return; }
        final Settings[] settings = new Settings[1];
        final String[] name = new String[1], avatar = new String[1];
        final boolean[] ageConfirmed = new boolean[1];
        final GameState[] loaded = new GameState[1];
        runOnBgAndWait(() -> {
            settings[0] = Settings.fromJson(SaveStore.getSettings(Session.pid));
            name[0] = SaveStore.getName(Session.pid);
            avatar[0] = SaveStore.getAvatar(Session.pid);
            ageConfirmed[0] = SaveStore.isAgeConfirmed(Session.pid);
            boolean fresh = "true".equalsIgnoreCase(System.getProperty("bj.testNew"));
            SaveStore.Progress progress = fresh ? null : SaveStore.load(Session.pid, caseId);
            GameState state = progress == null || !progress.hasSave() ? null : GameState.tryFromJson(progress.saveJson);
            if (state != null && state.flags.contains("case_done")) state = null;
            if (state == null) SaveStore.clear(Session.pid, caseId);
            loaded[0] = state;
        });
        Session.settings = settings[0];
        Session.name = name[0];
        Session.avatar = avatar[0];
        Session.ageConfirmed = ageConfirmed[0];
        applySettings();
        if (loaded[0] != null) show(new GameScreen(caseId, loaded[0], true));
        else show(new GameScreen(caseId, new GameState(), false));
    }

    public static void show(Screen s) {
        if (s == null) return;
        // Ignore a repeated show for the same screen that is already entered or already on its way in.
        if (s == current && (s == entered || s == pending)) return;
        current = s;
        // Short fade-out of the old screen, swap, then a style-matched fade-in of the new one.
        if (veil == null) {
            transitionSeq++;
            pending = null;
            if (veilAnim != null) { veilAnim.stop(); veilAnim = null; }
            swapIn(s);
            return;
        }
        final int kind = transitionFor(entered, s);
        if (stage != null && entered != null) App.sfx("page");
        if (veilAnim != null) veilAnim.stop();
        final int seq = ++transitionSeq;
        pending = s;
        veil.setMouseTransparent(false);            // no clicks mid-transition
        Timeline t = new Timeline(
                new KeyFrame(Duration.millis(150), new KeyValue(veil.opacityProperty(), 1, Interpolator.EASE_IN)),
                new KeyFrame(Duration.millis(150), e -> {
                    if (seq != transitionSeq || pending != s) return;
                    pending = null;
                    swapIn(s, seq, kind);
                }));
        veilAnim = t;
        t.play();
    }

    /** Chooses a short, consistent outer-screen transition from the old screen to the new one. */
    private static int transitionFor(Screen from, Screen to) {
        if (to instanceof CaseScreen) return T_ZOOM;
        if (to instanceof AchievementDashboardScreen) return T_SLIDE_RIGHT;
        if (from instanceof AchievementDashboardScreen && to instanceof OfficeScreen) return T_SLIDE_LEFT;
        if (from instanceof CaseScreen && to instanceof OfficeScreen) return T_ZOOM;
        if (from instanceof NameScreen && to instanceof OfficeScreen) return T_DOC_OPEN;
        if (to instanceof OfficeScreen && !(from instanceof GameScreen) && !(from instanceof EndingScreen)) return T_FADE;
        return T_FADE;
    }

    /** Puts the screen in the view behind the black veil, then lets the veil fade away. */
    private static void swapIn(Screen s) {
        swapIn(s, transitionSeq, T_FADE);
    }

    private static void swapIn(Screen s, int seq, int kind) {
        if (entered != null) {
            entered.leave();
            entered.cleanupModals();
        }
        entered = s;
        view.getChildren().setAll(s);
        // Reset transforms so every screen starts from its real geometry.
        s.setOpacity(1);
        s.setScaleX(1);
        s.setScaleY(1);
        s.setTranslateX(0);
        s.setTranslateY(0);
        if (veil == null) return;
        if (veilAnim != null) veilAnim.stop();
        veil.setMouseTransparent(false);            // keep input locked until the transition finishes

        double inMs = 260;
        Timeline in;
        if (kind == T_ZOOM) {
            s.setScaleX(0.972);
            s.setScaleY(0.972);
            in = new Timeline(
                    new KeyFrame(Duration.millis(300),
                            new KeyValue(s.scaleXProperty(), 1, Interpolator.EASE_OUT),
                            new KeyValue(s.scaleYProperty(), 1, Interpolator.EASE_OUT)),
                    new KeyFrame(Duration.millis(260),
                            new KeyValue(veil.opacityProperty(), 0, Interpolator.EASE_OUT)));
        } else if (kind == T_SLIDE_RIGHT || kind == T_SLIDE_LEFT) {
            double dx = kind == T_SLIDE_RIGHT ? 38 : -38;
            s.setTranslateX(dx);
            s.setOpacity(0.78);
            in = new Timeline(
                    new KeyFrame(Duration.millis(310),
                            new KeyValue(s.translateXProperty(), 0, Interpolator.EASE_OUT),
                            new KeyValue(s.opacityProperty(), 1, Interpolator.EASE_OUT)),
                    new KeyFrame(Duration.millis(230),
                            new KeyValue(veil.opacityProperty(), 0, Interpolator.EASE_OUT)));
        } else if (kind == T_DOC_OPEN) {
            s.setScaleX(0.992);
            s.setScaleY(0.955);
            s.setTranslateY(12);
            in = new Timeline(
                    new KeyFrame(Duration.millis(320),
                            new KeyValue(s.scaleXProperty(), 1, Interpolator.EASE_OUT),
                            new KeyValue(s.scaleYProperty(), 1, Interpolator.EASE_OUT),
                            new KeyValue(s.translateYProperty(), 0, Interpolator.EASE_OUT)),
                    new KeyFrame(Duration.millis(250),
                            new KeyValue(veil.opacityProperty(), 0, Interpolator.EASE_OUT)));
        } else {
            in = new Timeline(new KeyFrame(Duration.millis(240),
                    new KeyValue(veil.opacityProperty(), 0, Interpolator.EASE_OUT)));
        }
        in.setOnFinished(e -> {
            if (seq == transitionSeq) veil.setMouseTransparent(true);
            if (veilAnim == in) veilAnim = null;
        });
        veilAnim = in;
        in.play();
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
        BG.execute(App::enterGameOnBg);
    }

    /** Must run on the background executor. Waits for the database and reports a save-file failure instead of entering a broken game. */
    private static void enterGameOnBg() {
        if (!Db.isReady()) Db.init();
        if (!Db.isReady()) {
            final String err = Db.lastError();
            Platform.runLater(() -> showDbError(err));
            return;
        }
        Settings loaded = Settings.fromJson(SaveStore.getSettings(Session.pid));
        String saved = SaveStore.getName(Session.pid);
        String savedAvatar = SaveStore.getAvatar(Session.pid);
        boolean ageConfirmed = SaveStore.isAgeConfirmed(Session.pid);
        Platform.runLater(() -> {
            Session.settings = loaded;
            Session.name = saved;
            Session.avatar = savedAvatar;
            Session.ageConfirmed = ageConfirmed;
            PlayerAvatar.rememberLatest(savedAvatar);
            applySettings();
            // first start (no name or no age confirmation yet): ask once before entering the office
            if (saved.isBlank() || !ageConfirmed) show(new NameScreen(() -> show(new OfficeScreen())));
            else show(new OfficeScreen());
        });
    }

    private static String dbMessage(String my, String en, String ja) {
        String l = Fx.lang();
        return "my".equals(l) ? my : "ja".equals(l) ? ja : en;
    }

    private static void showDbError(String error) {
        javafx.scene.control.Alert alert = new javafx.scene.control.Alert(javafx.scene.control.Alert.AlertType.ERROR);
        alert.setTitle("Beyond Judgement");
        alert.setHeaderText(dbMessage("သိမ်းဆည်းဖိုင် ဖွင့်၍မရပါ။", "The save file could not be opened.", "セーブファイルを開けませんでした。"));
        alert.setContentText(error == null || error.isBlank() ? "?" : error);
        javafx.scene.control.ButtonType retry = new javafx.scene.control.ButtonType(
                dbMessage("ထပ်ကြိုးစားရန်", "Retry", "再試行"));
        javafx.scene.control.ButtonType quit = new javafx.scene.control.ButtonType(
                dbMessage("ထွက်ရန်", "Exit", "終了"), javafx.scene.control.ButtonBar.ButtonData.CANCEL_CLOSE);
        alert.getButtonTypes().setAll(retry, quit);
        java.util.Optional<javafx.scene.control.ButtonType> choice = alert.showAndWait();
        if (choice.isPresent() && choice.get() == retry) enterGame();
        else exit();
    }

    /** Called after a backup was imported: read everything again and return to the office. */
    public static void reloadAfterImport() {
        BG.execute(() -> { Db.init(); enterGameOnBg(); });
    }

    /** Called after the whole save was deleted: build an empty save and play the game from the very beginning. */
    public static void startFresh() {
        Session.settings = new Settings();
        Session.name = "";
        Session.avatar = "";
        Session.ageConfirmed = false;
        BG.execute(() -> {
            Db.init();
            if (!Db.isReady()) {
                final String err = Db.lastError();
                Platform.runLater(() -> showDbError(err));
                return;
            }
            Platform.runLater(() -> {
                applySettings();
                show(new IntroScreen(IntroScreen.GAME, App::enterGame));
            });
        });
    }

    /**
     * Runs a background task and waits for it to finish when called from the FX thread. All jobs are
     * submitted to the single background executor, so database writes keep their original order.
     * If already on the background thread (or the executor is shutting down) the job runs inline.
     */
    public static void runOnBgAndWait(Runnable job) {
        if (job == null) return;
        if ("bj-background".equals(Thread.currentThread().getName())) { job.run(); return; }
        try {
            BG.submit(job).get(8, java.util.concurrent.TimeUnit.SECONDS);
        } catch (java.util.concurrent.RejectedExecutionException e) {
            job.run();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        } catch (Exception e) {
            System.err.println("[DB] background task failed: " + e.getMessage());
        }
    }

    public static Stage stage() { return stage; }

    public static void exit() { shutdown(); Platform.exit(); }

    private static void shutdown() {
        if (shuttingDown) return;
        shuttingDown = true;
        // Give the current screen a chance to flush progress (GameScreen.leave() saves immediately).
        if (entered != null) {
            try { entered.leave(); } catch (RuntimeException e) { System.err.println("[App] leave failed: " + e.getMessage()); }
            try { entered.cleanupModals(); } catch (RuntimeException ignored) { }
        }
        AUDIO.shutdown();
        BG.shutdown();
        try { BG.awaitTermination(3, java.util.concurrent.TimeUnit.SECONDS); } catch (InterruptedException ignored) { }
    }

    public static void main(String[] args) { launch(args); }
}
