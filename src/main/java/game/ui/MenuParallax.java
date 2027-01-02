package game.ui;

import javafx.animation.AnimationTimer;
import javafx.beans.value.ChangeListener;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.input.MouseEvent;

import java.util.ArrayList;
import java.util.List;

/**
 * Smooth cursor-driven camera for the detective-desk menu. Each visual layer has its own depth
 * and slides a little in the opposite direction of the pointer; nearer layers travel further than
 * distant ones, which reads as a gentle perspective shift. An optional magnifying glass follows
 * the same eased pointer state. Positions are eased toward their targets every frame and glide
 * back to rest when the pointer leaves or a modal panel opens.
 */
final class MenuParallax {
    static final double OX = 80, OY = 45, LW = 1440, LH = 810;
    private static final double RESPONSE = 4.6; // 1/s easing speed

    private record Layer(Node node, double dx, double dy) { }

    private final List<Layer> layers = new ArrayList<>();
    private final Screen screen;
    private final ChangeListener<Scene> sceneListener;
    private AnimationTimer timer;
    private Scene scene;
    private MenuLens lens;
    private boolean started;
    private double targetX, targetY, curX, curY;
    private long lastNanos, lastBoundsCheck;

    MenuParallax(Screen screen) {
        this.screen = screen;
        this.sceneListener = (obs, oldScene, newScene) -> bind(newScene);
    }

    /** Adds a 1440x810 layer whose depth controls how far it slides for full-screen pointer travel. */
    void add(Node node, double depthX, double depthY) {
        node.setLayoutX(-OX);
        node.setLayoutY(-OY);
        layers.add(new Layer(node, depthX, depthY));
    }

    /** Attaches the magnifying glass; it follows the same eased pointer state as the layers. */
    void attachLens(MenuLens lens) {
        this.lens = lens;
        if (lens != null) lens.rest();
    }

    void start() {
        if (started) return;
        started = true;
        screen.sceneProperty().addListener(sceneListener);
        bind(screen.getScene());
        lastNanos = 0;
        timer = new AnimationTimer() {
            @Override public void handle(long now) {
                double dt = lastNanos == 0 ? 0.016 : Math.min(0.05, (now - lastNanos) / 1e9);
                lastNanos = now;
                boolean modal = screen.hasModal();
                if (lens != null) lens.setBlocked(modal);
                if (modal) {
                    targetX = 0; targetY = 0;
                    if (lens != null) lens.rest();
                }
                // Fallback for leaving the window from over a UI child: when the real OS pointer is
                // no longer inside the app window, ease back to rest even if no exit event arrived.
                if (now - lastBoundsCheck > 180_000_000L) {
                    lastBoundsCheck = now;
                    if (pointerOutsideWindow()) {
                        targetX = 0; targetY = 0;
                        if (lens != null) lens.rest();
                    }
                }
                double k = 1.0 - Math.exp(-dt * RESPONSE);
                curX += (targetX - curX) * k;
                curY += (targetY - curY) * k;
                if (Math.abs(targetX - curX) < 0.0004) curX = targetX;
                if (Math.abs(targetY - curY) < 0.0004) curY = targetY;
                for (Layer l : layers) {
                    l.node.setLayoutX(-OX - curX * l.dx);
                    l.node.setLayoutY(-OY - curY * l.dy);
                }
                if (lens != null) lens.tick(dt);
            }
        };
        timer.start();
    }

    void stop() {
        if (timer != null) timer.stop();
        timer = null;
        started = false;
        screen.sceneProperty().removeListener(sceneListener);
        bind(null);
    }

    private void bind(Scene next) {
        if (scene == next) return;
        if (scene != null) {
            scene.removeEventFilter(MouseEvent.MOUSE_MOVED, moveHandler);
            scene.removeEventFilter(MouseEvent.MOUSE_DRAGGED, moveHandler);
            scene.removeEventFilter(MouseEvent.MOUSE_EXITED, exitHandler);
        }
        scene = next;
        if (scene != null) {
            scene.addEventFilter(MouseEvent.MOUSE_MOVED, moveHandler);
            scene.addEventFilter(MouseEvent.MOUSE_DRAGGED, moveHandler);
            scene.addEventFilter(MouseEvent.MOUSE_EXITED, exitHandler);
        }
    }

    private final javafx.event.EventHandler<MouseEvent> moveHandler = this::onMove;
    private final javafx.event.EventHandler<MouseEvent> exitHandler = this::onExit;

    private void onMove(MouseEvent e) {
        if (screen.hasModal()) {
            targetX = 0; targetY = 0;
            if (lens != null) lens.rest();
            return;
        }
        javafx.geometry.Point2D p = screen.sceneToLocal(e.getSceneX(), e.getSceneY());
        if (p == null) return;
        double nx = clamp(p.getX() / App.W * 2.0 - 1.0);
        double ny = clamp(p.getY() / App.H * 2.0 - 1.0);
        targetX = nx;
        targetY = ny;
        if (lens != null) lens.aimAt(nx, ny);
    }

    private void onExit(MouseEvent e) {
        if (scene == null) return;
        Object t = e.getTarget();
        // Leaving the window fires MOUSE_EXITED on whatever node was hovered last. The event's scene
        // coordinates sit outside the scene at that moment, so use them in addition to the root targets.
        double sx = e.getSceneX(), sy = e.getSceneY();
        double w = scene.getWidth(), h = scene.getHeight();
        boolean leftScene = sx <= 0 || sy <= 0 || sx >= w || sy >= h;
        if (t == scene.getRoot() || t == screen || t == scene || leftScene) {
            targetX = 0;
            targetY = 0;
            if (lens != null) lens.rest();
        }
    }

    private boolean pointerOutsideWindow() {
        javafx.stage.Window win = screen.getScene() == null ? null : screen.getScene().getWindow();
        javafx.stage.Stage st = win instanceof javafx.stage.Stage s ? s : App.stage();
        if (st == null || !st.isShowing()) return false;
        try {
            java.awt.PointerInfo info = java.awt.MouseInfo.getPointerInfo();
            if (info == null) return false;
            java.awt.Point p = info.getLocation();
            javafx.stage.Screen sc = javafx.stage.Screen.getPrimary();
            double fxW = sc.getBounds().getWidth(), fxH = sc.getBounds().getHeight();
            double sx = sc.getOutputScaleX() > 0 ? sc.getOutputScaleX() : 1.0;
            double sy = sc.getOutputScaleY() > 0 ? sc.getOutputScaleY() : 1.0;
            // AWT reports logical pixels on DPI-aware JVMs and physical pixels otherwise; detect
            // which convention this JVM uses so window bounds and pointer share the same units.
            java.awt.Dimension awtScreen = java.awt.Toolkit.getDefaultToolkit().getScreenSize();
            double useSx = sx, useSy = sy;
            if (fxW > 0 && fxH > 0) {
                double rx = awtScreen.width / fxW, ry = awtScreen.height / fxH;
                if (Math.abs(rx - 1.0) <= Math.abs(rx - sx)) useSx = 1.0;
                if (Math.abs(ry - 1.0) <= Math.abs(ry - sy)) useSy = 1.0;
            }
            double lx = p.getX() / useSx, ly = p.getY() / useSy;
            double ex = 3.0 / useSx, ey = 3.0 / useSy;
            return lx < st.getX() - ex || ly < st.getY() - ey
                    || lx > st.getX() + st.getWidth() + ex
                    || ly > st.getY() + st.getHeight() + ey;
        } catch (Throwable ignored) {
            return false;
        }
    }

    private static double clamp(double v) {
        return Math.max(-1.0, Math.min(1.0, v));
    }
}
