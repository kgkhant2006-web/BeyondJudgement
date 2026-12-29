package game.ui;

import game.content.CaseDefinition;
import game.engine.Text;
import game.engine.career.CareerService;
import game.engine.career.CaseRecord;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Group;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.effect.DropShadow;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Pane;
import javafx.scene.layout.Region;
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
import javafx.scene.text.FontPosture;
import javafx.scene.text.FontWeight;

import java.util.ArrayList;
import java.util.List;

/**
 * Case ending: the closed case dossier resting on the detective's desk.
 * Aged paper, typed ink, a taped subject photograph, a burgundy rubber stamp and
 * the detective's final words. Achievement slips slide in from alternating sides.
 */
public final class EndingScreen extends Screen {
    private static final Color INK = Color.web("#241a0f");
    private static final Color INK_SOFT = Color.web("#4a3a27");
    private static final Color INK_MUTED = Color.web("#776447");
    private static final Color STAMP = Color.web("#7a1f24");
    private static final Color PAPER = Color.web("#e8dcc0");

    private static final String THEME = "assets/achievement/theme/";
    private static final double PAPER_X = 84, PAPER_Y = 102, PAPER_W = 1112, PAPER_H = 554;
    private static final double COL_X = 368, COL_W = PAPER_W - 38 - COL_X;

    /** Backwards-compatible constructor used only when no case is available. */
    public EndingScreen(Text ending) {
        this(ending, null);
    }

    public EndingScreen(Text ending, CaseDefinition def) {
        this(ending, def, null);
    }

    public EndingScreen(Text ending, CaseDefinition def, CareerService.CompletionOutcome outcome) {
        App.AUDIO.playMusic("case_closed");   // the case-file dossier has its own resolution theme
        setStyle("-fx-background-color: #07080d;");
        String lang = Fx.lang();

        Group backdrop = buildBackdrop();
        Fx.fadeIn(backdrop, 0.55);
        getChildren().add(backdrop);

        Pane stack = new Pane();
        stack.setPrefSize(App.W, App.H);
        stack.setMinSize(App.W, App.H);
        stack.setMaxSize(App.W, App.H);
        stack.getChildren().addAll(backFolder(), manilaSheet(), buildPaper(ending, def, outcome, lang));
        Pane paper = (Pane) stack.getChildren().get(2);
        paper.setLayoutX(PAPER_X);
        paper.setLayoutY(PAPER_Y);
        getChildren().add(stack);

        Motion.slideFadeIn(stack, 0, 16, 520, 90);
        if (outcome != null) CareerNotifications.showCompletion(this, outcome);
    }

    // ------------------------------------------------------------------ backdrop & layers
    private static Group buildBackdrop() {
        ImageView bg = new ImageView(Fx.bg("img/detective_office.jpg"));
        bg.setFitWidth(App.W);
        bg.setFitHeight(App.H);

        Rectangle shade = new Rectangle(App.W, App.H, Color.rgb(7, 8, 13, 0.82));

        Rectangle lampGlow = new Rectangle(App.W, App.H);
        lampGlow.setFill(new RadialGradient(0, 0, 0.5, 0.42, 0.64, true, CycleMethod.NO_CYCLE,
                new Stop(0, Color.rgb(255, 214, 136, 0.13)),
                new Stop(0.55, Color.rgb(255, 190, 100, 0.035)),
                new Stop(1, Color.TRANSPARENT)));

        Rectangle vignette = new Rectangle(App.W, App.H);
        vignette.setFill(new RadialGradient(0, 0, 0.5, 0.5, 0.78, true, CycleMethod.NO_CYCLE,
                new Stop(0.38, Color.rgb(0, 0, 0, 0)),
                new Stop(1, Color.rgb(0, 0, 0, 0.72))));

        return new Group(bg, shade, lampGlow, vignette);
    }

    /** Dark leather folder peeking out behind the papers. */
    private static Rectangle backFolder() {
        Rectangle r = new Rectangle(96, 90, 1110, 556);
        r.setArcWidth(20);
        r.setArcHeight(20);
        r.setFill(new LinearGradient(0, 0, 1, 1, true, CycleMethod.NO_CYCLE,
                new Stop(0, Color.web("#6d5437")),
                new Stop(0.55, Color.web("#4b3825")),
                new Stop(1, Color.web("#2e2217"))));
        r.setStroke(Color.web("#22170f"));
        r.setStrokeWidth(1.5);
        r.setRotate(1.7);
        r.setEffect(new DropShadow(24, 0, 9, Color.rgb(0, 0, 0, 0.62)));
        return r;
    }

