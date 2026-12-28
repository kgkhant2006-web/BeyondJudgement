package game.ui;

import javafx.scene.Group;
import javafx.scene.Node;
import javafx.scene.effect.GaussianBlur;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.Pane;
import javafx.scene.paint.Color;
import javafx.scene.paint.CycleMethod;
import javafx.scene.paint.LinearGradient;
import javafx.scene.paint.RadialGradient;
import javafx.scene.paint.Stop;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Rectangle;
import javafx.scene.transform.Rotate;

/**
 * A detective's magnifying glass resting over the evidence desk. It eases after the pointer and
 * shows a softly magnified copy of the desk, board and prop layers directly underneath the glass,
 * so the lens reads as a real piece of glass on the scene. When the pointer leaves the window or a
 * modal panel opens, the glass drifts back to its resting spot over the lower-left of the board.
 */
final class MenuLens extends Pane {
    static final double R = 92;                 // glass radius
    private static final double ZOOM = 1.28;    // magnification inside the glass
    private static final double REST_X = 606, REST_Y = 506;
    private static final double FOLLOW_RESPONSE = 7.0; // 1/s easing while following the pointer
    private static final double REST_RESPONSE = 4.2;   // 1/s easing back to the resting spot
    private static final double HANDLE_DEG = 40;       // handle points down-right, like the reference desk

    private final Node[] layers = new Node[3];
    private final ImageView[] zoom = new ImageView[3];
    private final Circle shadow;
    private final Circle glassClip;
    private final Circle sheen;
    private final Group rig;

    private double curX = REST_X, curY = REST_Y, targX = REST_X, targY = REST_Y;
    private boolean following;

    MenuLens(Node[] magnifiedLayers, Image[] images) {
        setPrefSize(App.W, App.H);
        setMinSize(App.W, App.H);
        setMaxSize(App.W, App.H);
        setMouseTransparent(true);
        setPickOnBounds(false);

        // ---- soft shadow under the rim (sits below the magnified glass)
        shadow = new Circle(curX + 4, curY + 6, R + 3, Color.rgb(0, 0, 0, 0.50));
        shadow.setEffect(new GaussianBlur(9));
        shadow.setMouseTransparent(true);

        // ---- magnified copy of the three desk layers, clipped to the round glass
        glassClip = new Circle(curX, curY, R);
        Group glass = new Group();
        glass.setClip(glassClip);
        glass.setMouseTransparent(true);
        for (int i = 0; i < 3; i++) {
            layers[i] = magnifiedLayers[i];
            ImageView v = new ImageView(images[i]);
            v.setFitWidth(MenuParallax.LW * ZOOM);
            v.setFitHeight(MenuParallax.LH * ZOOM);
            v.setPreserveRatio(false);
            v.setSmooth(true);
            v.setMouseTransparent(true);
            zoom[i] = v;
            glass.getChildren().add(v);
        }
        // curved glass shading: a small highlight upper-left, darkening toward the rim
        sheen = new Circle(curX, curY, R);
        sheen.setFill(new RadialGradient(0, 0, 0.36, 0.30, 0.72, true, CycleMethod.NO_CYCLE,
                new Stop(0, Color.rgb(255, 248, 230, 0.16)),
                new Stop(0.30, Color.rgb(255, 244, 220, 0.04)),
                new Stop(0.60, Color.rgb(0, 0, 0, 0.0)),
                new Stop(0.86, Color.rgb(0, 0, 0, 0.12)),
                new Stop(1, Color.rgb(0, 0, 0, 0.42))));
        sheen.setMouseTransparent(true);
        glass.getChildren().add(sheen);

        // ---- brass rim, handle and barrel, drawn rigidly around the glass centre
        rig = new Group();
        rig.setMouseTransparent(true);

        Group handle = new Group();
        handle.getTransforms().add(new Rotate(HANDLE_DEG, 0, 0));
        Rectangle handleShadow = new Rectangle(R - 2, -9, 156, 18);
        handleShadow.setArcWidth(18); handleShadow.setArcHeight(18);
        handleShadow.setFill(Color.rgb(0, 0, 0, 0.40));
        handleShadow.setTranslateX(4); handleShadow.setTranslateY(6);
        Rectangle ferrule = new Rectangle(R - 5, -11, 32, 22);
        ferrule.setArcWidth(7); ferrule.setArcHeight(7);
        ferrule.setFill(new LinearGradient(0, 0, 0, 1, true, CycleMethod.NO_CYCLE,
                new Stop(0, Color.web("#f6e0a6")),
                new Stop(0.45, Color.web("#bb8c46")),
                new Stop(1, Color.web("#553814"))));
        ferrule.setStroke(Color.rgb(18, 11, 5, 0.9));
        ferrule.setStrokeWidth(1.2);
        Rectangle grip = new Rectangle(R + 23, -9, 132, 18);
        grip.setArcWidth(16); grip.setArcHeight(16);
        grip.setFill(new LinearGradient(0, 0, 0, 1, true, CycleMethod.NO_CYCLE,
                new Stop(0, Color.web("#8a5636")),
                new Stop(0.42, Color.web("#55301d")),
                new Stop(1, Color.web("#1d0e08"))));
        grip.setStroke(Color.rgb(12, 7, 4, 0.9));
        grip.setStrokeWidth(1.4);
        Rectangle gripHighlight = new Rectangle(R + 34, -6.0, 106, 2.4);
        gripHighlight.setArcWidth(2.4); gripHighlight.setArcHeight(2.4);
        gripHighlight.setFill(Color.rgb(255, 226, 188, 0.22));
        Rectangle pommel = new Rectangle(R + 147, -10.5, 18, 21);
        pommel.setArcWidth(10); pommel.setArcHeight(10);
        pommel.setFill(new LinearGradient(0, 0, 0, 1, true, CycleMethod.NO_CYCLE,
                new Stop(0, Color.web("#f2d69a")),
                new Stop(0.5, Color.web("#a97a3a")),
                new Stop(1, Color.web("#4a3112"))));
        pommel.setStroke(Color.rgb(16, 10, 5, 0.9));
        pommel.setStrokeWidth(1.2);
        handle.getChildren().addAll(handleShadow, gripHighlight, grip, pommel, ferrule);

        // rim ring: brushed brass with a dark outer edge and a light inner bevel
        Circle rim = new Circle(0, 0, R);
        rim.setFill(null);
        rim.setStroke(new LinearGradient(0, 0, 1, 1, true, CycleMethod.NO_CYCLE,
                new Stop(0, Color.web("#f9e6b2")),
                new Stop(0.28, Color.web("#c69c55")),
                new Stop(0.55, Color.web("#77521f")),
                new Stop(0.78, Color.web("#b78b46")),
                new Stop(1, Color.web("#3a2610"))));
        rim.setStrokeWidth(10);
        Circle rimOuter = new Circle(0, 0, R + 5.4);
        rimOuter.setFill(null);
        rimOuter.setStroke(Color.rgb(14, 8, 4, 0.92));
        rimOuter.setStrokeWidth(1.4);
        Circle rimInner = new Circle(0, 0, R - 5.2);
        rimInner.setFill(null);
        rimInner.setStroke(Color.rgb(255, 236, 196, 0.30));
        rimInner.setStrokeWidth(1.2);
        Circle rimDark = new Circle(0, 0, R - 1.2);
        rimDark.setFill(null);
        rimDark.setStroke(Color.rgb(20, 12, 6, 0.45));
        rimDark.setStrokeWidth(2.6);

        rig.getChildren().addAll(handle, rim, rimDark, rimInner, rimOuter);

        getChildren().addAll(shadow, glass, rig);
        render();
    }

