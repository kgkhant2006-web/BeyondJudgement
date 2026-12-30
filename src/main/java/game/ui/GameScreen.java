package game.ui;

import game.content.CaseDefinition;
import game.content.CaseRegistry;
import game.db.SaveStore;
import game.engine.GameState;
import game.engine.Runner;
import game.engine.Story;
import game.engine.Ui;
import javafx.animation.*;
import javafx.application.Platform;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.effect.ColorAdjust;
import javafx.scene.effect.DropShadow;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.image.PixelWriter;
import javafx.scene.image.WritableImage;
import javafx.scene.input.Clipboard;
import javafx.scene.input.ClipboardContent;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.input.MouseEvent;
import javafx.geometry.Rectangle2D;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Pane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.*;
import java.util.Random;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Rectangle;
import javafx.util.Duration;

import java.io.InputStream;
import java.text.BreakIterator;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.Map;
import java.util.List;
import java.util.Set;
import java.util.function.Consumer;
import java.util.function.IntConsumer;

/**
 * The playable case. Implements the engine's Ui: the engine says WHAT happens, this class decides how it looks.
 * Layers (bottom to top): background, objects, HUD + inventory, editor, dialogue/menu/choice, viewer/puzzle, toast.
 */
public final class GameScreen extends Screen implements Ui {
    private final CaseDefinition caseDef;
    private final String caseId;
    private final boolean case1;
    private final Case1Ambience case1Ambience;
    private boolean pixel;            // Case 3: black-and-white pixel boxes
    private final Story STORY;

    private final GameState st;
    private final Runner runner;
    private final boolean resume;

    private final ImageView bg = new ImageView();
    private final Rectangle dim = new Rectangle(App.W, App.H, Color.rgb(0, 0, 0, 0.55));
    private final Pane objLayer = new Pane();
    private final Pane stage = new Pane();         // big characters during dialogue
    private final Pane hud = new Pane();
    private final HBox invBar = new HBox(8);         // item bar: horizontal, top centre
    private final Pane edgeLayer = new Pane();       // left-edge "Leave" strip for rooms without a door
    private final CaseWeather weather = new CaseWeather(App.W, App.H);
    private final Case2Rain case2Rain = new Case2Rain(App.W, App.H);
    private final Pane fxBase = new Pane();          // vignette + film grain
    private final Pane fxTop = new Pane();           // elevator + jump scares
    private final Pane clueFx = new Pane();          // Case 1 click rings
    private final Set<String> knownBar = new LinkedHashSet<>();
    private Timeline badgePulse;
    private boolean invSeeded, hudSeeded;
    private int lastUnread = -1;
    private final List<Animation> fxTimers = new ArrayList<>();
    private final Random rnd = new Random();
    private String bgPath = "";
    private Label locLabel;
    private ImageView faceView;
    private Rectangle faceFrame;
    private Label arrow;
    private static final String GOLD = "#d9a441", GOLD_LT = "#f1d28a";
    private static final String PANEL = "-fx-background-color: #f1e8cc; -fx-border-color: #c9bb93; -fx-border-width: 1; -fx-background-radius: 8; -fx-border-radius: 8; -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.55), 8, 0.2, 3, 4);";
    private final Pane editorLayer = new Pane();
    private final Pane dlgLayer = new Pane();
    private final Pane overlay = new Pane();       // menu / choice / viewer / puzzle
    private final Pane dragLayer = new Pane();
    private final Label toastLabel = new Label();
    private final Label hoverLabel = new Label();

    // Polished room-to-room transition: fade to black, swap behind it, show the location name, fade in.
    private final Pane transitionLayer = new Pane();
    private final Rectangle transitionVeil = new Rectangle(App.W, App.H, Color.BLACK);
    private final VBox transitionCard = new VBox(12);
    private final Label transitionTitle = new Label();
    private final Deque<TransitionJob> transitionQueue = new ArrayDeque<>();
    private Animation transitionAnim;
    private boolean transitioning;
    private boolean sceneShown;

    private record TransitionJob(Runnable swap, Runnable after) { }

    private final List<Node> objNodes = new ArrayList<>();
    private final List<Story.Obj> objData = new ArrayList<>();
    private final List<Timeline> idles = new ArrayList<>();
    private Node corridorShroud, corridorDoorway;
    private boolean editor;
    private boolean ended;
    private boolean discardSave;      // true while restarting a case: leave() must not write the old run back

    /** Full-screen deduction-board theme, and story dialogue ids that borrow their own track while on screen. */
    private static final String DEDUCTION_BOARD_MUSIC = "deduction_board";
    private static final Map<String, String> DIALOGUE_MUSIC = Map.of("k_board", "kaung_confession");
    private boolean dialogueMusic;

    // dialogue state
    private List<Ui.Line> lines;
    private int lineIdx;
    private Runnable lineDone;
    private Timeline typing;
    private Timeline toastAnim;
    private Timeline arrowBlink, faceCardLife;
    private AmbientDust dust;
    private boolean typingNow;
    private Label nameLabel, textLabel;
    private Button backLine;
    private String fullText = "";
    // overlay state
    private Runnable overlayClose;
    private boolean menuOpen, puzzleOpen;
    private Timeline clock;
    private int sinceSave;

    public GameScreen(GameState st, boolean resume) {
        this(null, st, resume);
    }

    public GameScreen(String caseId, GameState st, boolean resume) {
        CaseDefinition def = caseId == null || caseId.isBlank()
                ? CaseRegistry.defaultCase() : CaseRegistry.get().byId(caseId);
        if (def == null) def = CaseRegistry.defaultCase();
        if (def == null) throw new IllegalStateException("No case is registered in story/cases.json");
        this.caseDef = def;
        this.caseId = def.id;
        this.case1 = "case1".equals(this.caseId);
        this.case1Ambience = case1 ? new Case1Ambience(App.W, App.H) : null;
        this.pixel = "case3".equals(def.id);
        this.STORY = loadStory(def);
        this.st = st;
        this.resume = resume;
        this.runner = new Runner(STORY, st, this);
        // Begin the Case 1-only ambience immediately so the intro video hands off without a silent gap.
        if ("case1".equals(caseId)) App.AUDIO.playMusic("case1_ambient");
        setStyle("-fx-background-color: black;");

        bg.setFitWidth(App.W);
        bg.setFitHeight(App.H);
        dim.setMouseTransparent(true);
        dim.setVisible(false);
        objLayer.setPrefSize(App.W, App.H);
        hoverLabel.setVisible(false);
        hoverLabel.setMouseTransparent(true);
        hoverLabel.setStyle(hoverStyle(""));
        buildHud();
        invBar.setAlignment(Pos.CENTER);
        invBar.setLayoutY(12);
        invBar.setMouseTransparent(false);
        invBar.setVisible(false);
        stage.setMouseTransparent(true);
        dlgLayer.setVisible(false);
        Cursors.hand(dlgLayer);
        buildDialogueBox();
        editorLayer.setPrefSize(App.W, App.H);
        editorLayer.setMouseTransparent(true);
        dragLayer.setMouseTransparent(true);
        toastLabel.setVisible(false);
        toastLabel.setMouseTransparent(true);
        // Cream case-file tag with a red ink edge and a small red seal diamond.
        Rectangle toastSeal = new Rectangle(9, 9, Color.web("#a03428"));
        toastSeal.setRotate(45);
        toastSeal.setMouseTransparent(true);
        toastLabel.setGraphic(toastSeal);
        toastLabel.setGraphicTextGap(12);
        toastLabel.setStyle(toastStyle(""));
        if (pixel) toastSeal.setStyle("-fx-fill: #f2f2f2;");
        overlay.setPickOnBounds(false);

        fxBase.setMouseTransparent(true);
        fxTop.setPickOnBounds(false);
        fxTop.setMouseTransparent(true);
        edgeLayer.setPickOnBounds(false);

        clueFx.setPrefSize(App.W, App.H);
        clueFx.setMinSize(App.W, App.H);
        clueFx.setMaxSize(App.W, App.H);
        clueFx.setMouseTransparent(true);
        clueFx.setPickOnBounds(false);

        // Transition veil sits above every gameplay layer so nothing can be clicked while the room changes.
        transitionLayer.setPrefSize(App.W, App.H);
        transitionLayer.setMinSize(App.W, App.H);
        transitionLayer.setMaxSize(App.W, App.H);
        transitionLayer.setPickOnBounds(false);
        transitionLayer.setMouseTransparent(true);
        transitionLayer.setVisible(false);
        transitionVeil.setMouseTransparent(false);   // while visible, the black veil swallows every click
        transitionTitle.setAlignment(Pos.CENTER);
        transitionTitle.setWrapText(true);
        transitionTitle.setMaxWidth(App.W - 180);
        transitionTitle.setTextFill(Color.web("#f1e8cc"));
        transitionTitle.setMouseTransparent(true);
        Rectangle ruleTop = new Rectangle(58, 2, Color.web("#d9a441"));
        Rectangle ruleBottom = new Rectangle(58, 2, Color.web("#d9a441"));
        ruleTop.setOpacity(0.85);
        ruleBottom.setOpacity(0.85);
        transitionCard.setAlignment(Pos.CENTER);
        transitionCard.setPrefWidth(App.W);
        transitionCard.setLayoutY((App.H - 92) / 2.0);
        transitionCard.setMouseTransparent(true);
        transitionCard.getChildren().addAll(ruleTop, transitionTitle, ruleBottom);
        transitionLayer.getChildren().addAll(transitionVeil, transitionCard);

        getChildren().addAll(bg, case2Rain, dim);
        if (case1Ambience != null) getChildren().add(case1Ambience);
        getChildren().addAll(objLayer, clueFx, weather, stage, fxBase, edgeLayer, hoverLabel, hud, invBar, editorLayer, dlgLayer, overlay, fxTop, dragLayer, toastLabel, transitionLayer);
        installEditor();

        clock = new Timeline(new KeyFrame(Duration.seconds(1), e -> tick()));
        clock.setCycleCount(Timeline.INDEFINITE);
        clock.play();
        buildAtmosphere();
        Platform.runLater(() -> {
            // The How To Play card is not shown automatically: it lives in the office Help screen and in Settings.
            if (resume) runner.resume();
            else runner.startNewGame();
        });
    }

    private static Story loadStory(CaseDefinition def) {
        if (def == null || def.file == null) throw new IllegalStateException(UiText.of("Case has no story file: ") + def);
        try (InputStream in = GameScreen.class.getResourceAsStream(def.file)) {
            if (in == null) throw new IllegalStateException(UiText.of("Missing ") + def.file);
            return Story.load(in);
        } catch (Exception e) {
            throw new IllegalStateException(UiText.of("Cannot load ") + def.file, e);
        }
    }

    /** Cream hover tag; the font follows the text so Myanmar/Japanese stay readable. */
    private String hoverStyle(String text) {
        if (pixel) return PixelTheme.tag(text, 22);
        return "-fx-background-color: #f1e8cc; -fx-text-fill: #1d1a14; " + Fx.cssFontFor(text)
                + " -fx-font-weight: bold; -fx-padding: 4 12 4 12; -fx-font-size: 22px;"
                + " -fx-background-radius: 6; -fx-border-radius: 6;";
    }

    /** Cream case-file toast tag; inline font family so localized messages render. */
    private String toastStyle(String text) {
        if (pixel) return PixelTheme.tag(text, 22);
        return "-fx-background-color: linear-gradient(to bottom, #f7f0da, #eadfc0);"
                + " -fx-text-fill: #241d10; " + Fx.cssFontFor(text) + " -fx-font-weight: bold;"
                + " -fx-font-size: 21px; -fx-padding: 9 26 9 20;"
                + " -fx-background-radius: 3; -fx-border-radius: 3;"
                + " -fx-border-color: #b9a06a #b9a06a #b9a06a #a03428; -fx-border-width: 1 1 1 4;"
                + " -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.6), 12, 0.2, 0, 4);";
    }

    // ------------------------------------------------------------------ HUD
    private static final String ICON_NOTE = "assets/ui/icon_notebook.png";
    private static final String ICON_HINT = "assets/ui/icon_hint.png";
    private static final String ICON_SETTINGS = "assets/ui/icon_settings.png";
    private static final double HUD_ICON = 54;
    private Button noteBtn, hintBtn, menuBtn;
    private Label noteBadge;

    private void buildHud() {
        locLabel = new Label("");
        locLabel.setFont(Fx.ui(javafx.scene.text.FontWeight.BOLD, 23));
        locLabel.setTextFill(Color.web("#1d1a14"));
        locLabel.setMaxWidth(340);
        locLabel.setStyle(PANEL + " -fx-padding: 8 16 8 16;");
        locLabel.setLayoutX(16); locLabel.setLayoutY(12);
        if (pixel) {
            locLabel.setTextFill(Color.web("#f2f2f2"));
            locLabel.setStyle(PixelTheme.PANEL + " -fx-padding: 8 16 8 16;");
        }
        hintBtn = hudIconButton(ICON_HINT, UiText.of("Hints (G)"), this::openHints);
        noteBtn = hudIconButton(ICON_NOTE, UiText.of("Notebook (N)"), this::openNotebook);
        menuBtn = hudIconButton(ICON_SETTINGS, UiText.of("Menu / Settings (Esc)"), this::pause);
        for (Button b : new Button[]{hintBtn, noteBtn, menuBtn}) {
            b.setPrefSize(HUD_ICON, HUD_ICON); b.setMinSize(HUD_ICON, HUD_ICON); b.setMaxSize(HUD_ICON, HUD_ICON);
            b.setLayoutY(8);
        }
        menuBtn.setLayoutX(App.W - 16 - HUD_ICON);
        noteBtn.setLayoutX(App.W - 16 - HUD_ICON - 6 - HUD_ICON);
        hintBtn.setLayoutX(App.W - 16 - HUD_ICON - 6 - HUD_ICON - 6 - HUD_ICON);
        noteBadge = new Label();
        noteBadge.setMouseTransparent(true);
        noteBadge.setVisible(false);
        noteBadge.setStyle("-fx-background-color: #b3261e; -fx-text-fill: #fff8e7; -fx-font-family: 'Palatino Linotype'; " +
                "-fx-font-weight: bold; -fx-font-size: 12px; -fx-background-radius: 9; -fx-border-radius: 9; " +
                "-fx-border-color: #101014; -fx-border-width: 1; -fx-padding: 0 5 0 5; -fx-alignment: center;");
        noteBadge.setLayoutX(noteBtn.getLayoutX() + 33);
        noteBadge.setLayoutY(8);
        hud.getChildren().addAll(locLabel, hintBtn, noteBtn, menuBtn, noteBadge);
        hud.setPickOnBounds(false);
    }

