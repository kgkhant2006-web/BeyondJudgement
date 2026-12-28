package game.ui;

import javafx.scene.control.Button;
import javafx.scene.effect.ColorAdjust;
import javafx.scene.effect.DropShadow;
import javafx.scene.image.WritableImage;
import javafx.scene.layout.Pane;
import javafx.scene.paint.Color;
import javafx.scene.paint.ImagePattern;
import javafx.scene.paint.Paint;
import javafx.scene.shape.Rectangle;
import javafx.scene.text.Font;

/** Black-and-white pixel "indie" look for the dialogue and question boxes of Case 3. */
final class PixelTheme {
    private PixelTheme() { }

    private static String pixelFamily;

    /** VT323 pixel letters for English; Burmese and Japanese keep their own readable fonts. */
    static Font font(String lang, double size) {
        if (!"en".equals(lang)) return Fx.text(lang, size);
        if (pixelFamily == null) {
            try (var in = PixelTheme.class.getResourceAsStream("/fonts/VT323-Regular.ttf")) {
                Font f = in == null ? null : Font.loadFont(in, 20);
                pixelFamily = f == null ? "Monospaced" : f.getFamily();
            } catch (java.io.IOException e) {
                pixelFamily = "Monospaced";
            }
        }
        return Font.font(pixelFamily, size * 1.08);
    }

    static String cssFont(String lang) { return "-fx-font-family: '" + font(lang, 16).getFamily() + "';"; }

    static String cssFontFor(String text) {
        String lang = Fx.hasMyanmar(text) ? "my" : "ja".equals(Fx.lang()) ? "ja" : "en";
        return cssFont(lang);
    }

    /** Dark checkerboard "dither", like old 1-bit games. */
    private static Paint dither() {
        WritableImage img = new WritableImage(6, 6);
        for (int y = 0; y < 6; y++)
            for (int x = 0; x < 6; x++)
                img.getPixelWriter().setColor(x, y, Color.web((x / 3 + y / 3) % 2 == 0 ? "#0a0a0a" : "#121212"));
        return new ImagePattern(img, 0, 0, 6, 6, false);
    }

    private static Rectangle rect(double x, double y, double w, double h, Paint fill) {
        Rectangle r = new Rectangle(x, y, w, h);
        r.setFill(fill);
        r.setSmooth(false);
        return r;
    }

    /** Square double-bordered panel with a hard shadow and small corner blocks. */
    static Pane panel(double x, double y, double w, double h) {
        Pane p = new Pane();
        p.getChildren().addAll(
                rect(x + 8, y + 8, w, h, Color.rgb(0, 0, 0, 0.75)),
                rect(x, y, w, h, Color.web("#f2f2f2")),
                rect(x + 5, y + 5, w - 10, h - 10, Color.BLACK),
                rect(x + 9, y + 9, w - 18, h - 18, Color.web("#777777")),
                rect(x + 11, y + 11, w - 22, h - 22, dither()));
        for (double cx : new double[]{x - 3, x + w - 9})
            for (double cy : new double[]{y - 3, y + h - 9}) {
                p.getChildren().addAll(rect(cx, cy, 12, 12, Color.BLACK), rect(cx + 3, cy + 3, 6, 6, Color.web("#f2f2f2")));
            }
        return p;
    }

    static void frame(Rectangle face) {
        face.setArcWidth(0);
        face.setArcHeight(0);
        face.setFill(Color.BLACK);
        face.setStroke(Color.web("#f2f2f2"));
        face.setStrokeWidth(5);
        face.setEffect(new DropShadow(javafx.scene.effect.BlurType.ONE_PASS_BOX, Color.rgb(0, 0, 0, 0.75), 0, 0, 7, 7));
    }

    static ColorAdjust gray() { return new ColorAdjust(0, -1, 0, 0.08); }

    static final String NAME = "-fx-background-color: #f2f2f2; -fx-text-fill: #000000; -fx-border-color: #000000, #f2f2f2;"
            + " -fx-border-width: 3, 3; -fx-border-insets: 3, 0; -fx-padding: 6 26 6 26; -fx-background-radius: 0;";

    static String title(String lang) {
        return "-fx-background-color: #000000; -fx-text-fill: #f2f2f2; -fx-padding: 8 18 8 18;"
                + " -fx-border-color: #f2f2f2; -fx-border-width: 0 0 4 0; " + cssFont(lang);
    }

    private static String card(String bg, String fg, String border) {
        return "-fx-background-color: " + bg + "; -fx-text-fill: " + fg + "; -fx-border-color: " + border + ";"
                + " -fx-border-width: 4; -fx-background-radius: 0; -fx-border-radius: 0; -fx-padding: 11 22 11 20;"
                + " -fx-effect: dropshadow(one-pass-box, rgba(0,0,0,0.8), 0, 0, 6, 6);";
    }

    /** One answer of a question box: white frame, turns white-on-black inside out when the mouse is on it. */
    static void option(Button b, Rectangle mark, String lang, boolean seen) {
        String font = cssFont(lang) + " -fx-font-size: " + font(lang, 26).getSize() + "px;";
        String idle = (seen ? card("#111111", "#808080", "#555555") : card("#000000", "#f2f2f2", "#f2f2f2")) + font;
        String lit = card("#f2f2f2", "#000000", "#000000") + font;
        Color dot = Color.web(seen ? "#555555" : "#f2f2f2");
        mark.setRotate(0);
        mark.setWidth(12);
        mark.setHeight(12);
        mark.setFill(dot);
        b.setStyle(idle);
        b.setOnMouseEntered(e -> { b.setStyle(lit); mark.setFill(Color.BLACK); });
        b.setOnMouseExited(e -> { b.setStyle(idle); mark.setFill(dot); });
    }

    /** Small black tags: hover names and short messages. */
    static String tag(String text, int size) {
        return "-fx-background-color: #000000; -fx-text-fill: #f2f2f2; -fx-border-color: #f2f2f2; -fx-border-width: 3;"
                + " -fx-background-radius: 0; -fx-border-radius: 0; -fx-padding: 6 18 6 18; -fx-font-size: " + size + "px; "
                + cssFontFor(text);
    }

    static final String PANEL = "-fx-background-color: #000000; -fx-border-color: #f2f2f2; -fx-border-width: 5;"
            + " -fx-background-radius: 0; -fx-border-radius: 0; -fx-effect: dropshadow(one-pass-box, rgba(0,0,0,0.8), 0, 0, 8, 8);";

    static void button(Button b) {
        String text = b.getText();
        String idle = card("#000000", "#f2f2f2", "#f2f2f2") + "-fx-font-size: 24px; " + cssFontFor(text);
        String lit = card("#f2f2f2", "#000000", "#000000") + "-fx-font-size: 24px; " + cssFontFor(text);
        b.getStyleClass().remove("btn");
        b.setStyle(idle);
        b.setOnMouseEntered(e -> b.setStyle(lit));
        b.setOnMouseExited(e -> b.setStyle(idle));
    }
}
