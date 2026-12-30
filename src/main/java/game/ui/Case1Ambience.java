package game.ui;

import javafx.animation.Animation;
import javafx.animation.Interpolator;
import javafx.animation.KeyFrame;
import javafx.animation.KeyValue;
import javafx.animation.Timeline;
import javafx.scene.layout.Pane;
import javafx.scene.paint.Color;
import javafx.scene.paint.CycleMethod;
import javafx.scene.paint.RadialGradient;
import javafx.scene.paint.Stop;
import javafx.scene.shape.Rectangle;
import javafx.util.Duration;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Case 1 room lights: low-opacity glows that breathe gently over the fixtures in each background.
 * Sits above the room image but below clues and HUD, and never blocks pointer input.
 */
final class Case1Ambience extends Pane {
    private record Glow(double x, double y, double w, double h, Color color,
                        double minOpacity, double maxOpacity, double seconds, double delayMs) { }

    private static final Map<String, List<Glow>> SCENES = buildScenes();

    private final double width;
    private final double height;
    private final List<Animation> anims = new ArrayList<>();
    private String current = "";

    Case1Ambience(double width, double height) {
        this.width = width;
        this.height = height;
        setPrefSize(width, height);
        setMinSize(width, height);
        setMaxSize(width, height);
        setMouseTransparent(true);
        setPickOnBounds(false);
    }

    void show(String sceneId) {
        String id = sceneId == null ? "" : sceneId;
        if (id.equals(current) && !anims.isEmpty()) return;
        stop();
        current = id;
        List<Glow> glows = SCENES.get(id);
        if (glows == null || glows.isEmpty()) return;

        for (Glow g : glows) {
            double w = g.w() * width;
            double h = g.h() * height;
            Rectangle r = new Rectangle(g.x() * width - w / 2, g.y() * height - h / 2, w, h);
            r.setArcWidth(w * 0.88);
            r.setArcHeight(h * 0.88);
            int cr = (int) Math.round(g.color().getRed() * 255);
            int cg = (int) Math.round(g.color().getGreen() * 255);
            int cb = (int) Math.round(g.color().getBlue() * 255);
            r.setFill(new RadialGradient(0, 0, 0.5, 0.5, 0.5, true, CycleMethod.NO_CYCLE,
                    new Stop(0, Color.rgb(cr, cg, cb, 0.90)),
                    new Stop(0.42, Color.rgb(cr, cg, cb, 0.48)),
                    new Stop(1, Color.rgb(cr, cg, cb, 0.0))));
            r.setOpacity(g.minOpacity());
            r.setMouseTransparent(true);
            getChildren().add(r);

            Timeline t = new Timeline(
                    new KeyFrame(Duration.ZERO, new KeyValue(r.opacityProperty(), g.minOpacity(), Interpolator.EASE_BOTH)),
                    new KeyFrame(Duration.millis(g.seconds() * 1000),
                            new KeyValue(r.opacityProperty(), g.maxOpacity(), Interpolator.EASE_BOTH)));
            t.setAutoReverse(true);
            t.setCycleCount(Animation.INDEFINITE);
            t.setDelay(Duration.millis(g.delayMs()));
            t.play();
            anims.add(t);
        }
    }

    void stop() {
        for (Animation a : anims) a.stop();
        anims.clear();
        getChildren().clear();
        current = "";
    }

    private static Glow g(double x, double y, double w, double h, Color color,
                          double min, double max, double seconds, double delay) {
        return new Glow(x, y, w, h, color, min, max, seconds, delay);
    }

