package game.ui;

import game.db.Db;
import game.engine.career.CareerService;
import game.engine.career.CareerSnapshot;
import game.engine.career.Rank;
import javafx.animation.Animation;
import javafx.animation.FadeTransition;
import javafx.application.Platform;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.image.ImageView;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.layout.Pane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.paint.CycleMethod;
import javafx.scene.paint.RadialGradient;
import javafx.scene.paint.Stop;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Rectangle;
import javafx.util.Duration;

/** The detective's office (hub): title, menu on the left, credits at the bottom. A slow camera drift and flickering lamps keep it alive. */
public final class OfficeScreen extends Screen {
    /** Credits shown at the bottom. Edit freely: one string per line. */
    public static final String[] CREDITS = {
        "GROUP-4  PROJECT"
    };

    private final Animation[] anims = new Animation[3];
    private final Label idName = new Label();
    private final Label idRank = new Label();
    private final ImageView idAvatar = new ImageView();
    private final ImageView idEmblem = new ImageView();
    private Rank currentRank = Rank.ROOKIE;
    private ProfilePanel profilePanel;
    private AmbientDust dust;

    public OfficeScreen() {
        App.AUDIO.stopMusic();          // the office is silent
        ImageView bg = new ImageView(Fx.bg("img/detective_office.jpg"));
        bg.setFitWidth(App.W);
        bg.setFitHeight(App.H);
        // no zoom/drift on the picture: the whole room stays visible and still

        Circle lamp = glow(App.W * 0.36, App.H * 0.44, 150);
        Circle ceiling = glow(App.W * 0.49, App.H * 0.07, 190);
        anims[1] = pulse(lamp, 0.35, 1.0, 2.6);
        anims[2] = pulse(ceiling, 0.55, 1.0, 3.4);

        Rectangle vignette = new Rectangle(App.W, App.H);
        vignette.setFill(new RadialGradient(0, 0, 0.5, 0.5, 0.75, true, CycleMethod.NO_CYCLE,
                new Stop(0.5, Color.rgb(0, 0, 0, 0)), new Stop(1, Color.rgb(0, 0, 0, 0.75))));
        vignette.setMouseTransparent(true);
        Rectangle leftShade = new Rectangle(0, 0, 560, App.H);
        leftShade.setFill(new javafx.scene.paint.LinearGradient(0, 0, 1, 0, true, CycleMethod.NO_CYCLE,
                new Stop(0, Color.rgb(4, 6, 16, 0.88)), new Stop(1, Color.rgb(4, 6, 16, 0))));
        leftShade.setMouseTransparent(true);

        Label title = new Label("BEYOND\nJUDGEMENT");
        title.setFont(Fx.serif(60));
        title.setTextFill(Color.web("#f1e8cc"));
        title.setLineSpacing(-8);
        title.setEffect(new javafx.scene.effect.DropShadow(18, 2, 5, Color.rgb(0, 0, 0, 0.72)));
        Label sub = Fx.label("T H E   W H I S P E R   P A T H", 17, Color.web("#d04040"));
        VBox head = new VBox(4, title, sub);
        head.setLayoutX(70);
        head.setLayoutY(60);

        menuN = 0;
        VBox menu = new VBox(10,
                wide(Fx.menuItem("START", () -> App.show(new CaseScreen()))),
                wide(Fx.menuItem("ACHIEVEMENT", () -> App.show(new AchievementDashboardScreen()))),
                wide(Fx.menuItem("SETTINGS", () -> showModal(SettingsPanel.create(this::closeModal), true, App::saveSettings))),
                wide(Fx.menuItem("EXIT", App::exit)));
        menu.setLayoutX(70);
        menu.setLayoutY(282);

        // Round "?" help button in the bottom-right corner of the office.
        Button help = Fx.button("?", () -> showModal(HelpPanel.create(this::closeModal), true, null));
        help.setId("office-help");
        help.setTooltip(new javafx.scene.control.Tooltip("Help"));
        help.setPrefSize(56, 56);
        help.setMinSize(56, 56);
        help.setMaxSize(56, 56);
        help.setStyle("-fx-font-size: 30px; -fx-padding: 0; -fx-alignment: center; "
                + "-fx-background-radius: 28; -fx-border-radius: 28; -fx-background-insets: 0; -fx-border-width: 2; "
                + "-fx-border-color: #c9a24a #8a7a58 #8a7a58 #c9a24a;");
        help.setLayoutX(App.W - 56 - 28);
        help.setLayoutY(App.H - 56 - 28);

        VBox credits = new VBox(4);
        credits.setAlignment(Pos.CENTER_LEFT);
        for (String c : CREDITS) credits.getChildren().add(Fx.label(c, 14, Color.web("#c9b98a")));
        credits.setLayoutX(70);
        credits.setLayoutY(App.H - 78);

        String whoName = Session.name == null || Session.name.isBlank() ? "Detective" : Session.name;

        // Detective ID slip in the top-right: rank avatar, name and rank emblem/text. Click it to open the profile card.
        Pane idCard = new Pane();
        idCard.setId("office-identity");
        idCard.setLayoutX(App.W - 360);
        idCard.setLayoutY(22);
        idCard.setPrefSize(330, 68);
        idCard.setMinSize(330, 68);
        idCard.setMaxSize(330, 68);
        idCard.setRotate(1.0);
        idCard.setStyle(idCardStyle(false));
        Cursors.hand(idCard);
        idCard.setOnMouseEntered(e -> idCard.setStyle(idCardStyle(true)));
        idCard.setOnMouseExited(e -> idCard.setStyle(idCardStyle(false)));
        idCard.setOnMouseClicked(e -> {
            App.sfx("click");
            ProfilePanel panel = new ProfilePanel(this::closeModal, this::refreshIdentity);
            profilePanel = panel;
            showModal(panel.view(), true, () -> {
                panel.closed();
                profilePanel = null;
                refreshIdentity();
            });
        });
        Motion.slideFadeIn(idCard, 22, 0, 340, 150);

        Pane avatarFrame = new Pane();
        avatarFrame.setLayoutX(9);
        avatarFrame.setLayoutY(8);
        avatarFrame.setPrefSize(52, 52);
        avatarFrame.setMinSize(52, 52);
        avatarFrame.setMaxSize(52, 52);
        avatarFrame.setStyle("-fx-background-color: #19120c; -fx-border-color: #8a6a2f; -fx-border-width: 1; -fx-background-radius: 5; -fx-border-radius: 5;");
        idAvatar.setId("office-avatar");
        idAvatar.setFitWidth(44);
        idAvatar.setFitHeight(44);
        idAvatar.setPreserveRatio(true);
        idAvatar.setSmooth(false);
        idAvatar.setLayoutX(4);
        idAvatar.setLayoutY(4);
        avatarFrame.getChildren().add(idAvatar);
        idCard.getChildren().add(avatarFrame);

        idName.setText(whoName);
        idName.setId("office-name");
        idName.setFont(Fx.ui(javafx.scene.text.FontWeight.BOLD, 20));
        idName.setTextFill(Color.web("#1d1a14"));
        idName.setLayoutX(70);
        idName.setLayoutY(9);
        idName.setMaxWidth(206);
        idName.setWrapText(false);

        idRank.setText(Rank.ROOKIE.displayName);
        idRank.setId("office-rank");
        idRank.setFont(Fx.ui(javafx.scene.text.FontWeight.BOLD, 12));
        idRank.setTextFill(Color.web("#7a1f24"));
        idRank.setLayoutX(70);
        idRank.setLayoutY(36);
        idRank.setMaxWidth(206);

        idEmblem.setId("office-emblem");
        idEmblem.setFitWidth(32);
        idEmblem.setFitHeight(32);
        idEmblem.setPreserveRatio(true);
        idEmblem.setSmooth(false);
        idEmblem.setLayoutX(286);
        idEmblem.setLayoutY(18);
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

        dust = new AmbientDust(App.W, App.H, 46, Color.rgb(255, 205, 135));
        dust.setOpacity(0.9);
        dust.start();
        Motion.slideFadeIn(head, -18, 0, 360, 40);
        Motion.staggerIn(menu.getChildren(), -26, 0, 300, 65, 120);
        Motion.slideFadeIn(credits, 0, 10, 340, 320);
        Motion.slideFadeIn(help, 0, 18, 300, 360);

        getChildren().addAll(bg, dust, lamp, ceiling, vignette, leftShade, head, menu, credits, idCard, help);

        if (!Db.isReady() && !Db.lastError().isEmpty()) {
            Label warn = Fx.label("Save file problem: " + Db.lastError(), 14, Color.web("#ff8a80"));
            warn.setLayoutX(70);
            warn.setLayoutY(App.H - 30);
            getChildren().add(warn);
        }
    }