    /** Transparent icon button: the PNG is the whole button (no background, no text). */
    private Button hudIconButton(String iconPath, String tip, Runnable r) {
        Button b = new Button();
        ImageView iv = new ImageView(Fx.img(iconPath));
        iv.setFitWidth(HUD_ICON - 6);
        iv.setFitHeight(HUD_ICON - 6);
        iv.setPreserveRatio(true);
        iv.setSmooth(false);                        // keep crisp pixel-art edges
        b.setGraphic(iv);
        b.setContentDisplay(javafx.scene.control.ContentDisplay.GRAPHIC_ONLY);
        b.setStyle("-fx-background-color: transparent; -fx-padding: 0;");
        b.setFocusTraversable(false);
        b.setAccessibleText(tip);
        javafx.scene.control.Tooltip tt = new javafx.scene.control.Tooltip(tip);
        tt.setShowDelay(Duration.millis(250));
        b.setTooltip(tt);
        b.setOnAction(e -> { App.sfx("click"); r.run(); });
        Cursors.handButton(b);
        b.disabledProperty().addListener((obs, o, n) -> iv.setOpacity(n ? 0.4 : 1.0));
        return b;
    }

    private boolean canAct() { return !transitioning && !runner.busy() && !hasModal() && overlayClose == null && !puzzleOpen && !menuOpen && !dlgLayer.isVisible() && !ended; }

    private void updateHud() {
        boolean free = canAct();
        hud.setVisible(!dlgLayer.isVisible() && !menuOpen);
        hintBtn.setVisible(true);   // the hint guide is always available
        hintBtn.setDisable(!free);             // match openHints(), not merely panel visibility
        int unread = st.unreadNotes();
        boolean grew = hudSeeded && unread > lastUnread;
        noteBadge.setVisible(unread > 0);
        if (unread > 0) noteBadge.setText(unread > 99 ? "99+" : String.valueOf(unread));
        if (case1 && grew) badgePulse = Motion.pulse(noteBadge, 1.38, 320);
        lastUnread = unread;
        hudSeeded = true;
        invBar.setVisible(free && !st.bar().isEmpty());
    }

    // ------------------------------------------------------------------ Ui: scene
    @Override public void sceneChanged(Story.Scene sc) {
        closeOverlay();
        sceneShown = true;
        objLayer.setVisible(true);
        locLabel.setText(sc.title == null ? "" : sc.title);
        locLabel.setFont(Fx.ui(javafx.scene.text.FontWeight.BOLD, 23));
        locLabel.setStyle(PANEL + " -fx-padding: 8 16 8 16;");
        if (pixel) {
            locLabel.setTextFill(Color.web("#f2f2f2"));
            locLabel.setStyle(PixelTheme.PANEL + " -fx-padding: 8 16 8 16;");
        }
        Motion.slideFadeIn(locLabel, -14, 0, 260, 0);
        showBg(sc, true);
        zoomBg();
        buildEdge(sc);
        dim.setVisible(sc.dim);
        weather.show(sc.weather);
        if (case1Ambience != null) case1Ambience.show(sc.id);
        restoreSceneMusic(sc);
        rebuildObjects();
        refreshInventory();
        updateHud();
        save(false);
    }

    /** Puts back the current room's own track after the deduction board or a special dialogue borrowed the audio. */
    private void restoreSceneMusic() {
        restoreSceneMusic(st.scene == null ? null : STORY.scenes.get(st.scene));
    }

    private void restoreSceneMusic(Story.Scene sc) {
        if (sc != null && sc.music != null && !sc.music.isEmpty()) App.AUDIO.playMusic(sc.music);
        else App.AUDIO.playMusic("case1".equals(caseId) ? "case1_ambient" : "ambient");
    }

    /** Location name in the chosen language for the transition card. */
    private static String sceneTitle(Story.Scene sc) {
        return sc == null ? "" : sc.titleFor(Fx.lang());
    }

    // ------------------------------------------------------------------ room-to-room transition
    /**
     * Cinematic room change: block input, creak of the door, fade to black, swap the room behind the veil,
     * show the localized location name, fade into the new room, then run entry actions and restore input.
     * Calls arriving while a transition is playing are queued, never overlapped.
     */
    @Override public void transition(Runnable swap, Runnable after) {
        if (swap == null) { if (after != null) after.run(); return; }
        transitionQueue.addLast(new TransitionJob(swap, after));
        if (!transitioning) runNextTransition();
    }

    /** Instant first entry (e.g. a jumpscare stall): swap the room and run its entry actions on the click itself. */
    @Override public void instantTransition(Runnable swap, Runnable after) {
        if (swap == null) { if (after != null) after.run(); return; }
        if (transitioning || !transitionQueue.isEmpty()) { transition(swap, after); return; }
        hoverLabel.setVisible(false);
        swap.run();
        if (after != null) after.run();
    }

    private void runNextTransition() {
        if (transitioning) return;
        TransitionJob job = transitionQueue.pollFirst();
        if (job == null) return;
        transitioning = true;
        hoverLabel.setVisible(false);
        // Moving through a door or the edge strip: creak over the fade; first load/resume stays quiet.
        if (sceneShown) App.sfx("creak");
        if (transitionAnim != null) transitionAnim.stop();
        transitionVeil.setOpacity(0);
        transitionCard.setOpacity(0);
        transitionCard.setVisible(false);
        transitionLayer.setVisible(true);
        transitionLayer.setMouseTransparent(false);
        transitionLayer.toFront();

        FadeTransition out = new FadeTransition(Duration.millis(240), transitionVeil);
        out.setFromValue(0);
        out.setToValue(1);
        out.setInterpolator(Interpolator.EASE_IN);
        out.setOnFinished(e -> {
            try {
                job.swap().run();                 // switch GameState + draw the destination behind the black veil
            } catch (RuntimeException | Error ex) {
                transitionLayer.setVisible(false);
                transitionLayer.setMouseTransparent(true);
                transitionVeil.setOpacity(0);
                transitionAnim = null;
                transitioning = false;
                Platform.runLater(this::runNextTransition);
                throw ex;
            }
            showTransitionCard(job);
        });
        transitionAnim = out;
        out.play();
    }

    private void showTransitionCard(TransitionJob job) {
        String title = sceneTitle(scene());
        boolean hasTitle = title != null && !title.isBlank();
        transitionTitle.setText(hasTitle ? title : "");
        if (hasTitle) transitionTitle.setFont(titleFont(title, 46));
        transitionCard.setOpacity(0);
        transitionCard.setVisible(hasTitle);

        FadeTransition veilOut = new FadeTransition(Duration.millis(380), transitionVeil);
        veilOut.setFromValue(1);
        veilOut.setToValue(0);
        veilOut.setInterpolator(Interpolator.EASE_OUT);
        FadeTransition cardOut = new FadeTransition(Duration.millis(220), transitionCard);
        cardOut.setFromValue(hasTitle ? 1 : 0);
        cardOut.setToValue(0);
        ParallelTransition reveal = new ParallelTransition(veilOut, cardOut);

        Animation anim;
        if (hasTitle) {
            FadeTransition cardIn = new FadeTransition(Duration.millis(200), transitionCard);
            cardIn.setFromValue(0);
            cardIn.setToValue(1);
            cardIn.setInterpolator(Interpolator.EASE_OUT);
            PauseTransition hold = new PauseTransition(Duration.millis(520));
            anim = new SequentialTransition(cardIn, hold, reveal);
        } else {
            anim = reveal;
        }
        anim.setOnFinished(e -> finishTransition(job));
        transitionAnim = anim;
        anim.play();
    }

    private void finishTransition(TransitionJob job) {
        transitionLayer.setVisible(false);
        transitionLayer.setMouseTransparent(true);
        transitionVeil.setOpacity(0);
        transitionCard.setOpacity(0);
        transitionAnim = null;
        transitioning = false;
        updateHud();
        if (job.after() != null) job.after().run();
        if (!transitionQueue.isEmpty()) Platform.runLater(this::runNextTransition);
    }

    private static javafx.scene.text.Font titleFont(String text, double size) {
        if (Fx.hasMyanmar(text)) return Fx.text("my", size);
        if ("ja".equals(Fx.lang())) return Fx.text("ja", size);
        return Fx.text("en", size);
    }

    @Override public void refresh() {
        if (scene() != null) { showBg(scene(), false); buildEdge(scene()); }
        rebuildObjects();
        refreshInventory();
        updateHud();
        save(false);
    }

    @Override public void sfx(String name) { App.sfx(name); }

    private Story.Scene scene() { return STORY.scenes.get(st.scene); }

    private void stopIdles() {
        for (Animation a : idles) a.stop();
        idles.clear();
    }

    private void pauseIdles() {
        for (Animation a : idles) a.stop();
    }

    private void startIdle(ImageView v, String path) {
        List<Image> poses = new ArrayList<>();
        for (int i = 1; i <= 3; i++) {
            String p = path.replace(".png", "_Idle_0" + i + ".png");
            if (Fx.exists(p)) poses.add(Fx.img(p));
        }
        if (poses.isEmpty()) return;
        Image main = v.getImage();
        List<Image> cycle = new ArrayList<>();
        for (Image pose : poses) {
            cycle.add(pose);
            cycle.add(main);
        }
        int[] at = {0};
        Timeline t = new Timeline(new KeyFrame(Duration.millis(900), e -> {
            int n = at[0]++;
            v.setImage(cycle.get(n % cycle.size()));
        }));
        t.setCycleCount(Timeline.INDEFINITE);
        t.playFrom(Duration.millis(Math.floorMod(path.hashCode(), 800)));
        idles.add(t);
    }

    private void rebuildObjects() {
        stopIdles();
        objLayer.getChildren().clear();
        objNodes.clear();
        objData.clear();
        hoverLabel.setVisible(false);
        clueFx.getChildren().clear();
        Story.Scene sc = scene();
        if (sc == null) return;
        if (pixel && "corridor".equals(sc.id)) addCorridorState();
        for (Story.Obj o : sc.objects) {
            if (!runner.visible(o)) continue;
            Node n = o.button ? sceneButton(o) : o.cx != null ? sprite(o) : o.x != null ? hotspot(o) : null;
            if (n == null) continue;
            if (o.cx != null) objLayer.getChildren().add(groundShadow(n));
            Node shadeNode = null;
            boolean locked = !runner.unlocked(o);
            boolean done = o.charId != null && STORY.menus.containsKey(o.charId) && runner.menuDone(o.charId);
            if (o.cx != null) {
                if (locked) {
                    // locked sprites: solid black silhouette, not just dimmed. Preserves original transparency + size.
                    if (n instanceof ImageView iv && iv.getImage() != null) iv.setImage(solidBlackImage(iv.getImage()));
                    Cursors.arrow(n);
                }
                else if (done) n.setEffect(new ColorAdjust(0, -0.12, -0.3, 0));
                if (!locked && n instanceof ImageView person) {
                    String path = o.img != null ? o.img : (o.charId != null && STORY.chars.get(o.charId) != null ? STORY.chars.get(o.charId).sprite : null);
                    if (path != null) startIdle(person, path);
                }
            } else if (locked || done) {
                shadeNode = shade(n, locked ? 0.5 : 0.3);   // picture with people in it: soft dark patch, only while the mouse is on the person
                objLayer.getChildren().add(shadeNode);
                if (locked) Cursors.arrow(n);
            }
            final Story.Obj obj = o;
            if (!o.hidden) {
                final Node sh = shadeNode;
                n.setOnMouseEntered(e -> {
                    hover(obj, n);
                    if (sh != null) sh.setVisible(true);
                });
                n.setOnMouseExited(e -> {
                    hoverLabel.setVisible(false);
                    if (sh != null) sh.setVisible(false);
                });
            }
            if (o.button && !locked) Cursors.hand(n);
            else if (!o.hidden && !locked) Cursors.magnifier(n);
            else Cursors.arrow(n);
            if (o.button && n instanceof Button actionButton) {
                actionButton.setOnAction(e -> {
                    if (canAct() && !editor) {
                        hoverLabel.setVisible(false);
                        App.sfx("click");
                        if (case1 && !locked) {
                            var b = actionButton.getBoundsInParent();
                            clueRing(b.getCenterX(), b.getCenterY());
                        }
                        runner.click(obj);
                    }
                });
            } else {
                n.setOnMouseClicked(e -> {
                    if (canAct() && !editor) {
                        hoverLabel.setVisible(false);
                        App.sfx("click");
                        if (case1 && !locked) {
                            var p = clueFx.sceneToLocal(e.getSceneX(), e.getSceneY());
                            clueRing(p.getX(), p.getY());
                        }
                        runner.click(obj);
                    }
                });
            }
            objLayer.getChildren().add(n);
            objNodes.add(n);
            objData.add(o);
        }
        if (sc.banner != null && sc.banner.length > 0) {
            Label t1 = new Label(sc.banner[0]);
            t1.setStyle("-fx-font-family: 'Palatino Linotype'; -fx-font-size: 26px; -fx-font-weight: bold; -fx-text-fill: #f1e8cc;");
            VBox card = new VBox(2, t1);
            if (sc.banner.length > 1) {
                Label t2 = new Label(sc.banner[1]);
                t2.setStyle("-fx-font-family: 'Palatino Linotype'; -fx-font-size: 19px; -fx-text-fill: #d8cfb8;");
                t2.setEffect(new javafx.scene.effect.DropShadow(6, 0, 2, Color.rgb(0, 0, 0, 0.9)));
                card.getChildren().add(t2);
            }
            card.setAlignment(javafx.geometry.Pos.CENTER);
            card.setPadding(new javafx.geometry.Insets(8, 26, 8, 26));
            card.setStyle("-fx-background-color: transparent;");
            t1.setEffect(new javafx.scene.effect.DropShadow(6, 0, 2, Color.rgb(0, 0, 0, 0.9)));
            card.setMouseTransparent(true);
            card.setLayoutY(22);
            card.layoutBoundsProperty().addListener((o, a, b) -> card.setLayoutX((App.W - b.getWidth()) / 2));   // centred
            objLayer.getChildren().add(card);
        }
        if (sc.fg != null && Fx.exists(sc.fg)) {
            ImageView fgv = new ImageView(Fx.img(sc.fg));
            fgv.setFitWidth(App.W);
            fgv.setFitHeight(App.H);
            fgv.setMouseTransparent(true);
            objLayer.getChildren().add(fgv);
        }
    }

    /** Case 3 corridor: the painted Room 0 door stays hidden in shadow until the headmaster's plan reveals it. */
    private void addCorridorState() {
        if (!st.eval("has_note:note_room_gap")) {
            if (corridorShroud == null) corridorShroud = corridorShroud();
            objLayer.getChildren().add(corridorShroud);
        } else if (st.eval("door_open")) {
            if (corridorDoorway == null) corridorDoorway = openDoorway();
            objLayer.getChildren().add(corridorDoorway);
        }
    }

    private static double smoothStep(double t) {
        t = Math.max(0, Math.min(1, t));
        return t * t * (3 - 2 * t);
    }

