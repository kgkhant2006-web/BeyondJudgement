package game.ui;

import game.db.Db;
import game.engine.career.CareerService;
import game.engine.career.CareerSnapshot;
import game.engine.career.Rank;
import javafx.animation.Animation;
import javafx.animation.Interpolator;
import javafx.animation.KeyFrame;
import javafx.animation.KeyValue;
import javafx.animation.Timeline;
import javafx.application.Platform;
import javafx.geometry.BoundingBox;
import javafx.geometry.Bounds;
import javafx.geometry.Insets;
import javafx.geometry.Point2D;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.effect.DropShadow;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.image.PixelFormat;
import javafx.scene.image.WritableImage;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.Pane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.paint.CycleMethod;
import javafx.scene.paint.LinearGradient;
import javafx.scene.paint.RadialGradient;
import javafx.scene.paint.Stop;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Rectangle;
import javafx.util.Duration;

import java.util.ArrayList;
import java.util.List;

/**
 * The detective's desk (hub) at night: a warm, top-down evidence desk built from layered art
 * (wooden desktop, framed cork evidence board with suspect cards and red string, raised props,
 * blurred near folders) with cursor-driven parallax and a magnifying glass that follows the
 * pointer. All navigation stays the same.
 */
public final class OfficeScreen extends Screen {
    /** Credits shown at the bottom. Edit freely: one string per line. */
    public static final String[] CREDITS = {
        "GROUP-4  PROJECT"
    };

    private static final double MENU_Y = 288;
    private static final String DESK_ART = "img/menu/evidence_desk.jpeg";
    private static final String BOARD_ART = "img/menu/evidence_board.jpeg";
    private static final String PROPS_ART = "img/menu/desk_props.png";
    private static Image boardLayerCache;

    private final List<Animation> anims = new ArrayList<>();
    private final List<Animation> hoverAnims = new ArrayList<>();
    private final Label idName = new Label();
    private final Label idRank = new Label();
    private final ImageView idAvatar = new ImageView();
    private final ImageView idEmblem = new ImageView();
    private Rank currentRank = Rank.ROOKIE;
    private ProfilePanel profilePanel;
    private ParticleSystem dust;
    private LampAnimation lamp;
    private RainWindow window;
    private RavenController raven;
    private DetectiveTag tag;
    private FilmGrain grain;
    private MenuParallax parallax;
    private MenuLens lens;
    private Button lensToggle;

