package game.ui;

import javafx.scene.image.Image;
import javafx.scene.image.PixelFormat;
import javafx.scene.image.PixelReader;
import javafx.scene.image.PixelWriter;
import javafx.scene.image.WritableImage;

import java.util.HashMap;
import java.util.Map;

/**
 * Case 3 dialogue art is high-contrast ink on a solid silhouette. Tone it once for the stage so
 * bright fills let the background grain show through and pick up its warm paper cast, while the
 * ink lines stay solid; the result reads as drawn on the scene instead of a pasted cut-out.
 */
final class Case3Sprites {
    private static final Map<String, Image> CACHE = new HashMap<>();

    private Case3Sprites() { }

    static Image dialogueSprite(String path) {
        return CACHE.computeIfAbsent(path, p -> soften(Fx.img(p)));
    }

    private static Image soften(Image src) {
        if (src == null) return null;
        int w = (int) src.getWidth(), h = (int) src.getHeight();
        PixelReader pr = src.getPixelReader();
        WritableImage out = new WritableImage(w, h);
        PixelWriter pw = out.getPixelWriter();
        int[] row = new int[w];
        for (int y = 0; y < h; y++) {
            for (int x = 0; x < w; x++) {
                int argb = pr.getArgb(x, y);
                int a = argb >>> 24;
                if (a == 0) { row[x] = 0; continue; }
                int r = (argb >> 16) & 255, g = (argb >> 8) & 255, b = argb & 255;
                double lum = (0.299 * r + 0.587 * g + 0.114 * b) / 255.0;
                int nr = Math.min(255, (int) Math.round(r * 0.99));
                int ng = Math.min(255, (int) Math.round(g * 0.96));
                int nb = Math.min(255, (int) Math.round(b * 0.89));
                int na = (int) Math.round(a * (0.55 + 0.45 * (1.0 - lum)));
                row[x] = (na << 24) | (nr << 16) | (ng << 8) | nb;
            }
            pw.setPixels(0, y, w, 1, PixelFormat.getIntArgbInstance(), row, 0, w);
        }
        return out;
    }
}