    /** Soft-edged patch of grainy dark wall covering the painted door (948..1042 x 306..446) without touching the art. */
    private static Node corridorShroud() {
        double x0 = 900, y0 = 234, w = 208, h = 258;
        double lx0 = 38, lx1 = 148, ly0 = 48, ly1 = 222;   // opaque core safely covers the whole door
        int iw = (int) Math.round(w), ih = (int) Math.round(h);
        WritableImage img = new WritableImage(iw, ih);
        PixelWriter pw = img.getPixelWriter();
        java.util.Random noise = new java.util.Random(303L);
        double[] coarse = new double[64];
        for (int i = 0; i < coarse.length; i++) coarse[i] = noise.nextDouble();
        for (int y = 0; y < ih; y++) {
            double ay = smoothStep(y / ly0) * (1 - smoothStep((y - ly1) / (ih - ly1)));
            double vertical = Math.sin(Math.PI * y / (ih - 1.0));
            for (int x = 0; x < iw; x++) {
                double ax = smoothStep(x / lx0) * (1 - smoothStep((x - lx1) / (iw - lx1)));
                double a = ax * ay;
                if (a <= 0.001) { pw.setArgb(x, y, 0); continue; }
                double blot = coarse[((x / 11) + (y / 13) * 7) & 63] - 0.5;
                double grain = noise.nextDouble() - 0.5;
                int v = (int) Math.round(11.5 + 4.0 * vertical + 4.5 * blot + 6.0 * grain);
                v = Math.max(2, Math.min(27, v));
                pw.setArgb(x, y, ((int) Math.round(a * 255) << 24) | (v << 16) | (v << 8) | v);
            }
        }
        ImageView cover = new ImageView(img);
        cover.setLayoutX(x0);
        cover.setLayoutY(y0);
        cover.setSmooth(false);
        cover.setMouseTransparent(true);
        cover.setUserData("corridor-shroud");
        return cover;
    }

    /** After the latch gives way: the boards are gone and Room 0 is a pitch-black opening. */
    private static Node openDoorway() {
        Pane p = new Pane();
        p.setMouseTransparent(true);
        p.setUserData("corridor-open-door");
        Rectangle hole = new Rectangle(950, 320, 92, 122);
        hole.setFill(new LinearGradient(0, 0, 0, 1, true, CycleMethod.NO_CYCLE,
                new Stop(0, Color.web("#020203")), new Stop(0.65, Color.web("#060607")), new Stop(1, Color.web("#0b0b0c"))));
        p.getChildren().add(hole);
        return p;
    }

    /** Same pixels + alpha + dimensions, every visible pixel recolored solid black. */
    private static javafx.scene.image.Image solidBlackImage(javafx.scene.image.Image img) {
        int w = (int) img.getWidth();
        int h = (int) img.getHeight();
        if (w <= 0 || h <= 0 || img.getPixelReader() == null) return img;
        javafx.scene.image.WritableImage out = new javafx.scene.image.WritableImage(w, h);
        javafx.scene.image.PixelReader pr = img.getPixelReader();
        javafx.scene.image.PixelWriter pw = out.getPixelWriter();
        for (int y = 0; y < h; y++) {
            for (int x = 0; x < w; x++) {
                int argb = pr.getArgb(x, y);
                int a = argb >>> 24;             // keep original transparency
                pw.setArgb(x, y, a << 24);       // black RGB (0,0,0); alpha preserved
            }
        }
        return out;
    }

    /** Soft black patch over a clickable area (a person who is not unlocked yet, or one already interviewed). */
    private Node shade(Node hot, double alpha) {
        var b = hot.getBoundsInParent();
        Rectangle r = new Rectangle(b.getMinX() + 14, b.getMinY() + 14, Math.max(4, b.getWidth() - 28), Math.max(4, b.getHeight() - 28));
        r.setArcWidth(40); r.setArcHeight(40);
        r.setFill(Color.rgb(0, 0, 0, alpha));
        r.setEffect(new javafx.scene.effect.GaussianBlur(34));   // so the edges of the rectangle cannot be seen
        r.setMouseTransparent(true);
        r.setVisible(false);
        return r;
    }

    /** Soft dark ellipse under a character's feet so they stand in the room instead of floating on it. */
    private Node groundShadow(Node sprite) {
        var b = sprite.getBoundsInParent();
        double w = Math.max(40, b.getWidth() * 0.85), h = Math.max(10, b.getHeight() * 0.045);
        javafx.scene.shape.Ellipse e = new javafx.scene.shape.Ellipse(b.getMinX() + b.getWidth() / 2, b.getMaxY() - h * 0.3, w / 2, h);
        e.setFill(new javafx.scene.paint.RadialGradient(0, 0, 0.5, 0.5, 0.5, true, javafx.scene.paint.CycleMethod.NO_CYCLE,
                new javafx.scene.paint.Stop(0, Color.rgb(0, 0, 0, 0.5)), new javafx.scene.paint.Stop(1, Color.rgb(0, 0, 0, 0))));
        e.setMouseTransparent(true);
        return e;
    }

    private Node sceneButton(Story.Obj o) {
        Button button = new Button(o.label == null ? "" : o.label.get(Fx.lang()));
        button.setWrapText(true);
        button.setFocusTraversable(false);
        button.setFont(Fx.text(Fx.lang(), 15));
        button.setStyle(Fx.cssFont(Fx.lang())
                + "-fx-background-color: rgba(22, 10, 10, 0.68); -fx-text-fill: #ff6868; "
                + "-fx-font-weight: bold; -fx-underline: true; -fx-border-color: #a03428; "
                + "-fx-border-width: 1; -fx-background-radius: 4; -fx-border-radius: 4; "
                + "-fx-padding: 4 10 4 10; -fx-alignment: center;");
        button.setLayoutX(o.x * App.W / 100);
        button.setLayoutY(o.y * App.H / 100);
        button.setPrefSize(o.w * App.W / 100, o.h * App.H / 100);
        button.setMinSize(o.w * App.W / 100, o.h * App.H / 100);
        button.setMaxSize(o.w * App.W / 100, o.h * App.H / 100);
        return button;
    }

    private Node hotspot(Story.Obj o) {
        Rectangle r = new Rectangle(o.x * App.W / 100, o.y * App.H / 100, o.w * App.W / 100, o.h * App.H / 100);
        r.setFill(Color.TRANSPARENT);
        r.setStroke(Color.TRANSPARENT);
        r.setUserData("hotspot");
        return r;
    }

    private Node sprite(Story.Obj o) {
        String path = o.img;
        if (path == null && o.charId != null && STORY.chars.get(o.charId) != null) path = STORY.chars.get(o.charId).sprite;
        if (path == null || !Fx.exists(path)) return null;
        ImageView v = new ImageView(Fx.img(path));
        v.setPreserveRatio(true);
        double h = (o.size == null ? 40 : o.size) * App.H / 100;
        v.setFitHeight(h);
        double w = v.getBoundsInLocal().getWidth();
        v.setLayoutX(o.cx * App.W / 100 - w / 2);
        v.setLayoutY(o.by * App.H / 100 - h);
        v.setUserData("sprite");
        return v;
    }

    private void hover(Story.Obj o, Node n) {
        if (!canAct() || o.label == null) return;
        String label = runner.unlocked(o) ? o.label.get(Session.settings.lang) : "???";
        hoverLabel.setText(label);
        hoverLabel.setStyle(hoverStyle(label));
        hoverLabel.setVisible(true);
        hoverLabel.applyCss();
        hoverLabel.autosize();
        var b = n.getBoundsInParent();
        double x = b.getMinX() + b.getWidth() / 2 - hoverLabel.getWidth() / 2;
        hoverLabel.setLayoutX(Math.max(8, Math.min(App.W - hoverLabel.getWidth() - 8, x)));
        hoverLabel.setLayoutY(Math.max(84, b.getMinY() - 50));
    }

    /** Case 1: brief expanding ring at a clue click point. */
    private void clueRing(double x, double y) {
        if (clueFx == null) return;
        Circle ring = new Circle(x, y, 8);
        ring.setFill(Color.TRANSPARENT);
        ring.setStroke(Color.web("#f1d28a"));
        ring.setStrokeWidth(2.2);
        ring.setOpacity(0.85);
        ring.setMouseTransparent(true);
        clueFx.getChildren().add(ring);
        Timeline t = new Timeline(
                new KeyFrame(Duration.ZERO,
                        new KeyValue(ring.radiusProperty(), 8, Interpolator.EASE_OUT),
                        new KeyValue(ring.opacityProperty(), 0.85, Interpolator.EASE_OUT),
                        new KeyValue(ring.strokeWidthProperty(), 2.2)),
                new KeyFrame(Duration.millis(380),
                        new KeyValue(ring.radiusProperty(), 42, Interpolator.EASE_OUT),
                        new KeyValue(ring.opacityProperty(), 0, Interpolator.EASE_OUT),
                        new KeyValue(ring.strokeWidthProperty(), 0.7)));
        t.setOnFinished(e -> clueFx.getChildren().remove(ring));
        t.play();
    }

    // ------------------------------------------------------------------ inventory (drag an item onto something)
    private void refreshInventory() {
        invBar.getChildren().clear();
        List<String> current = st.bar();
        for (String id : current) {              // items you already used are gone from here (they stay in the notebook)
            Story.Item it = STORY.items.get(id);
            if (it == null || it.img == null) continue;
            ImageView v = new ImageView(Fx.img(it.img));
            v.setPreserveRatio(true);
            v.setFitHeight(54);
            v.setFitWidth(54);
            v.setMouseTransparent(true);
            Pane slot = new Pane(v);
            slot.setPrefSize(64, 64);
            slot.setMinSize(64, 64);
            slot.setMaxSize(64, 64);
            v.setLayoutX(5); v.setLayoutY(5);
            v.setEffect(new javafx.scene.effect.DropShadow(10, Color.rgb(0, 0, 0, 0.9)));
            final String idle = "-fx-background-color: transparent;";
            slot.setStyle(idle);
            Cursors.magnifier(slot);
            slot.setOnMouseEntered(e -> {
                String label = it.name.get(Session.settings.lang);
                hoverLabel.setText(label); hoverLabel.setStyle(hoverStyle(label)); hoverLabel.setVisible(true); hoverLabel.applyCss(); hoverLabel.autosize();
                var p = sceneToLocal(slot.localToScene(0, 0));
                hoverLabel.setLayoutX(Math.max(8, Math.min(App.W - hoverLabel.getWidth() - 8, p.getX() + 32 - hoverLabel.getWidth() / 2)));
                hoverLabel.setLayoutY(p.getY() + 72);
            });
            slot.setOnMouseExited(e -> hoverLabel.setVisible(false));
            slot.setUserData(id);               // inventory item id, for dropping onto another inventory item
            installDrag(slot, id, it);
            invBar.getChildren().add(slot);
            if (case1 && invSeeded && !knownBar.contains(id)) {
                Motion.popIn(slot, 280, 0.78);
            }
        }
        invSeeded = true;
        knownBar.clear();
        knownBar.addAll(current);
        invBar.setLayoutX((App.W - invBar.getChildren().size() * 72.0) / 2);
        invBar.setVisible(canAct() && !st.bar().isEmpty());
    }

    private void installDrag(Pane slot, String id, Story.Item it) {
        final double[] down = new double[2];
        final ImageView[] ghost = new ImageView[1];
        slot.setOnMousePressed(e -> { down[0] = e.getSceneX(); down[1] = e.getSceneY(); });
        slot.setOnMouseDragged(e -> {
            if (!canAct()) return;
            if (ghost[0] == null && Math.hypot(e.getSceneX() - down[0], e.getSceneY() - down[1]) > 8) {
                ghost[0] = new ImageView(Fx.img(it.img));
                ghost[0].setPreserveRatio(true);
                ghost[0].setFitHeight(90);
                ghost[0].setOpacity(0.9);
                dragLayer.getChildren().add(ghost[0]);
                hoverLabel.setVisible(false);
            }
            if (ghost[0] != null) {
                var p = dragLayer.sceneToLocal(e.getSceneX(), e.getSceneY());
                ghost[0].setLayoutX(p.getX() - 40);
                ghost[0].setLayoutY(p.getY() - 45);
            }
        });
        slot.setOnMouseReleased(e -> {
            if (ghost[0] == null) return;
            dragLayer.getChildren().remove(ghost[0]);
            ghost[0] = null;
            var p = objLayer.sceneToLocal(e.getSceneX(), e.getSceneY());
            for (int i = objNodes.size() - 1; i >= 0; i--) {
                if (objNodes.get(i).getBoundsInParent().contains(p)) {
                    if (runner.drop(objData.get(i), id)) { App.sfx("click"); return; }
                    break;
                }
            }
            // dropping onto another inventory item (e.g. unknown_phone onto call_log)
            var pInv = invBar.sceneToLocal(e.getSceneX(), e.getSceneY());
            for (Node s : invBar.getChildren()) {
                if (s == slot || !s.getBoundsInParent().contains(pInv)) continue;
                String target = (String) s.getUserData();
                if (target != null && runner.dropItem(target, id)) { App.sfx("click"); return; }
            }
            toast(UiText.of("That doesn't work here."));
            App.sfx("error");
        });
        slot.setOnMouseClicked(e -> { if (e.isStillSincePress() && canAct()) { App.sfx("page"); inspect(id, it); } });
    }

    private void inspect(String id, Story.Item it) {
        if (it.onInspect != null && !it.onInspect.isEmpty() && st.eval(it.inspectWhen)) { runner.runActs(it.onInspect); return; }
        List<String> imgs = new ArrayList<>();
        if (it.big != null && !it.big.isEmpty() && st.eval(it.bigWhen)) imgs.addAll(it.big);
        else if (it.img != null) imgs.add(it.img);
        viewer(imgs, it.name.get(Session.settings.lang), it.desc == null ? "" : it.desc.get(Session.settings.lang), null);
    }

