package game.ui;

import game.engine.career.Achievement;
import game.engine.career.CareerService;
import game.engine.career.Rank;
import javafx.animation.Animation;
import javafx.animation.FadeTransition;
import javafx.animation.Interpolator;
import javafx.animation.KeyFrame;
import javafx.animation.KeyValue;
import javafx.animation.ParallelTransition;
import javafx.animation.PauseTransition;
import javafx.animation.Timeline;
import javafx.animation.TranslateTransition;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.effect.DropShadow;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Pane;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.paint.CycleMethod;
import javafx.scene.paint.LinearGradient;
import javafx.scene.paint.RadialGradient;
import javafx.scene.paint.Stop;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Rectangle;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.util.Duration;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;

/**
 * Tasteful in-screen notifications for unlocked achievements and rank promotions.
 * Notifications queue one at a time and never block gameplay. On the case-closed screen
 * the paper slips alternate sides, sliding in from the left edge and then the right edge.
 */
public final class CareerNotifications {
    private CareerNotifications() {}

    private static final double PANEL_W = 470;
    private static final double EDGE_GAP = 24;
    private static final double SLIDE_OFFSET = PANEL_W + 60;
    private static final Map<Screen, Deque<Notice>> QUEUES = new WeakHashMap<>();
    private static final Map<Screen, Pane> ACTIVE = new WeakHashMap<>();
    private static final Map<Screen, Boolean> NEXT_FROM_LEFT = new WeakHashMap<>();

    private record Notice(Achievement achievement, Rank previousRank, Rank newRank) {
        boolean promotion() { return newRank != null; }
    }

    public static void showAchievements(Screen host, List<Achievement> achievements) {
        if (host == null || achievements == null || achievements.isEmpty()) return;
        for (Achievement a : new ArrayList<>(achievements)) {
            if (a != null) enqueue(host, new Notice(a, null, null));
        }
    }

    public static void showPromotion(Screen host, Rank previousRank, Rank newRank) {
        if (host == null || newRank == null) return;
        enqueue(host, new Notice(null, previousRank, newRank));
    }

    public static void showCompletion(Screen host, CareerService.CompletionOutcome outcome) {
        if (host == null || outcome == null) return;
        if (outcome.promoted() && outcome.currentRank() != null) {
            enqueue(host, new Notice(null, outcome.previousRank(), outcome.currentRank()));
        }
        showAchievements(host, outcome.newlyUnlocked());
    }

    private static void enqueue(Screen host, Notice notice) {
        Deque<Notice> q = QUEUES.computeIfAbsent(host, k -> new ArrayDeque<>());
        q.addLast(notice);
        if (!ACTIVE.containsKey(host)) showNext(host);
    }

    private static void showNext(Screen host) {
        Deque<Notice> q = QUEUES.get(host);
        if (q == null || q.isEmpty()) {
            QUEUES.remove(host);
            ACTIVE.remove(host);
            NEXT_FROM_LEFT.remove(host);
            return;
        }
        Notice notice = q.pollFirst();
        Pane panel = notice.promotion() ? promotionPanel(notice) : achievementPanel(notice.achievement());
        panel.setPrefWidth(PANEL_W);
        panel.setMaxWidth(PANEL_W);
        panel.setMinWidth(PANEL_W);

        // On the ending dossier, alternate slips between the left and right edges.
        // Elsewhere keep them upper-right so they never cover the in-game location HUD.
        boolean splitSides = host instanceof EndingScreen;
        boolean fromLeft = splitSides && NEXT_FROM_LEFT.getOrDefault(host, Boolean.TRUE);
        if (splitSides) NEXT_FROM_LEFT.put(host, !fromLeft);

        double hiddenDx = fromLeft ? -SLIDE_OFFSET : SLIDE_OFFSET;
        panel.setLayoutX(fromLeft ? EDGE_GAP : App.W - PANEL_W - EDGE_GAP);
        panel.setLayoutY(10);   // clear of the dossier headline on the ending sheet; still a top-corner slip elsewhere
        panel.setOpacity(0);
        panel.setTranslateX(hiddenDx);

        Pane layer = new Pane(panel);
        layer.setPrefSize(App.W, App.H);
        layer.setMinSize(App.W, App.H);
        layer.setMaxSize(App.W, App.H);
        layer.setPickOnBounds(false);
        layer.setMouseTransparent(true);
        ACTIVE.put(host, layer);
        host.getChildren().add(layer);
        // Paper slip entering + one stamp/chime accent when the icon and title reveal.
        App.sfx("page");
        boolean rare = notice.promotion()
                || (notice.achievement() != null && notice.achievement().rare);
        Timeline stampCue = new Timeline(new KeyFrame(Duration.millis(160),
                e -> App.sfx(rare ? "ding" : "click")));
        stampCue.play();

        FadeTransition fadeIn = new FadeTransition(Duration.millis(280), panel);
        fadeIn.setToValue(1);
        TranslateTransition slideIn = new TranslateTransition(Duration.millis(340), panel);
        slideIn.setInterpolator(Interpolator.EASE_OUT);
        slideIn.setToX(0);
        ParallelTransition enter = new ParallelTransition(fadeIn, slideIn);
        enter.play();

        // Reveal the badge art / rank transition / XP bar once the slip is on screen.
        Object revealObj = panel.getProperties().get("noticeReveal");
        List<Animation> reveal = new ArrayList<>();
        if (revealObj instanceof List<?> raw) {
            for (Object o : raw) if (o instanceof Animation an) {
                reveal.add(an);
                an.play();
            }
        }

        PauseTransition hold = new PauseTransition(Duration.seconds(notice.promotion() ? 5.4 : 4.6));
        hold.setOnFinished(e -> {
            FadeTransition fadeOut = new FadeTransition(Duration.millis(280), panel);
            fadeOut.setToValue(0);
            TranslateTransition slideOut = new TranslateTransition(Duration.millis(280), panel);
            slideOut.setInterpolator(Interpolator.EASE_IN);
            slideOut.setToX(hiddenDx);
            ParallelTransition exit = new ParallelTransition(fadeOut, slideOut);
            exit.setOnFinished(ev -> {
                for (Animation a : reveal) a.stop();
                host.getChildren().remove(layer);
                ACTIVE.remove(host);
                showNext(host);
            });
            exit.play();
        });
        hold.play();
    }