    public OfficeScreen() {
        App.AUDIO.playMusic("menu_theme");   // looping main-menu theme

        // ---------- layered background (1440x810 with 80/45 bleed so parallax never shows an edge)
        // Far plane: dark wooden desktop, lamp light pool and loose case folders.
        Image deskArt = Fx.img(DESK_ART);
        Image boardArt = boardLayerArt(Fx.img(BOARD_ART));
        Image propsArt = Fx.img(PROPS_ART);

        Pane deskLayer = backgroundLayer();
        deskLayer.getChildren().add(layerImage(deskArt));
        // Evidence board: framed cork, suspect cards, photos, red string and cut-out letter tiles.
        Pane boardLayer = backgroundLayer();
        boardLayer.getChildren().add(layerImage(boardArt));
        // Raised props: coffee mug, note, photos, key, pen, wax seal and stamps.
        Pane propsLayer = backgroundLayer();
        ImageView propsView = layerImage(propsArt);
        propsLayer.getChildren().add(propsView);
        // A barely-there sway on the loose desk props, as if a draught passed the lamp.
        Timeline propSway = new Timeline(
                new KeyFrame(Duration.ZERO,
                        new KeyValue(propsView.translateXProperty(), 0, Interpolator.EASE_BOTH),
                        new KeyValue(propsView.translateYProperty(), 0, Interpolator.EASE_BOTH)),
                new KeyFrame(Duration.millis(5200),
                        new KeyValue(propsView.translateXProperty(), 2.6, Interpolator.EASE_BOTH),
                        new KeyValue(propsView.translateYProperty(), -1.4, Interpolator.EASE_BOTH)),
                new KeyFrame(Duration.millis(10400),
                        new KeyValue(propsView.translateXProperty(), -1.8, Interpolator.EASE_BOTH),
                        new KeyValue(propsView.translateYProperty(), 1.1, Interpolator.EASE_BOTH)));
        propSway.setCycleCount(Animation.INDEFINITE);
        propSway.play();
        anims.add(propSway);
        // Room ambience layer: hanging lamp, rainy night window, the perched raven and its
        // hanging detective tag. The layer itself only picks on its children so the clickable
        // tag works while every decorative child stays mouse-transparent.
        Pane roomFxLayer = backgroundLayer();
        roomFxLayer.setMouseTransparent(false);
        roomFxLayer.setPickOnBounds(false);
        lamp = new LampAnimation(MenuParallax.LW, MenuParallax.LH, LAMP_X, LAMP_TOP, LAMP_SCALE);
        lamp.start();
        window = new RainWindow(WINDOW_W, WINDOW_H);
        window.setLayoutX(WINDOW_X);
        window.setLayoutY(WINDOW_Y);
        window.start();
        tag = new DetectiveTag(this::openProfile);
        tag.setLayoutX(TAG_ANCHOR_X - DetectiveTag.W / 2.0);
        tag.setLayoutY(TAG_ANCHOR_Y);
        tag.start();
        raven = new RavenController();
        raven.setLayoutX(WINDOW_CENTER_X - RavenController.ANCHOR_X * RavenController.SCALE);
        raven.setLayoutY(SILL_TOP_Y - RavenController.FEET_Y * RavenController.SCALE);
        raven.setOnTakeoff(() -> {
            lamp.kick(0.35);
            if (tag != null) tag.kick(0.5);
        });
        raven.setOnLanding(() -> {
            lamp.kick(1.0);
            if (tag != null) tag.kick(1.0);
        });
        raven.setOnFeathers((sx, sy, count) -> emitFeathers(sx, sy, count));
        raven.start();
        roomFxLayer.getChildren().addAll(lamp, window, raven);

        // The hanging tag sits on its own clickable layer in front of the desk props so no
        // painted prop can cover the card, while keeping the same parallax depth as the window.
        Pane tagLayer = backgroundLayer();
        tagLayer.setMouseTransparent(false);
        tagLayer.setPickOnBounds(false);
        tagLayer.getChildren().add(tag);

        // Near foreground: out-of-focus case folders crowding the lower corners.
        Pane fgLayer = backgroundLayer();
        fgLayer.getChildren().add(layerImage("img/menu/desk_near.png"));

        // All layered artwork lives in one world container so the lens can take a truthful,
        // magnified snapshot of the actual animated content underneath the glass.
        Pane world = new Pane();
        world.setPrefSize(App.W, App.H);
        world.setMinSize(App.W, App.H);
        world.setMaxSize(App.W, App.H);
        world.setPickOnBounds(false);
        world.setMouseTransparent(false);
        world.getChildren().addAll(deskLayer, boardLayer, roomFxLayer, propsLayer, tagLayer, fgLayer);

        // Full-screen toggleable detective magnifying lens: glides after the cursor and shows a
        // real 2x magnified view of the scene beneath, plus optical inspection overlays.
        lens = new MenuLens(world);
        lens.addSpot(new InspectSpot(InspectSpot.Kind.RAVEN,
                () -> sceneBoundsToLocal(raven.bodySceneBounds()),
                () -> scenePointToLocal(raven.eyeScenePosition())));
        lens.addSpot(new InspectSpot(InspectSpot.Kind.LAMP,
                () -> sceneBoundsToLocal(localToSceneBounds(lamp,
                        new BoundingBox(lamp.bulbX() - 80, lamp.bulbY() - 78, 160, 140)))));
        lens.addSpot(new InspectSpot(InspectSpot.Kind.TAG,
                () -> sceneBoundsToLocal(localToSceneBounds(tag, tag.inspectBoundsLocal()))));
        lens.addSpot(new InspectSpot(InspectSpot.Kind.WINDOW,
                () -> sceneBoundsToLocal(localToSceneBounds(window,
                        new BoundingBox(-12, -12, WINDOW_W + 24, WINDOW_H + 24)))));

        // ---------- fixed cinematic atmosphere over the moving layers
        double bulbScreenX = lamp.bulbX() - MenuParallax.OX;
        double bulbScreenY = lamp.bulbY() - MenuParallax.OY;
        dust = new ParticleSystem(App.W, App.H, 0x0FF1CEL);
        dust.addDust(18, 0, 0, App.W, App.H, 0.82);
        dust.addLampGlows(10, bulbScreenX, bulbScreenY, 215, 140, 0.85);
        dust.addSparks(1, bulbScreenX, bulbScreenY + 18, 46, 30);
        dust.setOpacity(0.86);
        dust.start();

        Rectangle vignette = new Rectangle(App.W, App.H);
        vignette.setFill(new RadialGradient(0, 0, 0.5, 0.5, 0.78, true, CycleMethod.NO_CYCLE,
                new Stop(0.44, Color.rgb(0, 0, 0, 0)), new Stop(1, Color.rgb(8, 4, 2, 0.64))));
        vignette.setMouseTransparent(true);
        Rectangle leftShade = new Rectangle(0, 0, 590, App.H);
        leftShade.setFill(new LinearGradient(0, 0, 1, 0, true, CycleMethod.NO_CYCLE,
                new Stop(0, Color.rgb(8, 4, 2, 0.86)),
                new Stop(0.58, Color.rgb(8, 4, 2, 0.50)),
                new Stop(1, Color.rgb(8, 4, 2, 0))));
        leftShade.setMouseTransparent(true);
        Rectangle topShade = new Rectangle(0, 0, App.W, 146);
        topShade.setFill(new LinearGradient(0, 0, 0, 1, true, CycleMethod.NO_CYCLE,
                new Stop(0, Color.rgb(8, 4, 2, 0.40)), new Stop(1, Color.rgb(8, 4, 2, 0))));
        topShade.setMouseTransparent(true);
        Rectangle bottomShade = new Rectangle(0, App.H - 170, App.W, 170);
        bottomShade.setFill(new LinearGradient(0, 0, 0, 1, true, CycleMethod.NO_CYCLE,
                new Stop(0, Color.rgb(6, 3, 2, 0)), new Stop(1, Color.rgb(6, 3, 2, 0.70))));
        bottomShade.setMouseTransparent(true);
        grain = FilmGrain.screen(App.W, App.H, 0.42);
        grain.start();

        // ---------- title block (bureau archive lettering: brass kicker, ivory serif, burgundy ink)
        Label kicker = ArchiveTheme.type("A  DETECTIVE  MYSTERY", 12, ArchiveTheme.BRASS, true);
        kicker.setOpacity(0.95);
        Label title = new Label("BEYOND\nJUDGEMENT");
        title.setFont(Fx.ui(javafx.scene.text.FontWeight.BOLD, 61));
        title.setTextFill(ArchiveTheme.PAPER_LIGHT);
        title.setLineSpacing(-26);
        title.setEffect(new DropShadow(18, 3, 5, Color.rgb(0, 0, 0, 0.80)));

        Rectangle rule = new Rectangle(0, 2);
        rule.setFill(new LinearGradient(0, 0, 1, 0, true, CycleMethod.NO_CYCLE,
                new Stop(0, ArchiveTheme.BURGUNDY_BRIGHT),
                new Stop(0.55, ArchiveTheme.BRASS),
                new Stop(1, Color.rgb(201, 162, 74, 0))));
        rule.setOpacity(0.94);
        Timeline ruleIn = new Timeline(new KeyFrame(Duration.millis(620),
                new KeyValue(rule.widthProperty(), 320.0, Interpolator.EASE_OUT)));
        ruleIn.setDelay(Duration.millis(260));
        ruleIn.play();
        anims.add(ruleIn);

        Label sub = ArchiveTheme.type("T H E   W H I S P E R   P A T H", 14.5, ArchiveTheme.BURGUNDY_LIGHT, true);

        VBox head = new VBox();
        head.setSpacing(0);
        head.getChildren().addAll(kicker, title, rule, sub);
        VBox.setMargin(title, new Insets(7, 0, 8, 0));
        VBox.setMargin(sub, new Insets(10, 0, 0, 0));
        head.setLayoutX(72);
        head.setLayoutY(50);

        // ---------- archive index menu (file numbers + quiet dark-wood rows)
        String[] labels = {"START", "ACHIEVEMENT", "SETTINGS", "EXIT"};
        Runnable[] actions = {
                () -> App.show(new CaseScreen()),
                () -> App.show(new AchievementDashboardScreen()),
                () -> showModal(SettingsPanel.create(this::closeModal), true, App::saveSettings),
                App::exit
        };
        VBox menu = new VBox(5);
        for (int i = 0; i < labels.length; i++) {
            Button b = Fx.menuItem(labels[i], actions[i]);
            b.getStyleClass().add("office-item");
            Label index = ArchiveTheme.type(String.format("%02d", i + 1), 11, ArchiveTheme.BRASS, true);
            index.setOpacity(0.72);
            index.setMouseTransparent(true);
            b.setGraphic(index);
            b.setGraphicTextGap(15);
            b.setPrefSize(334, 46);
            b.setMinHeight(46);
            b.setMaxHeight(46);
            b.setMaxWidth(334);
            b.addEventHandler(MouseEvent.MOUSE_ENTERED, e -> animateShiftX(b, 6, 1.032, 150));
            b.addEventHandler(MouseEvent.MOUSE_EXITED, e -> animateShiftX(b, 0, 1.0, 210));
            b.addEventHandler(MouseEvent.MOUSE_PRESSED, e -> animateShiftX(b, 2, 0.972, 70));
            b.addEventHandler(MouseEvent.MOUSE_RELEASED, e -> animateShiftX(b, 6, 1.032, 130));
            menu.getChildren().add(b);
        }
        menu.setLayoutX(72);
        menu.setLayoutY(MENU_Y);

        // ---------- credits
        VBox credits = new VBox(3);
        credits.setAlignment(Pos.CENTER_LEFT);
        for (String c : CREDITS) {
            Label cl = ArchiveTheme.type(c, 11.5, Color.web("#bfae8d"), false);
            cl.setOpacity(0.78);
            credits.getChildren().add(cl);
        }
        credits.setLayoutX(72);
        credits.setLayoutY(App.H - 44);

        // ---------- detective ID slip (top-right, click for the profile card)
        String whoName = Session.name == null || Session.name.isBlank() ? "Detective" : Session.name;
        Pane idCard = new Pane();
        idCard.setId("office-identity");
        idCard.setLayoutX(App.W - 20 - 300);
        idCard.setLayoutY(22);
        idCard.setPrefSize(300, 56);
        idCard.setMinSize(300, 56);
        idCard.setMaxSize(300, 56);
        idCard.setRotate(0.8);
        idCard.setStyle(idCardStyle(false));
        Cursors.hand(idCard);
        idCard.setOnMouseEntered(e -> {
            idCard.setStyle(idCardStyle(true));
            animateTilt(idCard, 1.03, 0.0, 170);
        });
        idCard.setOnMouseExited(e -> {
            idCard.setStyle(idCardStyle(false));
            animateTilt(idCard, 1.0, 0.8, 220);
        });
        idCard.setOnMousePressed(e -> animateTilt(idCard, 0.99, 0.4, 80));
        idCard.setOnMouseReleased(e -> animateTilt(idCard, 1.03, 0.0, 130));
        idCard.setOnMouseClicked(e -> openProfile());
        Timeline idIn = Motion.slideFadeIn(idCard, 16, 0, 360, 150);
        if (idIn != null) anims.add(idIn);

        Pane avatarFrame = new Pane();
        avatarFrame.setLayoutX(7);
        avatarFrame.setLayoutY(6);
        avatarFrame.setPrefSize(46, 44);
        avatarFrame.setMinSize(46, 44);
        avatarFrame.setMaxSize(46, 44);
        idAvatar.setId("office-avatar");
        idAvatar.setFitWidth(44);
        idAvatar.setFitHeight(44);
        idAvatar.setPreserveRatio(true);
        idAvatar.setSmooth(true);
        idAvatar.setLayoutX(1);
        idAvatar.setLayoutY(0);
        avatarFrame.getChildren().add(idAvatar);
        idCard.getChildren().add(avatarFrame);

        idName.setText(whoName);
        idName.setId("office-name");
        idName.setFont(Fx.ui(javafx.scene.text.FontWeight.BOLD, 19));
        idName.setTextFill(ArchiveTheme.PAPER_LIGHT);
        idName.setLayoutX(62);
        idName.setLayoutY(7);
        idName.setMaxWidth(196);
        idName.setWrapText(false);

        idRank.setText(Rank.ROOKIE.displayName);
        idRank.setId("office-rank");
        idRank.setFont(ArchiveTheme.typeFont(11.5, true));
        idRank.setTextFill(ArchiveTheme.BRASS_LIGHT);
        idRank.setLayoutX(62);
        idRank.setLayoutY(29);
        idRank.setMaxWidth(196);

        idEmblem.setId("office-emblem");
        idEmblem.setFitWidth(30);
        idEmblem.setFitHeight(30);
        idEmblem.setPreserveRatio(true);
        idEmblem.setSmooth(true);
        idEmblem.setLayoutX(263);
        idEmblem.setLayoutY(13);
        idCard.getChildren().addAll(idName, idRank, idEmblem);
        applyIdentity(idName, idRank, idAvatar, idEmblem, Rank.ROOKIE, whoName);

        // Read the current career rank off the UI thread, then refresh the ID slip.
        final int pid = Session.pid;
        App.BG.execute(() -> {
            CareerSnapshot loaded;
            try { loaded = CareerService.buildDashboard(pid); }
            catch (Exception e) { loaded = null; }
            if (loaded == null) return;
            final CareerSnapshot snap = loaded;
            final Rank loadedRank = snap.rank == null ? Rank.ROOKIE : snap.rank;
            Platform.runLater(() -> {
                currentRank = loadedRank;
                String sessionName = Session.name;
                String shown = sessionName != null && !sessionName.isBlank() ? sessionName : snap.detectiveName;
                refreshIdentity(loadedRank, shown);
            });
        });

        // ---------- round "?" help badge with a fixed, soft brass halo (bottom-right)
        Circle helpHalo = new Circle(App.W - 34 - 23, App.H - 34 - 23, 40);
        helpHalo.setFill(new RadialGradient(0, 0, 0.5, 0.5, 0.5, true, CycleMethod.NO_CYCLE,
                new Stop(0, Color.rgb(255, 208, 122, 0.24)),
                new Stop(0.55, Color.rgb(255, 192, 104, 0.08)),
                new Stop(1, Color.rgb(255, 180, 90, 0))));
        helpHalo.setOpacity(0.62);
        helpHalo.setMouseTransparent(true);

        Button help = Fx.button("?", () -> showModal(HelpPanel.create(this::closeModal), true, null));
        help.setId("office-help");
        help.getStyleClass().add("office-help");
        help.setTooltip(new javafx.scene.control.Tooltip("Help"));
        help.setPrefSize(46, 46);
        help.setMinSize(46, 46);
        help.setMaxSize(46, 46);
        help.setLayoutX(App.W - 34 - 46);
        help.setLayoutY(App.H - 34 - 46);
        help.setOnMouseEntered(e -> animateTilt(help, 1.10, 10.0, 170));
        help.setOnMouseExited(e -> animateTilt(help, 1.0, 0.0, 230));
        help.setOnMousePressed(e -> animateTilt(help, 1.02, 3.0, 70));
        help.setOnMouseReleased(e -> animateTilt(help, 1.10, 10.0, 130));

        // ---------- magnifying lens toggle (button + L key)
        lensToggle = Fx.button("LENS", this::toggleLens);
        lensToggle.setId("office-lens-toggle");
        lensToggle.getStyleClass().add("office-lens-toggle");
        lensToggle.setTooltip(new javafx.scene.control.Tooltip("Magnifying lens (L)"));
        lensToggle.setPrefSize(78, 46);
        lensToggle.setMinSize(78, 46);
        lensToggle.setMaxSize(78, 46);
        lensToggle.setLayoutX(App.W - 34 - 46 - 12 - 78);
        lensToggle.setLayoutY(App.H - 34 - 46);
        lensToggle.setOnMouseEntered(e -> animateTilt(lensToggle, 1.05, 0.0, 170));
        lensToggle.setOnMouseExited(e -> animateTilt(lensToggle, 1.0, 0.0, 230));
        lensToggle.setOnMousePressed(e -> animateTilt(lensToggle, 0.97, 0.0, 70));
        lensToggle.setOnMouseReleased(e -> animateTilt(lensToggle, 1.05, 0.0, 130));
        syncLensToggle();
        Timeline lensIn = Motion.slideFadeIn(lensToggle, 0, 12, 320, 380);
        if (lensIn != null) anims.add(lensIn);

        Timeline kickerIn = Motion.slideFadeIn(kicker, -10, 0, 280, 40);
        Timeline titleIn = Motion.popIn(title, 520, 0.965, 100);
        Timeline subIn = Motion.slideFadeIn(sub, -8, 0, 320, 280);
        if (kickerIn != null) anims.add(kickerIn);
        if (titleIn != null) anims.add(titleIn);
        if (subIn != null) anims.add(subIn);
        List<Timeline> menuIn = Motion.staggerIn(menu.getChildren(), -26, 0, 310, 70, 140);
        for (Timeline t : menuIn) anims.add(t);
        Timeline creditsIn = Motion.slideFadeIn(credits, 0, 8, 340, 330);
        Timeline helpIn = Motion.slideFadeIn(help, 0, 12, 320, 360);
        if (creditsIn != null) anims.add(creditsIn);
        if (helpIn != null) anims.add(helpIn);
        Timeline haloBreath = Motion.breatheOpacity(helpHalo, 0.45, 0.78, 2600, 0);
        if (haloBreath != null) anims.add(haloBreath);

        getChildren().addAll(world, lens, dust,
                vignette, leftShade, topShade, bottomShade, grain,
                head, menu, credits, idCard, helpHalo, lensToggle, help);

        // Smooth per-layer camera: nearest layers travel further than far ones, and the
        // magnifying glass rides the same eased pointer state.
        parallax = new MenuParallax(this);
        parallax.add(deskLayer, 6, 3);
        parallax.add(boardLayer, 10, 6);
        parallax.add(roomFxLayer, 11, 7);
        parallax.add(propsLayer, 16, 9);
        parallax.add(tagLayer, 11, 7);
        parallax.add(fgLayer, 32, 17);
        parallax.attachLens(lens);
        parallax.start();

        if (!Db.isReady() && !Db.lastError().isEmpty()) {
            Label warn = Fx.label("Save file problem: " + Db.lastError(), 14, Color.web("#ff8a80"));
            warn.setLayoutX(72);
            warn.setLayoutY(App.H - 26);
            getChildren().add(warn);
        }
    }