    // ------------------------------------------------------------------ dialogue
    private void buildDialogueBox() {
        dlgLayer.setPrefSize(App.W, App.H);
        dlgLayer.setOnMouseClicked(e -> { advance(); e.consume(); });
        final double bx = 24, by = App.H - 214, bw = App.W - 48, bh = 194;

        // Vintage cream-paper slip, matching the main menu cards: warm paper gradient,
        // dark leather-brown edge, ruled double inner frame and a soft drop shadow.
        Rectangle box = new Rectangle(bx, by, bw, bh);
        box.setFill(new LinearGradient(0, 0, 0, 1, true, CycleMethod.NO_CYCLE,
                new Stop(0, Color.web("#f8f1dd")), new Stop(0.55, Color.web("#f1e8cc")), new Stop(1, Color.web("#e7d9b4"))));
        box.setStroke(Color.web("#3b2f1f"));
        box.setStrokeWidth(3);
        box.setArcWidth(26);
        box.setArcHeight(26);
        DropShadow paperShadow = new DropShadow(16, 0, 7, Color.rgb(0, 0, 0, 0.62));
        paperShadow.setSpread(0.05);
        box.setEffect(paperShadow);
        Rectangle inner = new Rectangle(bx + 5, by + 5, bw - 10, bh - 10);
        inner.setFill(Color.TRANSPARENT);
        inner.setStroke(Color.web("#b7a679"));
        inner.setStrokeWidth(1.5);
        inner.setArcWidth(20);
        inner.setArcHeight(20);
        Rectangle inner2 = new Rectangle(bx + 8.5, by + 8.5, bw - 17, bh - 17);
        inner2.setFill(Color.TRANSPARENT);
        inner2.setStroke(Color.web("#d6c8a2"));
        inner2.setStrokeWidth(1);
        inner2.setArcWidth(16);
        inner2.setArcHeight(16);

        // Portrait frame: dark matte with the gold border from the detective ID card.
        faceFrame = new Rectangle(40, App.H - 234, 170, 170);
        faceFrame.setFill(Color.web("#19120c"));
        faceFrame.setStroke(Color.web("#c8a24a"));
        faceFrame.setStrokeWidth(3);
        faceFrame.setArcWidth(16);
        faceFrame.setArcHeight(16);
        faceFrame.setEffect(new DropShadow(10, 0, 4, Color.rgb(0, 0, 0, 0.55)));
        faceView = new ImageView();
        faceView.setFitWidth(164);
        faceView.setFitHeight(164);
        faceView.setLayoutX(43);
        faceView.setLayoutY(App.H - 231);

        // Red name tag, like the game's red seal buttons.
        nameLabel = new Label();
        nameLabel.setFont(Fx.serif(30));
        nameLabel.setStyle("-fx-background-color: #8e1b1b; -fx-border-color: #5a0f0f; -fx-border-width: 2; " +
                "-fx-text-fill: #fff6d8; -fx-padding: 6 26 6 26; -fx-background-radius: 6; -fx-border-radius: 6; " +
                "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.55), 8, 0.2, 3, 4);");
        nameLabel.setRotate(-1.2);
        nameLabel.setLayoutX(226);
        nameLabel.setLayoutY(App.H - 262);

        // Dark typewriter ink on the cream paper.
        textLabel = new Label();
        textLabel.setWrapText(true);
        textLabel.setTextFill(Color.web("#1d1a14"));
        textLabel.setAlignment(Pos.TOP_LEFT);
        textLabel.setLayoutX(232);
        textLabel.setLayoutY(App.H - 204);
        textLabel.setPrefSize(App.W - 232 - 80, 176);
        textLabel.setMinSize(App.W - 232 - 80, 176);
        textLabel.setMaxSize(App.W - 232 - 80, 176);
        textLabel.setMouseTransparent(true);
        arrow = new Label("\u25BC");
        arrow.setTextFill(Color.web("#8e1b1b"));
        arrow.setFont(Fx.serif(24));
        arrow.setLayoutX(App.W - 70);
        arrow.setLayoutY(App.H - 66);
        arrowBlink = new Timeline(new KeyFrame(Duration.millis(500), e -> arrow.setOpacity(arrow.getOpacity() > 0.5 ? 0.25 : 1)));
        arrowBlink.setCycleCount(Timeline.INDEFINITE);
        arrowBlink.play();
        if (case1) {
            faceCardLife = new Timeline(
                    new KeyFrame(Duration.ZERO,
                            new KeyValue(faceFrame.scaleXProperty(), 1.0),
                            new KeyValue(faceFrame.scaleYProperty(), 1.0),
                            new KeyValue(faceFrame.opacityProperty(), 0.90, Interpolator.EASE_BOTH)),
                    new KeyFrame(Duration.millis(2200),
                            new KeyValue(faceFrame.scaleXProperty(), 1.007),
                            new KeyValue(faceFrame.scaleYProperty(), 1.007),
                            new KeyValue(faceFrame.opacityProperty(), 1.0, Interpolator.EASE_BOTH)));
            faceCardLife.setAutoReverse(true);
            faceCardLife.setCycleCount(Timeline.INDEFINITE);
        }
        backLine = new Button("\u25C0 " + UiText.of("Back"));
        backLine.setStyle("-fx-background-color: transparent; -fx-text-fill: #6b5330; -fx-font-size: 20px; -fx-font-weight: bold;");
        backLine.setFocusTraversable(false);
        Cursors.handButton(backLine);
        backLine.setLayoutX(App.W - 190);
        backLine.setLayoutY(App.H - 68);
        backLine.setOnMouseClicked(e -> e.consume());
        backLine.setOnAction(e -> { App.sfx("click"); stepBackLine(); });
        dlgLayer.getChildren().addAll(box, inner, inner2, faceFrame, faceView, nameLabel, textLabel, arrow, backLine);
        if (pixel) {
            dlgLayer.getChildren().removeAll(box, inner, inner2);
            dlgLayer.getChildren().add(0, PixelTheme.panel(bx, by, bw, bh));
            PixelTheme.frame(faceFrame);
            faceView.setEffect(PixelTheme.gray());
            nameLabel.setFont(PixelTheme.font("en", 30));
            nameLabel.setStyle(PixelTheme.NAME);
            nameLabel.setRotate(0);
            textLabel.setTextFill(Color.web("#f2f2f2"));
            arrow.setTextFill(Color.web("#f2f2f2"));
            backLine.setStyle("-fx-background-color: transparent; -fx-text-fill: #bbbbbb; -fx-font-size: 22px; " + PixelTheme.cssFont("en"));
        }
    }

    @Override public void dialogue(List<Ui.Line> ls, Runnable done) { dialogue((String) null, ls, done); }

    @Override public void dialogue(String id, List<Ui.Line> ls, Runnable done) {
        hoverLabel.setVisible(false);
        String track = id == null ? null : DIALOGUE_MUSIC.get(id);
        dialogueMusic = track != null;
        if (track != null) App.AUDIO.playMusic(track);   // e.g. Kaung Khant Kyaw's confession theme
        lines = paginate(ls);
        lineIdx = 0;
        lineDone = done;
        buildStage(ls);
        // Instant switch: no slide/fade on the question box when it opens or advances.
        dlgLayer.setVisible(true);
        if (faceCardLife != null) faceCardLife.playFromStart();
        showLine();
        updateHud();
    }

    private void showLine() {
        Ui.Line l = lines.get(lineIdx);
        Story.Chr c = STORY.chars.get(l.speaker);
        nameLabel.setText(c != null ? c.name : l.speaker);
        boolean hasFace = c != null && c.face != null && Fx.exists(c.face);
        faceView.setVisible(hasFace);
        faceFrame.setVisible(hasFace);
        if (hasFace) setFaceImage(Fx.img(c.face));
        double tx = hasFace ? 232 : 60;
        textLabel.setLayoutX(tx);
        textLabel.setPrefWidth(App.W - tx - 80);
        textLabel.setMinWidth(App.W - tx - 80);
        textLabel.setMaxWidth(App.W - tx - 80);
        nameLabel.setLayoutX(tx - 6);
        positionName(l.speaker);
        if (case1) Motion.slideFadeIn(nameLabel, 0, -5, 160, 0);
        String lang = Session.settings.lang;
        fullText = l.text.get(lang);
        double size = fitSize(fullText, lang, baseSize(lang), App.W - tx - 80, 172);
        javafx.scene.text.Font font = pixel ? PixelTheme.font(lang, size) : Fx.text(lang, size);
        textLabel.setFont(font);
        // also set through the style, which nothing else can override
        textLabel.setStyle("-fx-font-size: " + font.getSize() + "px; -fx-font-family: '" + font.getFamily() + "';");
        System.out.println("[Dialogue] lang=" + lang + " size=" + size);
        applyMood(l);
        textLabel.setLineSpacing(size * 0.18);
        backLine.setVisible(lineIdx > 0);
        textLabel.setOpacity(1);
        textLabel.setTranslateX(0);
        startTyping();
    }

    /** Font size the player chose (Burmese letters look smaller, so they get a little more). */
    private static double baseSize(String lang) {
        double s = Session.settings.fontSize();
        return "my".equals(lang) ? s * 1.12 : s;
    }

    /** Longest sentence group that still fits at a comfortable size; longer lines become two or more pages. */
    private List<Ui.Line> paginate(List<Ui.Line> in) {
        String lang = Session.settings.lang;
        double floor = Math.max(32, baseSize(lang) * 0.82);
        double w = App.W - 232 - 80;
        List<Ui.Line> out = new ArrayList<>();
        for (Ui.Line l : in) {
            String t = l.text.get(lang);
            if (fits(t, lang, floor, w)) { out.add(l); continue; }
            for (String piece : pack(t, lang, floor, w, 0)) {
                game.engine.Text x = new game.engine.Text();
                x.my = piece; x.en = piece; x.ja = piece;
                out.add(new Ui.Line(l.speaker, x, l.mood));
            }
        }
        return out;
    }

    private static boolean fits(String text, String lang, double size, double width) {
        javafx.scene.text.Text t = new javafx.scene.text.Text(text);
        t.setFont(Fx.text(lang, size));
        t.setLineSpacing(size * 0.18);
        t.setWrappingWidth(width);
        return t.getLayoutBounds().getHeight() <= 172;
    }

    private static final String[] SPLITS = {"(?<=[.!?\u104B\u3002\uFF1F\uFF01\u2026])\\s*", "(?<=[,;:\u104A\u3001\uFF0C])\\s*", "\\s+"};

    private static List<String> pack(String text, String lang, double size, double width, int level) {
        List<String> out = new ArrayList<>();
        if (fits(text, lang, size, width)) { out.add(text); return out; }
        if (level >= SPLITS.length) {                       // no break points left: cut in the middle of a character cluster
            BreakIterator bi = BreakIterator.getCharacterInstance();
            bi.setText(text);
            int mid = bi.preceding(text.length() / 2 + 1);
            if (mid <= 0 || mid >= text.length()) { out.add(text); return out; }
            out.addAll(pack(text.substring(0, mid), lang, size, width, level));
            out.addAll(pack(text.substring(mid), lang, size, width, level));
            return out;
        }
        String[] parts = text.split(SPLITS[level]);
        if (parts.length < 2) return pack(text, lang, size, width, level + 1);
        String cur = "";
        for (String p : parts) {
            if (p.isEmpty()) continue;
            String joined = cur.isEmpty() ? p : cur + (level == 0 || level == 1 ? " " : " ") + p;
            if (cur.isEmpty() || fits(joined, lang, size, width)) { cur = joined; continue; }
            out.addAll(pack(cur, lang, size, width, level + 1));
            cur = p;
        }
        if (!cur.isEmpty()) out.addAll(pack(cur, lang, size, width, level + 1));
        return out;
    }

    /** Biggest font size (up to max) at which the whole line still fits inside the box. */
    private static double fitSize(String text, String lang, double max, double width, double height) {
        double size = max;
        while (size > 28) {
            javafx.scene.text.Text t = new javafx.scene.text.Text(text);
            t.setFont(Fx.text(lang, size));
            t.setLineSpacing(size * 0.18);
            t.setWrappingWidth(width);
            if (t.getLayoutBounds().getHeight() <= height) break;
            size -= 2;
        }
        return size;
    }

    private void startTyping() {
        stopTyping();
        double cps = Session.settings.cps();
        if (cps <= 0) { textLabel.setText(fullText); typingNow = false; return; }
        List<Integer> cuts = new ArrayList<>();
        BreakIterator it = BreakIterator.getCharacterInstance();   // whole grapheme clusters: safe for Burmese
        it.setText(fullText);
        for (int e = it.next(); e != BreakIterator.DONE; e = it.next()) cuts.add(e);
        textLabel.setText("");
        typingNow = true;
        final int[] n = {0};
        typing = new Timeline(new KeyFrame(Duration.millis(1000.0 / cps), e -> {
            n[0]++;
            if (n[0] >= cuts.size()) { textLabel.setText(fullText); typingNow = false; stopTyping(); }
            else textLabel.setText(fullText.substring(0, cuts.get(n[0] - 1)));
        }));
        typing.setCycleCount(Math.max(1, cuts.size()));
        typing.play();
    }

    private void stopTyping() { if (typing != null) { typing.stop(); typing = null; } }

    private void advance() {
        if (!dlgLayer.isVisible()) return;
        if (typingNow) { stopTyping(); textLabel.setText(fullText); typingNow = false; return; }
        App.sfx("click");
        if (lineIdx < lines.size() - 1) { lineIdx++; showLine(); return; }
        dlgLayer.setVisible(false);
        if (faceCardLife != null) faceCardLife.stop();
        clearStage();
        boolean restoreMusic = dialogueMusic;
        dialogueMusic = false;
        Runnable d = lineDone;
        lineDone = null;
        updateHud();
        if (d != null) d.run();
        // Confession music hands back to the room; if the dialogue triggered the ending, the ending theme takes over.
        if (restoreMusic && !ended && !dlgLayer.isVisible()) restoreSceneMusic();
    }

    private void stepBackLine() {
        if (!dlgLayer.isVisible() || lineIdx == 0) return;
        lineIdx--;
        showLine();
    }


    // ------------------------------------------------------------------ big characters (visual-novel style)
    private static final double HALF = 0.56, HALF_H = 400, HALF_W = 420;
    private final Map<String, ImageView> stageViews = new LinkedHashMap<>();
    private final Map<String, Boolean> stageRight = new LinkedHashMap<>();
    private final Map<String, Double> stageCx = new LinkedHashMap<>();
    private final List<Timeline> stageIdles = new ArrayList<>();
    private final Map<ImageView, Timeline> stageDimAnims = new HashMap<>();
    private final Map<ImageView, Timeline> stageMoodAnims = new HashMap<>();

    private void stopStageAnims() {
        Motion.stopAll(stageIdles);
        stageIdles.clear();
        for (Timeline t : stageDimAnims.values()) if (t != null) t.stop();
        stageDimAnims.clear();
        for (Timeline t : stageMoodAnims.values()) if (t != null) t.stop();
        stageMoodAnims.clear();
    }

