package game.ui;

import game.content.CaseDefinition;
import game.content.CaseRegistry;
import game.db.SaveStore;
import game.engine.GameState;
import game.engine.progression.CaseUnlockSystem;
import javafx.animation.FadeTransition;
import javafx.application.Platform;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.image.ImageView;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Pane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;
import javafx.util.Duration;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Case files on a dark desk, in one row that scrolls left/right. Every card comes from story/cases.json and
 * lock state comes from CaseUnlockSystem, so future cases appear without editing this class.
 */
public final class CaseScreen extends Screen {
    private static final String PANEL = "-fx-background-color: #f1e8cc; -fx-border-color: #c9bb93; -fx-border-width: 1; -fx-background-radius: 10; -fx-border-radius: 10; -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.6), 14, 0.2, 4, 6);";
    private static final double CARD_GAP = 400, CARD_X0 = 70;

    private final Pane detail = new Pane();
    private final Pane cardsPane = new Pane();
    private final ScrollPane cardScroll = new ScrollPane(cardsPane);
    private final Label contextLabel = Fx.label("", 16, Color.web("#c9b98a"));
    private final List<CaseDefinition> cases = CaseRegistry.get().all();
    private final Map<String, SaveStore.Progress> progressByCase = new HashMap<>();
    private Set<String> solved = new HashSet<>();
    private final AmbientDust dust;

    public CaseScreen() {
        App.AUDIO.playMusic("menu_theme");   // keep the menu theme playing over case selection

        ImageView bg = new ImageView(Fx.bg("img/detective_office.jpg"));
        bg.setFitWidth(App.W);
        bg.setFitHeight(App.H);
        Rectangle shade = new Rectangle(App.W, App.H, Color.rgb(3, 5, 14, 0.86));

        Label title = new Label("CASE FILES");
        title.setFont(Fx.serif(54));
        title.setTextFill(Color.web("#f1e8cc"));
        title.setLayoutX(70);
        title.setLayoutY(34);
        Label hint = Fx.label("Choose a file to open it.", 20, Color.web("#c9b98a"));
        hint.setLayoutX(74);
        hint.setLayoutY(104);
        contextLabel.setLayoutX(74);
        contextLabel.setLayoutY(132);
        Button office = Fx.button("Office", () -> App.show(new OfficeScreen()));
        office.setPrefWidth(190);
        office.setLayoutX(App.W - 190 - 70);
        office.setLayoutY(48);
        dust = new AmbientDust(App.W, App.H, 30, Color.rgb(255, 210, 150));
        dust.setOpacity(0.65);
        dust.start();
        getChildren().addAll(bg, shade, dust, title, hint, contextLabel, office);
        Motion.slideFadeIn(title, -18, 0, 340, 40);
        Motion.slideFadeIn(hint, -12, 0, 320, 110);
        Motion.slideFadeIn(contextLabel, -12, 0, 320, 150);
        Motion.slideFadeIn(office, 16, 0, 300, 140);

        // the case folders live in a horizontal scroll pane, so more cases fit without shrinking the cards
        int count = Math.max(1, cases.size());
        cardsPane.setPrefSize(CARD_X0 + count * CARD_GAP + 30, 500);
        cardsPane.setMinSize(CARD_X0 + count * CARD_GAP + 30, 500);
        cardScroll.setLayoutX(0);
        cardScroll.setLayoutY(160);
        cardScroll.setPrefSize(App.W, 540);
        cardScroll.setMinSize(App.W, 540);
        cardScroll.setMaxSize(App.W, 540);
        cardScroll.setHbarPolicy(ScrollPane.ScrollBarPolicy.AS_NEEDED);
        cardScroll.setVbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        cardScroll.setFitToHeight(true);
        cardScroll.setPannable(false);
        cardScroll.setFocusTraversable(false);
        cardScroll.setStyle("-fx-background: transparent; -fx-background-color: transparent;");
        cardScroll.setOnScroll(e -> {          // the mouse wheel (and a sideways trackpad swipe) moves the row left / right
            double d = Math.abs(e.getDeltaX()) > Math.abs(e.getDeltaY()) ? e.getDeltaX() : e.getDeltaY();
            double extra = cardsPane.getPrefWidth() - cardScroll.getViewportBounds().getWidth();
            if (extra > 0) cardScroll.setHvalue(Math.max(0, Math.min(1, cardScroll.getHvalue() - d / extra)));
            e.consume();
        });
        getChildren().add(cardScroll);

        getChildren().add(detail);
        buildCards();

        final int pid = Session.pid;
        App.BG.execute(() -> {
            for (CaseDefinition def : cases) progressByCase.put(def.id, SaveStore.load(pid, def.id));
            Set<String> closedFromDb = SaveStore.solvedCases(pid);
            Platform.runLater(() -> {
                solved = new HashSet<>(closedFromDb);
                contextLabel.setText(solved.size() + " / " + cases.size() + " cases closed");
                buildCards();
            });
        });
    }