    /** Ease the glass toward the pointer position, given normalized scene coordinates in [-1, 1]. */
    void aimAt(double nx, double ny) {
        following = true;
        double pad = R + 10;
        targX = clamp((nx + 1.0) * 0.5 * App.W, pad, App.W - pad);
        targY = clamp((ny + 1.0) * 0.5 * App.H, pad, App.H - pad);
    }

    /** Drift back to the resting spot on the desk (pointer left, modal panel open). */
    void rest() {
        following = false;
        targX = REST_X;
        targY = REST_Y;
    }

    /** True once the glass has eased back to its resting spot (used by checks). */
    boolean atRest() {
        return !following && Math.abs(curX - REST_X) < 0.25 && Math.abs(curY - REST_Y) < 0.25;
    }

    double focusX() { return curX; }
    double focusY() { return curY; }

    void tick(double dt) {
        double k = 1.0 - Math.exp(-dt * (following ? FOLLOW_RESPONSE : REST_RESPONSE));
        curX += (targX - curX) * k;
        curY += (targY - curY) * k;
        if (Math.abs(targX - curX) < 0.05) curX = targX;
        if (Math.abs(targY - curY) < 0.05) curY = targY;
        render();
    }

    private void render() {
        for (int i = 0; i < zoom.length; i++) {
            double lx = layers[i].getLayoutX(), ly = layers[i].getLayoutY();
            // a layer pixel under the glass centre must land at the centre, magnified by ZOOM
            zoom[i].setLayoutX(curX - (curX - lx) * ZOOM);
            zoom[i].setLayoutY(curY - (curY - ly) * ZOOM);
        }
        shadow.setCenterX(curX + 4);
        shadow.setCenterY(curY + 6);
        glassClip.setCenterX(curX);
        glassClip.setCenterY(curY);
        sheen.setCenterX(curX);
        sheen.setCenterY(curY);
        rig.setLayoutX(curX);
        rig.setLayoutY(curY);
    }

    private static double clamp(double v, double lo, double hi) {
        return Math.max(lo, Math.min(hi, v));
    }
}