    /** Up to two speakers are shown large, the detective on the left, the other person on the right. */
    private void buildStage(List<Ui.Line> ls) {
        stopStageAnims();
        stage.getChildren().clear();
        stageViews.clear();
        stageRight.clear();
        stageCx.clear();
        List<String> sp = new ArrayList<>();
        for (Ui.Line l : ls) {
            Story.Chr c = STORY.chars.get(l.speaker);
            if (c != null && c.sprite != null && Fx.exists(c.sprite) && !sp.contains(l.speaker)) sp.add(l.speaker);
        }
        if (sp.isEmpty()) { objLayer.setVisible(true); return; }
        if (sp.contains("detective")) { sp.remove("detective"); sp.add(0, "detective"); }
        if (sp.size() > 2) sp = new ArrayList<>(sp.subList(0, 2));
        Rectangle shade = new Rectangle(App.W, App.H, Color.rgb(0, 0, 0, 0.30));
        stage.getChildren().add(shade);
        objLayer.setVisible(false);
        hoverLabel.setVisible(false);
        for (int i = 0; i < sp.size(); i++) {
            String id = sp.get(i);
            boolean right = sp.size() == 2 ? i == 1 : !"detective".equals(id);
            Story.Chr chr = STORY.chars.get(id);
            boolean case3 = "case3".equals(caseId);
            javafx.scene.image.Image im = case3 ? Case3Sprites.dialogueSprite(chr.sprite) : Fx.img(chr.sprite);
            ImageView v = new ImageView(im);
            v.setPreserveRatio(true);
            // half body only: head, chest and arms (the lower half would be hidden behind the dialogue box anyway)
            v.setViewport(new Rectangle2D(0, 0, im.getWidth(), im.getHeight() * HALF));
            v.setFitHeight(HALF_H);
            v.setFitWidth(HALF_W);
            if (case3 && chr.facing != null) {
                String want = right ? "left" : "right";
                v.setScaleX(want.equalsIgnoreCase(chr.facing) ? 1 : -1);
            }
            double w = v.getBoundsInLocal().getWidth();
            double h = v.getBoundsInLocal().getHeight();
            double cx = right ? App.W - 300 : 300;
            v.setLayoutX(cx - w / 2);
            v.setLayoutY(App.H - 214 + 14 - h);
            v.setOpacity(0);
            v.setTranslateX(right ? 30 : -30);
            stageCx.put(id, cx);           // bottom edge tucked under the dialogue box
            stage.getChildren().add(v);
            stageViews.put(id, v);
            stageRight.put(id, right);
            ParallelTransition enter = new ParallelTransition(
                    new FadeTransition(Duration.millis(240), v),
                    new TranslateTransition(Duration.millis(280), v));
            ((FadeTransition) enter.getChildren().get(0)).setToValue(1);
            TranslateTransition tt = (TranslateTransition) enter.getChildren().get(1);
            tt.setToX(0);
            tt.setInterpolator(Interpolator.EASE_OUT);
            enter.play();
            if (case1) startStageBreath(v, i);
        }
    }

    /** Case 1: slow, tiny vertical breathing on each big stage character. */
    private void startStageBreath(ImageView v, int index) {
        Timeline t = new Timeline(
                new KeyFrame(Duration.ZERO, new KeyValue(v.translateYProperty(), 0, Interpolator.EASE_BOTH)),
                new KeyFrame(Duration.millis(1900 + index * 180), new KeyValue(v.translateYProperty(), -2.4, Interpolator.EASE_BOTH)),
                new KeyFrame(Duration.millis(3800 + index * 360), new KeyValue(v.translateYProperty(), 0, Interpolator.EASE_BOTH)));
        t.setCycleCount(Animation.INDEFINITE);
        t.setDelay(Duration.millis(320 + index * 420));
        stageIdles.add(t);
        t.play();
    }

    private void setStageImage(ImageView v, String speaker, javafx.scene.image.Image im) {
        v.setImage(im);
        v.setViewport(new Rectangle2D(0, 0, im.getWidth(), im.getHeight() * HALF));
        double w = v.getBoundsInLocal().getWidth(), h = v.getBoundsInLocal().getHeight();
        Double cx = stageCx.get(speaker);
        if (cx != null) { v.setLayoutX(cx - w / 2); v.setLayoutY(App.H - 214 + 14 - h); }
    }

    private void fadeSwapStageMood(ImageView v, String speaker, javafx.scene.image.Image im) {
        Timeline old = stageMoodAnims.remove(v);
        if (old != null) old.stop();
        double start = Math.max(0.55, v.getOpacity());
        Timeline dip = new Timeline(
                new KeyFrame(Duration.ZERO, new KeyValue(v.opacityProperty(), start)),
                new KeyFrame(Duration.millis(85), new KeyValue(v.opacityProperty(), 0.35, Interpolator.EASE_IN)));
        dip.setOnFinished(e -> {
            if (stageMoodAnims.get(v) != dip) return;
            setStageImage(v, speaker, im);
            Timeline rise = new Timeline(new KeyFrame(Duration.millis(150),
                    new KeyValue(v.opacityProperty(), 1, Interpolator.EASE_OUT)));
            stageMoodAnims.put(v, rise);
            rise.setOnFinished(ev -> stageMoodAnims.remove(v, rise));
            rise.play();
        });
        stageMoodAnims.put(v, dip);
        dip.play();
    }

    private void setFaceImage(javafx.scene.image.Image img) {
        if (img == null || faceView.getImage() == img) return;
        faceView.setImage(img);
        if (case1) Motion.popIn(faceView, 190, 0.94);
    }

    /** Swaps the speaker's big picture and face card for the mood of this line (think, confused...); falls back to the normal ones. */
    private void applyMood(Ui.Line l) {
        Story.Chr c = STORY.chars.get(l.speaker);
        if (c == null) return;
        ImageView v = stageViews.get(l.speaker);
        if (v != null && c.sprite != null) {
            String path = c.sprite;
            if (l.mood != null) { String p = c.sprite.replace(".png", "_" + l.mood + ".png"); if (Fx.exists(p)) path = p; }
            javafx.scene.image.Image im = "case3".equals(caseId) ? Case3Sprites.dialogueSprite(path) : Fx.img(path);
            Timeline running = stageMoodAnims.remove(v);
            if (running != null) { running.stop(); v.setOpacity(1); }
            if (im != null && v.getImage() != im) {
                if (case1 && v.getOpacity() >= 0.99) fadeSwapStageMood(v, l.speaker, im);
                else setStageImage(v, l.speaker, im);
            }
        }
        if (c.face != null && l.mood != null && faceView.isVisible()) {
            String f = c.face.replace(".png", "_" + l.mood + ".png");
            if (Fx.exists(f)) setFaceImage(Fx.img(f));
        }
    }

    private void clearStage() {
        stopStageAnims();
        stage.getChildren().clear();
        stageViews.clear();
        stageRight.clear();
        objLayer.setVisible(true);
    }

    /** Speaker is bright, the listener is dimmed; the name tag sits on the speaker's side of the box. */
    private void positionName(String speaker) {
        if (!case1) {
            for (Map.Entry<String, ImageView> e : stageViews.entrySet()) {
                boolean me = e.getKey().equals(speaker);
                e.getValue().setEffect(me ? null : new ColorAdjust(0, -0.25, -0.5, 0));
            }
            return;
        }
        for (Map.Entry<String, ImageView> e : stageViews.entrySet()) {
            boolean me = e.getKey().equals(speaker);
            ImageView v = e.getValue();
            ColorAdjust eff;
            if (v.getEffect() instanceof ColorAdjust ca) eff = ca;
            else {
                eff = new ColorAdjust();
                v.setEffect(eff);
            }
            Timeline old = stageDimAnims.remove(v);
            if (old != null) old.stop();
            Timeline t = new Timeline(new KeyFrame(Duration.millis(220),
                    new KeyValue(eff.saturationProperty(), me ? 0 : -0.25, Interpolator.EASE_BOTH),
                    new KeyValue(eff.brightnessProperty(), me ? 0 : -0.5, Interpolator.EASE_BOTH)));
            stageDimAnims.put(v, t);
            t.setOnFinished(ev -> stageDimAnims.remove(v, t));
            t.play();
        }
    }

    // ------------------------------------------------------------------ menu / choice
    private static String L(String lang, String my, String en, String ja) {
        return "my".equals(lang) ? my : "ja".equals(lang) ? ja : en;
    }

    @Override public void menu(Story.Menu menu, List<Story.Option> visible, IntConsumer picked) {
        VBox box = new VBox(11);
        box.setAlignment(Pos.CENTER_LEFT);
        String lang = Session.settings.lang;
        if (menu.title != null) {
            Label t = new Label(menu.title.get(lang));
            t.setFont(Fx.text(lang, 32));
            t.setTextFill(Color.web("#f1e8cc"));
            t.setWrapText(true);
            t.setMaxWidth(800);
            t.setStyle("-fx-padding: 0 0 9 2;"
                    + " -fx-border-color: transparent transparent rgba(201,162,74,0.8) transparent;"
                    + " -fx-border-width: 0 0 1.5 0; " + Fx.cssFont(lang));
            if (pixel) {
                t.setFont(PixelTheme.font(lang, 32));
                t.setTextFill(Color.web("#f2f2f2"));
                t.setStyle(PixelTheme.title(lang));
            }
            box.getChildren().add(t);
        }
        for (int i = 0; i < visible.size(); i++) {
            final int idx = i;
            box.getChildren().add(optionButton(visible.get(i).label.get(lang), lang, visible.get(i).seen, () -> { closeMenu(); picked.accept(idx); }));
        }
        Button goodbye = optionButton(L(lang, "ပြန်သွားမည်", "Goodbye", "さようなら"), lang, false, () -> { closeMenu(); picked.accept(-1); });
        presentList(box, goodbye);
    }

    @Override public void choice(List<Story.Choice> visible, IntConsumer picked) {
        VBox box = new VBox(11);
        box.setAlignment(Pos.CENTER_LEFT);
        String lang = Session.settings.lang;
        for (int i = 0; i < visible.size(); i++) {
            final int idx = i;
            box.getChildren().add(optionButton(visible.get(i).label.get(lang), lang, false, () -> { closeMenu(); picked.accept(idx); }));
        }
        presentList(box, null);
    }

    /** A dossier-style answer card: dark card, gold left rule and diamond marker, colour-only hover. */
    private Button optionButton(String text, String lang, boolean seen, Runnable r) {
        Button b = new Button(text);
        b.setWrapText(true);
        b.setMaxWidth(Double.MAX_VALUE);
        b.setMinWidth(600);
        b.setAlignment(Pos.CENTER_LEFT);
        b.setFont(Fx.text(lang, 26));
        b.setFocusTraversable(false);
        final Rectangle mark = new Rectangle(9, 9);
        mark.setRotate(45);
        mark.setFill(Color.web(seen ? "#6b5f45" : "#c9a24a"));
        mark.setMouseTransparent(true);
        b.setGraphic(mark);
        b.setGraphicTextGap(18);
        // "seen" = dialogue already finished for this option: dark/dim card so the player knows.
        final String idle = seen
                ? "-fx-background-color: linear-gradient(to right, rgba(28,26,23,0.94), rgba(17,16,15,0.90));"
                    + " -fx-text-fill: #8d8571; -fx-border-color: #3d372c; -fx-border-width: 1 1 1 4;"
                    + " -fx-padding: 12 24 12 20; -fx-background-radius: 4; -fx-border-radius: 4;"
                : "-fx-background-color: linear-gradient(to right, rgba(36,30,23,0.97), rgba(19,17,15,0.95));"
                    + " -fx-text-fill: #efe6d2; -fx-border-color: #6b5a30 #463c2b #463c2b #c9a24a; -fx-border-width: 1 1 1 4;"
                    + " -fx-padding: 12 24 12 20; -fx-background-radius: 4; -fx-border-radius: 4;"
                    + " -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.55), 10, 0.15, 0, 3);";
        final String lit = seen
                ? "-fx-background-color: linear-gradient(to right, rgba(52,47,40,0.96), rgba(30,28,24,0.94));"
                    + " -fx-text-fill: #b3aa93; -fx-border-color: #5a5140 #5a5140 #5a5140 #8a7440; -fx-border-width: 1 1 1 4;"
                    + " -fx-padding: 12 24 12 20; -fx-background-radius: 4; -fx-border-radius: 4;"
                    + " -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.55), 10, 0.15, 0, 3);"
                : "-fx-background-color: linear-gradient(to right, rgba(66,50,27,0.97), rgba(34,27,18,0.96));"
                    + " -fx-text-fill: #fff6d8; -fx-border-color: #c9a24a; -fx-border-width: 1 1 1 4;"
                    + " -fx-padding: 12 24 12 20; -fx-background-radius: 4; -fx-border-radius: 4;"
                    + " -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.55), 12, 0.2, 0, 3);";
        final String font = Fx.cssFont(lang) + " -fx-font-size: 26px;";
        b.setStyle(idle + " " + font);
        b.setOnMouseEntered(e -> { b.setStyle(lit + " " + font); mark.setFill(Color.web(seen ? "#9a8a62" : "#ffe08a")); });
        b.setOnMouseExited(e -> { b.setStyle(idle + " " + font); mark.setFill(Color.web(seen ? "#6b5f45" : "#c9a24a")); });
        if (pixel) { b.setFont(PixelTheme.font(lang, 26)); PixelTheme.option(b, mark, lang, seen); }
        b.setOnAction(e -> { App.sfx("click"); r.run(); });
        Cursors.handButton(b);
        return b;
    }

    /** Long question lists scroll in the middle while Goodbye stays pinned below, so the menu can always be closed. */
    private void presentList(VBox box, Button footer) {
        menuOpen = true;
        closeOverlay();
        Pane shade = new Pane();
        shade.setPrefSize(App.W, App.H);
        shade.setStyle("-fx-background-color: rgba(0,0,0," + (pixel ? 0.68 : 0.52) + ");");
        shade.setOnMouseClicked(e -> e.consume());

        final double width = 880;
        box.setPrefWidth(width - 16);
        box.setMinWidth(0);
        box.setMaxWidth(width - 16);
        box.setStyle("-fx-padding: 4 8 4 6;");

        ScrollPane scroll = new ScrollPane(box);
        scroll.setFitToWidth(true);
        scroll.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        scroll.setVbarPolicy(ScrollPane.ScrollBarPolicy.AS_NEEDED);
        scroll.setPrefWidth(width);
        scroll.setMinWidth(width);
        scroll.setMaxWidth(width);
        scroll.setFocusTraversable(false);
        scroll.setStyle("-fx-background: transparent; -fx-background-color: transparent; -fx-padding: 0;"
                + " -fx-background-insets: 0; -fx-border-color: transparent;");

        VBox panel = new VBox(11);
        panel.setPrefWidth(width);
        panel.setMaxWidth(width);
        panel.getChildren().add(scroll);
        if (footer != null) panel.getChildren().add(footer);
        panel.setLayoutX((App.W - width) / 2);
        overlay.getChildren().addAll(shade, panel);
        overlay.applyCss();
        overlay.layout();

        double footerH = footer == null ? 0 : footer.prefHeight(width) + 11;
        double maxContentH = Math.max(140, App.H - 48 - footerH);
        double contentH = box.prefHeight(width - 24) + 8;
        double viewportH = Math.min(contentH, maxContentH);
        scroll.setPrefViewportHeight(viewportH);
        scroll.setMinHeight(viewportH);
        scroll.setMaxHeight(viewportH);
        overlay.applyCss();
        overlay.layout();

        double panelH = panel.prefHeight(width);
        panel.setLayoutY(Math.max(24, (App.H - panelH) / 2));
        // No entrance animation on the question/answer boxes.
        updateHud();
    }

