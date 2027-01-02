package game.ui;

import javafx.scene.Group;
import javafx.scene.paint.Color;
import javafx.scene.paint.CycleMethod;
import javafx.scene.paint.LinearGradient;
import javafx.scene.paint.Stop;
import javafx.scene.shape.Rectangle;
import javafx.scene.transform.Rotate;

/**
 * Vintage antique-brass handle for the office magnifying glass. Built along the +x axis from the
 * lens centre and rotated around the centre of the glass, so the circular frame and handle behave
 * as one instrument. The default rest angle points to the lower-right of the frame.
 */
final class LensHandle extends Group {
    /** Default rest angle: lower-right of the circular lens. */
    static final double DEFAULT_ANGLE = Math.toRadians(32);

    private static final double SHADOW_DX = 3.0;
    private static final double SHADOW_DY = 5.0;
    /** Conservative reach from the lens centre to the furthest handle/shadow pixel. */
    private static final double REACH_EXTRA = 128.0;

    private final double radius;
    private final Rotate rotate;

    LensHandle(double radius) {
        this.radius = radius;
        setId("lens-handle");
        setMouseTransparent(true);
        setPickOnBounds(false);
        rotate = new Rotate(Math.toDegrees(DEFAULT_ANGLE), 0, 0);
        getTransforms().add(rotate);

        // ---- crisp offset shadow under the handle (matches the lens's soft shadow direction)
        Rectangle shadow = new Rectangle(radius - 1, -8.5, radius + 123 - (radius - 1), 17.0);
        shadow.setArcWidth(8);
        shadow.setArcHeight(8);
        shadow.setFill(Color.rgb(0, 0, 0, 0.28));
        shadow.setStroke(null);
        shadow.setMouseTransparent(true);
        shadow.setTranslateX(SHADOW_DX);
        shadow.setTranslateY(SHADOW_DY);

        Group body = new Group();
        body.setMouseTransparent(true);

        // flared ferrule clamped onto the rim
        Rectangle ferrule = part(radius - 2, -8.5, 24, 17.0, 6);
        ferrule.setFill(metalGradient(0.18, 0.46, 0.78, 1.0));
        ferrule.setStroke(Color.rgb(16, 10, 5, 0.92));
        ferrule.setStrokeWidth(1.2);
        Rectangle ferruleGlint = new Rectangle(radius + 2, -6.2, 14, 2.1);
        ferruleGlint.setArcWidth(2);
        ferruleGlint.setArcHeight(2);
        ferruleGlint.setFill(Color.rgb(255, 238, 188, 0.30));
        ferruleGlint.setStroke(null);

        // narrow brass neck
        Rectangle neck = part(radius + 19, -4.7, 60, 9.4, 3);
        neck.setFill(metalGradient(0.16, 0.42, 0.76, 1.0));
        neck.setStroke(Color.rgb(20, 12, 6, 0.92));
        neck.setStrokeWidth(1.0);
        Rectangle neckGlint = new Rectangle(radius + 24, -3.5, 46, 1.6);
        neckGlint.setFill(Color.rgb(255, 238, 190, 0.34));
        neckGlint.setStroke(null);
        Rectangle neckShade = new Rectangle(radius + 24, 2.2, 46, 1.4);
        neckShade.setFill(Color.rgb(24, 14, 6, 0.50));
        neckShade.setStroke(null);

        // raised brass ring between neck and grip
        Rectangle collar = part(radius + 72, -8.0, 9, 16.0, 4);
        collar.setFill(metalGradient(0.12, 0.40, 0.75, 1.0));
        collar.setStroke(Color.rgb(16, 10, 5, 0.92));
        collar.setStrokeWidth(1.0);

        // dark antique-brass grip with subtle engraved bands and pixel highlights
        Rectangle grip = part(radius + 76, -8.2, 38, 16.4, 6);
        grip.setFill(new LinearGradient(0, 0, 0, 1, true, CycleMethod.NO_CYCLE,
                new Stop(0, Color.web("#9e7a43")),
                new Stop(0.20, Color.web("#74552a")),
                new Stop(0.58, Color.web("#4a3216")),
                new Stop(1, Color.web("#24160a"))));
        grip.setStroke(Color.rgb(18, 11, 5, 0.94));
        grip.setStrokeWidth(1.1);
        Rectangle gripGlintA = new Rectangle(radius + 81, -6.2, 9, 1.8);
        gripGlintA.setFill(Color.rgb(250, 231, 176, 0.32));
        gripGlintA.setStroke(null);
        Rectangle gripGlintB = new Rectangle(radius + 96, -6.2, 6, 1.8);
        gripGlintB.setFill(Color.rgb(250, 231, 176, 0.22));
        gripGlintB.setStroke(null);
        Rectangle grooveA = new Rectangle(radius + 80, -2.3, 30, 0.9);
        grooveA.setFill(Color.rgb(18, 11, 5, 0.48));
        grooveA.setStroke(null);
        Rectangle grooveB = new Rectangle(radius + 80, 2.4, 30, 0.9);
        grooveB.setFill(Color.rgb(18, 11, 5, 0.44));
        grooveB.setStroke(null);

        // end cap / pommel ring
        Rectangle pommelRing = part(radius + 109, -9.0, 7, 18.0, 3);
        pommelRing.setFill(metalGradient(0.10, 0.38, 0.74, 1.0));
        pommelRing.setStroke(Color.rgb(16, 10, 5, 0.94));
        pommelRing.setStrokeWidth(1.0);
        Rectangle pommel = part(radius + 114, -9.5, 10, 19.0, 9);
        pommel.setFill(metalGradient(0.10, 0.34, 0.72, 1.0));
        pommel.setStroke(Color.rgb(16, 10, 5, 0.94));
        pommel.setStrokeWidth(1.1);
        Rectangle pommelGlint = new Rectangle(radius + 116, -6.8, 4.5, 2.2);
        pommelGlint.setArcWidth(2);
        pommelGlint.setArcHeight(2);
        pommelGlint.setFill(Color.rgb(255, 240, 194, 0.36));
        pommelGlint.setStroke(null);

        body.getChildren().addAll(ferrule, ferruleGlint, neck, neckGlint, neckShade,
                collar, grip, gripGlintA, gripGlintB, grooveA, grooveB,
                pommelRing, pommel, pommelGlint);
        for (javafx.scene.Node n : body.getChildren()) n.setMouseTransparent(true);

        getChildren().addAll(shadow, body);
    }

    /** Conservative distance from the lens centre that contains the whole handle and shadow. */
    double reach() {
        return radius + REACH_EXTRA;
    }

    /** Sets the handle orientation in radians around the lens centre. */
    void setAngle(double radians) {
        rotate.setAngle(Math.toDegrees(radians));
    }

    /** Current handle orientation in radians. */
    double angle() {
        return Math.toRadians(rotate.getAngle());
    }

    double angleDegrees() {
        return rotate.getAngle();
    }

    private static Rectangle part(double x, double y, double w, double h, double arc) {
        Rectangle r = new Rectangle(x, y, w, h);
        r.setArcWidth(arc);
        r.setArcHeight(arc);
        r.setMouseTransparent(true);
        return r;
    }

    private static LinearGradient metalGradient(double topStop, double upperStop, double midStop, double bottomStop) {
        return new LinearGradient(0, 0, 0, 1, true, CycleMethod.NO_CYCLE,
                new Stop(topStop * 0.5, Color.web("#f1d89c")),
                new Stop(upperStop, Color.web("#b58a48")),
                new Stop(midStop, Color.web("#6d4a20")),
                new Stop(bottomStop, Color.web("#2f1e0c")));
    }
}