    private static Pane backgroundLayer() {
        Pane p = new Pane();
        p.setPrefSize(MenuParallax.LW, MenuParallax.LH);
        p.setMinSize(MenuParallax.LW, MenuParallax.LH);
        p.setMaxSize(MenuParallax.LW, MenuParallax.LH);
        p.setMouseTransparent(true);
        return p;
    }

    private static ImageView layerImage(String path) {
        return layerImage(Fx.img(path));
    }

    private static ImageView layerImage(Image image) {
        ImageView v = new ImageView(image);
        v.setFitWidth(MenuParallax.LW);
        v.setFitHeight(MenuParallax.LH);
        v.setPreserveRatio(false);
        v.setSmooth(true);
        v.setMouseTransparent(true);
        return v;
    }

    /** Lamp bulb centre in the 1440x810 layered backdrop, measured from the board artwork. */
    private static final double LAMP_X = MenuParallax.LW * 852.0 / 1344.0;
    /** Layer-space placement of the extracted hanging lamp, rainy window and raven perch. */
    private static final double LAMP_TOP = -65;
    private static final double LAMP_SCALE = 1.25;
    private static final double WINDOW_W = 142, WINDOW_H = 166;
    private static final double WINDOW_X = 1200, WINDOW_Y = 131;     // rest position on screen: 1120, 86
    private static final double WINDOW_CENTER_X = WINDOW_X + WINDOW_W / 2.0;
    /** Layer-space top edge of the wooden sill (RainWindow draws it from local y = h - 1). */
    private static final double SILL_TOP_Y = WINDOW_Y + WINDOW_H - 1;
    /** Layer-space attachment point of the hanging detective tag on the window's lower-left frame. */
    private static final double TAG_ANCHOR_X = WINDOW_X + 6;
    private static final double TAG_ANCHOR_Y = SILL_TOP_Y + 4;