    private void closeMenu() {
        menuOpen = false;
        overlay.getChildren().clear();
        updateHud();
    }

    // ------------------------------------------------------------------ viewer (evidence images, items)
    @Override public void show(List<String> images, Runnable done) { viewer(images, null, null, done); }
    @Override public void show(List<String> images, game.engine.Text caption, Runnable done) {
        viewer(images, null, caption == null ? null : caption.get(Fx.lang()), done, UiText.of("click anywhere to continue"));
    }

    private void viewer(List<String> images, String title, String caption, Runnable done) {
        viewer(images, title, caption, done, UiText.of("click anywhere to close"));
    }

    private void viewer(List<String> images, String title, String caption, Runnable done, String prompt) {
        closeOverlay();
        App.sfx("page");
        Pane shade = new Pane();
        shade.setPrefSize(App.W, App.H);
        shade.setStyle("-fx-background-color: rgba(4,4,8,0.74);");
        HBox row = new HBox(24);
        row.setAlignment(Pos.CENTER);
        row.setPrefSize(App.W, App.H - 150);
        final boolean twoSided = images.size() == 2 && Fx.exists(images.get(0)) && Fx.exists(images.get(1));
        double each = twoSided ? 560 : Math.min(560, (App.W - 160 - 24 * (images.size() - 1)) / Math.max(1, images.size()));
        for (String p : (twoSided ? images.subList(0, 1) : images)) {
            if (!Fx.exists(p)) continue;
            ImageView v = new ImageView(Fx.img(p));
            v.setPreserveRatio(true);
            v.setFitWidth(each);
            v.setFitHeight(App.H - 190);
            v.setEffect(new javafx.scene.effect.DropShadow(26, Color.rgb(0, 0, 0, 0.85)));
            row.getChildren().add(v);
        }
        row.setLayoutY(20);
        VBox text = new VBox(4);
        text.setAlignment(Pos.CENTER);
        text.setPrefWidth(App.W);
        text.setLayoutY(App.H - 150);
        text.setEffect(new javafx.scene.effect.DropShadow(8, Color.BLACK));
        String lang = Fx.lang();
        if (title != null) { Label t = new Label(title); t.setStyle(Fx.cssFont(lang)); t.setFont(Fx.text(lang, 34)); t.setTextFill(Color.web("#e6dfd0")); text.getChildren().add(t); }
        if (caption != null && !caption.isEmpty()) {
            Label c = new Label(caption);
            c.setStyle(Fx.cssFont(lang));
            c.setFont(Fx.text(lang, Fx.big(16)));
            c.setTextFill(Color.web("#bbaa88"));
            c.setWrapText(true);
            c.setMaxWidth(900);
            c.setAlignment(Pos.CENTER);
            text.getChildren().add(c);
        }
        text.getChildren().add(Fx.label(twoSided ? UiText.of("click the picture to flip it  \u00b7  click outside to close") : prompt, 13, Color.web("#777777")));
        overlay.getChildren().addAll(shade, row, text);
        Motion.slideFadeIn(shade, 0, 0, 180, 0);
        Motion.slideFadeIn(text, 0, 10, 220, 80);
        overlayClose = () -> { overlay.getChildren().clear(); overlayClose = null; updateHud(); if (done != null) done.run(); };
        Cursors.hand(shade);
        Cursors.hand(row);
        shade.setOnMouseClicked(e -> { e.consume(); closeViewer(); });
        row.setOnMouseClicked(e -> { e.consume(); closeViewer(); });
        if (twoSided && !row.getChildren().isEmpty()) {
            ImageView face = (ImageView) row.getChildren().get(0);
            boolean[] back = {false};
            row.setPickOnBounds(false);          // clicks beside the picture reach the shade and close it
            face.setOnMouseClicked(e -> {
                e.consume();
                back[0] = !back[0];
                face.setImage(Fx.img(images.get(back[0] ? 1 : 0)));
                App.sfx("page");
            });
        }
        updateHud();
    }

    private void closeViewer() { if (overlayClose != null) { Runnable r = overlayClose; r.run(); } }

    private void closeOverlay() {
        overlay.getChildren().clear();
        overlayClose = null;
        menuOpen = false;
    }

    // ------------------------------------------------------------------ puzzles
    @Override public void puzzle(String id, Consumer<Boolean> result) {
        closeOverlay();
        // Detective Board puzzle: full-screen, drag notebook notes; returns to this scene + runs `then` on solve.
        if ("detective_board".equals(id)) {
            puzzleOpen = true;
            updateHud();
            // Let the dialogue/event finish before swapping the entire application screen.
            // Construct the board first so a failed build cannot leave the player with audio only.
            Platform.runLater(() -> {
                try {
                    DetectiveBoardScreen board = new DetectiveBoardScreen(STORY, st, () -> {
                        puzzleOpen = false;
                        App.show(this);          // return to normal game scene
                        restoreSceneMusic();     // hand the audio back to the room (or to the ending that follows)
                        updateHud();
                        recordBoardCompletionIfNeeded();   // save board credit before any `then` actions can end the case
                        result.accept(true);     // solved -> run `then`
                    }, () -> save(false), caseId, () -> {
                        puzzleOpen = false;
                        updateHud();
                        save(false);
                        App.show(this);          // Back from the board: return without solving/advancing
                        restoreSceneMusic();
                        result.accept(false);    // cancel the puzzle branch (no `then` actions run)
                    });
                    App.show(board);
                    Platform.runLater(() -> {
                        if (App.current() == board) App.AUDIO.playMusic(DEDUCTION_BOARD_MUSIC);
                    });
                } catch (RuntimeException ex) {
                    ex.printStackTrace();
                    puzzleOpen = false;
                    updateHud();
                    restoreSceneMusic();
                    toast(UiText.of("Could not open the Detective Board. Please try again."));
                    result.accept(false);
                }
            });
            return;
        }
        final Pane[] holder = new Pane[1];
        Consumer<Boolean> finish = ok -> {
            if (holder[0] != null) overlay.getChildren().remove(holder[0]);
            puzzleOpen = false;
            updateHud();
            result.accept(ok);
        };
        Pane p;
        Runnable onHintProgress = () -> { updateHud(); save(false); };
        if ("c3_lock".equals(id)) p = new Case3LockPuzzle(finish);
        else if ("c3_ledger".equals(id)) p = new Case3LedgerPuzzle(finish);
        else if ("key".equals(id)) p = new KeyPuzzle(finish, STORY, st, onHintProgress, caseId);
        else if ("ascii".equals(id)) p = new AsciiPuzzle(finish, STORY, st, onHintProgress, caseId);
        else if ("plan".equals(id)) p = new PlanPuzzle(finish, STORY, st, onHintProgress, caseId);
        else if ("phonelock".equals(id)) p = new PhoneLockPuzzle(finish, STORY, st, onHintProgress, caseId);
        else if ("timeline".equals(id)) p = "case1".equals(caseId)
                ? new Case1TimelinePuzzle(finish, STORY, st, onHintProgress, caseId)
                : new TimelinePuzzle(finish, STORY, st, onHintProgress, caseId);
        else if ("newspaper".equals(id)) p = new NewspaperPuzzle(finish, STORY, st, onHintProgress, caseId);
        else if ("c5_method".equals(id)) p = new MethodPuzzle(finish, STORY, st, onHintProgress, caseId);
        else if (STORY.puzzles != null && STORY.puzzles.containsKey(id) && "spot".equals(STORY.puzzles.get(id).type))
            p = new SpotPuzzle(finish, STORY, st, onHintProgress, caseId, id);
        else if (STORY.puzzles != null && STORY.puzzles.containsKey(id) && "choices".equals(STORY.puzzles.get(id).type))
            p = new ComparePuzzle(finish, STORY, st, onHintProgress, caseId, id);
        else if ("language".equals(id)) p = new LanguagePuzzle(finish, STORY, st, onHintProgress, caseId);
        else {
            // Unknown puzzle ids must never silently open an unrelated puzzle.
            System.err.println("[GameScreen] unknown puzzle id: " + id);
            finish.accept(false);
            return;
        }
        holder[0] = p;
        overlay.getChildren().add(p);
        // Instant: no fade/slide/scale on the question box when it opens.
        p.setOpacity(1);
        p.setScaleX(1);
        p.setScaleY(1);
        p.setTranslateX(0);
        p.setTranslateY(0);
        puzzleOpen = true;
        updateHud();
    }

    // ------------------------------------------------------------------ popup (closed with the button, a click, Enter or Esc)
    @Override public void popup(String title, String text, Runnable done) {
        closeOverlay();
        hoverLabel.setVisible(false);
        App.sfx("evidence");
        String lang = Session.settings.lang;
        Pane shade = new Pane();
        shade.setPrefSize(App.W, App.H);
        shade.setStyle("-fx-background-color: rgba(0,0,0,0.6);");
        shade.setOnMouseClicked(e -> e.consume());
        Label head = new Label(title);
        head.setStyle("-fx-text-fill: #8e1b1b; -fx-font-size: 32px; -fx-font-weight: bold; " + Fx.cssFont(lang));
        Label body = new Label(text);
        body.setWrapText(true);
        body.setMaxWidth(640);
        body.setTextAlignment(javafx.scene.text.TextAlignment.CENTER);
        body.setStyle("-fx-text-fill: #1d1a14; -fx-font-size: 26px; " + Fx.cssFont(lang));
        VBox card = new VBox(18, head, body, Fx.button(L(lang, "အိုကေ", "OK", "OK"), this::closeViewer));
        card.setAlignment(Pos.CENTER);
        card.setPadding(new javafx.geometry.Insets(26, 36, 26, 36));
        card.setStyle(PANEL);
        card.setPrefWidth(720);
        card.setLayoutX((App.W - 720) / 2);
        card.layoutBoundsProperty().addListener((o, a, b) -> card.setLayoutY((App.H - b.getHeight()) / 2));
        overlay.getChildren().addAll(shade, card);
        overlayClose = () -> { overlay.getChildren().clear(); overlayClose = null; updateHud(); done.run(); };
        updateHud();
    }

    // ------------------------------------------------------------------ toast
    @Override public void toast(String message) {
        toastLabel.setText(message);
        toastLabel.setStyle(toastStyle(message));
        toastLabel.setVisible(true);
        toastLabel.applyCss();
        toastLabel.autosize();
        toastLabel.setLayoutX((App.W - toastLabel.getWidth()) / 2);
        toastLabel.setLayoutY(88);
        if (toastAnim != null) toastAnim.stop();
        toastAnim = new Timeline(
                new KeyFrame(Duration.ZERO,
                        new KeyValue(toastLabel.opacityProperty(), 0),
                        new KeyValue(toastLabel.translateYProperty(), -12)),
                new KeyFrame(Duration.millis(180),
                        new KeyValue(toastLabel.opacityProperty(), 1, Interpolator.EASE_OUT),
                        new KeyValue(toastLabel.translateYProperty(), 0, Interpolator.EASE_OUT)),
                new KeyFrame(Duration.millis(2400),
                        new KeyValue(toastLabel.opacityProperty(), 1),
                        new KeyValue(toastLabel.translateYProperty(), 0)),
                new KeyFrame(Duration.millis(2660),
                        new KeyValue(toastLabel.opacityProperty(), 0),
                        new KeyValue(toastLabel.translateYProperty(), -6)));
        toastAnim.setOnFinished(e -> {
            toastLabel.setVisible(false);
            toastLabel.setOpacity(1);
            toastLabel.setTranslateY(0);
        });
        toastAnim.playFromStart();
    }

    // ------------------------------------------------------------------ notebook / pause
    private void openNotebook() {
        if (!canAct()) return;
        App.sfx("page");
        showModal(NotebookPanel.create(runner, caseId, this::closeModal, () -> { closeModal(); runner.startReview(); }), true, () -> { updateHud(); save(false); });
    }

    private void openHints() {
        if (!canAct()) return;
        st.recordHintOpen();
        App.sfx("page");
        showModal(HintPanel.create(caseId, STORY, st, this::closeModal,
                () -> { updateHud(); save(false); }), true,
                () -> { updateHud(); save(false); });
    }

    private void pause() {
        if (hasModal()) return;
        save(true);
        showModal(PausePanel.create(this::closeModal, this::restartCase, this::pauseSettings, this::toOffice, App::exit), true, null);
    }

    private void pauseSettings() {
        showModal(SettingsPanel.create(() -> { closeModal(); pause(); }), true, () -> { App.saveSettings(); updateHud(); });
    }

    private void restartCase() {
        discardSave = true;
        final int pid = Session.pid;
        // Finish the clear before the fresh screen can write its first save, and never save this old run from leave().
        App.runOnBgAndWait(() -> SaveStore.clear(pid, caseId));
        App.show(new GameScreen(caseId, new GameState(), false));
    }

    private void toOffice() {
        save(true);
        App.show(new OfficeScreen());
    }

    // ------------------------------------------------------------------ ending
    @Override public void ending() {
        if (ended) return;
        ended = true;
        Story.AltEnding alt = STORY.altEnding(st);
        if (alt != null && alt.unansweredBoardCounts) {
            for (DetectiveBoardScreen.BoardQuestion q : DetectiveBoardScreen.questionList(caseId)) {
                if (!st.flags.contains(DetectiveBoardScreen.flagFor(q))) {
                    st.recordBoardAttempt(q.id, q.requiredNoteIds.size(), false);
                }
            }
        }
        CaseDefinition shown = alt == null ? caseDef : caseDef.withEnding(alt.headline, alt.finalWords);
        if (alt != null) {
            if (alt.hideCulprit) shown.killerName = null;
            shown.closedTitle = alt.title;
        }
        final String json = st.toJson();
        final int pid = Session.pid;
        final List<String> items = new ArrayList<>(st.inventory), notes = new ArrayList<>(st.notes.keySet());
        final game.engine.career.ScoreBreakdown breakdown = game.engine.career.ScoreCalculator.score(st, caseId);
        if (alt != null && "wrong".equals(alt.type)) {
            App.runOnBgAndWait(() -> {
                game.engine.history.EndingHistory.record(pid, caseDef, alt, st);
                SaveStore.clear(pid, caseId);
            });
            App.show(new EndingScreen(STORY.ending, shown, null));
            return;
        }
        // Persist completion + clues + career record before leaving the case so closing the game cannot lose it.
        final game.engine.career.CareerService.CompletionOutcome[] outcome =
                new game.engine.career.CareerService.CompletionOutcome[1];
        App.runOnBgAndWait(() -> {
            SaveStore.complete(pid, caseId, json);
            game.engine.history.EndingHistory.record(pid, caseDef, alt, st);
            SaveStore.clues(pid, caseId, items, notes);
            outcome[0] = game.engine.career.CareerService.recordCaseCompletion(pid, caseId, breakdown);
        });
        Runnable results = () -> App.show(new EndingScreen(STORY.ending, shown, outcome[0]));
        if (alt == null && STORY.teaser != null) App.show(new TeaserScreen(STORY.teaser, results));
        else results.run();
    }

