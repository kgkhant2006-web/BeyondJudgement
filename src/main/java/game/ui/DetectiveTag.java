package game.ui;

import game.engine.career.Rank;
import javafx.animation.Animation;
import javafx.animation.Interpolator;
import javafx.animation.KeyFrame;
import javafx.animation.KeyValue;
import javafx.animation.Timeline;
import javafx.geometry.BoundingBox;
import javafx.geometry.Bounds;
import javafx.geometry.Pos;
import javafx.scene.Cursor;
import javafx.scene.Group;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.effect.DropShadow;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.Pane;
import javafx.scene.paint.Color;
import javafx.scene.paint.CycleMethod;
import javafx.scene.paint.LinearGradient;
import javafx.scene.paint.RadialGradient;
import javafx.scene.paint.Stop;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Ellipse;
import javafx.scene.shape.Line;
import javafx.scene.shape.Rectangle;
import javafx.scene.text.FontWeight;
import javafx.scene.text.TextAlignment;
import javafx.scene.transform.Rotate;
import javafx.util.Duration;

import java.util.Random;

/**
 * Vintage detective identification tag hanging on a short brass chain from the window frame.
 * It sways very gently, gives a small damped pendulum kick when the raven takes off or lands,
 * and opens the existing profile card when clicked. The whole tag rotates around its visible
 * attachment point at the top (the hook/chain), so the chain always stays pinned to the frame.
 */
final class DetectiveTag extends Pane {
    static final double W = 90, H = 124;
    static final double CHAIN = 26;
    static final double CARD_W = 76, CARD_H = 96;
    static final double CARD_X = (W - CARD_W) / 2.0;
    static final double CARD_Y = CHAIN;

    private final Rotate rotate = new Rotate(0, W / 2.0, 0);
    private final Pane pivot = new Pane();
    private final Pane card = new Pane();
    private final Rectangle border = new Rectangle(0, 0, CARD_W, CARD_H);
    private final Rectangle inner = new Rectangle(3, 3, CARD_W - 6, CARD_H - 6);
    private final Label nameLabel = new Label("Detective");
    private final Label rankLabel = new Label("ROOKIE");
    private final ImageView avatar = new ImageView();

    private final Random rnd = new Random(System.nanoTime() ^ 0x7A6L);
    private Timeline idleSwing;
    private Timeline impulse;
    private boolean running;
    private boolean kickRight;
    private final Runnable onOpen;

