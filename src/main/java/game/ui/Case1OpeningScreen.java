package game.ui;

import javafx.animation.Animation;
import javafx.animation.FadeTransition;
import javafx.animation.Interpolator;
import javafx.animation.KeyFrame;
import javafx.animation.KeyValue;
import javafx.animation.PauseTransition;
import javafx.animation.Timeline;
import javafx.geometry.Pos;
import javafx.scene.Group;
import javafx.scene.control.Label;
import javafx.scene.effect.DropShadow;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.layout.Pane;
import javafx.scene.paint.Color;
import javafx.scene.paint.CycleMethod;
import javafx.scene.paint.LinearGradient;
import javafx.scene.paint.RadialGradient;
import javafx.scene.paint.Stop;
import javafx.scene.shape.Arc;
import javafx.scene.shape.ArcType;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Rectangle;
import javafx.scene.shape.StrokeLineCap;
import javafx.scene.text.TextAlignment;
import javafx.util.Duration;

import java.util.ArrayList;
import java.util.List;

/**
 * Case 1 opening cinematic, played immediately after the Case 1 intro video.
 *
 * The detective is thinking at his desk when the rotary phone starts ringing. The phone sprite
 * rattles with warm ringing sound waves and a bell tone, then the handset is picked up (sound +
 * switch to the holding-the-phone artwork) and the detective answers with "abcdefg".
 * Click / Space / Enter skips the ringing or advances the dialogue.
 */
public final class Case1OpeningScreen extends Screen {
    public static final String ART_RING = "img/case1_office.jpg";
    public static final String ART_PLATE = "img/case1_office_plate.png";
    public static final String ART_PHONE = "img/case1_phone_sprite.png";
    public static final String ART_ANSWER = "img/case1_office_answer.jpg";

    /** Opening phone call script (speaker, display name, face, line). */
    public static final String[][] LINES = {
            {"police", "Police", "chars/face_police.png", "စုံထောက်ကြီး ရဲစခန်းကပါ။ အရေးကြီးတဲ့အမှုတစ်ခုအတွက် ဆက်သွယ်တာပါ။"},
            {"detective", "Detective", "chars/face_detective.png", "ဘာအမှုလဲ။"},
            {"police", "Police", "chars/face_police.png", "Phyo Ei Zin ဆိုတဲ့ အသက် ၂၀အရွယ် ကျောင်းသူတစ်ဦး ကျောင်းအိမ်သာထဲမှာ သေဆုံးနေတာကို တွေ့ရှိခဲ့ပါတယ်။"},
            {"detective", "Detective", "chars/face_detective.png", "လူသတ်မှုလို့ သတ်မှတ်ထားပြီလား။"},
            {"police", "Police", "chars/face_police.png", "ဟုတ်ကဲ့ ကနဦးစစ်ဆေးချက်တွေအရ သေဆုံးသူကိုယ်မှာ ခေါင်းကွဲဒဏ်ရာ နဲ့ ဓားထိုးရာတွေကိုတွေ့ရပါတယ်"},
            {"detective", "Detective", "chars/face_detective.png", "နားလည်ပြီ။ လက်ရှိအခြေနေအားလုံးကို မထိခိုက်အောင် ထိန်းသိမ်းထားပါ။ ကျွန်တော် အမှုကို လက်ခံစစ်ဆေးမယ်။"}
    };

    /** How long the phone rings before it is picked up (matches phone_ring.wav). */
    public static final double RING_MS = 4600;

    // Phone sprite placement in the 1280x720 office plate (must match img/case1_phone_sprite.png).
    private static final double PHONE_X = 804, PHONE_Y = 411;
    private static final double PHONE_CX = 853, PHONE_CY = 450;

    public static final int PHASE_RINGING = 0, PHASE_PICKUP = 1, PHASE_TALKING = 2, PHASE_DONE = 3;

    private final Runnable next;

    private ImageView plateView;
    private ImageView answerView;
    private ImageView phoneView;
    private Circle glow;
    private Group ringsLayer;
    private final List<Group> rippleGroups = new ArrayList<>();

    private Timeline shakeTimeline, rippleTimeline, glowTimeline, blinkTimeline, typingTimeline;
    private PauseTransition ringStart, autoPickup, pickupDelay, pickupFade;