    /** Aged manila sheet sitting between the folder and the report. */
    private static Rectangle manilaSheet() {
        Rectangle r = new Rectangle(69, 111, 1120, 534);
        r.setArcWidth(14);
        r.setArcHeight(14);
        r.setFill(new LinearGradient(0, 0, 0, 1, true, CycleMethod.NO_CYCLE,
                new Stop(0, Color.web("#cbb17c")),
                new Stop(0.5, Color.web("#b79d69")),
                new Stop(1, Color.web("#a08758"))));
        r.setStroke(Color.web("#7b6543"));
        r.setStrokeWidth(1);
        r.setRotate(-1.3);
        r.setEffect(new DropShadow(20, 0, 7, Color.rgb(0, 0, 0, 0.55)));
        return r;
    }

    private Pane buildPaper(Text ending, CaseDefinition def, CareerService.CompletionOutcome outcome, String lang) {
        Pane paper = new Pane();
        paper.setPrefSize(PAPER_W, PAPER_H);
        paper.setMinSize(PAPER_W, PAPER_H);
        paper.setMaxSize(PAPER_W, PAPER_H);
        paper.setStyle("-fx-background-color: #e8dcc0; -fx-border-width: 1; " +
                "-fx-border-color: #7d6641 #4a3a24 #3a2c1a #6b5636; -fx-background-radius: 8; -fx-border-radius: 8; " +
                "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.68), 26, 0.18, 0, 10);");

        ImageView texture = themeImage("paper_report.png", PAPER_W, PAPER_H);
        if (texture != null) {
            roundClip(texture, PAPER_W, PAPER_H, 7);
            paper.getChildren().add(texture);
        }

        Rectangle innerFrame = new Rectangle(13, 13, PAPER_W - 26, PAPER_H - 26);
        innerFrame.setArcWidth(8);
        innerFrame.setArcHeight(8);
        innerFrame.setFill(Color.TRANSPARENT);
        innerFrame.setStroke(Color.rgb(122, 31, 36, 0.16));
        innerFrame.setStrokeWidth(1);
        innerFrame.setMouseTransparent(true);
        paper.getChildren().add(innerFrame);

        ImageView clip = themeImage("paperclip.png", 18, 42);
        if (clip != null) {
            clip.setLayoutX(PAPER_W - 56);
            clip.setLayoutY(-11);
            clip.setRotate(7);
            paper.getChildren().add(clip);
        }

        // Header: case identity and close status.
        Label eyebrow = ui("BEYOND JUDGEMENT  |  " + (def == null ? "CASE CLOSED" : def.label()), 11.5, STAMP, true);
        eyebrow.setLayoutX(40);
        eyebrow.setLayoutY(15);

        Label title = ui("CASE CLOSED", 42, STAMP, true);
        title.setLayoutX(38);
        title.setLayoutY(29);

        String caseTitleText = def != null && def.title != null && !def.title.isBlank()
                ? def.title.toUpperCase() : "CASE FILE";
        Label caseTitle = ui(caseTitleText, 17.5, INK, true);
        caseTitle.setAlignment(Pos.CENTER_RIGHT);
        caseTitle.setPrefWidth(430);
        caseTitle.setLayoutX(PAPER_W - 40 - 430);
        caseTitle.setLayoutY(32);

        Label caseSub = ui("THE KILLER HAS BEEN IDENTIFIED", 10.5, INK_MUTED, true);
        caseSub.setAlignment(Pos.CENTER_RIGHT);
        caseSub.setPrefWidth(430);
        caseSub.setLayoutX(PAPER_W - 40 - 430);
        caseSub.setLayoutY(61);

        Rectangle topRule = new Rectangle(38, 91, PAPER_W - 76, 2);
        topRule.setFill(Color.rgb(122, 31, 36, 0.75));
        Rectangle topRuleThin = new Rectangle(38, 96, PAPER_W - 76, 1);
        topRuleThin.setFill(Color.rgb(36, 26, 15, 0.28));
        paper.getChildren().addAll(eyebrow, title, caseTitle, caseSub, topRule, topRuleThin);

        buildKillerColumn(paper, def);
        buildReportColumn(paper, ending, def, outcome, lang);

        // Rubber stamp stamped over the lower-left of the sheet.
        Pane seal = caseClosedSeal();
        seal.setLayoutX(300 - 48);
        seal.setLayoutY(498 - 48);
        seal.setRotate(-11);
        paper.getChildren().add(seal);

        Rectangle footRule = new Rectangle(38, 500, PAPER_W - 76, 1);
        footRule.setFill(Color.rgb(74, 58, 39, 0.38));
        paper.getChildren().add(footRule);

        Label foot = ui("BUREAU RECORDS  ·  CASE FILE CLOSED", 9.5, INK_MUTED, true);
        foot.setLayoutX(40);
        foot.setLayoutY(518);
        foot.setMaxWidth(212);
        paper.getChildren().add(foot);

        Button back = returnButton();
        back.setLayoutX(PAPER_W - 38 - 190);
        back.setLayoutY(509);
        paper.getChildren().add(back);

        return paper;
    }