    DetectiveTag(Runnable onOpen) {
        this.onOpen = onOpen;
        setPrefSize(W, H);
        setMinSize(W, H);
        setMaxSize(W, H);
        setPickOnBounds(false);
        setMouseTransparent(false);

        pivot.setPrefSize(W, H);
        pivot.setMinSize(W, H);
        pivot.setMaxSize(W, H);
        pivot.setPickOnBounds(false);
        pivot.setMouseTransparent(false);
        pivot.getTransforms().add(rotate);

        // ---- hook, string and small brass chain links down to the card eyelet
        Group chain = new Group();
        chain.setMouseTransparent(true);
        double chainX = W / 2.0;
        Line string = new Line(chainX, 5, chainX, CARD_Y + 6);
        string.setStroke(Color.rgb(26, 18, 12, 0.9));
        string.setStrokeWidth(1.0);
        chain.getChildren().add(string);
        for (int i = 0; i < 6; i++) {
            double y = 9.0 + i * 3.9;
            Ellipse link = new Ellipse(chainX + (i % 2 == 0 ? -1.1 : 1.1), y, 1.9, 2.6);
            link.setFill(null);
            link.setStroke(i % 2 == 0 ? Color.web("#c9a24a") : Color.web("#8f6d35"));
            link.setStrokeWidth(1.1);
            chain.getChildren().add(link);
        }
        Circle hook = new Circle(chainX, 3.2, 3.2);
        hook.setFill(Color.web("#2a1c10"));
        hook.setStroke(Color.web("#c9a24a"));
        hook.setStrokeWidth(1.3);
        chain.getChildren().add(hook);
        Circle hookPin = new Circle(chainX, 3.2, 1.0);
        hookPin.setFill(Color.web("#f0dca6"));
        hookPin.setOpacity(0.65);
        chain.getChildren().add(hookPin);

        // ---- aged-paper identification card
        card.setLayoutX(CARD_X);
        card.setLayoutY(CARD_Y);
        card.setPrefSize(CARD_W, CARD_H);
        card.setMinSize(CARD_W, CARD_H);
        card.setMaxSize(CARD_W, CARD_H);
        card.setPickOnBounds(true);
        card.setCursor(Cursor.HAND);
        card.setEffect(new DropShadow(7, 2, 3, Color.rgb(0, 0, 0, 0.58)));

        border.setArcWidth(8);
        border.setArcHeight(8);
        border.setFill(new LinearGradient(0, 0, 1, 1, true, CycleMethod.NO_CYCLE,
                new Stop(0, Color.web("#e5d6b2")),
                new Stop(0.55, Color.web("#cdb88d")),
                new Stop(1, Color.web("#b59a6f"))));
        border.setStroke(Color.web("#2b1c12"));
        border.setStrokeWidth(1.6);
        card.getChildren().add(border);

        inner.setArcWidth(4);
        inner.setArcHeight(4);
        inner.setFill(null);
        inner.setStroke(Color.rgb(122, 31, 36, 0.55));
        inner.setStrokeWidth(0.8);
        card.getChildren().add(inner);

        // aged paper fibres and a faint stain
        int[][] fibres = {
                {7, 32, 21, 32}, {52, 34, 66, 34}, {8, 21, 15, 21}, {58, 16, 68, 16},
                {10, 54, 18, 54}, {56, 22, 66, 22}, {11, 48, 24, 48}, {48, 90, 58, 90},
                {10, 88, 25, 88}, {42, 92, 53, 92}
        };
        for (int[] f : fibres) {
            Line fibre = new Line(f[0], f[1], f[2], f[3]);
            fibre.setStroke(Color.rgb(86, 66, 40, 0.22));
            fibre.setStrokeWidth(0.8);
            card.getChildren().add(fibre);
        }
        Circle stain = new Circle(CARD_W - 13, CARD_H - 15, 12);
        stain.setFill(new RadialGradient(0, 0, 0.5, 0.5, 0.5, true, CycleMethod.NO_CYCLE,
                new Stop(0, Color.rgb(104, 72, 36, 0.13)), new Stop(1, Color.rgb(104, 72, 36, 0))));
        card.getChildren().add(stain);

        // header strip
        Rectangle band = new Rectangle(4, 13.5, CARD_W - 8, 1.1);
        band.setFill(Color.rgb(122, 31, 36, 0.58));
        card.getChildren().add(band);
        Label header = label("DETECTIVE BUREAU", 5.6, Color.web("#5b2019"), true);
        header.setLayoutX(0);
        header.setLayoutY(4.4);
        header.setPrefWidth(CARD_W);
        header.setAlignment(Pos.CENTER);
        card.getChildren().add(header);

        // portrait frame / fallback silhouette / avatar (centred on the card)
        double cx = CARD_W / 2.0;
        Rectangle frame = new Rectangle(cx - 13, 19, 26, 26);
        frame.setFill(Color.web("#1c1510"));
        frame.setStroke(Color.web("#6b5638"));
        frame.setStrokeWidth(1.1);
        card.getChildren().add(frame);
        Circle silhouetteHead = new Circle(cx, 29.5, 4.5, Color.rgb(92, 78, 58, 0.55));
        Rectangle silhouetteBody = new Rectangle(cx - 8, 34.5, 16, 9);
        silhouetteBody.setArcWidth(8);
        silhouetteBody.setArcHeight(8);
        silhouetteBody.setFill(Color.rgb(92, 78, 58, 0.55));
        card.getChildren().addAll(silhouetteHead, silhouetteBody);
        avatar.setFitWidth(24);
        avatar.setFitHeight(24);
        avatar.setPreserveRatio(false);
        avatar.setLayoutX(cx - 12);
        avatar.setLayoutY(20);
        avatar.setSmooth(true);
        card.getChildren().add(avatar);
        Rectangle frameHighlight = new Rectangle(cx - 12, 20, 24, 24);
        frameHighlight.setFill(null);
        frameHighlight.setStroke(Color.rgb(241, 232, 204, 0.18));
        frameHighlight.setStrokeWidth(0.8);
        card.getChildren().add(frameHighlight);

        // brass eyelet punched through the top edge of the card
        Circle eyelet = new Circle(cx, 6.6, 3.0);
        eyelet.setFill(Color.web("#1b120c"));
        eyelet.setStroke(Color.web("#c9a24a"));
        eyelet.setStrokeWidth(1.0);
        card.getChildren().add(eyelet);

        nameLabel.setLayoutX(2);
        nameLabel.setLayoutY(49);
        nameLabel.setPrefWidth(CARD_W - 4);
        nameLabel.setAlignment(Pos.CENTER);
        nameLabel.setTextAlignment(TextAlignment.CENTER);
        nameLabel.setTextFill(Color.web("#241a0f"));
        nameLabel.setFont(Fx.ui(FontWeight.BOLD, 9.6));
        nameLabel.setMouseTransparent(true);
        card.getChildren().add(nameLabel);

        rankLabel.setLayoutX(2);
        rankLabel.setLayoutY(62);
        rankLabel.setPrefWidth(CARD_W - 4);
        rankLabel.setAlignment(Pos.CENTER);
        rankLabel.setTextAlignment(TextAlignment.CENTER);
        rankLabel.setTextFill(Color.web("#7a1f24"));
        rankLabel.setFont(Fx.ui(FontWeight.BOLD, 7.0));
        rankLabel.setMouseTransparent(true);
        card.getChildren().add(rankLabel);

        Rectangle divider = new Rectangle(12, 74.5, CARD_W - 24, 0.8);
        divider.setFill(Color.rgb(36, 26, 15, 0.35));
        card.getChildren().add(divider);
        Label footer = label("ID  \u2022  VERIFIED", 5.4, Color.web("#6b5638"), false);
        footer.setLayoutX(0);
        footer.setLayoutY(77.5);
        footer.setPrefWidth(CARD_W);
        footer.setAlignment(Pos.CENTER);
        card.getChildren().add(footer);

        for (Node n : card.getChildren()) n.setMouseTransparent(true);

        card.setOnMouseEntered(e -> hoverCard(true));
        card.setOnMouseExited(e -> hoverCard(false));
        card.setOnMousePressed(e -> hoverCard(true));
        card.setOnMouseClicked(e -> {
            if (onOpen != null) onOpen.run();
        });

        pivot.getChildren().addAll(chain, card);
        getChildren().add(pivot);
    }