    private Pane dialogueLayer;
    private ImageView faceView;
    private Rectangle faceFrame;
    private Label nameLabel, textLabel, arrow;

    private int phase = PHASE_RINGING;
    private boolean finished;
    private boolean typingNow;
    private int lineIndex = 0;
    private String fullText = "";

    public Case1OpeningScreen(Runnable next) {
        this.next = next;
        Cursors.hand(this);
        setOnMouseClicked(e -> { advance(); e.consume(); });

        // Keep the case ambience going through the cinematic; GameScreen continues the same track.
        App.AUDIO.playMusic("case1_ambient");
        App.AUDIO.preload("phone_ring", "phone_pickup");

        buildScene();
        buildDialogueBox();
        startRinging();
    }

    private void buildScene() {
        getChildren().add(new Rectangle(App.W, App.H, Color.BLACK));

        boolean hasPlate = Fx.exists(ART_PLATE) && Fx.exists(ART_PHONE);
        Image baseImg = Fx.exists(ART_PLATE) ? Fx.bg(ART_PLATE)
                : Fx.exists(ART_RING) ? Fx.bg(ART_RING) : null;
        if (baseImg != null) {
            plateView = new ImageView(baseImg);
            plateView.setFitWidth(App.W);
            plateView.setFitHeight(App.H);
            plateView.setMouseTransparent(true);
            getChildren().add(plateView);
        }

        if (Fx.exists(ART_ANSWER)) {
            answerView = new ImageView(Fx.bg(ART_ANSWER));
            answerView.setFitWidth(App.W);
            answerView.setFitHeight(App.H);
            answerView.setOpacity(0);
            answerView.setVisible(false);
            answerView.setMouseTransparent(true);
            getChildren().add(answerView);
        }

        if (hasPlate) {
            glow = new Circle(PHONE_CX, PHONE_CY, 92);
            glow.setFill(new RadialGradient(0, 0, 0.5, 0.5, 0.5, true, CycleMethod.NO_CYCLE,
                    new Stop(0, Color.rgb(255, 230, 158, 0.55)),
                    new Stop(0.45, Color.rgb(255, 206, 112, 0.22)),
                    new Stop(1, Color.rgb(255, 186, 80, 0))));
            glow.setOpacity(0);
            glow.setVisible(false);
            glow.setMouseTransparent(true);
            getChildren().add(glow);

            ringsLayer = new Group();
            ringsLayer.setMouseTransparent(true);
            ringsLayer.setVisible(false);
            for (int i = 0; i < 3; i++) {
                Group g = new Group();
                for (int q = 0; q < 4; q++) {
                    Arc a = new Arc(PHONE_CX, PHONE_CY, 58, 58, q * 90 + 24, 42);
                    a.setType(ArcType.OPEN);
                    a.setFill(Color.TRANSPARENT);
                    a.setStroke(Color.web("#ffe7ad"));
                    a.setStrokeWidth(3.2);
                    a.setStrokeLineCap(StrokeLineCap.ROUND);
                    a.setEffect(new DropShadow(8, Color.rgb(255, 198, 92, 0.75)));
                    g.getChildren().add(a);
                }
                g.setOpacity(0);
                rippleGroups.add(g);
                ringsLayer.getChildren().add(g);
            }
            getChildren().add(ringsLayer);

            Image sprite = Fx.img(ART_PHONE);
            if (sprite != null) {
                phoneView = new ImageView(sprite);
                phoneView.setLayoutX(PHONE_X);
                phoneView.setLayoutY(PHONE_Y);
                phoneView.setPreserveRatio(true);
                phoneView.setMouseTransparent(true);
                phoneView.setScaleX(1.02);
                phoneView.setScaleY(1.02);
                getChildren().add(phoneView);
            }
        }
    }

    private void startRinging() {
        ringStart = new PauseTransition(Duration.millis(170)); // let the screen fade in first
        ringStart.setOnFinished(e -> {
            if (phase != PHASE_RINGING) return;
            App.sfx("phone_ring");
            playRingingEffects();
            autoPickup = new PauseTransition(Duration.millis(RING_MS));
            autoPickup.setOnFinished(ev -> showPickup());
            autoPickup.play();
        });
        ringStart.play();
    }

