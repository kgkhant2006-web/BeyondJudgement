package game.ui;

import javafx.scene.control.Label;
import javafx.scene.image.ImageView;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

/**
 * Palette, type and texture helpers shared by the outer detective-bureau shell
 * (title, office, profile setup, case files, settings, achievements).
 * Keeping these in one place stops the menu screens from drifting into separate looks.
 */
final class ArchiveTheme {
    static final String THEME = "assets/achievement/theme/";

    // Aged paper and dark ink.
    static final Color INK = Color.web("#241a0f");
    static final Color INK_SOFT = Color.web("#4a3a27");
    static final Color INK_MUTED = Color.web("#776447");
    static final Color PAPER = Color.web("#f1e8cc");
    static final Color PAPER_LIGHT = Color.web("#f8f1dd");

    // Restrained burgundy ink, brass fittings and dark wood.
    static final Color BURGUNDY = Color.web("#7a1f24");
    static final Color BURGUNDY_BRIGHT = Color.web("#8e1b1b");
    static final Color BURGUNDY_LIGHT = Color.web("#d98c80");   // readable burgundy ink on dark wood
    static final Color BRASS = Color.web("#c9a24a");
    static final Color BRASS_LIGHT = Color.web("#e8cf8a");
    static final Color BRONZE = Color.web("#8a6a2f");
    static final Color IVORY = Color.web("#f1e8cc");
    static final Color WOOD_DARK = Color.web("#17110c");

    private static String monoFamily;
    private static String monoFamily() {
        if (monoFamily == null) {
            monoFamily = Fx.pick("Consolas", "Lucida Console", "Courier New", "Monospaced");
        }
        return monoFamily;
    }
    private ArchiveTheme() { }

    /** Cached theme texture stretched into a pane-sized decorative layer. */
    static ImageView texture(String name, double width, double height) {
        ImageView v = new ImageView(Fx.img(THEME + name));
        v.setFitWidth(width);
        v.setFitHeight(height);
        v.setPreserveRatio(false);
        v.setSmooth(true);
        v.setMouseTransparent(true);
        return v;
    }

    /** Typewriter/mono label font; falls back to the language UI font for Myanmar/Japanese. */
    static Font typeFont(double size, boolean bold) {
        if (!"en".equals(Fx.lang())) {
            return bold ? Fx.ui(FontWeight.BOLD, size) : Fx.ui(size);
        }
        return Font.font(monoFamily(), bold ? FontWeight.BOLD : FontWeight.NORMAL, size);
    }

    /** A small typed caption (archive labels, kickers, file tags). */
    static Label type(String text, double size, Color color, boolean bold) {
        Label l = new Label(text);
        l.setFont(typeFont(size, bold));
        l.setTextFill(color);
        return l;
    }

    /** A burgundy rubber-stamp label for active files and archive marks. */
    static Label stamp(String text, double size) {
        Label l = type(text, size, BURGUNDY, true);
        l.setStyle("-fx-border-color: #7a1f24; -fx-border-width: 2; -fx-padding: 4 8 4 8; " +
                "-fx-background-color: rgba(122,31,36,0.04); -fx-background-radius: 3; -fx-border-radius: 3;");
        l.setRotate(-4);
        return l;
    }
}
