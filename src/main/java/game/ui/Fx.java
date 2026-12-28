package game.ui;

import javafx.animation.FadeTransition;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.util.Duration;

import java.io.InputStream;
import java.net.URL;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.HashMap;
import java.util.Map;

/** Small helpers: image cache, fonts, quick buttons and labels. */
public final class Fx {
    private static final Map<String, Image> IMAGES = new HashMap<>();
    public static String myFamily = "Arial";
    private static String uiFamily, handFamily, jaFamily;
    private Fx() {}

    /** First installed font family from the list (Windows has all the good ones, but stay safe). */
    public static String pick(String... families) {
        java.util.Set<String> have = new java.util.HashSet<>(Font.getFamilies());
        for (String f : families) if (have.contains(f)) return f;
        return Font.getDefault().getFamily();
    }
    /** The game's one UI font: an elegant old-style serif. */
    public static String uiFamily() {
        if (uiFamily == null) uiFamily = pick("Palatino Linotype", "Book Antiqua", "Constantia", "Georgia", "Segoe UI");
        return uiFamily;
    }
    /** Handwriting font used for the player's own notes. */
    public static String handFamily() {
        if (handFamily == null) handFamily = pick("Segoe Script", "Ink Free", "Segoe Print", "Lucida Handwriting", uiFamily());
        return handFamily;
    }
    private static String jaFamily() {
        if (jaFamily == null) jaFamily = pick("Yu Mincho", "Yu Gothic UI", "Meiryo", "MS Mincho");
        return jaFamily;
    }
    public static Font ui(double size) { return text(lang(), size); }
    public static Font ui(FontWeight weight, double size) { return text(lang(), weight, size); }
    public static Font text(String lang, FontWeight weight, double size) {
        return Font.font(text(lang, size).getFamily(), weight, size);
    }
    public static Font hand(double size) {
        return "en".equals(lang()) ? Font.font(handFamily(), size) : text(lang(), size);
    }

    /**
     * Myanmar text uses the OS composite font ("System" -> Myanmar Text on Windows). It renders
     * Burmese cleanly and keeps normal line metrics; the bundled Noto face has very tall metrics
     * that wrap/clip text inside fixed-size buttons, rows and headers.
     */
    public static void loadFonts() {
        myFamily = Font.getDefault().getFamily();
        System.out.println("[Font] Myanmar font: " + myFamily + " (system fallback)");
    }

    public static Image img(String path) {
        Image cached = IMAGES.get(path);
        if (cached != null) return cached;
        URL u = Fx.class.getResource("/" + path);
        if (u == null) { System.err.println("[Fx] missing image " + path); return null; }
        Image im = new Image(u.toExternalForm());
        IMAGES.put(path, im);
        return im;
    }

    /** Backgrounds are decoded once at screen size (1280x720) so they stay light on memory. */
    public static Image bg(String path) {
        String key = "bg:" + path;
        Image cached = IMAGES.get(key);
        if (cached != null) return cached;
        URL u = Fx.class.getResource("/" + path);
        if (u == null) { System.err.println("[Fx] missing background " + path); return null; }
        Image im = new Image(u.toExternalForm(), App.W, App.H, true, true);
        IMAGES.put(key, im);
        return im;
    }

    public static boolean exists(String path) { return Fx.class.getResource("/" + path) != null; }

    /** Media/audio need a real file URI; resources inside a jar are copied to a temp file once. */
    public static String fileUri(String path) {
        try {
            URL u = Fx.class.getResource("/" + path);
            if (u == null) return null;
            if ("file".equals(u.getProtocol())) return u.toExternalForm();
            Path tmp = Files.createTempFile("bj-", "-" + path.replace('/', '_'));
            tmp.toFile().deleteOnExit();
            try (InputStream in = u.openStream()) { Files.copy(in, tmp, StandardCopyOption.REPLACE_EXISTING); }
            return tmp.toUri().toString();
        } catch (Exception e) {
            return null;
        }
    }

    public static ImageView view(String path, double fitHeight) {
        ImageView v = new ImageView(img(path));
        v.setPreserveRatio(true);
        v.setSmooth(true);
        v.setFitHeight(fitHeight);
        return v;
    }

    /** Dialogue/question font by language (Myanmar uses the bundled Myanmar font). */
    public static Font text(String lang, double size) {
        if ("my".equals(lang)) return Font.font(myFamily, size);
        if ("ja".equals(lang)) return Font.font(jaFamily(), size);
        return Font.font(uiFamily(), size);
    }

    /** Language chosen in Settings ("en" when unset). */
    public static String lang() {
        Settings s = Session.settings;
        return s == null || s.lang == null ? "en" : s.lang;
    }

    /** True when the text contains any Myanmar script character (U+1000..U+109F). */
    public static boolean hasMyanmar(String s) {
        if (s == null) return false;
        for (int i = 0, n = s.length(); i < n; i++) {
            char c = s.charAt(i);
            if (c >= '\u1000' && c <= '\u109F') return true;
        }
        return false;
    }

    /**
     * Inline CSS font-family for a language. Inline styles beat stylesheet font rules
     * (e.g. .btn/.menu-item force the UI font, which cannot draw Myanmar glyphs).
     */
    public static String cssFont(String lang) {
        String l = lang == null ? "en" : lang;
        return "-fx-font-family: '" + text(l, 16).getFamily() + "';";
    }

    /** Inline CSS font-family that can render this exact text (Myanmar -> bundled font, else the language/UI font). */
    public static String cssFontFor(String text) {
        if (hasMyanmar(text)) return cssFont("my");
        return cssFont("ja".equals(lang()) ? "ja" : "en");
    }

    public static Font serif(double size) { return text(lang(), FontWeight.NORMAL, size); }

    /** Small text was too hard to read: everything under 26px is drawn bigger. */
    public static double big(double size) {
        if (size <= 14) return size * 1.45;
        if (size <= 18) return size * 1.3;
        if (size <= 24) return size * 1.15;
        return size;
    }

    public static Label label(String text, double size, Color color) {
        Label l = new Label(text);
        l.setFont(text(hasMyanmar(text) ? "my" : lang(), big(size)));
        l.setTextFill(color);
        return l;
    }

    public static Button button(String text, Runnable action) {
        Button b = new Button(text);
        b.getStyleClass().add("btn");
        b.setStyle(cssFontFor(text));
        b.setFocusTraversable(false);
        b.setOnAction(e -> { App.sfx("click"); action.run(); });
        Cursors.handButton(b);
        return b;
    }

    public static Button compactButton(String text, double fontSize, Runnable action) {
        Button b = button(text, action);
        b.setStyle(cssFontFor(text) + "-fx-font-size: " + fontSize + "px; -fx-padding: 6 12 6 12;");
        return b;
    }

    public static Button menuItem(String text, Runnable action) {
        Button b = new Button(text);
        b.getStyleClass().add("menu-item");
        b.setStyle(cssFontFor(text));
        b.setFocusTraversable(false);
        b.setOnAction(e -> { App.sfx("click"); action.run(); });
        Cursors.handButton(b);
        return b;
    }

    public static void fadeIn(javafx.scene.Node n, double seconds) {
        n.setOpacity(0);
        FadeTransition f = new FadeTransition(Duration.seconds(seconds), n);
        f.setToValue(1);
        f.play();
    }
}