    private void playRingingEffects() {
        if (phoneView != null) {
            shakeTimeline = new Timeline(
                    key(0, 0, 0, 0, 1.02),
                    key(45, -4.2, -3.5, 1.2, 1.05),
                    key(90, 3.8, 3.5, -1.4, 1.03),
                    key(135, -3.1, -2.9, 1.0, 1.05),
                    key(180, 4.4, 3.8, -1.2, 1.04),
                    key(225, -2.2, -2.0, 0.8, 1.03),
                    key(270, 0, 0, 0, 1.02));
            shakeTimeline.setCycleCount(Animation.INDEFINITE);
            shakeTimeline.play();
        }
        if (glow != null) {
            glow.setVisible(true);
            glowTimeline = new Timeline(
                    new KeyFrame(Duration.ZERO, new KeyValue(glow.opacityProperty(), 0.25, Interpolator.EASE_BOTH)),
                    new KeyFrame(Duration.millis(210), new KeyValue(glow.opacityProperty(), 0.95, Interpolator.EASE_BOTH)));
            glowTimeline.setAutoReverse(true);
            glowTimeline.setCycleCount(Animation.INDEFINITE);
            glowTimeline.play();
        }
        if (ringsLayer != null) {
            ringsLayer.setVisible(true);
            rippleTimeline = buildRippleTimeline();
            rippleTimeline.play();
        }
    }

    private KeyFrame key(double ms, double rotate, double tx, double ty, double scale) {
        return new KeyFrame(Duration.millis(ms),
                new KeyValue(phoneView.rotateProperty(), rotate, Interpolator.EASE_BOTH),
                new KeyValue(phoneView.translateXProperty(), tx, Interpolator.EASE_BOTH),
                new KeyValue(phoneView.translateYProperty(), ty, Interpolator.EASE_BOTH),
                new KeyValue(phoneView.scaleXProperty(), scale, Interpolator.EASE_BOTH),
                new KeyValue(phoneView.scaleYProperty(), scale, Interpolator.EASE_BOTH));
    }

    private Timeline buildRippleTimeline() {
        final double cycle = 2100, expand = 680, gap = 700;
        List<KeyFrame> frames = new ArrayList<>();
        for (int i = 0; i < rippleGroups.size(); i++) {
            Group g = rippleGroups.get(i);
            double t0 = i * gap;
            if (t0 > 0) {
                frames.add(new KeyFrame(Duration.millis(t0 - 1), rippleStart(g)));
                frames.add(new KeyFrame(Duration.millis(t0), rippleAt(g, 96, 0.95)));
            } else {
                frames.add(new KeyFrame(Duration.ZERO, rippleAt(g, 96, 0.95)));
            }
            frames.add(new KeyFrame(Duration.millis(t0 + expand), rippleAt(g, 184, 0)));
            frames.add(new KeyFrame(Duration.millis(t0 + expand + 8), rippleStart(g)));
        }
        frames.add(new KeyFrame(Duration.millis(cycle), rippleStart(rippleGroups.get(0))));
        Timeline t = new Timeline();
        t.getKeyFrames().addAll(frames);
        t.setCycleCount(Animation.INDEFINITE);
        return t;
    }

    private KeyValue[] rippleStart(Group g) { return rippleAt(g, 96, 0); }

    private KeyValue[] rippleAt(Group g, double radius, double opacity) {
        List<KeyValue> vs = new ArrayList<>();
        vs.add(new KeyValue(g.opacityProperty(), opacity, Interpolator.EASE_OUT));
        for (javafx.scene.Node n : g.getChildren()) {
            if (n instanceof Arc a) {
                vs.add(new KeyValue(a.radiusXProperty(), radius, Interpolator.EASE_OUT));
                vs.add(new KeyValue(a.radiusYProperty(), radius, Interpolator.EASE_OUT));
            }
        }
        return vs.toArray(new KeyValue[0]);
    }