    /**
     * The board artwork is an opaque wall scene; feather it to the cork-board and hanging-lamp area
     * so it blends over the wooden desk instead of hiding the whole desk layer.
     */
    private static Image boardLayerArt(Image source) {
        if (source == null) return null;
        if (boardLayerCache != null) return boardLayerCache;
        int w = (int) Math.round(source.getWidth());
        int h = (int) Math.round(source.getHeight());
        int[] pixels = new int[w * h];
        source.getPixelReader().getPixels(0, 0, w, h, PixelFormat.getIntArgbInstance(), pixels, 0, w);
        double sx = w / 1344.0, sy = h / 756.0;
        for (int y = 0; y < h; y++) {
            double yy = y / sy;
            for (int x = 0; x < w; x++) {
                double xx = x / sx;
                double a = Math.max(boxMask(xx, yy, 502, 166, 1248, 638, 30),
                        ellipseMask(xx, yy, 850, 96, 84, 66, 34));
                // Paint out the old painted lamp's bright underside; the animated hanging lamp now
                // sits there, and any uncovered rim blends into the dark wall instead of peeking out.
                double oldLamp = ellipseMask(xx, yy, 853.5, 112, 78, 23, 10);
                if (a >= 0.999 && oldLamp <= 0.0001) continue;
                int idx = y * w + x;
                int argb = pixels[idx];
                if (oldLamp > 0.0001) {
                    int r = (argb >> 16) & 255, g = (argb >> 8) & 255, b = argb & 255;
                    r = (int) Math.round(r + (22 - r) * oldLamp);
                    g = (int) Math.round(g + (20 - g) * oldLamp);
                    b = (int) Math.round(b + (16 - b) * oldLamp);
                    argb = (argb & 0xFF000000) | (r << 16) | (g << 8) | b;
                }
                int alpha = (int) Math.round((argb >>> 24) * a);
                pixels[idx] = (argb & 0x00FFFFFF) | (alpha << 24);
            }
        }
        WritableImage out = new WritableImage(w, h);
        out.getPixelWriter().setPixels(0, 0, w, h, PixelFormat.getIntArgbInstance(), pixels, 0, w);
        boardLayerCache = out;
        return out;
    }