    // ------------------------------------------------------------------ killer column
    private void buildKillerColumn(Pane paper, CaseDefinition def) {
        if (def == null || def.killerName == null || def.killerName.isBlank()) return;

        Label personTag = ui("PERSON OF INTEREST", 10.5, STAMP, true);
        personTag.setLayoutX(40);
        personTag.setLayoutY(110);
        paper.getChildren().add(personTag);

        double pw = 212, ph = 236;
        Pane polaroid = new Pane();
        polaroid.setPrefSize(pw, ph);
        polaroid.setMinSize(pw, ph);
        polaroid.setMaxSize(pw, ph);
        polaroid.setLayoutX(40);
        polaroid.setLayoutY(132);
        polaroid.setRotate(-2.8);
        polaroid.setStyle("-fx-background-color: linear-gradient(to bottom, #fbf6e8, #e7dcc3); " +
                "-fx-border-width: 1; -fx-border-color: #b9aa8a #8d7f66 #756851 #d8ccb3; " +
                "-fx-background-radius: 2; -fx-border-radius: 2; " +
                "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.48), 12, 0.2, 2, 5);");

        StackPane photoBox = new StackPane();
        photoBox.setPrefSize(188, 188);
        photoBox.setMinSize(188, 188);
        photoBox.setMaxSize(188, 188);
        photoBox.setLayoutX(12);
        photoBox.setLayoutY(12);
        photoBox.setStyle("-fx-background-color: #2a2118; -fx-border-width: 1; -fx-border-color: #8f7d60;");
        if (def.killerAsset != null && !def.killerAsset.isBlank() && Fx.exists(def.killerAsset)) {
            ImageView portrait = new ImageView(Fx.img(def.killerAsset));
            portrait.setFitWidth(186);
            portrait.setFitHeight(186);
            portrait.setPreserveRatio(true);
            portrait.setSmooth(false);
            portrait.setMouseTransparent(true);
            photoBox.getChildren().add(portrait);
        } else {
            Label none = ui("NO PHOTOGRAPH\nON FILE", 9.5, Color.web("#b9a67d"), true);
            none.setAlignment(Pos.CENTER);
            photoBox.getChildren().add(none);
        }

        Label caption = ui("SUBJECT PHOTOGRAPH", 8.4, INK_MUTED, true);
        caption.setAlignment(Pos.CENTER);
        caption.setPrefWidth(pw);
        caption.setLayoutY(ph - 25);

        Rectangle tape = new Rectangle(64, 18, Color.rgb(231, 219, 177, 0.78));
        tape.setArcWidth(2);
        tape.setArcHeight(2);
        tape.setStroke(Color.rgb(138, 117, 78, 0.35));
        tape.setStrokeWidth(1);
        tape.setLayoutX((pw - 64) / 2);
        tape.setLayoutY(-10);
        tape.setRotate(4);
        tape.setMouseTransparent(true);

        polaroid.getChildren().addAll(photoBox, caption, tape);
        paper.getChildren().add(polaroid);

        VBox killerInfo = new VBox(7);
        killerInfo.setLayoutX(40);
        killerInfo.setLayoutY(382);
        killerInfo.setPrefWidth(300);
        killerInfo.setAlignment(Pos.TOP_LEFT);

        Label killerName = ui(def.killerName.toUpperCase(), 22, INK, true);
        killerName.setWrapText(true);
        killerName.setMaxWidth(300);

        Label killerTag = ui("THE KILLER", 11, STAMP, true);
        killerTag.setPadding(new Insets(3, 10, 3, 10));
        killerTag.setMaxWidth(Region.USE_PREF_SIZE);
        killerTag.setStyle("-fx-background-color: rgba(122,31,36,0.06); -fx-border-color: #7a1f24; " +
                "-fx-border-width: 2; -fx-background-radius: 4; -fx-border-radius: 4;");
        killerTag.setRotate(-1.5);
        HBox tagRow = new HBox(killerTag);
        tagRow.setAlignment(Pos.CENTER_LEFT);

        killerInfo.getChildren().addAll(killerName, tagRow);
        if (def.killerAlias != null && !def.killerAlias.isBlank()) {
            Label alias = new Label(def.killerAlias);
            alias.setFont(Font.font(Fx.uiFamily(), FontPosture.ITALIC, 12));
            alias.setTextFill(INK_SOFT);
            alias.setWrapText(true);
            alias.setMaxWidth(212);
            killerInfo.getChildren().add(alias);
        }
        paper.getChildren().add(killerInfo);
    }