    private static final String NOTICE_PAPER =
            "-fx-background-color: linear-gradient(to bottom, #241d16, #17120d 62%, #100c08); " +
            "-fx-border-width: 2; -fx-border-color: #c9a24a #4a3520 #3a2817 #8a6a2f; " +
            "-fx-background-radius: 6; -fx-border-radius: 6; " +
            "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.72), 13, 0.22, 3, 5);";

    private static final String NOTICE_RARE =
            "-fx-background-color: linear-gradient(to bottom, #2c2217, #1a130d 62%, #110c08); " +
            "-fx-border-width: 2; -fx-border-color: #e8cf8a #6b4c26 #4a3219 #b8892f; " +
            "-fx-background-radius: 6; -fx-border-radius: 6; " +
            "-fx-effect: dropshadow(gaussian, rgba(232,207,138,0.32), 15, 0.22, 2, 4);";

    private static StackPane framedArt(String asset, double fit, double box) {
        ImageView art = new ImageView(Fx.img(asset));
        art.setFitWidth(fit);
        art.setFitHeight(fit);
        art.setPreserveRatio(true);
        art.setSmooth(false);
        StackPane frame = new StackPane(art);
        frame.setMinSize(box, box);
        frame.setPrefSize(box, box);
        frame.setMaxSize(box, box);
        frame.setStyle("-fx-background-color: #12100c; -fx-border-color: #c9a24a #3a2817 #3a2817 #8a6a2f; -fx-border-width: 2; -fx-background-radius: 4; -fx-border-radius: 4;");
        return frame;
    }

    /** Rank portrait/emblem art already has its own frame, so it is shown without a background box. */
    private static ImageView plainArt(String asset, double fit) {
        ImageView art = new ImageView(Fx.img(asset));
        art.setFitWidth(fit);
        art.setFitHeight(fit);
        art.setPreserveRatio(true);
        art.setSmooth(true);
        return art;
    }