    /** 1 inside an axis-aligned box, smoothly fading to 0 over {@code feather} pixels outside it. */
    private static double boxMask(double x, double y, double x0, double y0, double x1, double y1, double feather) {
        double dx = Math.max(x0 - x, x - x1);
        double dy = Math.max(y0 - y, y - y1);
        double d = Math.hypot(Math.max(dx, 0), Math.max(dy, 0)) + Math.min(Math.max(dx, dy), 0);
        return 1.0 - smoothStep(d / feather);
    }

    /** 1 inside an ellipse, smoothly fading to 0 over {@code feather} pixels outside its edge. */
    private static double ellipseMask(double x, double y, double cx, double cy, double rx, double ry, double feather) {
        double nx = (x - cx) / rx, ny = (y - cy) / ry;
        double d = (Math.sqrt(nx * nx + ny * ny) - 1.0) * Math.min(rx, ry);
        return 1.0 - smoothStep(d / feather);
    }

    private static double smoothStep(double t) {
        double c = Math.max(0.0, Math.min(1.0, t));
        return c * c * (3.0 - 2.0 * c);
    }

    /** Opens the existing profile card modal (shared by the ID slip and the hanging tag). */
    private void openProfile() {
        App.sfx("click");
        ProfilePanel panel = new ProfilePanel(this::closeModal, this::refreshIdentity);
        profilePanel = panel;
        showModal(panel.view(), true, () -> {
            panel.closed();
            profilePanel = null;
            refreshIdentity();
        });
    }

