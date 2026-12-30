package game.ui;

import game.engine.career.Achievement;
import game.engine.career.CareerService;
import game.engine.career.Rank;
import javafx.animation.FadeTransition;
import javafx.animation.Interpolator;
import javafx.animation.ParallelTransition;
import javafx.animation.PauseTransition;
import javafx.animation.TranslateTransition;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Pane;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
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

        FadeTransition fadeIn = new FadeTransition(Duration.millis(280), panel);
        fadeIn.setToValue(1);
        TranslateTransition slideIn = new TranslateTransition(Duration.millis(320), panel);
        slideIn.setInterpolator(Interpolator.EASE_OUT);
        slideIn.setToX(0);
        ParallelTransition enter = new ParallelTransition(fadeIn, slideIn);
        enter.play();

        PauseTransition hold = new PauseTransition(Duration.seconds(notice.promotion() ? 5.2 : 4.4));
        hold.setOnFinished(e -> {
            FadeTransition fadeOut = new FadeTransition(Duration.millis(280), panel);
            fadeOut.setToValue(0);
            TranslateTransition slideOut = new TranslateTransition(Duration.millis(280), panel);
            slideOut.setInterpolator(Interpolator.EASE_IN);
            slideOut.setToX(hiddenDx);
            ParallelTransition exit = new ParallelTransition(fadeOut, slideOut);
            exit.setOnFinished(ev -> {
                host.getChildren().remove(layer);
                ACTIVE.remove(host);
                showNext(host);
            });
            exit.play();
        });
        hold.play();
    }

    private static final String NOTICE_PAPER =
            "-fx-background-color: linear-gradient(to bottom, #f0e5ca, #dccba5); " +
            "-fx-border-width: 2; -fx-border-color: #c9a24a #5c3a1e #5c3a1e #8a6a2f; " +
            "-fx-background-radius: 8; -fx-border-radius: 8; " +
            "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.65), 11, 0.2, 3, 4);";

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
        frame.setStyle("-fx-background-color: #19130d; -fx-border-color: #8a6a2f; -fx-border-width: 2; -fx-background-radius: 5; -fx-border-radius: 5;");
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
        card.setStyle(NOTICE_PAPER);

        if (a.asset != null && Fx.exists(a.asset)) {
            card.getChildren().add(framedArt(a.asset, 60, 70));
        }

        Label kicker = pixelLabel("ACHIEVEMENT UNLOCKED", 12, Color.web("#7a1f24"), true);
        Label title = pixelLabel(a.title, 20, Color.web("#241a0f"), true);
        title.setWrapText(true);
        Label desc = pixelLabel(a.description, 13, Color.web("#4a3a27"), false);
        desc.setWrapText(true);
        desc.setMaxWidth(300);
        Label note = pixelLabel("BUREAU RECORDS  ·  BADGE ARCHIVED", 9, Color.web("#776447"), false);
        VBox text = new VBox(3, kicker, title, desc, note);
        text.setAlignment(Pos.CENTER_LEFT);
        card.getChildren().add(text);
        return card;
    }

    private static Pane promotionPanel(Notice n) {
        Rank rank = n.newRank();
        HBox card = new HBox(12);
        card.setAlignment(Pos.CENTER_LEFT);
        card.setPadding(new Insets(14, 18, 14, 14));
        card.setStyle(NOTICE_PAPER);

        if (rank.avatarAsset != null && Fx.exists(rank.avatarAsset)) {
            card.getChildren().add(plainArt(rank.avatarAsset, 72));
        }
        if (rank.iconAsset != null && Fx.exists(rank.iconAsset)) {
            card.getChildren().add(plainArt(rank.iconAsset, 44));
        }

        Label kicker = pixelLabel("PROMOTION", 12, Color.web("#7a1f24"), true);
        Label title = pixelLabel("RANK UP — " + rank.displayName, 20, Color.web("#241a0f"), true);
        title.setWrapText(true);
        String from = n.previousRank() == null ? "Your record earned a new rank." :
                "Promoted from " + n.previousRank().displayName + " to " + rank.displayName + ".";
        Label desc = pixelLabel(from, 13, Color.web("#4a3a27"), false);
        desc.setWrapText(true);
        desc.setMaxWidth(280);
        Label note = pixelLabel("Careers " + rank.rangeLabel() + " · rank avatar and emblem updated", 11,
                Color.web("#776447"), false);
        note.setWrapText(true);
        note.setMaxWidth(280);
        VBox text = new VBox(3, kicker, title, desc, note);
        text.setAlignment(Pos.CENTER_LEFT);
        card.getChildren().add(text);
        return card;
    }
    private static Label pixelLabel(String text, double size, Color color, boolean bold) {
        Label l = new Label(text);
        l.setFont(Fx.ui(bold ? FontWeight.BOLD : FontWeight.NORMAL, size));
        l.setTextFill(color);
        return l;
    }
}