    // ------------------------------------------------------------------ report column
    private void buildReportColumn(Pane paper, Text ending, CaseDefinition def,
                                   CareerService.CompletionOutcome outcome, String lang) {
        if (outcome != null && outcome.score() != null) {
            int run = outcome.score().finalScore();
            String grade = outcome.score().grade() == null ? "-" : outcome.score().grade().name();

            Label scoreCap = ui("CASE SCORE", 10.5, STAMP, true);
            scoreCap.setLayoutX(COL_X);
            scoreCap.setLayoutY(110);

            Label score = ui("SCORE " + run, 29, INK, true);
            Label gradeBadge = ui("GRADE " + grade, 19, STAMP, true);
            gradeBadge.setPadding(new Insets(2, 12, 2, 12));
            gradeBadge.setMaxWidth(Region.USE_PREF_SIZE);
            gradeBadge.setStyle("-fx-background-color: rgba(122,31,36,0.06); -fx-border-color: #7a1f24; " +
                    "-fx-border-width: 2; -fx-background-radius: 5; -fx-border-radius: 5;");
            gradeBadge.setRotate(-1.2);

            HBox scoreRow = new HBox(14, score, gradeBadge);
            scoreRow.setAlignment(Pos.CENTER_LEFT);
            scoreRow.setLayoutX(COL_X);
            scoreRow.setLayoutY(124);

            Label note = ui(bestRecordNote(outcome, run), 10.5, INK_MUTED, true);
            note.setLayoutX(COL_X + 2);
            note.setLayoutY(166);

            paper.getChildren().addAll(scoreCap, scoreRow, note);
        } else {
            Label noScore = ui("THE KILLER HAS BEEN IDENTIFIED", 12, INK_MUTED, true);
            noScore.setLayoutX(COL_X);
            noScore.setLayoutY(120);
            paper.getChildren().add(noScore);
        }

        Rectangle midRule = new Rectangle(COL_X, 187, COL_W, 1);
        midRule.setFill(Color.rgb(74, 58, 39, 0.45));

        Label wordsHeading = ui("Detective's Final Words", 19, INK, true);
        wordsHeading.setLayoutX(COL_X);
        wordsHeading.setLayoutY(193);

        String words = null;
        if (def != null && def.finalWords != null && !def.finalWords.isBlank()) words = def.finalWords;
        else if (ending != null) words = ending.get(lang);

        VBox paragraphs = new VBox(11);
        paragraphs.setPadding(new Insets(0, 8, 4, 0));
        if (words != null && !words.isBlank()) {
            for (String para : splitParagraphs(words)) {
                Label p = new Label(para);
                p.setFont(Fx.text(lang, 15.5));
                p.setStyle(Fx.cssFont(lang));
                p.setTextFill(INK);
                p.setWrapText(true);
                p.setMaxWidth(COL_W - 22);
                p.setLineSpacing(4.5);
                paragraphs.getChildren().add(p);
            }
        } else {
            Label none = ui("No final statement was recorded for this case.", 14, INK_SOFT, false);
            none.setWrapText(true);
            none.setMaxWidth(COL_W - 22);
            paragraphs.getChildren().add(none);
        }

        ScrollPane wordsScroll = new ScrollPane(paragraphs);
        wordsScroll.getStyleClass().add("paper-scroll");
        wordsScroll.setFitToWidth(true);
        wordsScroll.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        wordsScroll.setVbarPolicy(ScrollPane.ScrollBarPolicy.AS_NEEDED);
        wordsScroll.setFocusTraversable(false);
        wordsScroll.setLayoutX(COL_X);
        wordsScroll.setLayoutY(224);
        wordsScroll.setPrefSize(COL_W, 264);
        wordsScroll.setMinSize(COL_W, 264);
        wordsScroll.setMaxSize(COL_W, 264);
        wordsScroll.setStyle("-fx-background: transparent; -fx-background-color: transparent; -fx-padding: 0;");

        paper.getChildren().addAll(midRule, wordsHeading, wordsScroll);
    }