    private void toggleLens() {
        if (lens == null) return;
        lens.toggle();
        syncLensToggle();
    }

    /** Reflects the lens on/off state on the toggle button. */
    private void syncLensToggle() {
        if (lensToggle == null || lens == null) return;
        boolean on = lens.isActive();
        lensToggle.pseudoClassStateChanged(javafx.css.PseudoClass.getPseudoClass("off"), !on);
        lensToggle.setText(on ? "LENS" : "LENS OFF");
        lensToggle.setOpacity(on ? 1.0 : 0.72);
    }

    /** Re-reads the ID slip and the hanging tag from the current session (after profile changes). */
    private void refreshIdentity() {
        refreshIdentity(currentRank, Session.name);
    }

    private void refreshIdentity(Rank rank, String name) {
        applyIdentity(idName, idRank, idAvatar, idEmblem, rank, name);
        if (tag != null) {
            Rank r = rank == null ? Rank.ROOKIE : rank;
            tag.setIdentity(r, name, PlayerAvatar.resolve(Session.avatar, r));
        }
    }

    /** Converts a scene-space bounds (from a nested animated node) to OfficeScreen-local coordinates. */
    private Bounds sceneBoundsToLocal(Bounds b) {
        if (b == null || getScene() == null) return null;
        Point2D a = sceneToLocal(b.getMinX(), b.getMinY());
        Point2D c = sceneToLocal(b.getMaxX(), b.getMaxY());
        if (a == null || c == null) return null;
        return new BoundingBox(a.getX(), a.getY(), c.getX() - a.getX(), c.getY() - a.getY());
    }