    private void buildCards() {
        cardsPane.getChildren().clear();
        int i = 0;
        for (CaseDefinition def : cases) {
            cardsPane.getChildren().add(card(def, CARD_X0 + i * CARD_GAP, 20, i));
            i++;
        }
        Motion.staggerIn(cardsPane.getChildren(), 0, 26, 330, 70, 80);
    }

    /** One folder card, 340 x 440, driven by the case manifest and its unlock state. */
    private VBox card(CaseDefinition def, double x, double y, int index) {
        CaseUnlockSystem.UnlockState us = CaseUnlockSystem.state(def, solved);
        boolean open = us.open();
        boolean locked = us.locked();

        Label no = Fx.label(def.label(), 17,
                open ? Color.web("#6b5f44") : Color.web("#8a8470"));
        no.setFont(Fx.ui(javafx.scene.text.FontWeight.BOLD, 18));
        Label name = new Label(open ? (def.title == null || def.title.isBlank() ? def.label() : def.title)
                : locked ? "Locked" : "Coming Soon");
        name.setFont(Fx.ui(javafx.scene.text.FontWeight.BOLD, 28));
        name.setTextFill(open ? Color.web("#1d1a14") : Color.web("#8a8470"));
        name.setWrapText(true);
        name.setMaxWidth(290);
        String lineText = open
                ? (def.description == null ? "" : def.description)
                : locked ? us.reason() : "A new case is on its way. Stay tuned!";
        Label line = Fx.label(lineText, 18, open ? Color.web("#3b3426") : Color.web("#8a8470"));
        line.setFont(Fx.ui(18));
        line.setWrapText(true);
        line.setMaxWidth(290);
        Rectangle rule = new Rectangle(290, 3, open ? Color.web("#1d1a14") : Color.web("#b3aa8c"));

        String stampText;
        if (open) {
            stampText = solved.contains(def.id) ? "CLOSED" : "OPEN";
        } else {
            stampText = locked ? "LOCKED" : "SOON";
        }
        Label stamp = new Label(stampText);
        stamp.setFont(Fx.ui(javafx.scene.text.FontWeight.BOLD, 24));
        stamp.setTextFill(open ? Color.web("#a02020") : Color.web("#8a8470"));
        stamp.setRotate(-6);
        stamp.setStyle("-fx-border-color: " + (open ? "#a02020" : "#8a8470") + "; -fx-border-width: 3; -fx-padding: 2 12 2 12; -fx-background-radius: 4; -fx-border-radius: 4;");

        VBox box = new VBox(14, no, name, rule, line);
        box.setPadding(new javafx.geometry.Insets(24));
        Pane spacer = new Pane();
        spacer.setPrefHeight(open ? 56 : 44);
        VBox stampBox = new VBox(stamp);
        stampBox.setAlignment(Pos.CENTER);
        stampBox.setPadding(new javafx.geometry.Insets(28, 0, 0, 0));
        box.getChildren().addAll(spacer, stampBox);
        box.setPrefSize(340, 440);
        box.setMaxSize(340, 440);
        final String shadow = " -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.6), 12, 0.2, 4, 6);";
        final String base = "-fx-background-color: " + (open ? "#f1e8cc" : "#d6ceb0") + "; -fx-border-color: #c9bb93; -fx-border-width: 1; -fx-background-radius: 8; -fx-border-radius: 8;" + shadow;
        final String lit = "-fx-background-color: #fff6d8; -fx-border-color: #c9bb93; -fx-border-width: 1; -fx-background-radius: 8; -fx-border-radius: 8;" + shadow;
        box.setStyle(base);
        box.setLayoutX(x);
        box.setLayoutY(y);
        box.setRotate(index % 2 == 0 ? -1.2 : 1.2);
        Cursors.hand(box);
        box.setOnMouseEntered(e -> { if (open) box.setStyle(lit); });
        box.setOnMouseExited(e -> box.setStyle(base));
        box.setOnMouseClicked(e -> { App.sfx(open ? "click" : "error"); showDetail(def); });
        return box;
    }

