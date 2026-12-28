package game.ui;

import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.effect.ColorAdjust;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.image.WritableImage;
import javafx.scene.layout.Pane;
import javafx.scene.layout.Region;
import javafx.scene.paint.Color;
import javafx.scene.paint.CycleMethod;
import javafx.scene.paint.ImagePattern;
import javafx.scene.paint.Paint;
import javafx.scene.paint.RadialGradient;
import javafx.scene.paint.Stop;
import javafx.scene.shape.Rectangle;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

/** Shared black-and-white pixel look for the Case 3 drawer lock and torn-page puzzles. */
final class Case3PixelUi {
    static final Color WHITE = Color.web("#f2f2f2");
    static final Color INK = Color.web("#141414");
    static final Color DIM = Color.web("#8c8c8c");
    static final Color FAINT = Color.web("#6f6f6f");
    static final Color PAPER = Color.web("#e8e5d9");
    private static final String MONO = Fx.pick("Consolas", "Courier New", "Lucida Console");
    private static ImagePattern checker;

    private Case3PixelUi() { }

    static String lang() {
        Settings s = Session.settings;
        return s == null || s.lang == null ? "en" : s.lang;
    }

    static String tr(String my, String en, String ja) {
        String l = lang();
        return "my".equals(l) ? my : "ja".equals(l) ? ja : en;
    }

    /** Pixel font for the active language (VT323 for English, readable legacy fonts for Burmese/Japanese). */
    static Font font(double size) { return PixelTheme.font(lang(), size); }

    /** VT323 digits for the mechanical wheels, whatever the UI language. */
    static Font numberFont(double size) { return PixelTheme.font("en", size); }

    /** Typewriter lettering on the aged ledger paper. */
    static Font ledgerFont(boolean header) {
        if ("en".equals(lang())) return Font.font(MONO, FontWeight.BOLD, header ? 25 : 22);
        return Fx.text(lang(), header ? 22 : 20);
    }

    static Label label(String text, double size, Color color) {
        Label l = new Label(text);
        l.setFont(font(size));
        l.setTextFill(color);
        return l;
    }

    static Label wrapLabel(String text, double size, Color color, double width) {
        Label l = label(text, size, color);
        l.setWrapText(true);
        l.setMaxWidth(width);
        l.setPrefWidth(width);
        l.setMinHeight(Region.USE_PREF_SIZE);
        return l;
    }

    static Rectangle rect(double x, double y, double w, double h, Paint fill) {
        Rectangle r = new Rectangle(x, y, w, h);
        r.setFill(fill);
        r.setSmooth(false);
        return r;
    }

    static Rectangle framed(double x, double y, double w, double h, Paint fill, Color stroke, double width) {
        Rectangle r = rect(x, y, w, h, fill);
        r.setStroke(stroke);
        r.setStrokeWidth(width);
        return r;
    }

    static Region rule(double width) {
        Region r = new Region();
        r.setPrefWidth(width);
        r.setMaxWidth(width);
        r.setPrefHeight(3);
        r.setMinHeight(3);
        r.setStyle("-fx-background-color: #5a5a5a;");
        return r;
    }

    private static final String BTN_BASE = "-fx-background-radius: 0; -fx-border-radius: 0;"
            + " -fx-background-insets: 0; -fx-border-insets: 0; -fx-alignment: CENTER;"
            + " -fx-padding: 4 12 4 12; -fx-font-weight: normal;"
            + " -fx-effect: dropshadow(one-pass-box, rgba(0,0,0,0.85), 0, 0, 5, 5);";

    private static String buttonStyle(boolean primary, boolean hover, Font font) {
        String base = BTN_BASE + " -fx-font-family: '" + font.getFamily() + "'; -fx-font-size: " + font.getSize() + "px;";
        if (primary) {
            return base + (hover
                    ? " -fx-background-color: #000000; -fx-text-fill: #f2f2f2; -fx-border-color: #f2f2f2; -fx-border-width: 3;"
                    : " -fx-background-color: #f2f2f2; -fx-text-fill: #000000; -fx-border-color: #f2f2f2; -fx-border-width: 3;");
        }
        return base + (hover
                ? " -fx-background-color: #f2f2f2; -fx-text-fill: #000000; -fx-border-color: #f2f2f2; -fx-border-width: 3;"
                : " -fx-background-color: #000000; -fx-text-fill: #f2f2f2; -fx-border-color: #8a8a8a; -fx-border-width: 3;");
    }

    static Button button(String text, boolean primary, double fontSize, Runnable action) {
        Font f = font(fontSize);
        Button b = new Button(text);
        b.setFont(f);
        b.setFocusTraversable(false);
        // Full inline styling: stylesheet font/radius rules beat programmatic setFont/setStyle values.
        b.setStyle(buttonStyle(primary, false, f));
        b.setOnMouseEntered(e -> { if (!b.isDisabled()) b.setStyle(buttonStyle(primary, true, f)); });
        b.setOnMouseExited(e -> b.setStyle(buttonStyle(primary, false, f)));
        Cursors.handButton(b);
        b.setOnAction(e -> { App.sfx("click"); action.run(); });
        return b;
    }

    private static ImagePattern checker() {
        if (checker == null) {
            WritableImage img = new WritableImage(4, 4);
            for (int y = 0; y < 4; y++)
                for (int x = 0; x < 4; x++)
                    img.getPixelWriter().setColor(x, y, Color.rgb(0, 0, 0, (x + y) % 2 == 0 ? 0.36 : 0.0));
            checker = new ImagePattern(img, 0, 0, 4, 4, false);
        }
        return checker;
    }

    /** A dim, blurred-feeling close-up of the staff room under a pixel checkerboard and vignette. */
    static void backdrop(Pane root) {
        Image img = Fx.img("img/c3_staffroom.jpg");
        if (img != null) {
            ImageView v = new ImageView(img);
            v.setFitWidth(img.getWidth() * 1.55);
            v.setFitHeight(img.getHeight() * 1.55);
            v.setLayoutX(-345);
            v.setLayoutY(-330);
            v.setSmooth(true);
            v.setEffect(new ColorAdjust(0, -1, -0.66, 0));
            root.getChildren().add(v);
        }
        root.getChildren().add(rect(0, 0, App.W, App.H, Color.rgb(0, 0, 0, 0.40)));
        Rectangle dither = new Rectangle(0, 0, App.W, App.H);
        dither.setFill(checker());
        root.getChildren().add(dither);
        Rectangle vig = new Rectangle(0, 0, App.W, App.H);
        vig.setFill(new RadialGradient(0, 0, 0.5, 0.5, 0.78, true, CycleMethod.NO_CYCLE,
                new Stop(0, Color.TRANSPARENT), new Stop(0.55, Color.TRANSPARENT), new Stop(1, Color.rgb(0, 0, 0, 0.86))));
        root.getChildren().add(vig);
    }
}