    /** Records a completed Detective Board once per playthrough, unlocking board achievements immediately. */
    private void recordBoardCompletionIfNeeded() {
        if (st.boardCompletionRecorded) return;
        final boolean flawless = game.engine.career.CareerService.isFlawlessBoard(st, DetectiveBoardScreen.questionList(caseId).size());
        st.boardCompletionRecorded = true;
        save(true);                                       // persist the guard + first-attempt stats before `then` actions
        final int pid = Session.pid;
        App.BG.execute(() -> {
            final game.engine.career.CareerService.BoardOutcome outcome =
                    game.engine.career.CareerService.recordBoardCompletion(pid, caseId, flawless);
            if (!outcome.newlyUnlocked().isEmpty()) {
                Platform.runLater(() -> {
                    Screen host = App.current();
                    CareerNotifications.showAchievements(host != null ? host : this, outcome.newlyUnlocked());
                });
            }
        });
    }

    // ------------------------------------------------------------------ saving / clock
    private void tick() {
        if (ended) return;
        if (!hasModal()) st.playSeconds++;
        if (++sinceSave >= 30) save(false);
    }

    private void save(boolean now) {
        if (ended || Session.pid == 0 || st.scene == null) return;
        sinceSave = 0;
        final String json = st.toJson();
        final int pid = Session.pid;
        final List<String> items = new ArrayList<>(st.inventory), notes = new ArrayList<>(st.notes.keySet());
        Runnable job = () -> { SaveStore.save(pid, caseId, json); SaveStore.clues(pid, caseId, items, notes); };
        if (now) App.runOnBgAndWait(job);
        else App.BG.execute(job);
    }

    // ------------------------------------------------------------------ keys
    @Override public void key(KeyEvent e) {
        super.key(e);
        if (e.isConsumed()) return;
        KeyCode k = e.getCode();
        if (k == KeyCode.F2) { toggleEditor(); return; }
        if (hasModal()) return;
        if (transitioning) return;                 // keys stay inert while the room fades
        if (overlayClose != null) {
            if (k == KeyCode.SPACE || k == KeyCode.ENTER || k == KeyCode.ESCAPE) closeViewer();
            return;
        }
        if (k == KeyCode.ESCAPE) { pause(); return; }
        if (puzzleOpen) return;
        if (dlgLayer.isVisible()) {
            if (k == KeyCode.SPACE || k == KeyCode.ENTER) advance();
            else if (k == KeyCode.BACK_SPACE || k == KeyCode.LEFT) stepBackLine();
            return;
        }
        if (menuOpen || puzzleOpen || ended) return;
        if (k == KeyCode.N) openNotebook();
        else if (k == KeyCode.BACK_SPACE && canAct()) runner.leave();
        else if (k == KeyCode.G) openHints();
    }

    @Override public void leave() {
        if (!discardSave && !ended) save(true);          // flush progress on every exit (office, pause-exit, window close)
        stopIdles();
        if (transitionAnim != null) { transitionAnim.stop(); transitionAnim = null; }
        transitionQueue.clear();
        transitioning = false;
        transitionLayer.setVisible(false);
        transitionLayer.setMouseTransparent(true);
        stopTyping();
        stopStageAnims();
        if (faceCardLife != null) faceCardLife.stop();
        if (arrowBlink != null) arrowBlink.stop();
        if (badgePulse != null) badgePulse.stop();
        clueFx.getChildren().clear();
        for (Animation a : fxTimers) a.stop();
        if (clock != null) clock.stop();
        if (toastAnim != null) toastAnim.stop();
        if (dust != null) dust.stop();
        weather.show("");
        if (case1Ambience != null) case1Ambience.stop();
        case2Rain.leave();
    }

    /** A tiny camera push-in when a new scene appears, so rooms feel alive instead of swapping stills. */
    private void zoomBg() {
        bg.setScaleX(1.018);
        bg.setScaleY(1.018);
        case2Rain.setScaleX(1.018);
        case2Rain.setScaleY(1.018);
        Timeline t = new Timeline(new KeyFrame(Duration.millis(1100),
                new KeyValue(bg.scaleXProperty(), 1, Interpolator.EASE_OUT),
                new KeyValue(bg.scaleYProperty(), 1, Interpolator.EASE_OUT),
                new KeyValue(case2Rain.scaleXProperty(), 1, Interpolator.EASE_OUT),
                new KeyValue(case2Rain.scaleYProperty(), 1, Interpolator.EASE_OUT)));
        t.play();
    }

    // ------------------------------------------------------------------ background rules + left-edge exit (no Back button)
    /** Shows the picture of the scene right now (for example the store room without the wallet once it is taken). */
    private void showBg(Story.Scene sc, boolean fade) {
        String path = runner.bgOf(sc);
        if (path == null) return;
        if (!path.equals(bgPath)) {
            bgPath = path;
            bg.setImage(Fx.bg(path));
        }
        if ("case2".equals(caseId)) case2Rain.show(path);
        if (fade) {
            bg.setOpacity(0);
            FadeTransition f = new FadeTransition(Duration.millis(420), bg);
            f.setToValue(1);
            f.play();
        }
    }

    /** Rooms without a visible door: a thin strip on the left edge of the screen, "Leave" appears on hover. */
    private void buildEdge(Story.Scene sc) {
        edgeLayer.getChildren().clear();
        Story.Exit ex = sc.exit;
        if (ex == null || ex.scene == null || Boolean.FALSE.equals(ex.edge)) return;
        Rectangle zone = new Rectangle(0, 0, 40, App.H);
        zone.setFill(Color.rgb(255, 220, 120, 0.0));
        Cursors.hand(zone);
        Label tag = new Label("◀  " + (ex.label == null || ex.label.isEmpty() ? UiText.of("Leave") : ex.label));
        tag.setFont(Fx.ui(javafx.scene.text.FontWeight.BOLD, 34));
        tag.setTextFill(Color.WHITE);
        tag.setStyle("-fx-padding: 8 20 8 20; -fx-effect: dropshadow(gaussian, black, 10, 0.7, 0, 0);");
        tag.setLayoutX(52);
        tag.setLayoutY(App.H / 2 - 28);
        tag.setVisible(false);
        tag.setMouseTransparent(true);
        zone.setOnMouseEntered(e -> {
            if (!canAct() || editor) return;
            tag.setVisible(true);
            hoverLabel.setVisible(false);
        });
        zone.setOnMouseExited(e -> tag.setVisible(false));
        zone.setOnMouseClicked(e -> { if (canAct() && !editor) { tag.setVisible(false); runner.leave(); } });
        edgeLayer.getChildren().addAll(zone, tag);
    }

    // ------------------------------------------------------------------ horror atmosphere: vignette, film grain, flicker, creaks
    private void buildAtmosphere() {
        // A soft, slow breathing light from above plus drifting dust gives every room depth.
        Rectangle breath = new Rectangle(App.W, App.H);
        breath.setFill(new RadialGradient(0, 0, 0.42, 0.36, 0.72, true, CycleMethod.NO_CYCLE,
                new Stop(0, Color.rgb(255, 202, 118, 0.16)),
                new Stop(0.55, Color.rgb(255, 170, 70, 0.05)),
                new Stop(1, Color.TRANSPARENT)));
        breath.setMouseTransparent(true);
        FadeTransition breathing = new FadeTransition(Duration.seconds(6.5), breath);
        breathing.setFromValue(0.42);
        breathing.setToValue(1.0);
        breathing.setAutoReverse(true);
        breathing.setCycleCount(Animation.INDEFINITE);
        breathing.play();
        fxTimers.add(breathing);
        dust = new AmbientDust(App.W, App.H, 38, Color.rgb(235, 222, 190));
        dust.setOpacity(0.85);
        dust.start();

        Rectangle vig = new Rectangle(App.W, App.H);
        vig.setFill(new RadialGradient(0, 0, 0.5, 0.5, 0.78, true, CycleMethod.NO_CYCLE,
                new Stop(0.55, Color.TRANSPARENT), new Stop(1, Color.rgb(0, 0, 0, 0.70))));
        vig.setMouseTransparent(true);
        ImageView grain = new ImageView(Fx.img("ui/grain.png"));
        grain.setOpacity(0.10);
        grain.setMouseTransparent(true);
        fxBase.setClip(new Rectangle(App.W, App.H));
        fxBase.getChildren().addAll(breath, dust, vig, grain);
        Timeline jitter = new Timeline(new KeyFrame(Duration.millis(90), e -> {
            grain.setTranslateX(-rnd.nextInt(140));
            grain.setTranslateY(-rnd.nextInt(100));
        }));
        jitter.setCycleCount(Animation.INDEFINITE);
        jitter.play();
        fxTimers.add(jitter);
        PauseTransition ambient = new PauseTransition(Duration.seconds(25 + rnd.nextInt(30)));
        ambient.setOnFinished(e -> {
            if (canAct()) {
                if ("case2".equals(caseId) && rnd.nextInt(3) != 0) scare("thunder_soft", () -> { });   // storm outside the train
                else App.sfx(rnd.nextBoolean() ? "creak" : "whisper");
                if (rnd.nextInt(3) == 0) dipLight();
            }
            ambient.setDuration(Duration.seconds(25 + rnd.nextInt(35)));
            ambient.playFromStart();
        });
        ambient.play();
        fxTimers.add(ambient);
    }

    private void dipLight() {
        Rectangle r = new Rectangle(App.W, App.H, Color.BLACK);
        r.setOpacity(0);
        r.setMouseTransparent(true);
        fxTop.getChildren().add(r);
        Timeline t = new Timeline(
                new KeyFrame(Duration.ZERO, new KeyValue(r.opacityProperty(), 0)),
                new KeyFrame(Duration.millis(70), new KeyValue(r.opacityProperty(), 0.55)),
                new KeyFrame(Duration.millis(150), new KeyValue(r.opacityProperty(), 0.05)),
                new KeyFrame(Duration.millis(230), new KeyValue(r.opacityProperty(), 0.5)),
                new KeyFrame(Duration.millis(400), new KeyValue(r.opacityProperty(), 0)));
        t.setOnFinished(e -> fxTop.getChildren().remove(r));
        t.play();
    }

    // ------------------------------------------------------------------ elevator ride
    private static String ord(int n) { return n == 1 ? "1st" : n == 2 ? "2nd" : n == 3 ? "3rd" : n + "th"; }

    @Override public void elevator(int from, int to, String title, Runnable mid, Runnable done) {
        hoverLabel.setVisible(false);
        boolean up = to > from;
        Pane ov = new Pane();
        ov.setPrefSize(App.W, App.H);
        Rectangle l = new Rectangle(0, 0, App.W / 2, App.H), r = new Rectangle(App.W / 2, 0, App.W / 2, App.H);
        Paint metal = new LinearGradient(0, 0, 1, 0, true, CycleMethod.NO_CYCLE,
                new Stop(0, Color.web("#4b5260")), new Stop(0.5, Color.web("#9aa3b0")), new Stop(1, Color.web("#4b5260")));
        l.setFill(metal); r.setFill(metal);
        l.setStroke(Color.web("#22262e")); r.setStroke(Color.web("#22262e"));
        l.setStrokeWidth(4); r.setStrokeWidth(4);
        l.setTranslateX(-App.W / 2); r.setTranslateX(App.W / 2);

        Pane panel = new Pane();
        panel.setLayoutX(440); panel.setLayoutY(120); panel.setPrefSize(400, 330);
        panel.setStyle("-fx-background-color: #0b0b0b; -fx-border-color: #d9a441; -fx-border-width: 4; -fx-background-radius: 10; -fx-border-radius: 10;");
        Label arrow = new Label(up ? "▲" : "▼");
        arrow.setFont(Fx.ui(javafx.scene.text.FontWeight.BOLD, 96));
        arrow.setTextFill(Color.web("#ff9a2e"));
        arrow.setLayoutX(40); arrow.setLayoutY(70);
        Label num = new Label(String.valueOf(from));
        num.setFont(Fx.ui(javafx.scene.text.FontWeight.BOLD, 170));
        num.setTextFill(Color.web("#ff9a2e"));
        num.setLayoutX(190); num.setLayoutY(10);
        panel.getChildren().addAll(arrow, num);
        panel.setOpacity(0);

        Label txt = new Label((up ? UiText.of("Going up to the ") : UiText.of("Going down to the ")) + ord(to) + " floor...");
        txt.setFont(Fx.serif(40));
        txt.setTextFill(Color.web("#f7f0de"));
        txt.setPrefWidth(App.W); txt.setAlignment(Pos.CENTER); txt.setLayoutY(490);
        txt.setOpacity(0);
        Label big = new Label(ord(to).toUpperCase() + " FLOOR");
        big.setFont(Fx.serif(104));
        big.setTextFill(Color.web(GOLD_LT));
        big.setPrefWidth(App.W); big.setAlignment(Pos.CENTER); big.setLayoutY(240); big.setOpacity(0);
        Label sub = new Label(title == null ? "" : title);
        sub.setFont(Fx.serif(46));
        sub.setTextFill(Color.web("#f7f0de"));
        sub.setPrefWidth(App.W); sub.setAlignment(Pos.CENTER); sub.setLayoutY(380); sub.setOpacity(0);
        ov.getChildren().addAll(panel, txt, l, r, big, sub);
        fxTop.getChildren().add(ov);
        fxTop.setMouseTransparent(false);
        App.sfx("click");

        TranslateTransition cl = new TranslateTransition(Duration.millis(750), l); cl.setToX(0);
        TranslateTransition cr = new TranslateTransition(Duration.millis(750), r); cr.setToX(0);
        ParallelTransition close = new ParallelTransition(cl, cr);

        // doors open again on the new floor: the floor name fades in and out
        TranslateTransition ol = new TranslateTransition(Duration.millis(900), l); ol.setToX(-App.W / 2);
        TranslateTransition or = new TranslateTransition(Duration.millis(900), r); or.setToX(App.W / 2);
        FadeTransition bigIn = new FadeTransition(Duration.millis(450), big); bigIn.setToValue(1);
        FadeTransition subIn = new FadeTransition(Duration.millis(450), sub); subIn.setToValue(1);
        FadeTransition bigOut = new FadeTransition(Duration.millis(700), big); bigOut.setToValue(0); bigOut.setDelay(Duration.millis(1000));
        FadeTransition subOut = new FadeTransition(Duration.millis(700), sub); subOut.setToValue(0); subOut.setDelay(Duration.millis(1000));
        ParallelTransition open = new ParallelTransition(ol, or, bigIn, subIn, bigOut, subOut);
        open.setOnFinished(e -> { fxTop.getChildren().remove(ov); fxTop.setMouseTransparent(true); done.run(); });

        // the floor number counts while the lift moves
        Timeline ride = new Timeline();
        int steps = Math.abs(to - from);
        for (int i = 1; i <= steps; i++) {
            final int fl = from + (up ? i : -i);
            ride.getKeyFrames().add(new KeyFrame(Duration.millis(900.0 * i), e -> num.setText(String.valueOf(fl))));
        }
        ride.getKeyFrames().add(new KeyFrame(Duration.millis(900.0 * steps + 500)));
        Timeline blink = new Timeline(new KeyFrame(Duration.millis(300), e -> arrow.setOpacity(arrow.getOpacity() > 0.5 ? 0.2 : 1)));
        blink.setCycleCount(Animation.INDEFINITE);
        ride.setOnFinished(e -> {
            blink.stop();
            App.sfx("ding");
            panel.setOpacity(0); txt.setOpacity(0);
            open.play();
        });
        close.setOnFinished(e -> {
            App.sfx("elevator");
            mid.run();                                   // the new floor is drawn behind the closed doors
            panel.toFront(); txt.toFront();
            panel.setOpacity(1); txt.setOpacity(1);
            blink.play();
            ride.play();
        });
        close.play();
    }