    private void showDetail(CaseDefinition def) {
        detail.getChildren().clear();
        Rectangle backdrop = new Rectangle(App.W, App.H, Color.rgb(0, 0, 0, 0.60));
        Cursors.hand(backdrop);
        backdrop.setOnMouseClicked(e -> { e.consume(); detail.getChildren().clear(); });
        detail.getChildren().add(backdrop);
        Motion.slideFadeIn(backdrop, 0, 0, 180, 0);
        Pane back = new Pane();
        back.setStyle(PANEL);
        back.setLayoutX(110);
        back.setLayoutY(130);
        back.setPrefSize(1060, 460);
        back.setOnMouseClicked(e -> e.consume());
        back.setOpacity(1);
        back.setScaleX(1);
        back.setScaleY(1);
        detail.getChildren().add(back);

        CaseUnlockSystem.UnlockState us = CaseUnlockSystem.state(def, solved);
        boolean open = us.open();
        SaveStore.Progress progress = progressByCase.getOrDefault(def.id, new SaveStore.Progress());

        Label t;
        Label meta = null;
        Label body;
        HBox row = new HBox(20);
        if (open) {
            t = new Label(def.label() + "  -  " + (def.title == null ? "" : def.title.toUpperCase()));
            String status = progress.completed ? "Closed" : "Open";
            meta = Fx.label("Status: " + status, 18, Color.web("#6b5f44"));
            meta.setFont(Fx.ui(18));
            String desc = def.description == null ? "" : def.description;
            body = Fx.label(desc, 20, Color.web("#1d1a14"));
            body.setFont(Fx.ui(20));
            if (progress.hasSave()) {
                row.getChildren().add(Fx.button("Continue", () -> play(def, true)));
                row.getChildren().add(Fx.button("New game", () -> play(def, false)));
            } else {
                Button start = Fx.button(progress.completed ? "Play again" : "Start", () -> play(def, false));
                start.getStyleClass().add("btn-red");
                row.getChildren().add(start);
            }
        } else {
            boolean locked = us.locked();
            t = new Label(def.label() + (locked ? "  -  LOCKED" : "  -  COMING SOON"));
            body = Fx.label(locked
                    ? us.reason() + "\n\nCases closed: " + solved.size() + " of " + cases.size()
                    : "A new case is on its way. Stay tuned!", 22, Color.web("#1d1a14"));
        }
        t.setFont(Fx.ui(javafx.scene.text.FontWeight.BOLD, 32));
        t.setTextFill(Color.web("#1d1a14"));
        t.setLayoutX(150);
        t.setLayoutY(156);
        t.setMaxWidth(980);
        body.setWrapText(true);
        body.setPrefWidth(960);
        body.setLayoutX(150);
        body.setLayoutY(open ? 268 : 232);
        detail.getChildren().addAll(t, body);
        if (meta != null) {
            meta.setLayoutX(150);
            meta.setLayoutY(220);
            detail.getChildren().add(meta);
        }
        row.getChildren().add(Fx.button("Close", () -> detail.getChildren().clear()));
        row.setLayoutX(150);
        row.setLayoutY(515);
        detail.getChildren().add(row);
        FadeTransition f = new FadeTransition(Duration.millis(150), detail);
        f.setFromValue(0);
        f.setToValue(1);
        f.play();
        Motion.slideFadeIn(row, 0, 12, 220, 50);
    }

    private void play(CaseDefinition def, boolean resume) {
        App.AUDIO.stopMusic();          // leaving the menu: let the case video/game take over the audio
        final int pid = Session.pid;
        SaveStore.Progress progress = progressByCase.getOrDefault(def.id, new SaveStore.Progress());
        GameState loaded = resume ? GameState.fromJson(progress.saveJson) : null;
        if (loaded != null && loaded.flags.contains("case_done")) resume = false;   // already ended -> start fresh
        if (resume && loaded != null) {
            GameState st = loaded;
            App.show(new DisclaimerScreen(() -> App.show(new GameScreen(def.id, st, true))));
        } else {
            App.show(new DisclaimerScreen(() -> App.BG.execute(() -> {
                SaveStore.clear(pid, def.id);
                Platform.runLater(() -> {
                    String[] intro = introFor(def);
                    Runnable afterIntro = () -> {
                        if (def.number == 1) {
                            App.show(new Case1OpeningScreen(
                                    () -> App.show(new GameScreen(def.id, new GameState(), false))));
                        } else {
                            App.show(new GameScreen(def.id, new GameState(), false));
                        }
                    };
                    App.show(new IntroScreen(intro, afterIntro));
                });
            })));
        }
    }

    private static String[] introFor(CaseDefinition def) {
        if (def.number == 1) return IntroScreen.CASE;
        String sub = def.description == null ? "" : def.description;
        if (sub.length() > 70) sub = sub.substring(0, 67) + "...";
        return new String[]{
                "C A S E   " + String.format("%03d", def.number),
                def.title == null ? "" : def.title.toUpperCase(),
                sub,
                "video/case" + def.number + "_intro.mp4"
        };
    }

    @Override public void key(KeyEvent e) {
        super.key(e);
        if (e.getCode() == KeyCode.ESCAPE) {
            if (!detail.getChildren().isEmpty()) detail.getChildren().clear();
            else App.show(new OfficeScreen());
        }
    }

    @Override public void leave() { if (dust != null) dust.stop(); }
}