    private Point2D scenePointToLocal(Point2D p) {
        if (p == null || getScene() == null) return null;
        return sceneToLocal(p.getX(), p.getY());
    }

    /** Converts bounds local to a node into the OfficeScreen's coordinate space. */
    private Bounds localToSceneBounds(Node node, Bounds local) {
        if (node == null || local == null || node.getScene() == null || getScene() == null) return null;
        Bounds scene = node.localToScene(local);
        return sceneBoundsToLocal(scene);
    }

    /** Spawns a few tiny feather particles from a raven feather-shake (scene coordinates). */
    private void emitFeathers(double sceneX, double sceneY, int count) {
        if (dust == null) return;
        Point2D p = sceneToLocal(sceneX, sceneY);
        if (p != null) dust.spawnFeathers(p.getX(), p.getY(), count);
    }

    /** Menu row hover: slide right a touch and lift slightly, eased, then glide back on exit. */
    private void animateShiftX(Node node, double x, double scale, double ms) {
        Object prev = node.getProperties().get("officeHover");
        if (prev instanceof Animation) ((Animation) prev).stop();
        Timeline t = new Timeline(new KeyFrame(Duration.millis(ms),
                new KeyValue(node.translateXProperty(), x, Interpolator.EASE_OUT),
                new KeyValue(node.scaleXProperty(), scale, Interpolator.EASE_OUT),
                new KeyValue(node.scaleYProperty(), scale, Interpolator.EASE_OUT)));
        node.getProperties().put("officeHover", t);
        hoverAnims.add(t);
        t.setOnFinished(e -> {
            hoverAnims.remove(t);
            if (node.getProperties().get("officeHover") == t) node.getProperties().remove("officeHover");
        });
        t.play();
    }

