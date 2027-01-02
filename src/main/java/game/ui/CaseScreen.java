package game.ui;

import game.content.CaseDefinition;
import game.content.CaseRegistry;
import game.db.EndingStore;
import game.db.SaveStore;
import game.engine.GameState;
import game.engine.history.CaseEndingRecord;
import game.engine.history.EndingHistory;
import game.engine.progression.CaseUnlockSystem;
import javafx.animation.Animation;
import javafx.animation.Interpolator;
import javafx.animation.KeyFrame;
import javafx.animation.KeyValue;
import javafx.animation.Timeline;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.effect.DropShadow;
import javafx.scene.image.ImageView;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Pane;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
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
    private static final String PANEL = "-fx-background-color: linear-gradient(to bottom, #272019, #19130e 58%, #120d09); " +
            "-fx-border-color: #c9a24a #4a3520 #3a2817 #8a6a2f; -fx-border-width: 2; " +
            "-fx-background-radius: 8; -fx-border-radius: 8; " +
            "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.72), 18, 0.25, 4, 7);";
    private static final double CARD_GAP = 400, CARD_X0 = 70;

    private final Pane detail = new Pane();
    private final Pane cardsPane = new Pane();
    private final ScrollPane cardScroll = new ScrollPane(cardsPane);
    private final Label contextLabel = Fx.label("", 16, Color.web("#c9b98a"));
    private final List<CaseDefinition> cases = CaseRegistry.get().all();
    private final Map<String, SaveStore.Progress> progressByCase = new HashMap<>();
    private Set<String> solved = new HashSet<>();
    private Map<String, CaseEndingRecord> endings = new HashMap<>();
    private final ParticleSystem dust;
    private FilmGrain grain;
    private final List<Animation> anims = new ArrayList<>();
    private final List<Animation> detailAnims = new ArrayList<>();
    private Node selectedCard;
    private boolean detailOpen;
    private int detailToken;

    public CaseScreen() {
        App.AUDIO.playMusic("menu_theme");   // keep the menu theme playing over case selection

        ImageView bg = new ImageView(Fx.bg("img/detective_office.jpg"));
        bg.setFitWidth(App.W);
        bg.setFitHeight(App.H);
        Rectangle shade = new Rectangle(App.W, App.H, Color.rgb(3, 5, 14, 0.86));

        Label title = new Label(UiText.of("CASE FILES"));
        title.setFont(Fx.serif(54));
        title.setTextFill(Color.web("#f1e8cc"));
        title.setLayoutX(70);
        title.setLayoutY(34);
        Label hint = Fx.label(UiText.of("Choose a file to open it."), 20, Color.web("#c9b98a"));
        hint.setLayoutX(74);
        hint.setLayoutY(104);
        contextLabel.setLayoutX(74);
        contextLabel.setLayoutY(132);
        Button office = Fx.button(UiText.of("Office"), () -> App.show(new OfficeScreen()));
        office.setPrefWidth(190);
        office.setLayoutX(App.W - 190 - 70);
        office.setLayoutY(48);
        Motion.tactile(office);
        Motion.interactive(office, 1.03, 0.97, 120, 170);
        dust = new ParticleSystem(App.W, App.H, 0xCA5E5L);
        dust.addDust(16, 0, 0, App.W, App.H, 0.62);
        dust.setOpacity(0.62);
        dust.start();
        Rectangle vignette = OuterAtmosphere.vignette();
        grain = FilmGrain.screen(App.W, App.H, 0.42);
        grain.start();

        // Red archive stamp in the header: the whole shelf reads as classified bureau files.
        Label classified = ArchiveTheme.stamp("CLASSIFIED  //  BUREAU ARCHIVE", 13);
        classified.setLayoutX(420);
        classified.setLayoutY(54);
        classified.setOpacity(0.9);

        getChildren().addAll(bg, shade, vignette, dust, title, hint, contextLabel, classified, office);
        addAnim(Motion.slideFadeIn(title, -22, 0, 380, 50));
        addAnim(Motion.slideFadeIn(hint, -14, 0, 340, 130));
        addAnim(Motion.slideFadeIn(contextLabel, -14, 0, 340, 180));
        addAnim(Motion.slideFadeIn(office, 18, 0, 320, 160));
        addAnim(Motion.popIn(classified, 280, 0.84, 240));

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
        getChildren().add(grain);          // subtle film grain over the whole shelf and detail folder

        final int pid = Session.pid;
        // Load progress before building the cards, so cards never show a stale lock/open state.
        final Map<String, SaveStore.Progress> loaded = new HashMap<>();
        final Set<String> closedFromDb = new HashSet<>();
        final List<CaseEndingRecord> endingRows = new ArrayList<>();
        App.runOnBgAndWait(() -> {
            for (CaseDefinition def : cases) loaded.put(def.id, SaveStore.load(pid, def.id));
            closedFromDb.addAll(SaveStore.solvedCases(pid));
            endingRows.addAll(EndingStore.all(pid));
        });
        progressByCase.putAll(loaded);
        solved = closedFromDb;
        endings = EndingHistory.currentAll(endingRows);
        contextLabel.setText(UiText.fmt("%d / %d cases closed", solved.size(), cases.size()));
        buildCards();
    }

    private void buildCards() {
        cardsPane.getChildren().clear();
        int i = 0;
        for (CaseDefinition def : cases) {
            Pane c = card(def, CARD_X0 + i * CARD_GAP, 20, i);
            cardsPane.getChildren().add(c);
            Node stamp = c.lookup("#case-file-stamp");
            if (stamp != null) addAnim(Motion.popIn(stamp, 250, 0.82, 80 + i * 70 + 180));
            i++;
        }
        for (Timeline t : Motion.staggerIn(cardsPane.getChildren(), 0, 32, 360, 80, 90)) addAnim(t);
    }

    private void addAnim(Animation a) {
        if (a != null) anims.add(a);
    }

    private void addDetailAnim(Animation a) {
        if (a != null) detailAnims.add(a);
    }

    private void clearDetailAnims() {
        Motion.stopAll(detailAnims);
        detailAnims.clear();
    }

    /** Opens the detail sheet while the chosen folder slides forward under the dimmed desk. */
    private void openDetail(CaseDefinition def, Node card) {
        if (selectedCard != null && selectedCard != card) resetSelectedCard();
        detailToken++;
        clearDetailAnims();
        detail.setOpacity(1);
        detail.setTranslateY(0);
        detail.setMouseTransparent(false);
        detail.getChildren().clear();
        detailOpen = true;
        selectedCard = card;
        if (card != null) {
            card.setEffect(cardGlow());
            Motion.glide(card, 0, -10, 160);
            scaleCard(card, 1.055);
        }
        App.sfx("page");                 // the paper folder opening
        showDetail(def);
    }

    private void clearDetail() {
        if (!detailOpen && detail.getChildren().isEmpty()) {
            resetSelectedCard();
            return;
        }
        detailOpen = false;
        final int token = ++detailToken;
        clearDetailAnims();
        resetSelectedCard();
        if (detail.getChildren().isEmpty()) return;
        detail.setMouseTransparent(true);
        Timeline close = new Timeline(new KeyFrame(Duration.millis(150),
                new KeyValue(detail.opacityProperty(), 0, Interpolator.EASE_IN),
                new KeyValue(detail.translateYProperty(), 8, Interpolator.EASE_OUT)));
        close.setOnFinished(e -> {
            if (token != detailToken) return;
            detail.getChildren().clear();
            detail.setOpacity(1);
            detail.setTranslateY(0);
            detailAnims.remove(close);
        });
        addDetailAnim(close);
        close.play();
    }

    private static DropShadow cardGlow() {
        return new DropShadow(16, Color.rgb(232, 207, 138, 0.55));
    }

    private void resetSelectedCard() {
        Node old = selectedCard;
        selectedCard = null;
        if (old == null) return;
        old.setEffect(null);
        Motion.glide(old, 0, 0, 200);
        scaleCard(old, 1.0);
    }

    private void scaleCard(Node card, double scale) {
        Motion.scaleTo(card, scale, 170);
    }

    /** One folder card, 340 x 440, driven by the case manifest and its unlock state. */
    private Pane card(CaseDefinition def, double x, double y, int index) {
        CaseUnlockSystem.UnlockState us = CaseUnlockSystem.state(def, solved);
        boolean open = us.open();
        boolean locked = us.locked();
        if ("pixel_bw".equals(def.cardTheme)) return pixelCard(def, x, y, open, locked, us);
        return themedCard(def, x, y, open, locked);
    }

    /**
     * Themed card built by {@link CaseCardThemes} (440 x 600) and scaled into the existing 340 x 440 card slot.
     * Locked and coming-soon files use the sealed artwork, so no story details leak before release.
     */
    private Pane themedCard(CaseDefinition def, double x, double y, boolean open, boolean locked) {
        CaseEndingRecord ending = endings.get(def.id);
        String title = open ? def.title(Fx.lang())
                : locked ? UiText.of("Locked") : UiText.of("Coming Soon");
        String description = open
                ? def.description(Fx.lang())
                : locked ? UiText.unlockReason(def, solved.size())
                : UiText.of("A new case is on its way. Stay tuned!");
        String status = "";
        String endingLine = "";
        if (open) {
            status = solved.contains(def.id) ? "COMPLETED" : "NOT COMPLETED";
            endingLine = "Ending: " + (ending == null ? "Unknown" : ending.endingTitle());
        }
        String stamp = open
                ? (solved.contains(def.id) ? UiText.of("CLOSED") : UiText.of("OPEN"))
                : locked ? UiText.of("LOCKED") : UiText.of("SOON");
        boolean myanmar = Fx.hasMyanmar(title) || Fx.hasMyanmar(description)
                || Fx.hasMyanmar(stamp) || Fx.hasMyanmar(status) || Fx.hasMyanmar(endingLine);

        Pane art = CaseCardThemes.card(def.number, def.label(), title, description,
                status, endingLine, stamp, !open, myanmar, null);
        art.setMouseTransparent(true);
        art.getTransforms().add(new javafx.scene.transform.Scale(340.0 / 440.0, 440.0 / 600.0, 0, 0));

        Pane box = new Pane(art);
        box.setPrefSize(340, 440);
        box.setMinSize(340, 440);
        box.setMaxSize(340, 440);
        box.setLayoutX(x);
        box.setLayoutY(y);
        box.setPickOnBounds(true);
        Cursors.hand(box);
        if (open) {
            box.setOnMouseEntered(e -> {
                if (box != selectedCard) {
                    Motion.glide(box, 0, -10, 150);
                    scaleCard(box, 1.036);
                    box.setEffect(cardGlow());
                }
            });
            box.setOnMouseExited(e -> {
                if (box != selectedCard) {
                    Motion.glide(box, 0, 0, 200);
                    scaleCard(box, 1.0);
                    box.setEffect(null);
                }
            });
            box.setOnMousePressed(e -> {
                if (box != selectedCard) scaleCard(box, 1.01);
            });
            box.setOnMouseReleased(e -> {
                if (box != selectedCard && box.isHover()) scaleCard(box, 1.036);
            });
        }
        box.setOnMouseClicked(e -> { App.sfx(open ? "click" : "error"); openDetail(def, box); });
        return box;
    }

    // ------------------------------------------------------------------ black-and-white pixel card
    private static Font pixelFont(FontWeight weight, double size) {
        if (!"en".equals(Fx.lang())) return Fx.text(Fx.lang(), weight, size);
        return Font.font(Fx.pick("OCR A Extended", "Consolas", "Lucida Console", "Courier New", "Monospaced"), weight, size);
    }

    private static Font monoFont(double size) {
        if (!"en".equals(Fx.lang())) return Fx.text(Fx.lang(), size);
        return Font.font(Fx.pick("Consolas", "Lucida Console", "Courier New", "Monospaced"), size);
    }

    /**
     * Alternate card treatment selected by "cardTheme": "pixel_bw" in the case manifest.
     * Hard square borders, dithering, a procedural monochrome pixel scene and block typography.
     */
    private Pane pixelCard(CaseDefinition def, double x, double y, boolean open, boolean locked,
                           CaseUnlockSystem.UnlockState us) {
        final Color WHITE = Color.web("#f4f4ee");
        final Color CHROME = open ? WHITE : Color.web("#b8b8b0");
        final Color INK = Color.web("#080808");
        final Color BODY = Color.web(open ? "#e4e4de" : "#a6a6a0");

        Pane root = new Pane();
        root.setPrefSize(340, 440);
        root.setMinSize(340, 440);
        root.setMaxSize(340, 440);
        root.setLayoutX(x);
        root.setLayoutY(y);

        Rectangle shadow = new Rectangle(8, 8, 332, 432);
        shadow.setFill(open ? WHITE : Color.web("#74746f"));
        shadow.setMouseTransparent(true);

        Pane body = new Pane();
        body.setPrefSize(332, 432);
        body.setMinSize(332, 432);
        body.setMaxSize(332, 432);
        final String base = "-fx-background-color: #080808; -fx-border-color: " + (open ? "#f4f4ee" : "#a8a8a0")
                + "; -fx-border-width: 3;";
        final String lit = "-fx-background-color: #111110; -fx-border-color: #ffffff; -fx-border-width: 3;"
                + " -fx-effect: dropshadow(gaussian, rgba(255,255,255,0.28), 14, 0.10, 0, 0);";
        body.setStyle(base);

        // Sparse pixel dust in the margins, behind the content.
        int[][] dust = {
                {306, 12, 4, 4}, {298, 12, 4, 4}, {314, 58, 2, 2}, {14, 148, 2, 2},
                {312, 190, 3, 3}, {14, 396, 3, 3}, {302, 402, 2, 2}, {96, 13, 2, 2}
        };
        for (int[] d : dust) {
            Rectangle px = new Rectangle(d[0], d[1], d[2], d[3]);
            px.setFill(Color.web(open ? "#2c2c2a" : "#222220"));
            body.getChildren().add(px);
        }

        // Top-left inverted file number chip.
        Rectangle chip = new Rectangle(22, 18, 112, 24);
        chip.setFill(CHROME);
        Label no = new Label(def.label());
        no.setFont(pixelFont(FontWeight.BOLD, 15));
        no.setTextFill(INK);
        no.setAlignment(Pos.CENTER);
        no.setPrefSize(112, 24);
        no.setLayoutX(22);
        no.setLayoutY(18);
        body.getChildren().addAll(chip, no);

        // Three blocky "signal" squares at the top right.
        Color[] signal = {CHROME, Color.web(open ? "#9c9c96" : "#6c6c68"), Color.web(open ? "#4a4a46" : "#3a3a38")};
        for (int i = 0; i < 3; i++) {
            Rectangle b = new Rectangle(284 + i * 10, 27, 6, 6);
            b.setFill(signal[i]);
            body.getChildren().add(b);
        }

        String display = open ? def.title(Fx.lang())
                : locked ? UiText.of("Locked") : UiText.of("Coming Soon");
        String upper = display.toUpperCase();
        Label titleShadow = pixelTitle(upper, 35, Color.web(open ? "#50504d" : "#3c3c3a"));
        titleShadow.setLayoutX(25);
        titleShadow.setLayoutY(54);
        Label title = pixelTitle(upper, 35, open ? WHITE : CHROME);
        title.setLayoutX(22);
        title.setLayoutY(51);
        body.getChildren().addAll(titleShadow, title);

        pixelDashedLine(body, 22, 101, 288, 4, 12, 6, CHROME);
        pixelDashedLine(body, 28, 108, 282, 2, 6, 10, Color.web("#5a5a56"));

        String lineText = open
                ? def.description(Fx.lang())
                : locked ? UiText.unlockReason(def, solved.size())
                : UiText.of("A new case is on its way. Stay tuned!");
        Label line = new Label(lineText);
        line.setFont(monoFont(14));
        line.setTextFill(BODY);
        line.setWrapText(true);
        line.setPrefWidth(288);
        line.setMaxWidth(288);
        line.setLayoutX(22);
        line.setLayoutY(121);
        line.setLineSpacing(1.5);
        body.getChildren().add(line);

        // Framed procedural pixel-art scene of the dark wing.
        Pane artFrame = new Pane();
        artFrame.setLayoutX(20);
        artFrame.setLayoutY(210);
        artFrame.setPrefSize(292, 124);
        artFrame.setMinSize(292, 124);
        artFrame.setMaxSize(292, 124);
        artFrame.setStyle("-fx-background-color: #080808; -fx-border-color: " + (open ? "#f4f4ee" : "#8a8a84")
                + "; -fx-border-width: 2;");
        Pane art = pixelArt(6);
        art.setLayoutX(2);
        art.setLayoutY(2);
        art.setMouseTransparent(true);
        artFrame.getChildren().add(art);
        body.getChildren().add(artFrame);

        addBarcode(body, 22, 350, open ? WHITE : Color.web("#8c8c86"), def.number);

        String stampText = open ? (solved.contains(def.id) ? UiText.of("CLOSED") : UiText.of("OPEN"))
                : locked ? UiText.of("LOCKED") : UiText.of("SOON");
        CaseEndingRecord pixelEnding = endings.get(def.id);
        if (open || pixelEnding != null) {
            Label endingLine = new Label("ENDING: " + (pixelEnding == null ? "Unknown" : pixelEnding.endingTitle()));
            endingLine.setFont(pixelFont(FontWeight.BOLD, 9.5));
            endingLine.setTextFill(BODY);
            endingLine.setLayoutX(22);
            endingLine.setLayoutY(394);
            endingLine.setMaxWidth(288);
            body.getChildren().add(endingLine);
        }
        Label stamp = new Label(stampText);
        stamp.setFont(pixelFont(FontWeight.BOLD, 21));
        stamp.setTextFill(open ? WHITE : Color.web("#a8a8a2"));
        stamp.setStyle("-fx-border-color: " + (open ? "#f4f4ee" : "#8a8a84")
                + "; -fx-border-width: 3; -fx-padding: 2 10 2 10; -fx-background-color: #080808;");
        stamp.setRotate(-5);
        HBox stampBox = new HBox(stamp);
        stampBox.setId("case-file-stamp");
        stampBox.setAlignment(Pos.CENTER_RIGHT);
        stampBox.setPrefSize(134, 44);
        stampBox.setLayoutX(176);
        stampBox.setLayoutY(344);
        body.getChildren().add(stampBox);

        pixelCheckerStrip(body, 22, 410, 288, 4, 2,
                open ? WHITE : Color.web("#a0a09a"), Color.web("#42423f"));

        root.getChildren().addAll(shadow, body);
        Cursors.hand(root);
        root.setOnMouseEntered(e -> {
            if (open) {
                body.setStyle(lit);
                shadow.setFill(Color.WHITE);
                if (root != selectedCard) {
                    Motion.glide(root, 0, -10, 150);
                    scaleCard(root, 1.036);
                }
            }
        });
        root.setOnMouseExited(e -> {
            body.setStyle(base);
            shadow.setFill(open ? WHITE : Color.web("#74746f"));
            if (root != selectedCard) {
                Motion.glide(root, 0, 0, 200);
                if (open) scaleCard(root, 1.0);
            }
        });
        if (open) {
            root.setOnMousePressed(e -> { if (root != selectedCard) scaleCard(root, 1.01); });
            root.setOnMouseReleased(e -> { if (root != selectedCard && root.isHover()) scaleCard(root, 1.036); });
        }
        root.setOnMouseClicked(e -> { App.sfx(open ? "click" : "error"); openDetail(def, root); });
        return root;
    }

    private static Label pixelTitle(String text, double size, Color color) {
        Label title = new Label(text);
        title.setFont(pixelFont(FontWeight.BOLD, size));
        title.setTextFill(color);
        title.setWrapText(true);
        title.setPrefWidth(288);
        title.setMaxWidth(288);
        title.setMouseTransparent(true);
        return title;
    }

    private static void pixelDashedLine(Pane p, double x, double y, double width,
                                        double height, double dash, double gap, Color color) {
        for (double dx = 0; dx < width; dx += dash + gap) {
            double w = Math.min(dash, width - dx);
            Rectangle r = new Rectangle(x + dx, y, w, height);
            r.setFill(color);
            p.getChildren().add(r);
        }
    }

    private static void pixelCheckerStrip(Pane p, double x, double y, double width,
                                          double cell, int rows, Color a, Color b) {
        int cols = (int) Math.ceil(width / cell);
        for (int r = 0; r < rows; r++) {
            for (int c = 0; c < cols; c++) {
                double w = Math.min(cell, width - c * cell);
                Rectangle sq = new Rectangle(x + c * cell, y + r * cell, w, cell);
                sq.setFill((r + c) % 2 == 0 ? a : b);
                p.getChildren().add(sq);
            }
        }
    }

    private static void addBarcode(Pane p, double x, double y, Color barColor, int number) {
        String code = "1101001011100101101001110100110101100101";
        double unit = 2, barHeight = 20;
        for (int i = 0; i < code.length(); i++) {
            if (code.charAt(i) != '1') continue;
            Rectangle bar = new Rectangle(x + i * unit, y, unit, barHeight);
            bar.setFill(barColor);
            bar.setMouseTransparent(true);
            p.getChildren().add(bar);
        }
        Label cap = new Label(String.format(UiText.of("ARCHIVE COPY // %03d"), number));
        cap.setFont(pixelFont(FontWeight.BOLD, 9.5));
        cap.setTextFill(Color.web("#8f8f89"));
        cap.setLayoutX(x);
        cap.setLayoutY(y + barHeight + 4);
        p.getChildren().add(cap);
    }

    /** 48 x 20 monochrome pixel scene: the dark corridor and a small figure in the lit Room 0 doorway. */
    private static Pane pixelArt(double cell) {
        final int cols = 48, rows = 20;
        char[][] g = new char[rows][cols];
        for (int r = 0; r < rows; r++) java.util.Arrays.fill(g[r], ' ');

        // Dithered wall on both sides of the doorway.
        for (int r = 1; r <= 15; r++) {
            for (int c = 0; c < cols; c++) {
                if (c >= 16 && c <= 31) continue;
                if ((c * 5 + r * 3) % 17 == 0) g[r][c] = '.';
                else if ((c * 2 + r * 7) % 29 == 0) g[r][c] = ':';
            }
        }
        // Light from the room: bright centre, dithered edges.
        for (int r = 2; r <= 15; r++) {
            for (int c = 17; c <= 30; c++) {
                boolean edge = c <= 19 || c >= 28;
                g[r][c] = edge ? ((c + r) % 3 == 0 ? ':' : '+') : '#';
            }
        }
        // Door frame.
        for (int r = 1; r <= 16; r++) { g[r][16] = '#'; g[r][31] = '#'; }
        for (int c = 16; c <= 31; c++) g[1][c] = '#';
        for (int c = 17; c <= 30; c++) g[16][c] = '#';

        // Small silhouette in the doorway (head, pigtails, dress, legs).
        int[][] figure = {
                {7, 24, 25}, {8, 24, 25},
                {8, 22, 22}, {9, 22, 22}, {8, 27, 27}, {9, 27, 27},
                {9, 24, 25}, {10, 23, 26}, {11, 23, 26}, {12, 22, 27}, {13, 22, 27},
                {14, 23, 23}, {14, 26, 26}, {15, 23, 23}, {15, 26, 26}
        };
        for (int[] f : figure) for (int c = f[1]; c <= f[2]; c++) g[f[0]][c] = ' ';

        // Floor line, then a pixel checkerboard with light spilling out of the doorway.
        for (int c = 0; c < cols; c++) {
            if (c < 16 || c > 31) g[16][c] = c % 2 == 0 ? '.' : ' ';
        }
        for (int r = 17; r <= 19; r++) {
            for (int c = 0; c < cols; c++) {
                boolean spill = c >= 18 && c <= 29 && r <= 18;
                if (spill) g[r][c] = ((c + r) % 2 == 0) ? '#' : '+';
                else g[r][c] = ((c + r) % 2 == 0) ? ((r == 17) ? ':' : '.') : ' ';
            }
        }

        Pane art = new Pane();
        art.setPrefSize(cols * cell, rows * cell);
        art.setMinSize(cols * cell, rows * cell);
        art.setMaxSize(cols * cell, rows * cell);
        for (int r = 0; r < rows; r++) {
            for (int c = 0; c < cols; c++) {
                Color fill = switch (g[r][c]) {
                    case '#' -> Color.web("#f4f4ee");
                    case '+' -> Color.web("#b8b8b0");
                    case ':' -> Color.web("#6e6e68");
                    case '.' -> Color.web("#343432");
                    default -> null;
                };
                if (fill == null) continue;
                Rectangle px = new Rectangle(c * cell, r * cell, cell, cell);
                px.setFill(fill);
                art.getChildren().add(px);
            }
        }
        return art;
    }

    private void showDetail(CaseDefinition def) {
        clearDetailAnims();
        detail.getChildren().clear();
        if ("pixel_bw".equals(def.cardTheme)) { pixelDetail(def); return; }
        Rectangle backdrop = new Rectangle(App.W, App.H, Color.rgb(0, 0, 0, 0.66));
        Cursors.hand(backdrop);
        backdrop.setOnMouseClicked(e -> { App.sfx("click"); e.consume(); clearDetail(); });
        detail.getChildren().add(backdrop);
        addDetailAnim(Motion.slideFadeIn(backdrop, 0, 0, 200, 0));
        Pane back = new Pane();
        back.setStyle(PANEL);
        back.setLayoutX(110);
        back.setLayoutY(130);
        back.setPrefSize(1060, 460);
        back.setOnMouseClicked(e -> e.consume());
        detail.getChildren().add(back);
        addDetailAnim(Motion.unfoldPanel(back, 0.985, 0.82, 22, 330, 20));

        // Red classified stamp in the corner of the opened folder.
        Label classifiedStamp = ArchiveTheme.stamp("CLASSIFIED", 17);
        classifiedStamp.setLayoutX(968);
        classifiedStamp.setLayoutY(148);
        classifiedStamp.setOpacity(0.92);
        detail.getChildren().add(classifiedStamp);
        addDetailAnim(Motion.popIn(classifiedStamp, 260, 0.82, 150));

        CaseUnlockSystem.UnlockState us = CaseUnlockSystem.state(def, solved);
        boolean open = us.open();
        SaveStore.Progress progress = progressByCase.getOrDefault(def.id, new SaveStore.Progress());

        Label t;
        Label meta = null;
        Label body;
        HBox row = new HBox(20);
        if (open) {
            t = new Label(def.label() + "  -  " + def.title(Fx.lang()).toUpperCase());
            String status = progress.completed ? UiText.of("Closed") : UiText.of("Open");
            CaseEndingRecord ending = endings.get(def.id);
            meta = Fx.label(UiText.fmt("Status: %s", status) + "\nEnding: "
                    + (ending == null ? "Unknown" : ending.endingTitle()), 18, Color.web("#c9b98a"));
            meta.setFont(Fx.ui(18));
            String desc = def.description(Fx.lang());
            body = Fx.label(desc, 20, Color.web("#e6dcc2"));
            body.setFont(Fx.ui(20));
            if (progress.hasSave()) {
                row.getChildren().add(Fx.button(UiText.of("Continue"), () -> play(def, true)));
                row.getChildren().add(Fx.button(UiText.of("New game"), () -> play(def, false)));
            } else {
                Button start = Fx.button(progress.completed ? UiText.of("Play again") : UiText.of("Start"), () -> play(def, false));
                start.getStyleClass().add("btn-red");
                row.getChildren().add(start);
            }
        } else {
            boolean locked = us.locked();
            t = new Label(def.label() + (locked ? "  -  " + UiText.of("LOCKED") : "  -  " + UiText.of("COMING SOON")));
            body = Fx.label(locked
                    ? UiText.unlockReason(def, solved.size()) + "\n\n" + UiText.fmt("Cases closed: %d of %d", solved.size(), cases.size())
                    : UiText.of("A new case is on its way. Stay tuned!"), 22, Color.web("#e6dcc2"));
        }
        t.setFont(Fx.ui(javafx.scene.text.FontWeight.BOLD, 32));
        t.setTextFill(Color.web("#f1e8cc"));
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
        row.getChildren().add(Fx.button(UiText.of("Close"), this::clearDetail));
        for (Node n : row.getChildren()) if (n instanceof Button b) {
            Motion.tactile(b);
            Motion.interactive(b, 1.03, 0.97, 120, 170);
        }
        row.setLayoutX(150);
        row.setLayoutY(515);
        detail.getChildren().add(row);
        addDetailAnim(Motion.slideFadeIn(t, -10, 0, 240, 60));
        if (meta != null) addDetailAnim(Motion.slideFadeIn(meta, -8, 0, 240, 90));
        addDetailAnim(Motion.slideFadeIn(body, 0, 8, 260, 110));
        addDetailAnim(Motion.slideFadeIn(row, 0, 12, 220, 150));
    }

    /** Detail modal for the black-and-white pixel card theme, matching the card's square mono treatment. */
    private void pixelDetail(CaseDefinition def) {
        final Color INK = Color.web("#080808");
        final Color WHITE = Color.web("#f4f4ee");
        final Color MUTED = Color.web("#b8b8b0");

        Rectangle backdrop = new Rectangle(App.W, App.H, Color.rgb(0, 0, 0, 0.72));
        Cursors.hand(backdrop);
        backdrop.setOnMouseClicked(e -> { e.consume(); clearDetail(); });
        detail.getChildren().add(backdrop);
        addDetailAnim(Motion.slideFadeIn(backdrop, 0, 0, 180, 0));

        Rectangle shadow = new Rectangle(118, 138, 1060, 460);
        shadow.setFill(WHITE);
        shadow.setMouseTransparent(true);

        Pane back = new Pane();
        back.setLayoutX(110);
        back.setLayoutY(130);
        back.setPrefSize(1060, 460);
        back.setMinSize(1060, 460);
        back.setMaxSize(1060, 460);
        back.setStyle("-fx-background-color: #080808; -fx-border-color: #f4f4ee; -fx-border-width: 3;");
        back.setOnMouseClicked(e -> e.consume());
        detail.getChildren().addAll(shadow, back);
        addDetailAnim(Motion.slideFadeIn(shadow, 0, 0, 220, 20));
        addDetailAnim(Motion.unfoldPanel(back, 0.985, 0.82, 22, 330, 20));

        // Margin pixel dust, matching the card behind this modal.
        int[][] dust = {{1014, 30, 4, 4}, {1006, 30, 4, 4}, {30, 302, 2, 2}, {1020, 270, 3, 3},
                {1024, 396, 2, 2}, {32, 438, 2, 2}};
        for (int[] d : dust) {
            Rectangle px = new Rectangle(d[0], d[1], d[2], d[3]);
            px.setFill(Color.web("#2c2c2a"));
            px.setMouseTransparent(true);
            back.getChildren().add(px);
        }

        Rectangle chip = new Rectangle(40, 34, 208, 26);
        chip.setFill(WHITE);
        Label chipText = new Label(String.format(UiText.of("CASE FILE // %03d"), def.number));
        chipText.setFont(pixelFont(FontWeight.BOLD, 14));
        chipText.setTextFill(INK);
        chipText.setAlignment(Pos.CENTER);
        chipText.setPrefSize(208, 26);
        chipText.setLayoutX(40);
        chipText.setLayoutY(34);
        back.getChildren().addAll(chip, chipText);

        Color[] signal = {WHITE, MUTED, Color.web("#6e6e68")};
        for (int i = 0; i < 3; i++) {
            Rectangle b = new Rectangle(968 + i * 16, 43, 10, 10);
            b.setFill(signal[i]);
            back.getChildren().add(b);
        }

        CaseUnlockSystem.UnlockState us = CaseUnlockSystem.state(def, solved);
        boolean open = us.open();
        SaveStore.Progress progress = progressByCase.getOrDefault(def.id, new SaveStore.Progress());

        String heading = def.label() + " - " + (open
                ? def.title(Fx.lang()).toUpperCase()
                : us.locked() ? UiText.of("LOCKED") : UiText.of("COMING SOON"));
        Label titleShadow = pixelDetailTitle(heading, 34, Color.web("#50504d"));
        titleShadow.setLayoutX(43);
        titleShadow.setLayoutY(73);
        Label t = pixelDetailTitle(heading, 34, WHITE);
        t.setLayoutX(40);
        t.setLayoutY(70);
        back.getChildren().addAll(titleShadow, t);

        pixelDashedLine(back, 40, 122, 980, 4, 12, 6, WHITE);
        pixelDashedLine(back, 40, 129, 980, 2, 6, 10, Color.web("#5a5a56"));

        HBox row = new HBox(16);
        row.setAlignment(Pos.CENTER_LEFT);
        Label body;
        if (open) {
            CaseEndingRecord ending = endings.get(def.id);
            Label meta = new Label(UiText.fmt("STATUS: %s", progress.completed ? UiText.of("CLOSED") : UiText.of("OPEN"))
                    + "   ENDING: " + (ending == null ? "Unknown" : ending.endingTitle()));
            meta.setFont(pixelFont(FontWeight.BOLD, 15));
            meta.setTextFill(MUTED);
            meta.setLayoutX(40);
            meta.setLayoutY(144);
            back.getChildren().add(meta);

            body = pixelDetailBody(def.description(Fx.lang()));
            body.setLayoutY(182);
            if (progress.hasSave()) {
                row.getChildren().add(pixelButton(UiText.of("CONTINUE"), true, () -> play(def, true)));
                row.getChildren().add(pixelButton(UiText.of("NEW GAME"), false, () -> play(def, false)));
            } else {
                row.getChildren().add(pixelButton(progress.completed ? UiText.of("PLAY AGAIN") : UiText.of("START"), true,
                        () -> play(def, false)));
            }
        } else {
            boolean locked = us.locked();
            body = pixelDetailBody(locked
                    ? UiText.unlockReason(def, solved.size()) + "\n\n" + UiText.fmt("Cases closed: %d of %d", solved.size(), cases.size())
                    : UiText.of("A new case is on its way. Stay tuned!"));
            body.setLayoutY(176);
        }
        back.getChildren().add(body);
        row.getChildren().add(pixelButton(UiText.of("CLOSE"), false, this::clearDetail));
        row.setLayoutX(40);
        row.setLayoutY(386);
        back.getChildren().add(row);

        addBarcode(back, 792, 400, Color.web("#8f8f89"), def.number);
        pixelCheckerStrip(back, 40, 446, 980, 4, 2, WHITE, Color.web("#42423f"));

        addDetailAnim(Motion.slideFadeIn(row, 0, 12, 220, 170));
    }

    private static Label pixelDetailTitle(String text, double size, Color color) {
        Label title = new Label(text);
        title.setFont(pixelFont(FontWeight.BOLD, size));
        title.setTextFill(color);
        title.setMouseTransparent(true);
        return title;
    }

    private static Label pixelDetailBody(String text) {
        Label body = new Label(text);
        body.setFont(monoFont(19));
        body.setTextFill(Color.web("#e4e4de"));
        body.setWrapText(true);
        body.setPrefWidth(980);
        body.setMaxWidth(980);
        body.setLayoutX(40);
        body.setLineSpacing(2);
        return body;
    }

    private static Button pixelButton(String text, boolean primary, Runnable action) {
        Button b = Fx.button(text, action);
        b.setFont(pixelFont(FontWeight.BOLD, 17));
        String base = primary
                ? "-fx-background-color: #f4f4ee; -fx-text-fill: #080808; -fx-border-color: #f4f4ee;"
                : "-fx-background-color: #080808; -fx-text-fill: #f4f4ee; -fx-border-color: #f4f4ee;";
        String hover = primary
                ? "-fx-background-color: #080808; -fx-text-fill: #f4f4ee; -fx-border-color: #f4f4ee;"
                : "-fx-background-color: #f4f4ee; -fx-text-fill: #080808; -fx-border-color: #f4f4ee;";
        String tail = " -fx-border-width: 3; -fx-background-radius: 0; -fx-border-radius: 0; -fx-effect: none;"
                + " -fx-padding: 8 22 8 22; -fx-cursor: hand;";
        b.setStyle(base + tail);
        b.setOnMouseEntered(e -> b.setStyle(hover + tail));
        b.setOnMouseExited(e -> b.setStyle(base + tail));
        Motion.tactile(b);
        Motion.interactive(b, 1.03, 0.97, 120, 170);
        return b;
    }

    private void play(CaseDefinition def, boolean resume) {
        App.AUDIO.stopMusic();          // leaving the menu: let the case video/game take over the audio
        final int pid = Session.pid;
        SaveStore.Progress progress = progressByCase.getOrDefault(def.id, new SaveStore.Progress());
        GameState loaded = resume ? GameState.tryFromJson(progress.saveJson) : null;
        if (loaded != null && loaded.flags.contains("case_done")) resume = false;   // already ended -> start fresh
        if (resume && loaded != null) {
            GameState st = loaded;
            App.show(new DisclaimerScreen(() -> App.show(new GameScreen(def.id, st, true))));
        } else {
            App.show(new DisclaimerScreen(() -> {
                // Clear synchronously before the new run starts writing saves, so the new game can never be wiped.
                App.runOnBgAndWait(() -> SaveStore.clear(pid, def.id));
                String[] intro = introFor(def);
                App.show(new IntroScreen(intro, () -> {
                    if ("case1".equals(def.id)) {
                        App.show(new Case1OpeningScreen(
                                () -> App.show(new GameScreen(def.id, new GameState(), false))));
                    } else {
                        App.show(new GameScreen(def.id, new GameState(), false));
                    }
                }));
            }));
        }
    }

    private static String[] introFor(CaseDefinition def) {
        if (def.number == 1) return IntroScreen.CASE;
        String sub = def.description(Fx.lang());
        if (sub.length() > 70) sub = sub.substring(0, 67) + "...";
        return new String[]{
                "C A S E   " + String.format("%03d", def.number),
                def.title(Fx.lang()).toUpperCase(),
                sub,
                "video/case" + def.number + "_intro.mp4"
        };
    }

    @Override public void key(KeyEvent e) {
        super.key(e);
        if (e.getCode() == KeyCode.ESCAPE) {
            if (detailOpen) clearDetail();
            else if (!detail.getChildren().isEmpty()) { detailToken++; clearDetailAnims(); detail.getChildren().clear(); resetSelectedCard(); }
            else App.show(new OfficeScreen());
        }
    }

    @Override public void leave() {
        Motion.stopAll(anims);
        anims.clear();
        detailToken++;
        clearDetailAnims();
        detailOpen = false;
        selectedCard = null;
        detail.getChildren().clear();
        detail.setOpacity(1);
        detail.setTranslateY(0);
        detail.setMouseTransparent(false);
        if (dust != null) dust.stop();
        if (grain != null) grain.stop();
    }
}
