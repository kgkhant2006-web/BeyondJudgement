package game.ui;

import javafx.animation.Interpolator;
import javafx.animation.KeyFrame;
import javafx.animation.KeyValue;
import javafx.animation.Timeline;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.layout.Pane;
import javafx.scene.layout.StackPane;
import javafx.util.Duration;

/** A full 1280x720 screen. The app scales it to the window. Also hosts one modal panel (settings, pause, ...). */
public abstract class Screen extends Pane {
    private static final double MODAL_OPEN_MS = 190;
    private static final double MODAL_CLOSE_MS = 170;

    /** The logical modal currently receiving input. Null as soon as closeModal() is called. */
    private StackPane modalHost;
    private boolean modalEsc;
    private Runnable modalClosed;
    private Timeline modalOpenAnim;
    /** A closed modal kept on screen for a few frames while it fades out; not logically modal anymore. */
    private StackPane outgoingModal;
    private Timeline outgoingAnim;

    protected Screen() {
        setPrefSize(App.W, App.H);
        setMinSize(App.W, App.H);
        setMaxSize(App.W, App.H);
    }

    /** Called for every key press. Override and call super.key(e) first. */
    public void key(KeyEvent e) {
        if (e.getCode() == KeyCode.ESCAPE && hasModal() && modalEsc) { closeModal(); e.consume(); }
    }

    /** Called when the app leaves this screen. */
    public void leave() { }

    public boolean hasModal() { return modalHost != null; }

    public void showModal(Node content, boolean closeOnEsc, Runnable onClosed) {
        if (content == null) return;
        // A new modal replaces any old one immediately: close it (running its callback) and drop the old ghost.
        if (modalHost != null) closeModal();
        discardOutgoingModal();

        modalEsc = closeOnEsc;
        modalClosed = onClosed;
        StackPane host = new StackPane();
        // A subtle grain + dust + vignette backdrop keeps modals feeling like part of the dark outer shell.
        FilmGrain grain = FilmGrain.screen(App.W, App.H, 0.5);
        grain.start();
        ParticleSystem modalDust = new ParticleSystem(App.W, App.H, 0x30DA1L);
        modalDust.addDust(10, 0, 0, App.W, App.H, 0.75);
        modalDust.setOpacity(0.42);
        modalDust.start();
        host.getChildren().addAll(grain, modalDust, content);
        host.setPrefSize(App.W, App.H);
        host.setMinSize(App.W, App.H);
        host.setMaxSize(App.W, App.H);
        host.setStyle("-fx-background-color: radial-gradient(center 50% 50%, radius 78%, rgba(0,0,0,0.56), rgba(0,0,0,0.86));");
        host.setOnMouseClicked(e -> e.consume());
        host.setOnMousePressed(e -> e.consume());
        host.setOpacity(0);
        host.getProperties().put("modalGrain", grain);
        host.getProperties().put("modalDust", modalDust);
        getChildren().add(host);
        modalHost = host;

        Timeline open = new Timeline(new KeyFrame(Duration.millis(MODAL_OPEN_MS),
                new KeyValue(host.opacityProperty(), 1, Interpolator.EASE_OUT)));
        open.setOnFinished(e -> { if (modalOpenAnim == open) modalOpenAnim = null; });
        modalOpenAnim = open;
        open.play();
        // The panel content rises and settles into place while the backdrop fades in.
        Motion.panelRise(content, 14, 0.975, 220);
    }

    public void closeModal() {
        if (modalHost == null) return;
        StackPane host = modalHost;
        modalHost = null;
        modalEsc = false;
        if (modalOpenAnim != null) { modalOpenAnim.stop(); modalOpenAnim = null; }

        Runnable r = modalClosed;
        modalClosed = null;

        // Clear lookup ids immediately so tests and UI code see the panel as gone the moment it closes,
        // while the visual layer briefly fades/shrinks away.
        clearIds(host);
        stopModalFx(host);
        host.setMouseTransparent(true);
        discardOutgoingModal();
        outgoingModal = host;
        Timeline close = new Timeline(new KeyFrame(Duration.millis(MODAL_CLOSE_MS),
                new KeyValue(host.opacityProperty(), 0, Interpolator.EASE_IN),
                new KeyValue(host.scaleXProperty(), 0.985, Interpolator.EASE_IN),
                new KeyValue(host.scaleYProperty(), 0.985, Interpolator.EASE_IN),
                new KeyValue(host.translateYProperty(), 8, Interpolator.EASE_IN)));
        close.setOnFinished(e -> {
            if (outgoingModal == host) {
                getChildren().remove(host);
                outgoingModal = null;
                outgoingAnim = null;
            }
        });
        outgoingAnim = close;
        close.play();

        if (r != null) r.run();
    }

    /** Removes the current modal without animating (used when a new modal replaces it or the screen is left). */
    private void discardModalImmediate() {
        if (modalOpenAnim != null) { modalOpenAnim.stop(); modalOpenAnim = null; }
        if (modalHost != null) {
            stopModalFx(modalHost);
            getChildren().remove(modalHost);
            modalHost = null;
        }
        modalEsc = false;
        modalClosed = null;
    }

    /** Stops backdrop grain/dust and drops any modal hosts when this screen is permanently left. */
    void cleanupModals() {
        discardModalImmediate();
        discardOutgoingModal();
    }

    private void discardOutgoingModal() {
        if (outgoingAnim != null) { outgoingAnim.stop(); outgoingAnim = null; }
        if (outgoingModal != null) {
            stopModalFx(outgoingModal);
            getChildren().remove(outgoingModal);
            outgoingModal = null;
        }
    }

    private static void stopModalFx(StackPane host) {
        if (host == null) return;
        Object g = host.getProperties().get("modalGrain");
        if (g instanceof FilmGrain grain) grain.stop();
        Object d = host.getProperties().get("modalDust");
        if (d instanceof ParticleSystem dust) dust.stop();
    }

    private static void clearIds(Node node) {
        if (node == null) return;
        node.setId(null);
        if (node instanceof Parent parent) {
            for (Node child : parent.getChildrenUnmodifiable()) clearIds(child);
        }
    }
}
