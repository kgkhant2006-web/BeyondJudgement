package game.ui;

import javafx.geometry.Bounds;
import javafx.geometry.Point2D;

import java.util.function.Supplier;

/** One inspectable object for the detective lens, described in screen-local coordinates. */
final class InspectSpot {
    enum Kind { RAVEN, LAMP, TAG, WINDOW }

    final Kind kind;
    /** Current visible bounds in screen-local coordinates; null when the object is hidden. */
    final Supplier<Bounds> bounds;
    /** Optional focus point (the raven eye) in screen-local coordinates. */
    final Supplier<Point2D> focus;

    InspectSpot(Kind kind, Supplier<Bounds> bounds) {
        this(kind, bounds, null);
    }

    InspectSpot(Kind kind, Supplier<Bounds> bounds, Supplier<Point2D> focus) {
        this.kind = kind;
        this.bounds = bounds;
        this.focus = focus;
    }
}