    private static Pane achievementPanel(Achievement a) {
        HBox card = new HBox(14);
        card.setAlignment(Pos.CENTER_LEFT);
        card.setPadding(new Insets(14, 18, 14, 14));
        card.setStyle(a.rare ? NOTICE_RARE : NOTICE_PAPER);
        List<Animation> reveal = new ArrayList<>();

        if (a.asset != null && Fx.exists(a.asset)) {
            StackPane frame = framedArt(a.asset, 60, 70);
            if (a.rare) {
                Circle halo = new Circle(42);
                halo.setMouseTransparent(true);
                halo.setFill(new RadialGradient(0, 0, 0.5, 0.5, 0.5, true, CycleMethod.NO_CYCLE,
                        new Stop(0, Color.rgb(255, 229, 150, 0.65)),
                        new Stop(0.55, Color.rgb(232, 207, 138, 0.25)),
                        new Stop(1, Color.rgb(232, 207, 138, 0))));
                halo.setOpacity(0.4);
                StackPane artWrap = new StackPane(halo, frame);
                card.getChildren().add(artWrap);
                Timeline glow = new Timeline(
                        new KeyFrame(Duration.ZERO, new KeyValue(halo.opacityProperty(), 0.35)),
                        new KeyFrame(Duration.millis(500), new KeyValue(halo.opacityProperty(), 0.92, Interpolator.EASE_OUT)),
                        new KeyFrame(Duration.millis(1400), new KeyValue(halo.opacityProperty(), 0.45, Interpolator.EASE_BOTH)));
                glow.setDelay(Duration.millis(180));
                reveal.add(glow);
            } else {
                card.getChildren().add(frame);
            }
            reveal.add(Motion.popIn(frame, 360, 0.72, 140));
        }

        Label kicker = pixelLabel("ACHIEVEMENT UNLOCKED", 12, Color.web(a.rare ? "#f0d581" : "#e8cf8a"), true);
        Label title = pixelLabel(a.title, 20, Color.web("#f6eed7"), true);
        title.setWrapText(true);
        Label desc = pixelLabel(a.description, 13, Color.web("#c9bb9c"), false);
        desc.setWrapText(true);
        desc.setMaxWidth(300);
        Label note = pixelLabel("BUREAU RECORDS  ·  BADGE ARCHIVED", 9, Color.web("#8f7f63"), false);
        VBox text = new VBox(3, kicker, title, desc, note);
        text.setAlignment(Pos.CENTER_LEFT);
        card.getChildren().add(text);
        reveal.add(Motion.slideFadeIn(text, 8, 0, 260, 160));
        if (a.rare) {
            Timeline rareLift = new Timeline(
                    new KeyFrame(Duration.ZERO,
                            new KeyValue(card.scaleXProperty(), 1), new KeyValue(card.scaleYProperty(), 1)),
                    new KeyFrame(Duration.millis(180),
                            new KeyValue(card.scaleXProperty(), 1.022, Interpolator.EASE_OUT),
                            new KeyValue(card.scaleYProperty(), 1.022, Interpolator.EASE_OUT)),
                    new KeyFrame(Duration.millis(440),
                            new KeyValue(card.scaleXProperty(), 1.0, Interpolator.EASE_BOTH),
                            new KeyValue(card.scaleYProperty(), 1.0, Interpolator.EASE_BOTH)));
            rareLift.setDelay(Duration.millis(130));
            reveal.add(rareLift);
        }
        card.getProperties().put("noticeReveal", reveal);
        return card;
    }