    private static int menuN = 0;
    private static Button wide(Button b) {
        b.setPrefWidth(360);
        b.setRotate(menuN++ % 2 == 0 ? -1.2 : 0.9);
        return b;
    }

    /** Re-reads the ID slip from the current session (after the profile card changed name or avatar). */
    private void refreshIdentity() {
        refreshIdentity(currentRank, Session.name);
    }

    private void refreshIdentity(Rank rank, String name) {
        applyIdentity(idName, idRank, idAvatar, idEmblem, rank, name);
    }

    private static String idCardStyle(boolean hover) {
        return "-fx-background-color: " + (hover ? "#fff6d8" : "#f1e8cc") + "; " +
                "-fx-border-color: " + (hover ? "#e8cf8a #b9a06a #b9a06a #e8cf8a" : "#c9a24a #8a7a58 #8a7a58 #c9a24a") + "; " +
                "-fx-border-width: 1; -fx-background-radius: 6; -fx-border-radius: 6; " +
                "-fx-effect: dropshadow(gaussian, rgba(0,0,0," + (hover ? "0.68" : "0.55") + "), " + (hover ? "12" : "8") + ", 0.2, 3, 4);";
    }

    private static void applyIdentity(Label name, Label rank, ImageView avatar, ImageView emblem, Rank r, String n) {
        String display = n == null || n.isBlank() ? "Detective" : n;
        name.setText(display);
        // Keep long detective names inside the ID slip, clear of the rank emblem.
        double nameSize = display.length() <= 16 ? 20 : 16;
        name.setFont(Fx.ui(javafx.scene.text.FontWeight.BOLD, nameSize));
        rank.setText(r.displayName);
        javafx.scene.image.Image chosen = PlayerAvatar.resolve(Session.avatar, r);
        avatar.setSmooth(PlayerAvatar.isCustom(Session.avatar));
        if (chosen != null) avatar.setImage(chosen);
        if (Fx.exists(r.iconAsset)) emblem.setImage(Fx.img(r.iconAsset));
    }

    private static Circle glow(double x, double y, double r) {
        Circle c = new Circle(x, y, r);
        c.setFill(new RadialGradient(0, 0, 0.5, 0.5, 0.5, true, CycleMethod.NO_CYCLE,
                new Stop(0, Color.rgb(255, 196, 96, 0.55)), new Stop(1, Color.rgb(255, 160, 60, 0))));
        c.setMouseTransparent(true);
        return c;
    }

    private static Animation pulse(Circle c, double from, double to, double seconds) {
        FadeTransition f = new FadeTransition(Duration.seconds(seconds), c);
        f.setFromValue(from);
        f.setToValue(to);
        f.setAutoReverse(true);
        f.setCycleCount(Animation.INDEFINITE);
        f.play();
        return f;
    }

    @Override public void key(KeyEvent e) {
        if (e.getCode() == KeyCode.ESCAPE && profilePanel != null && profilePanel.cancelCropIfOpen()) {
            e.consume();
            return;
        }
        super.key(e);
    }

    @Override public void leave() { for (Animation a : anims) if (a != null) a.stop(); if (dust != null) dust.stop(); }
}