    private void showPickup() {
        if (phase != PHASE_RINGING) return;
        phase = PHASE_PICKUP;
        stopRinging();

        if (answerView != null) {
            answerView.setVisible(true);
            pickupFade = new PauseTransition(Duration.millis(170));
            pickupFade.setOnFinished(e -> {
                if (plateView != null && Fx.exists(ART_ANSWER)) plateView.setImage(Fx.bg(ART_ANSWER));
            });
            pickupFade.play();
            FadeTransition ft = new FadeTransition(Duration.millis(170), answerView);
            ft.setFromValue(0);
            ft.setToValue(1);
            ft.play();
        } else if (plateView != null && Fx.exists(ART_ANSWER)) {
            plateView.setImage(Fx.bg(ART_ANSWER));
        } else if (phoneView != null) {
            phoneView.setVisible(false);
        }

        App.sfx("phone_pickup");

        pickupDelay = new PauseTransition(Duration.millis(240));
        pickupDelay.setOnFinished(e -> showDialogue());
        pickupDelay.play();
    }

    private void stopRinging() {
        if (ringStart != null) { ringStart.stop(); ringStart = null; }
        if (autoPickup != null) { autoPickup.stop(); autoPickup = null; }
        if (shakeTimeline != null) { shakeTimeline.stop(); shakeTimeline = null; }
        if (rippleTimeline != null) { rippleTimeline.stop(); rippleTimeline = null; }
        if (glowTimeline != null) { glowTimeline.stop(); glowTimeline = null; }
        App.AUDIO.stopSfx("phone_ring");
        if (phoneView != null) {
            phoneView.setVisible(false);
            phoneView.setRotate(0);
            phoneView.setTranslateX(0);
            phoneView.setTranslateY(0);
            phoneView.setScaleX(1);
            phoneView.setScaleY(1);
        }
        if (glow != null) { glow.setOpacity(0); glow.setVisible(false); }
        if (ringsLayer != null) ringsLayer.setVisible(false);
        for (Group g : rippleGroups) g.setOpacity(0);
    }

    private void buildDialogueBox() {
        dialogueLayer = new Pane();
        dialogueLayer.setPrefSize(App.W, App.H);
        dialogueLayer.setMinSize(App.W, App.H);
        dialogueLayer.setMaxSize(App.W, App.H);
        dialogueLayer.setVisible(false);
        dialogueLayer.setMouseTransparent(true);

        final double bx = 24, by = App.H - 214, bw = App.W - 48, bh = 194;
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
        faceView.setVisible(false);
        faceFrame.setVisible(false);

        nameLabel = new Label("Detective");
        nameLabel.setFont(Fx.serif(30));
        nameLabel.setStyle("-fx-background-color: #8e1b1b; -fx-border-color: #5a0f0f; -fx-border-width: 2; "
                + "-fx-text-fill: #fff6d8; -fx-padding: 6 26 6 26; -fx-background-radius: 6; -fx-border-radius: 6; "
                + "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.55), 8, 0.2, 3, 4);");
        nameLabel.setRotate(-1.2);
        nameLabel.setLayoutX(226);
        nameLabel.setLayoutY(App.H - 262);

        textLabel = new Label();
        textLabel.setWrapText(true);
        textLabel.setTextFill(Color.web("#1d1a14"));
        textLabel.setTextAlignment(TextAlignment.LEFT);
        textLabel.setAlignment(Pos.TOP_LEFT);
        double tx = 232;
        textLabel.setLayoutX(tx);
        textLabel.setLayoutY(App.H - 204);
        textLabel.setPrefSize(App.W - tx - 80, 176);
        textLabel.setMinSize(App.W - tx - 80, 176);
        textLabel.setMaxSize(App.W - tx - 80, 176);
        String lang = Fx.lang();
        double size = Session.settings == null ? 35 : Session.settings.fontSize();
        textLabel.setFont(Fx.text(lang, size));
        textLabel.setStyle("-fx-font-size: " + size + "px; -fx-font-family: '" + Fx.text(lang, size).getFamily() + "';");
        textLabel.setLineSpacing(size * 0.18);

        arrow = new Label("\u25BC");
        arrow.setTextFill(Color.web("#8e1b1b"));
        arrow.setFont(Fx.serif(24));
        arrow.setLayoutX(App.W - 70);
        arrow.setLayoutY(App.H - 66);

        dialogueLayer.getChildren().addAll(box, inner, inner2, faceFrame, faceView, nameLabel, textLabel, arrow);
        getChildren().add(dialogueLayer);
    }

