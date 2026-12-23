package game.ui;

import javafx.scene.Cursor;
import javafx.scene.Node;
import javafx.scene.control.ButtonBase;

/**
 * Shared custom pixel-art cursors: arrow (default), hand (buttons / UI clickables) and
 * magnifier (in-world clickable objects). Falls back to JavaFX's built-in cursors if the
 * images or toolkit are unavailable.
 */
final class Cursors {
    private static final String ARROW = "assets/ui/cursor_arrow.png";
    private static final String HAND = "assets/ui/cursor_hand.png";
    private static final String MAGNIFIER = "assets/ui/cursor_magnifier.png";

    private static Cursor arrow, hand, magnifier;
    private static boolean arrowResolved, handResolved, magnifierResolved;

    private Cursors() { }

    static Cursor arrow() {
        if (!arrowResolved) {
            arrowResolved = true;
            arrow = load(ARROW, 0, 0, Cursor.DEFAULT);
        }
        return arrow;
    }

    static Cursor hand() {
        if (!handResolved) {
            handResolved = true;
            hand = load(HAND, 9, 0, Cursor.HAND);
        }
        return hand;
    }

    static Cursor magnifier() {
        if (!magnifierResolved) {
            magnifierResolved = true;
            magnifier = load(MAGNIFIER, 20, 12, Cursor.HAND);
        }
        return magnifier;
    }

    private static Cursor load(String asset, double hx, double hy, Cursor fallback) {
        try {
            javafx.scene.image.Image img = Fx.img(asset);
            if (img != null) return new javafx.scene.ImageCursor(img, hx, hy);
        } catch (Throwable ignored) { }
        return fallback;
    }

    private static void apply(Node n, Cursor c) {
        if (n == null) return;
        try { n.setCursor(c); } catch (Throwable ignored) { }
    }

    /** Default arrow cursor. */
    static void arrow(Node n) { apply(n, arrow()); }

    /** Custom hand cursor for clickable UI / buttons. */
    static void hand(Node n) { apply(n, hand()); }

    /** Custom magnifier cursor for in-world clickable objects. */
    static void magnifier(Node n) { apply(n, magnifier()); }

    /** Hand while enabled, arrow while disabled (auto-updates with the disabled state). */
    static void handButton(ButtonBase b) {
        if (b == null) return;
        updateButton(b);
        b.disabledProperty().addListener((obs, old, disabled) -> updateButton(b));
    }

    private static void updateButton(ButtonBase b) {
        apply(b, b.isDisabled() ? arrow() : hand());
    }
}