    private static String bestRecordNote(CareerService.CompletionOutcome outcome, int run) {
        CaseRecord best = outcome.bestRecord();
        if (!outcome.newCompletion() && outcome.bestImproved()) return "NEW BEST RECORD  ·  ARCHIVED";
        if (best != null && !best.legacyUnscored && best.bestScore >= 0 && best.bestScore != run) {
            String note = "CAREER BEST: " + best.bestScore;
            if (best.grade != null && !best.grade.isBlank()) note += " (" + best.grade + ")";
            return note + "  ·  BEST RECORD KEPT";
        }
        return "RECORDED IN THE CAREER ARCHIVE";
    }

    private static List<String> splitParagraphs(String text) {
        List<String> out = new ArrayList<>();
        if (text == null) return out;
        for (String raw : text.split("\\r?\\n+")) {
            String p = raw.trim();
            if (!p.isEmpty()) out.add(p);
        }
        return out;
    }

    // ------------------------------------------------------------------ stamp & controls
    private static Pane caseClosedSeal() {
        Color stamp = Color.rgb(122, 31, 36, 0.78);
        Pane seal = new Pane();
        seal.setPrefSize(96, 96);
        seal.setMinSize(96, 96);
        seal.setMaxSize(96, 96);
        seal.setMouseTransparent(true);
        seal.setOpacity(0.82);

        Circle outer = new Circle(48, 48, 44);
        outer.setFill(Color.TRANSPARENT);
        outer.setStroke(stamp);
        outer.setStrokeWidth(4);
        Circle inner = new Circle(48, 48, 36.5);
        inner.setFill(Color.TRANSPARENT);
        inner.setStroke(stamp);
        inner.setStrokeWidth(1.3);

        Label top = new Label("BUREAU VERIFIED");
        top.setFont(Fx.ui(FontWeight.BOLD, 6.4));
        top.setTextFill(stamp);
        Label main = new Label("CASE\nCLOSED");
        main.setFont(Fx.ui(FontWeight.BOLD, 14.5));
        main.setTextFill(stamp);
        main.setAlignment(Pos.CENTER);
        main.setLineSpacing(-2.5);
        Label stars = new Label("★  ★  ★");
        stars.setFont(Fx.ui(FontWeight.BOLD, 7.5));
        stars.setTextFill(stamp);

        VBox content = new VBox(-1, top, main, stars);
        content.setPrefSize(96, 96);
        content.setAlignment(Pos.CENTER);

        seal.getChildren().addAll(outer, inner, content);
        return seal;
    }

    private static Button returnButton() {
        Button b = new Button("Return to Office");
        b.setId("ending-return");
        b.setFocusTraversable(false);
        b.setPrefSize(190, 36);
        b.setMinSize(190, 36);
        b.setMaxSize(190, 36);
        b.setStyle(returnButtonStyle(false));
        b.setOnMouseEntered(e -> b.setStyle(returnButtonStyle(true)));
        b.setOnMouseExited(e -> b.setStyle(returnButtonStyle(false)));
        b.setOnAction(e -> { App.sfx("click"); App.show(new OfficeScreen()); });
        Cursors.handButton(b);
        return b;
    }

    private static String returnButtonStyle(boolean hover) {
        return "-fx-background-color: " + (hover ? "#33231a" : "#241810") + "; -fx-text-fill: #f1e8cc; " +
                "-fx-font-family: 'Palatino Linotype'; -fx-font-weight: bold; -fx-font-size: 16px; " +
                "-fx-background-radius: 6; -fx-border-radius: 6; -fx-border-width: 2; " +
                "-fx-border-color: " + (hover ? "#e8cf8a" : "#c9a24a") + " #3a2618 #3a2618 " +
                (hover ? "#e8cf8a" : "#8a6a2f") + "; -fx-padding: 0 16 0 16;";
    }

    // ------------------------------------------------------------------ small helpers
    private static Label ui(String text, double size, Color color, boolean bold) {
        Label l = new Label(text);
        l.setFont(Fx.ui(bold ? FontWeight.BOLD : FontWeight.NORMAL, size));
        l.setTextFill(color);
        return l;
    }

    private static ImageView themeImage(String name, double w, double h) {
        String path = THEME + name;
        if (!Fx.exists(path)) return null;
        ImageView v = new ImageView(Fx.img(path));
        v.setFitWidth(w);
        v.setFitHeight(h);
        v.setSmooth(false);
        v.setMouseTransparent(true);
        return v;
    }

    private static void roundClip(ImageView v, double w, double h, double radius) {
        Rectangle clip = new Rectangle(w, h);
        clip.setArcWidth(radius * 2);
        clip.setArcHeight(radius * 2);
        v.setClip(clip);
    }
}