    private static Map<String, List<Glow>> buildScenes() {
        Color cool = Color.rgb(205, 225, 255);
        Color hall = Color.rgb(226, 236, 226);
        Color warmWhite = Color.rgb(255, 208, 150);
        Color lamp = Color.rgb(255, 190, 116);
        Color amber = Color.rgb(255, 186, 105);
        Color moon = Color.rgb(125, 160, 230);
        Color mist = Color.rgb(176, 200, 236);
        Color lockerBlue = Color.rgb(170, 195, 255);

        Map<String, List<Glow>> m = new HashMap<>();

        m.put("entrance", List.of(
                g(0.50, 0.31, 0.46, 0.26, warmWhite, 0.07, 0.15, 5.4, 0),
                g(0.095, 0.10, 0.16, 0.20, lamp, 0.12, 0.25, 4.1, 300),
                g(0.905, 0.10, 0.16, 0.20, lamp, 0.12, 0.25, 4.8, 900)
        ));
        m.put("hall1", List.of(
                g(0.405, 0.095, 0.18, 0.15, hall, 0.09, 0.20, 4.8, 0),
                g(0.75, 0.095, 0.18, 0.15, hall, 0.09, 0.20, 5.5, 700)
        ));
        m.put("hall2", List.of(
                g(0.41, 0.10, 0.17, 0.15, hall, 0.09, 0.20, 5.1, 200),
                g(0.75, 0.10, 0.17, 0.15, hall, 0.09, 0.20, 4.6, 800)
        ));
        m.put("toilet_hall", List.of(
                g(0.505, 0.03, 0.10, 0.10, cool, 0.08, 0.20, 4.4, 0),
                g(0.50, 0.10, 0.075, 0.08, cool, 0.06, 0.16, 4.9, 500),
                g(0.50, 0.17, 0.055, 0.06, cool, 0.04, 0.12, 5.3, 900)
        ));
        m.put("toilet_in", List.of(
                g(0.50, 0.075, 0.28, 0.18, cool, 0.10, 0.23, 4.4, 0)
        ));
        m.put("toilet_stalls", List.of(
                g(0.435, 0.03, 0.11, 0.11, cool, 0.07, 0.17, 5.0, 0)
        ));
        m.put("toilet_empty", List.of(
                g(0.50, 0.06, 0.36, 0.26, cool, 0.06, 0.14, 5.6, 0)
        ));
        m.put("toilet_body", List.of(
                g(0.50, 0.06, 0.38, 0.28, cool, 0.06, 0.14, 5.9, 200)
        ));
        m.put("window", List.of(
                g(0.62, 0.38, 0.46, 0.62, moon, 0.10, 0.21, 6.8, 0),
                g(0.62, 0.55, 0.34, 0.24, mist, 0.04, 0.09, 7.8, 600)
        ));
        m.put("bag_view", List.of(
                g(0.56, 0.28, 0.52, 0.46, cool, 0.04, 0.10, 6.0, 0)
        ));
        m.put("storeroom", List.of(
                g(0.50, 0.075, 0.29, 0.18, cool, 0.10, 0.22, 4.5, 0)
        ));
        m.put("storeroom_zoom", List.of(
                g(0.665, 0.04, 0.28, 0.22, cool, 0.09, 0.20, 4.8, 0)
        ));
        m.put("locker_room", List.of(
                g(0.50, 0.065, 0.23, 0.16, cool, 0.08, 0.18, 4.9, 0)
        ));
        m.put("locker_row", List.of(
                g(0.50, 0.055, 0.36, 0.22, cool, 0.05, 0.12, 5.0, 0)
        ));
        m.put("locker_open", List.of(
                g(0.54, 0.06, 0.32, 0.20, cool, 0.05, 0.12, 5.3, 0),
                g(0.54, 0.24, 0.26, 0.42, lockerBlue, 0.05, 0.12, 6.0, 400)
        ));
        m.put("office", List.of(
                g(0.195, 0.365, 0.27, 0.34, amber, 0.14, 0.30, 3.8, 0),
                g(0.35, 0.28, 0.34, 0.26, moon, 0.03, 0.08, 6.4, 500)
        ));
        List<Glow> classroom = List.of(
                g(0.27, 0.075, 0.15, 0.13, cool, 0.08, 0.19, 4.6, 0),
                g(0.53, 0.075, 0.15, 0.13, cool, 0.08, 0.19, 5.2, 350),
                g(0.76, 0.075, 0.15, 0.13, cool, 0.08, 0.19, 4.9, 700),
                g(0.89, 0.36, 0.24, 0.45, moon, 0.03, 0.08, 6.6, 200)
        );
        m.put("classroom", classroom);
        m.put("ending_scene", classroom);
        m.put("disused_classroom", List.of(
                g(0.26, 0.08, 0.14, 0.12, cool, 0.05, 0.15, 4.2, 0),
                g(0.54, 0.08, 0.13, 0.12, cool, 0.04, 0.12, 5.4, 400),
                g(0.87, 0.37, 0.24, 0.42, moon, 0.04, 0.10, 6.8, 200)
        ));
        return Map.copyOf(m);
    }
}
