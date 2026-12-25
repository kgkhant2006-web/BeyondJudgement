package game.ui;

import game.content.CaseDefinition;
import game.engine.Text;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;

import java.util.ArrayList;
import java.util.List;

/** Case ending: black minimalist reveal with killer profile, final words and Return to Office. */
public final class EndingScreen extends Screen {
    private static final Color WHITE = Color.web("#FFFFFF");
    private static final Color SECONDARY = Color.web("#CCCCCC");
    private static final Color GOLD = Color.web("#C6A66B");
    private static final Color DIVIDER = Color.web("#181818");
    private static final Color KILLER_TAG_TEXT = Color.web("#E56B70");
    private static final Color FINAL_WORDS_TEXT = Color.web("#E0E0E0");

    private static final double FRAME_PICTURE_H = 544;

    /** Backwards-compatible constructor used only when no case is available. */
    public EndingScreen(Text ending) {
        this(ending, null);
    }

    public EndingScreen(Text ending, CaseDefinition def) {
        this(ending, def, null);
    }

    public EndingScreen(Text ending, CaseDefinition def, game.engine.career.CareerService.CompletionOutcome outcome) {
        setStyle("-fx-background-color: #000000;");
        String lang = Fx.lang();

        // Header
        Label eyebrow = new Label("BEYOND JUDGEMENT  |  " + (def == null ? "CASE CLOSED" : def.label()));
        eyebrow.setFont(Fx.serif(12));
        eyebrow.setStyle("-fx-font-size: 12px; -fx-text-fill: #FFFFFF;");
        eyebrow.setTextFill(WHITE);
        eyebrow.setAlignment(Pos.CENTER);

        Label title = new Label("CASE CLOSED");
        title.setFont(Fx.serif(46));
        title.setStyle("-fx-font-size: 46px; -fx-font-weight: bold; -fx-text-fill: #C6A66B;");
        title.setTextFill(GOLD);
        title.setAlignment(Pos.CENTER);

        String scoreLine = "THE KILLER HAS BEEN IDENTIFIED";
        if (outcome != null && outcome.score() != null) {
            int run = outcome.score().finalScore();
            scoreLine += "   |   SCORE " + run + "   |   GRADE " + outcome.score().grade().name();
            // The career record keeps the best run, so show it whenever this run did not beat it.
            game.engine.career.CaseRecord best = outcome.bestRecord();
            if (!outcome.newCompletion() && outcome.bestImproved()) {
                scoreLine += "   |   NEW BEST";
            } else if (best != null && !best.legacyUnscored && best.bestScore >= 0 && best.bestScore != run) {
                scoreLine += "   |   BEST " + best.bestScore
                        + (best.grade == null || best.grade.isBlank() ? "" : " (" + best.grade + ")");
            }
        }
        Label subtitle = new Label(scoreLine);
        subtitle.setFont(Fx.serif(12));
        subtitle.setStyle("-fx-font-size: 11px; -fx-text-fill: #CCCCCC;");
        subtitle.setTextFill(SECONDARY);
        subtitle.setAlignment(Pos.CENTER);

        VBox header = new VBox(8, eyebrow, title, subtitle);
        header.setAlignment(Pos.CENTER);
        header.setPadding(new Insets(20, 40, 8, 40));

        // Left: killer profile (data comes from the case manifest; hidden when a case does not define one).
        VBox killer = new VBox(10);
        killer.setAlignment(Pos.TOP_CENTER);
        killer.setPadding(new Insets(8, 10, 8, 10));
        killer.setPrefWidth(340);
        killer.setMinWidth(340);
        killer.setMaxWidth(340);
        // A whole picture (mugshot) gets its own tall frame; other cases keep the small face card.
        boolean fullFrame = def != null && def.killerFullFrame && def.killerAsset != null && Fx.exists(def.killerAsset);
        if (def != null && def.killerName != null && !def.killerName.isBlank()) {
            if (!fullFrame && def.killerAsset != null && !def.killerAsset.isBlank() && Fx.exists(def.killerAsset)) {
                ImageView portrait = new ImageView(Fx.img(def.killerAsset));
                portrait.setPreserveRatio(true);
                portrait.setFitHeight(230);
                portrait.setFitWidth(220);
                portrait.setSmooth(true);
                portrait.setMouseTransparent(true);
                portrait.setAccessibleText(def.killerName + ", killer profile");
                killer.getChildren().add(portrait);
            }
            Label killerName = new Label(def.killerName.toUpperCase());
            killerName.setFont(Fx.serif(24));
            killerName.setStyle("-fx-font-size: 24px; -fx-font-weight: bold; -fx-text-fill: #FFFFFF;");
            killerName.setTextFill(WHITE);
            killerName.setAlignment(Pos.CENTER);
            killerName.setWrapText(true);
            killerName.setMaxWidth(310);

            Label killerTag = new Label("THE KILLER");
            killerTag.setFont(Fx.serif(12));
            killerTag.setStyle("-fx-background-color: #451C20; -fx-text-fill: #E56B70; -fx-padding: 5 18 5 18; -fx-background-radius: 999; -fx-font-size: 12px; -fx-font-weight: bold;");
            killerTag.setTextFill(KILLER_TAG_TEXT);
            killerTag.setAlignment(Pos.CENTER);

            killer.getChildren().addAll(killerName, killerTag);
            if (def.killerAlias != null && !def.killerAlias.isBlank()) {
                Label alias = new Label(def.killerAlias);
                alias.setFont(Fx.serif(12));
                alias.setStyle("-fx-font-size: 12px; -fx-text-fill: #CCCCCC;");
                alias.setTextFill(SECONDARY);
                alias.setAlignment(Pos.CENTER);
                killer.getChildren().add(alias);
            }
        }

        // Right: closing words and return button.
        VBox right = new VBox(12);
        right.setAlignment(Pos.TOP_LEFT);
        right.setPrefWidth(760);
        right.setMinWidth(760);
        right.setMaxWidth(760);
        HBox.setHgrow(right, Priority.ALWAYS);

        if (fullFrame) {
            // The name, tag and alias move to the top of the right side; the picture takes the whole left side.
            killer.setSpacing(6);
            killer.setPadding(new Insets(0, 4, 4, 4));
            killer.setMinWidth(720);
            killer.setPrefWidth(720);
            killer.setMaxWidth(720);
            right.getChildren().add(killer);
            right.setPrefWidth(740);
            right.setMinWidth(740);
            right.setMaxWidth(740);
        }

        // Detective's final words (from the manifest, falling back to the story ending text).
        String words = null;
        if (def != null && def.finalWords != null && !def.finalWords.isBlank()) words = def.finalWords;
        else if (ending != null) words = ending.get(lang);

        Label wordsHeading = new Label("Detective's Final Words");
        wordsHeading.setFont(Fx.text(lang, 18));
        wordsHeading.setStyle("-fx-font-size: 18px; -fx-font-weight: bold; -fx-text-fill: #FFFFFF; " + Fx.cssFont(lang));
        wordsHeading.setTextFill(WHITE);

        VBox paragraphs = new VBox(12);
        paragraphs.setAlignment(Pos.TOP_LEFT);
        if (words != null && !words.isBlank()) {
            for (String para : splitParagraphs(words)) {
                Label p = new Label(para);
                p.setFont(Fx.text(lang, 16));
                p.setStyle("-fx-font-size: 16px; -fx-text-fill: #E0E0E0; " + Fx.cssFont(lang));
                p.setTextFill(FINAL_WORDS_TEXT);
                p.setWrapText(true);
                p.setMaxWidth(720);
                p.setLineSpacing(4);
                paragraphs.getChildren().add(p);
            }
        }

        ScrollPane wordsScroll = new ScrollPane(paragraphs);
        wordsScroll.setFitToWidth(true);
        wordsScroll.setPrefHeight(170);
        wordsScroll.setMinHeight(120);
        wordsScroll.setStyle("-fx-background: transparent; -fx-background-color: transparent;");
        VBox.setVgrow(wordsScroll, Priority.ALWAYS);

        VBox finalWords = new VBox(8, wordsHeading, wordsScroll);
        finalWords.setAlignment(Pos.TOP_LEFT);
        finalWords.setPadding(new Insets(6, 4, 6, 4));
        right.getChildren().add(finalWords);

        Button back = Fx.button("Return to Office", () -> App.show(new OfficeScreen()));
        HBox returnBox = new HBox(back);
        returnBox.setAlignment(Pos.CENTER_LEFT);
        returnBox.setPadding(new Insets(4, 0, 4, 4));
        right.getChildren().add(returnBox);

        HBox body = new HBox(20, fullFrame ? framedPicture(def) : killer, right);
        body.setAlignment(Pos.TOP_LEFT);
        body.setPadding(new Insets(8, 48, 16, 48));
        body.setPrefHeight(560);
        HBox.setHgrow(right, Priority.ALWAYS);

        VBox root = new VBox(0, header, divider(), body);
        root.setStyle("-fx-background-color: black;");
        root.setPrefSize(App.W, App.H);
        root.setMinSize(App.W, App.H);
        root.setMaxSize(App.W, App.H);
        root.setAlignment(Pos.TOP_CENTER);
        getChildren().add(root);
        Fx.fadeIn(root, 1.6);
        if (outcome != null) CareerNotifications.showCompletion(this, outcome);
    }

    /** The whole picture (nothing cropped) inside a gold frame, as tall as the screen allows. */
    private static StackPane framedPicture(CaseDefinition def) {
        ImageView picture = new ImageView(Fx.img(def.killerAsset));
        picture.setPreserveRatio(true);
        picture.setFitHeight(FRAME_PICTURE_H);
        picture.setSmooth(true);
        picture.setAccessibleText(def.killerName + ", killer picture");
        StackPane frame = new StackPane(picture);
        frame.setStyle("-fx-border-color: #C6A66B; -fx-border-width: 3; -fx-padding: 5; -fx-background-color: #000000;");
        frame.setMinSize(Region.USE_PREF_SIZE, Region.USE_PREF_SIZE);
        frame.setMaxSize(Region.USE_PREF_SIZE, Region.USE_PREF_SIZE);
        return frame;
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

    private static Rectangle divider() {
        Rectangle r = new Rectangle(App.W - 92, 1, DIVIDER);
        r.setMouseTransparent(true);
        return r;
    }
}
