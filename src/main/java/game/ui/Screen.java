package game.ui;

import javafx.animation.Interpolator;
import javafx.animation.KeyFrame;
import javafx.animation.KeyValue;
import javafx.animation.Timeline;
import javafx.scene.Node;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.layout.Pane;
import javafx.scene.layout.StackPane;
import javafx.util.Duration;

/** A full 1280x720 screen. The app scales it to the window. Also hosts one modal panel (settings, pause, ...). */
public abstract class Screen extends Pane {
    private StackPane modalHost;
    private boolean modalEsc;
    private Runnable modalClosed;
    private Timeline modalAnim;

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
        closeModal();
        modalEsc = closeOnEsc;
        modalClosed = onClosed;
        modalHost = new StackPane(content);
        modalHost.setPrefSize(App.W, App.H);
        modalHost.setMinSize(App.W, App.H);
        modalHost.setMaxSize(App.W, App.H);
        modalHost.setStyle("-fx-background-color: rgba(0,0,0,0.72);");
        modalHost.setOnMouseClicked(e -> e.consume());
        modalHost.setOnMousePressed(e -> e.consume());
        getChildren().add(modalHost);
        content.setOpacity(0);
        modalAnim = new Timeline(new KeyFrame(Duration.millis(200),
                new KeyValue(content.opacityProperty(), 1, Interpolator.EASE_OUT)));
        modalAnim.play();
    }

    public void closeModal() {
        if (modalHost == null) return;
        if (modalAnim != null) { modalAnim.stop(); modalAnim = null; }
        getChildren().remove(modalHost);
        modalHost = null;
        Runnable r = modalClosed;
        modalClosed = null;
        if (r != null) r.run();
    }
}