    private static Label label(String text, double size, Color color, boolean bold) {
        Label l = new Label(text);
        l.setFont(Fx.ui(bold ? FontWeight.BOLD : FontWeight.NORMAL, size));
        l.setTextFill(color);
        l.setMouseTransparent(true);
        return l;
    }

    private void hoverCard(boolean on) {
        border.setStroke(on ? Color.web("#f2dfa8") : Color.web("#2b1c12"));
        inner.setStroke(on ? Color.rgb(232, 207, 138, 0.95) : Color.rgb(122, 31, 36, 0.55));
    }

    /** Uses the existing profile identity (rank, name, avatar), never a second profile system. */
    void setIdentity(Rank rank, String name, Image avatarImage) {
        String display = name == null || name.isBlank() ? "Detective" : name;
        nameLabel.setText(display);
        double size = display.length() <= 12 ? 9.6 : display.length() <= 19 ? 8.0 : 6.8;
        nameLabel.setFont(Fx.ui(FontWeight.BOLD, size));
        Rank r = rank == null ? Rank.ROOKIE : rank;
        rankLabel.setText(r.displayName);
        if (avatarImage != null) avatar.setImage(avatarImage);
    }

    /** Card bounds in this node's local coordinates (used by the magnifying lens). */
    Bounds inspectBoundsLocal() {
        return new BoundingBox(CARD_X, CARD_Y, CARD_W, CARD_H);
    }

    // ------------------------------------------------------------------ swing lifecycle

    void start() {
        if (running) return;
        running = true;
        startIdleSwing();
    }

    void stop() {
        running = false;
        stopTimeline(idleSwing);
        stopTimeline(impulse);
        idleSwing = impulse = null;
        rotate.setAngle(0);
    }

    private void startIdleSwing() {
        if (!running) return;
        stopTimeline(idleSwing);
        Timeline t = new Timeline(
                new KeyFrame(Duration.ZERO, new KeyValue(rotate.angleProperty(), -1.4, Interpolator.EASE_BOTH)),
                new KeyFrame(Duration.millis(2800), new KeyValue(rotate.angleProperty(), 1.4, Interpolator.EASE_BOTH)));
        t.setAutoReverse(true);
        t.setCycleCount(Animation.INDEFINITE);
        idleSwing = t;
        t.play();
    }

    /** Small damped pendulum reaction when the raven leaves or lands (strength ~0..1.2). */
    void kick(double strength) {
        if (!running) return;
        stopTimeline(idleSwing);
        stopTimeline(impulse);
        idleSwing = null;
        double s = Math.max(0.15, Math.min(1.3, strength));
        double base = rotate.getAngle();
        kickRight = !kickRight;
        double dir = kickRight ? 1.0 : -1.0;
        double amp = (3.8 + 1.8 * s) * dir;
        Timeline t = new Timeline(
                new KeyFrame(Duration.ZERO, new KeyValue(rotate.angleProperty(), base, Interpolator.LINEAR)),
                new KeyFrame(Duration.millis(160), new KeyValue(rotate.angleProperty(), base + amp, Interpolator.EASE_OUT)),
                new KeyFrame(Duration.millis(430), new KeyValue(rotate.angleProperty(), base - 0.62 * amp, Interpolator.EASE_BOTH)),
                new KeyFrame(Duration.millis(720), new KeyValue(rotate.angleProperty(), base + 0.36 * amp, Interpolator.EASE_BOTH)),
                new KeyFrame(Duration.millis(1020), new KeyValue(rotate.angleProperty(), base - 0.18 * amp, Interpolator.EASE_BOTH)),
                new KeyFrame(Duration.millis(1320), new KeyValue(rotate.angleProperty(), base + 0.06 * amp + 0.1 * rnd.nextDouble(), Interpolator.EASE_BOTH)),
                new KeyFrame(Duration.millis(1550), new KeyValue(rotate.angleProperty(), -1.4, Interpolator.EASE_BOTH)));
        impulse = t;
        t.setOnFinished(e -> {
            if (impulse == t) impulse = null;
            if (running) startIdleSwing();
        });
        t.play();
    }

    private static void stopTimeline(Timeline t) {
        if (t != null) t.stop();
    }

    boolean isRunning() { return running; }
    double angle() { return rotate.getAngle(); }
}
