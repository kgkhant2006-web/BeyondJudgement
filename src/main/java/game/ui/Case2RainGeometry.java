package game.ui;

import java.util.ArrayList;
import java.util.List;

/**
 * Where Case 2's code-drawn rain is allowed to fall, per background picture.
 * Coordinates are pixels in the 1280x720 logical screen (same space as the background images).
 * Every shape is combined as one clip path: the outer glass / outdoor areas are added as solid regions
 * and window bars, mullions or foreground silhouettes are added as holes (even-odd fill rule).
 */
final class Case2RainGeometry {
    private Case2RainGeometry() { }

    /** Axis-aligned rounded rectangle. */
    record RoundRect(double x, double y, double w, double h, double r) { }

    /** Arbitrary polygon, given as x0,y0,x1,y1,... in order. */
    record Poly(double... pts) { }

    static List<Object> clip(String bgPath) {
        List<Object> out = new ArrayList<>();
        if (bgPath == null) return out;
        String name = bgPath.replace('\\', '/');
        int slash = name.lastIndexOf('/');
        if (slash >= 0) name = name.substring(slash + 1);
        switch (name) {
            case "c2_room.jpg" -> room(out);
            case "c2_body.jpg" -> body(out);
            case "c2_under_1.jpg", "c2_under_2.jpg", "c2_under_3.jpg" -> underBed(out);
            case "c2_corridor.jpg" -> corridor(out);
            case "c2_dining.jpg" -> dining(out);
            case "c2_outside.jpg" -> outside(out);
            default -> { }
        }
        return out;
    }

    static boolean hasClip(String bgPath) {
        return !clip(bgPath).isEmpty();
    }

    /** Narrow band around a line: used to punch a window bar out of the glass clip. */
    private static Poly bar(double x0, double y0, double x1, double y1, double half) {
        return new Poly(x0, y0 - half, x1, y1 - half, x1, y1 + half, x0, y0 + half);
    }

    // Compartment 7: the one large window.
    private static void room(List<Object> out) {
        out.add(new RoundRect(513, 68, 352, 205, 18));
    }

    // The victim: the right-hand edge of the window.
    private static void body(List<Object> out) {
        out.add(new RoundRect(1085, -40, 215, 256, 22));
    }

    // Under the bed: the same upper-right window in all three variants.
    private static void underBed(List<Object> out) {
        out.add(new RoundRect(1055, -40, 230, 206, 22));
    }

    private static void corridor(List<Object> out) {
        // Large rear-window / rear-exit opening on the right.
        out.add(new Poly(
                908, 158, 932, 133, 1177, 0, 1234, 0,
                1234, 522, 1216, 533, 960, 442, 936, 433, 912, 414));
        // Its three guard bars.
        out.add(bar(910, 204, 1233, 102, 4));
        out.add(bar(910, 275, 1233, 256, 4));
        out.add(bar(910, 344, 1233, 414, 4));

        // Mid window.
        out.add(new Poly(772, 224, 784, 213, 836, 180, 836, 390, 784, 350, 772, 347));
        out.add(bar(774, 244, 835, 222, 4));
        out.add(bar(774, 282, 835, 277, 4));
        out.add(bar(774, 321, 835, 333, 4));

        // Smaller window.
        out.add(new Poly(733, 242, 746, 228, 746, 338, 733, 327));

        // Narrow far window sliver.
        out.add(new RoundRect(705, 249, 8, 73, 2));

        // Small glass pane in the door at the far end.
        out.add(new RoundRect(624, 253, 29, 46, 5));
    }

    private static void dining(List<Object> out) {
        // Left wall, far to near.
        out.add(new Poly(0, 47, 170, 103, 188, 125, 188, 356, 170, 370, 0, 405));
        out.add(bar(0, 143, 188, 185, 4));
        out.add(bar(0, 265, 188, 271, 4));
        out.add(bar(0, 352, 188, 333, 4));

        // Second window: its lower-right corner is behind the blonde passenger's hair.
        out.add(new Poly(282, 151, 366, 184, 366, 338, 349, 341, 349, 286, 282, 286));
        out.add(bar(282, 202, 366, 226, 4));
        out.add(bar(282, 267, 366, 278, 4));
        out.add(bar(282, 313, 349, 315, 4));

        out.add(new Poly(421, 205, 455, 226, 455, 312, 421, 317));
        out.add(bar(421, 235, 455, 249, 4));
        out.add(bar(421, 273, 455, 278, 4));
        out.add(bar(421, 300, 455, 299, 4));

        out.add(new Poly(489, 228, 497, 227, 497, 269, 489, 271));

        // Right wall, near to far.
        out.add(new Poly(1093, 122, 1107, 103, 1279, 49, 1279, 408, 1140, 371, 1134, 371, 1132, 347, 1093, 345));
        out.add(bar(1093, 182, 1279, 146, 4));
        out.add(bar(1093, 270, 1279, 264, 4));
        out.add(bar(1093, 332, 1279, 353, 4));

        out.add(new Poly(912, 193, 924, 185, 997, 151, 997, 288, 912, 288));
        out.add(bar(912, 223, 997, 205, 4));
        out.add(bar(912, 275, 997, 272, 4));

        out.add(new Poly(823, 230, 843, 205, 857, 205, 857, 316, 840, 317, 824, 316));
        out.add(bar(823, 253, 857, 235, 4));
        out.add(bar(823, 282, 857, 273, 4));
        out.add(bar(823, 303, 857, 299, 4));

        out.add(new Poly(780, 240, 792, 229, 792, 264, 780, 271));
    }

    private static void outside(List<Object> out) {
        // Everything outside the train body, its open doorway and its steps: the sky above the roof
        // and the tracks / forest / landslide to the right and below.
        out.add(new Poly(
                205, 0, 1280, 0, 1280, 720, 0, 720,
                0, 560, 185, 560, 185, 620, 300, 620, 300, 505,
                500, 475, 745, 450, 738, 389));
    }
}