    // ------------------------------------------------------------------ jump scares
    @Override public void scare(String kind, Runnable done) {
        if (kind == null) { done.run(); return; }
        if (kind.startsWith("ghost:")) { ghostScare(kind.substring(6), done); return; }   // "ghost:chars/xyz.png": dark figure of that sprite
        switch (kind) {
            case "thunder", "thunder_soft" -> {                       // lightning (double flash) and a rolling thunderclap
                boolean big = "thunder".equals(kind);
                Rectangle white = new Rectangle(App.W, App.H, Color.rgb(215, 225, 255)); white.setOpacity(0); white.setMouseTransparent(true);
                fxTop.getChildren().add(white);
                PauseTransition boom = new PauseTransition(Duration.millis(big ? 260 : 450));
                boom.setOnFinished(e -> App.sfx(big ? "thunder" : "rumble"));
                boom.play();
                double top = big ? 0.95 : 0.55;
                Timeline t = new Timeline(
                        new KeyFrame(Duration.ZERO, new KeyValue(white.opacityProperty(), 0)),
                        new KeyFrame(Duration.millis(50), new KeyValue(white.opacityProperty(), top)),
                        new KeyFrame(Duration.millis(130), new KeyValue(white.opacityProperty(), 0.08)),
                        new KeyFrame(Duration.millis(210), new KeyValue(white.opacityProperty(), top * 0.85)),
                        new KeyFrame(Duration.millis(520), new KeyValue(white.opacityProperty(), 0)));
                t.setOnFinished(e -> { fxTop.getChildren().remove(white); done.run(); });
                if (big) shake();
                t.play();
            }
            case "shadow" -> scare("thunder", () -> ghostScare("chars/c2_aungmyo.png", done));   // lightning shows a figure at the window
            case "flash" -> {
                App.sfx("stinger");
                Rectangle white = new Rectangle(App.W, App.H, Color.WHITE); white.setOpacity(0);
                Rectangle red = new Rectangle(App.W, App.H, Color.web("#a00000")); red.setOpacity(0);
                white.setMouseTransparent(true); red.setMouseTransparent(true);
                fxTop.getChildren().addAll(red, white);
                Timeline t = new Timeline(
                        new KeyFrame(Duration.ZERO, new KeyValue(white.opacityProperty(), 0)),
                        new KeyFrame(Duration.millis(60), new KeyValue(white.opacityProperty(), 0.95), new KeyValue(red.opacityProperty(), 0.5)),
                        new KeyFrame(Duration.millis(260), new KeyValue(white.opacityProperty(), 0)),
                        new KeyFrame(Duration.millis(900), new KeyValue(red.opacityProperty(), 0)));
                t.setOnFinished(e -> { fxTop.getChildren().removeAll(red, white); done.run(); });
                shake();
                t.play();
            }
            case "face" -> faceScare(done);
            case "ghost" -> ghostScare("chars/phyo.png", done);
            case "flicker" -> {
                App.sfx("flicker");
                Rectangle b = new Rectangle(App.W, App.H, Color.BLACK); b.setOpacity(0); b.setMouseTransparent(true);
                fxTop.getChildren().add(b);
                double[] o = {0.95, 0, 0.8, 0.1, 1, 0, 0.9, 0};
                Timeline t = new Timeline();
                for (int i = 0; i < o.length; i++)
                    t.getKeyFrames().add(new KeyFrame(Duration.millis(110.0 * (i + 1)), new KeyValue(b.opacityProperty(), o[i], Interpolator.DISCRETE)));
                t.setOnFinished(e -> { fxTop.getChildren().remove(b); done.run(); });
                t.play();
            }
            default -> {   // "whisper"
                App.sfx("whisper"); App.sfx("heartbeat");
                Rectangle b = new Rectangle(App.W, App.H, Color.BLACK); b.setOpacity(0); b.setMouseTransparent(true);
                fxTop.getChildren().add(b);
                Timeline t = new Timeline(
                        new KeyFrame(Duration.ZERO, new KeyValue(b.opacityProperty(), 0)),
                        new KeyFrame(Duration.millis(700), new KeyValue(b.opacityProperty(), 0.6)),
                        new KeyFrame(Duration.millis(1500), new KeyValue(b.opacityProperty(), 0)));
                t.setOnFinished(e -> { fxTop.getChildren().remove(b); done.run(); });
                t.play();
            }
        }
    }

    /** A pale ghost portrait pops up for a moment over the room, with a stinger and shake. */
    private void faceScare(Runnable done) {
        if (!Fx.exists("chars/ghost_face.png")) { scare("whisper", done); return; }
        App.sfx("stinger"); App.sfx("heartbeat");
        Image img = Fx.img("chars/ghost_face.png");
        ImageView g = new ImageView(img);
        g.setPreserveRatio(true);
        g.setSmooth(true);
        g.setFitHeight(App.H * 1.08);
        double w = img.getWidth() * (App.H * 1.08) / img.getHeight();
        double h = App.H * 1.08;
        g.setLayoutX((App.W - w) / 2);
        g.setLayoutY((App.H - h) / 2);
        g.setOpacity(0);
        g.setMouseTransparent(true);
        g.setEffect(new DropShadow(26, Color.rgb(180, 0, 0, 0.55)));
        fxTop.getChildren().add(g);
        Timeline t = new Timeline(
                new KeyFrame(Duration.ZERO, new KeyValue(g.opacityProperty(), 0),
                        new KeyValue(g.scaleXProperty(), 0.82), new KeyValue(g.scaleYProperty(), 0.82)),
                new KeyFrame(Duration.millis(60), new KeyValue(g.opacityProperty(), 1),
                        new KeyValue(g.scaleXProperty(), 1.03), new KeyValue(g.scaleYProperty(), 1.03)),
                new KeyFrame(Duration.millis(620), new KeyValue(g.opacityProperty(), 1),
                        new KeyValue(g.scaleXProperty(), 1.07), new KeyValue(g.scaleYProperty(), 1.07)),
                new KeyFrame(Duration.millis(880), new KeyValue(g.opacityProperty(), 0),
                        new KeyValue(g.scaleXProperty(), 1.12), new KeyValue(g.scaleYProperty(), 1.12)));
        t.setOnFinished(e -> { fxTop.getChildren().remove(g); done.run(); });
        shake();
        t.play();
    }

    /** The ghost jumpscare: the animated ghost lunges out of the dark with its dedicated audio/scream. */
    private static final String GHOST_GIF = "chars/ghost.gif";
    private static final String GHOST_SOUND = "ghost_scare";

    private void ghostScare(String sprite, Runnable done) {
        Fx.Gif gif = Fx.gif(GHOST_GIF);
        if (gif != null) { playGhostGif(gif, done); return; }
        if (!Fx.exists(sprite)) { done.run(); return; }
        App.sfx(GHOST_SOUND);
        ImageView g = new ImageView(Fx.img(sprite));
        g.setPreserveRatio(true);
        g.setFitHeight(780);
        ColorAdjust dark = new ColorAdjust();
        dark.setBrightness(-0.95);
        g.setEffect(dark);
        double w = g.getBoundsInLocal().getWidth();
        g.setLayoutX(rnd.nextBoolean() ? 160 : App.W - 160 - w);
        g.setLayoutY(-20);
        g.setOpacity(0);
        g.setMouseTransparent(true);
        fxTop.getChildren().add(g);
        Timeline t = new Timeline(
                new KeyFrame(Duration.ZERO, new KeyValue(g.opacityProperty(), 0)),
                new KeyFrame(Duration.millis(800), new KeyValue(g.opacityProperty(), 0.8)),
                new KeyFrame(Duration.millis(1200), new KeyValue(g.scaleXProperty(), 1.0), new KeyValue(g.scaleYProperty(), 1.0)),
                new KeyFrame(Duration.millis(1280), new KeyValue(g.scaleXProperty(), 1.35), new KeyValue(g.scaleYProperty(), 1.35), new KeyValue(g.opacityProperty(), 1)),
                new KeyFrame(Duration.millis(1400), new KeyValue(g.opacityProperty(), 0)));
        t.setOnFinished(e -> { fxTop.getChildren().remove(g); done.run(); });
        t.play();
    }

    /** Plays chars/ghost.gif frame by frame: it creeps out, lunges at the screen (with ghost_scare audio and shake), then vanishes. */
    private void playGhostGif(Fx.Gif gif, Runnable done) {
        App.sfx(GHOST_SOUND);
        List<Image> frames = gif.frames();
        Image first = frames.get(0);
        double fitH = 760;
        double fitW = first.getWidth() * fitH / first.getHeight();
        ImageView g = new ImageView(first);
        g.setPreserveRatio(true);
        g.setSmooth(true);
        g.setFitHeight(fitH);
        g.setLayoutX((App.W - fitW) / 2);
        g.setLayoutY((App.H - fitH) / 2 + 8);
        g.setOpacity(0);
        g.setMouseTransparent(true);
        fxTop.getChildren().add(g);

        double frameMs = gif.frameMs();
        double t0 = 40;
        double lungeEnd = t0 + frameMs * frames.size();   // 40 + 6*140 = 880ms
        Timeline t = new Timeline(
                new KeyFrame(Duration.ZERO, new KeyValue(g.imageProperty(), first), new KeyValue(g.opacityProperty(), 0)),
                new KeyFrame(Duration.millis(90), new KeyValue(g.opacityProperty(), 1)),
                new KeyFrame(Duration.millis(lungeEnd), new KeyValue(g.scaleXProperty(), 1.0), new KeyValue(g.scaleYProperty(), 1.0)),
                new KeyFrame(Duration.millis(lungeEnd + 170), new KeyValue(g.scaleXProperty(), 1.3), new KeyValue(g.scaleYProperty(), 1.3)),
                new KeyFrame(Duration.millis(lungeEnd + 550), new KeyValue(g.opacityProperty(), 1)),
                new KeyFrame(Duration.millis(lungeEnd + 1050), new KeyValue(g.opacityProperty(), 0),
                        new KeyValue(g.scaleXProperty(), 1.36), new KeyValue(g.scaleYProperty(), 1.36)));
        for (int i = 1; i < frames.size(); i++)
            t.getKeyFrames().add(new KeyFrame(Duration.millis(t0 + frameMs * i),
                    new KeyValue(g.imageProperty(), frames.get(i), Interpolator.DISCRETE)));
        PauseTransition hit = new PauseTransition(Duration.millis(lungeEnd));
        hit.setOnFinished(e -> shake());
        t.setOnFinished(e -> { fxTop.getChildren().remove(g); done.run(); });
        hit.play();
        t.play();
    }

    private void shake() {
        Node[] nodes = {bg, objLayer, stage};
        Timeline t = new Timeline();
        for (int i = 0; i < 8; i++) {
            double dx = (i % 2 == 0 ? 1 : -1) * (14 - i), dy = (i % 2 == 0 ? -1 : 1) * (10 - i);
            for (Node n : nodes) t.getKeyFrames().add(new KeyFrame(Duration.millis(40.0 * i),
                    new KeyValue(n.translateXProperty(), dx, Interpolator.DISCRETE), new KeyValue(n.translateYProperty(), dy, Interpolator.DISCRETE)));
        }
        for (Node n : nodes) t.getKeyFrames().add(new KeyFrame(Duration.millis(340), new KeyValue(n.translateXProperty(), 0), new KeyValue(n.translateYProperty(), 0)));
        t.play();
    }

    // ------------------------------------------------------------------ F2: hotspot editor (drag a box, it prints x,y,w,h in %)
    private Rectangle editBox;
    private double ex, ey;

    private void installEditor() {
        editorLayer.addEventFilter(MouseEvent.MOUSE_PRESSED, e -> {
            if (!editor) return;
            ex = e.getX(); ey = e.getY();
            editBox = new Rectangle(ex, ey, 1, 1);
            editBox.setFill(Color.rgb(80, 200, 255, 0.25));
            editBox.setStroke(Color.CYAN);
            editorLayer.getChildren().add(editBox);
        });
        editorLayer.addEventFilter(MouseEvent.MOUSE_DRAGGED, e -> {
            if (!editor || editBox == null) return;
            editBox.setX(Math.min(ex, e.getX())); editBox.setY(Math.min(ey, e.getY()));
            editBox.setWidth(Math.abs(e.getX() - ex)); editBox.setHeight(Math.abs(e.getY() - ey));
        });
        editorLayer.addEventFilter(MouseEvent.MOUSE_RELEASED, e -> {
            if (!editor || editBox == null) return;
            String s = String.format("\"x\": %.0f, \"y\": %.0f, \"w\": %.0f, \"h\": %.0f",
                    editBox.getX() * 100 / App.W, editBox.getY() * 100 / App.H, editBox.getWidth() * 100 / App.W, editBox.getHeight() * 100 / App.H);
            System.out.println("[hotspot] scene=" + st.scene + "  " + s);
            ClipboardContent cc = new ClipboardContent();
            cc.putString(s);
            Clipboard.getSystemClipboard().setContent(cc);
            toast("Copied: " + s);
            editorLayer.getChildren().remove(editBox);
            editBox = null;
        });
    }

    private void toggleEditor() {
        editor = !editor;
        editorLayer.setMouseTransparent(!editor);
        rebuildObjects();
        toast(editor ? "HOTSPOT EDITOR ON: drag a box, values are copied (F2 to leave)" : "Hotspot editor off");
    }
}