    private static Pane promotionPanel(Notice n) {
        Rank rank = n.newRank();
        HBox card = new HBox(12);
        card.setAlignment(Pos.CENTER_LEFT);
        card.setPadding(new Insets(14, 18, 14, 14));
        card.setStyle(NOTICE_RARE);
        List<Animation> reveal = new ArrayList<>();

        if (rank.avatarAsset != null && Fx.exists(rank.avatarAsset)) {
            ImageView avatar = plainArt(rank.avatarAsset, 72);
            card.getChildren().add(avatar);
            reveal.add(Motion.popIn(avatar, 340, 0.78, 120));
        }

        // Previous rank emblem fades back as the new emblem takes its place with a scale/glow reveal.
        if (n.previousRank() != null && n.previousRank().iconAsset != null
                && !n.previousRank().iconAsset.equals(rank.iconAsset)
                && Fx.exists(n.previousRank().iconAsset)) {
            ImageView oldEmblem = plainArt(n.previousRank().iconAsset, 32);
            oldEmblem.setOpacity(0.55);
            card.getChildren().add(oldEmblem);
            Timeline oldOut = new Timeline(
                    new KeyFrame(Duration.ZERO,
                            new KeyValue(oldEmblem.opacityProperty(), 0.55),
                            new KeyValue(oldEmblem.scaleXProperty(), 1.0),
                            new KeyValue(oldEmblem.scaleYProperty(), 1.0)),
                    new KeyFrame(Duration.millis(650),
                            new KeyValue(oldEmblem.opacityProperty(), 0.30, Interpolator.EASE_BOTH),
                            new KeyValue(oldEmblem.scaleXProperty(), 0.82, Interpolator.EASE_BOTH),
                            new KeyValue(oldEmblem.scaleYProperty(), 0.82, Interpolator.EASE_BOTH)));
            oldOut.setDelay(Duration.millis(420));
            reveal.add(oldOut);
        }
        if (rank.iconAsset != null && Fx.exists(rank.iconAsset)) {
            ImageView emblem = plainArt(rank.iconAsset, 46);
            Circle halo = new Circle(30);
            halo.setMouseTransparent(true);
            halo.setFill(new RadialGradient(0, 0, 0.5, 0.5, 0.5, true, CycleMethod.NO_CYCLE,
                    new Stop(0, Color.rgb(255, 229, 150, 0.75)),
                    new Stop(0.55, Color.rgb(232, 207, 138, 0.28)),
                    new Stop(1, Color.rgb(232, 207, 138, 0))));
            halo.setOpacity(0);
            StackPane emblemWrap = new StackPane(halo, emblem);
            emblemWrap.setEffect(new DropShadow(10, Color.rgb(232, 207, 138, 0.65)));
            card.getChildren().add(emblemWrap);
            Timeline haloIn = new Timeline(
                    new KeyFrame(Duration.ZERO, new KeyValue(halo.opacityProperty(), 0)),
                    new KeyFrame(Duration.millis(420), new KeyValue(halo.opacityProperty(), 0.95, Interpolator.EASE_OUT)),
                    new KeyFrame(Duration.millis(1400), new KeyValue(halo.opacityProperty(), 0.35, Interpolator.EASE_BOTH)));
            haloIn.setDelay(Duration.millis(480));
            reveal.add(haloIn);
            reveal.add(Motion.popIn(emblem, 420, 0.55, 470));
        }

        Label kicker = pixelLabel("PROMOTION", 12, Color.web("#f0d581"), true);
        Label title = pixelLabel("RANK UP — " + rank.displayName, 20, Color.web("#f6eed7"), true);
        title.setWrapText(true);
        String from = n.previousRank() == null ? "Your record earned a new rank." :
                "Promoted from " + n.previousRank().displayName + " to " + rank.displayName + ".";
        Label desc = pixelLabel(from, 13, Color.web("#d8c89a"), false);
        desc.setWrapText(true);
        desc.setMaxWidth(280);
        Label note = pixelLabel("Careers " + rank.rangeLabel() + " · rank avatar and emblem updated", 11,
                Color.web("#a89a76"), false);
        note.setWrapText(true);
        note.setMaxWidth(280);

        // Animated career XP bar: grows from the previous rank threshold to the new rank threshold.
        double xpW = 280;
        double fromFrac = n.previousRank() == null ? 0 : n.previousRank().minCompleted / (double) Rank.TOTAL_CASES;
        double toFrac = rank.minCompleted / (double) Rank.TOTAL_CASES;
        if (toFrac <= fromFrac) toFrac = Math.min(1, fromFrac + 0.12);
        Rectangle xpTrack = new Rectangle(xpW, 6);
        xpTrack.setArcWidth(6);
        xpTrack.setArcHeight(6);
        xpTrack.setFill(Color.rgb(201, 162, 74, 0.20));
        Rectangle xpFill = new Rectangle(xpW * fromFrac, 6);
        xpFill.setArcWidth(6);
        xpFill.setArcHeight(6);
        xpFill.setFill(new LinearGradient(0, 0, 1, 0, true, CycleMethod.NO_CYCLE,
                new Stop(0, Color.web("#8a6a2f")), new Stop(1, Color.web("#f0d581"))));
        StackPane xpBar = new StackPane(xpTrack, xpFill);
        xpBar.setAlignment(Pos.CENTER_LEFT);
        xpBar.setMinSize(xpW, 6);
        xpBar.setPrefSize(xpW, 6);
        xpBar.setMaxSize(xpW, 6);
        VBox text = new VBox(3, kicker, title, desc, note, xpBar);
        text.setAlignment(Pos.CENTER_LEFT);
        card.getChildren().add(text);
        reveal.add(Motion.slideFadeIn(text, 8, 0, 260, 150));
        Timeline xpGrow = new Timeline(
                new KeyFrame(Duration.ZERO, new KeyValue(xpFill.widthProperty(), xpW * fromFrac)),
                new KeyFrame(Duration.millis(900), new KeyValue(xpFill.widthProperty(), xpW * toFrac, Interpolator.EASE_OUT)));
        xpGrow.setDelay(Duration.millis(320));
        reveal.add(xpGrow);
        card.getProperties().put("noticeReveal", reveal);
        return card;
    }
    private static Label pixelLabel(String text, double size, Color color, boolean bold) {
        Label l = new Label(text);
        l.setFont(Fx.ui(bold ? FontWeight.BOLD : FontWeight.NORMAL, size));
        l.setTextFill(color);
        return l;
    }
}