    private void showDialogue() {
        if (phase == PHASE_TALKING || phase == PHASE_DONE) return;
        if (pickupDelay != null) { pickupDelay.stop(); pickupDelay = null; }
        phase = PHASE_TALKING;
        lineIndex = 0;
        dialogueLayer.setVisible(true);
        applyLine();
        startTyping();
        if (blinkTimeline == null) {
            blinkTimeline = new Timeline(new KeyFrame(Duration.millis(500),
                    e -> arrow.setOpacity(arrow.getOpacity() > 0.5 ? 0.25 : 1)));
            blinkTimeline.setCycleCount(Animation.INDEFINITE);
        }
        blinkTimeline.play();
    }

    private void applyLine() {
        String[] line = LINES[Math.max(0, Math.min(lineIndex, LINES.length - 1))];
        String speaker = line[1];
        String face = line[2];
        fullText = line[3];

        boolean hasFace = face != null && Fx.exists(face);
        faceView.setVisible(hasFace);
        faceFrame.setVisible(hasFace);
        if (hasFace) faceView.setImage(Fx.img(face));

        nameLabel.setText(speaker);
        double tx = hasFace ? 232 : 60;
        nameLabel.setLayoutX(hasFace ? 226 : 50);
        textLabel.setLayoutX(tx);
        textLabel.setPrefSize(App.W - tx - 80, 176);
        textLabel.setMinSize(App.W - tx - 80, 176);
        textLabel.setMaxSize(App.W - tx - 80, 176);
    }

    private void startTyping() {
        stopTyping();
        double cps = Session.settings == null ? 70 : Session.settings.cps();
        if (cps <= 0) { textLabel.setText(fullText); typingNow = false; return; }
        textLabel.setText("");
        typingNow = true;
        final int[] n = {0};
        typingTimeline = new Timeline(new KeyFrame(Duration.millis(1000.0 / cps), e -> {
            n[0]++;
            if (n[0] >= fullText.length()) {
                textLabel.setText(fullText);
                typingNow = false;
                stopTyping();
            } else {
                textLabel.setText(fullText.substring(0, n[0]));
            }
        }));
        typingTimeline.setCycleCount(Math.max(1, fullText.length()));
        typingTimeline.play();
    }

    private void stopTyping() { if (typingTimeline != null) { typingTimeline.stop(); typingTimeline = null; } }
    private void finishTyping() { stopTyping(); textLabel.setText(fullText); typingNow = false; }

    private void advance() {
        if (finished) return;
        if (phase == PHASE_RINGING) {
            showPickup();
        } else if (phase == PHASE_PICKUP) {
            showDialogue();
        } else if (phase == PHASE_TALKING) {
            if (typingNow) {
                finishTyping();
            } else if (lineIndex < LINES.length - 1) {
                App.sfx("click");
                lineIndex++;
                applyLine();
                startTyping();
            } else {
                App.sfx("click");
                finish();
            }
        }
    }

    private void finish() {
        if (finished) return;
        finished = true;
        phase = PHASE_DONE;
        cleanup();
        if (next != null) next.run();
    }

    private void cleanup() {
        stopRinging();
        if (pickupDelay != null) { pickupDelay.stop(); pickupDelay = null; }
        if (pickupFade != null) { pickupFade.stop(); pickupFade = null; }
        if (blinkTimeline != null) { blinkTimeline.stop(); blinkTimeline = null; }
        stopTyping();
    }

    @Override public void key(KeyEvent e) {
        super.key(e);
        if (e.getCode() == KeyCode.SPACE || e.getCode() == KeyCode.ENTER || e.getCode() == KeyCode.ESCAPE) {
            advance();
            e.consume();
        }
    }

    @Override public void leave() { cleanup(); }

    String phaseName() {
        return switch (phase) {
            case PHASE_RINGING -> "ringing";
            case PHASE_PICKUP -> "pickup";
            case PHASE_TALKING -> "talking";
            default -> "done";
        };
    }
    boolean dialogueShowing() { return dialogueLayer != null && dialogueLayer.isVisible(); }
    String shownDialogueText() { return textLabel == null ? "" : textLabel.getText(); }
    ImageView phoneSprite() { return phoneView; }
    ImageView answerArt() { return answerView; }
}