    /** Smooth tilt/lift for the ID slip and the round help badge. */
    private void animateTilt(Node node, double scale, double rotate, double ms) {
        Object prev = node.getProperties().get("officeHover");
        if (prev instanceof Animation) ((Animation) prev).stop();
        Timeline t = new Timeline(new KeyFrame(Duration.millis(ms),
                new KeyValue(node.scaleXProperty(), scale, Interpolator.EASE_OUT),
                new KeyValue(node.scaleYProperty(), scale, Interpolator.EASE_OUT),
                new KeyValue(node.rotateProperty(), rotate, Interpolator.EASE_OUT)));
        node.getProperties().put("officeHover", t);
        hoverAnims.add(t);
        t.setOnFinished(e -> {
            hoverAnims.remove(t);
            if (node.getProperties().get("officeHover") == t) node.getProperties().remove("officeHover");
        });
        t.play();
    }

    private static String idCardStyle(boolean hover) {
        return "-fx-background-color: " + (hover ? "rgba(36, 24, 15, 0.95)" : "rgba(18, 11, 8, 0.86)") + "; " +
                "-fx-border-color: " + (hover ? "#e8cf8a #c9a24a #c9a24a #8e1b1b" : "#b08d4f #6b5638 #6b5638 #7a1f24") + "; " +
                "-fx-border-width: 1 1 1 3; -fx-background-radius: 5; -fx-border-radius: 5; " +
                "-fx-effect: dropshadow(gaussian, rgba(0,0,0," + (hover ? "0.64" : "0.42") + "), " + (hover ? "12" : "8") + ", 0.2, 2, 4);";
    }

    private static void applyIdentity(Label name, Label rank, ImageView avatar, ImageView emblem, Rank r, String n) {
        String display = n == null || n.isBlank() ? "Detective" : n;
        name.setText(display);
        // Keep long detective names inside the ID slip, clear of the rank emblem.
        double nameSize = display.length() <= 16 ? 19 : 15.5;
        name.setFont(Fx.ui(javafx.scene.text.FontWeight.BOLD, nameSize));
        rank.setText(r.displayName);
        javafx.scene.image.Image chosen = PlayerAvatar.resolve(Session.avatar, r);
        avatar.setSmooth(true);
        if (chosen != null) avatar.setImage(chosen);
        if (Fx.exists(r.iconAsset)) emblem.setImage(Fx.img(r.iconAsset));
    }

    @Override public void key(KeyEvent e) {
        if (e.getCode() == KeyCode.ESCAPE && profilePanel != null && profilePanel.cancelCropIfOpen()) {
            e.consume();
            return;
        }
        if (e.getCode() == KeyCode.L && !hasModal() && e.getEventType() == KeyEvent.KEY_PRESSED) {
            toggleLens();
            e.consume();
            return;
        }
        super.key(e);
    }

    @Override public void leave() {
        for (Animation a : anims) if (a != null) a.stop();
        anims.clear();
        for (Animation a : hoverAnims) if (a != null) a.stop();
        hoverAnims.clear();
        if (lamp != null) lamp.stop();
        if (window != null) window.stop();
        if (tag != null) tag.stop();
        if (raven != null) raven.stop();
        if (lens != null) lens.stop();
        if (dust != null) dust.stop();
        if (grain != null) grain.stop();
        if (parallax != null) parallax.stop();
        super.cleanupModals();
    }
}
