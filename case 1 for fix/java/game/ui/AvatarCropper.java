package game.ui;

import javafx.application.Platform;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.Slider;
import javafx.scene.image.ImageView;
import javafx.scene.layout.Pane;
import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.FileChooser;

import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.File;
import java.util.function.Consumer;

/**
 * Square "move + zoom" cropper for uploaded profile photos. Shared by the profile card and the
 * first-run name screen. The player drags the photo inside a square viewport and zooms with the
 * slider (or mouse wheel); the result is kept as a 256x256 PNG value by PlayerAvatar.
 */
public final class AvatarCropper {
    private static final double VIEW = 340;
    private static final double DIALOG_W = 700, DIALOG_H = 540;

    private AvatarCropper() { }

    /** Opens the native image picker, then reads the chosen file off the UI thread. */
    public static void choose(Consumer<PlayerAvatar.Upload> ready, Consumer<String> failed) {
        FileChooser fc = new FileChooser();
        fc.setTitle("Choose a profile photo");
        fc.getExtensionFilters().add(new FileChooser.ExtensionFilter(
                "Images (*.png, *.jpg, *.jpeg, *.gif, *.bmp)", "*.png", "*.jpg", "*.jpeg", "*.gif", "*.bmp"));
        File file = fc.showOpenDialog(App.stage());
        if (file == null) return;
        App.BG.execute(() -> {
            try {
                PlayerAvatar.Upload up = PlayerAvatar.loadUpload(file);
                Platform.runLater(() -> ready.accept(up));
            } catch (Exception ex) {
                String msg = ex.getMessage() == null || ex.getMessage().isBlank()
                        ? "That image could not be used." : ex.getMessage();
                Platform.runLater(() -> failed.accept(msg));
            }
        });
    }

    /**
     * Builds a dim overlay (sized overlayW x overlayH) with the crop dialog centered on it.
     * onCropped receives the stored {@code "custom:..."} value after the square PNG is prepared.
     */
    public static Pane create(PlayerAvatar.Upload upload, double overlayW, double overlayH,
                              Runnable onCancel, Consumer<String> onCropped) {
        BufferedImage src = upload.image();
        final double iw = src.getWidth(), ih = src.getHeight();
        final double base = Math.max(VIEW / iw, VIEW / ih);
        final double[] zoom = {1.0, 0.0, 0.0};          // zoom, pan dx, pan dy
        final double[] drag = new double[4];            // press sceneX, sceneY, start dx, start dy

        Pane dialog = new Pane();
        dialog.setId("crop-dialog");
        dialog.getStyleClass().add("panel");
        dialog.setPrefSize(DIALOG_W, DIALOG_H);
        dialog.setMinSize(DIALOG_W, DIALOG_H);
        dialog.setMaxSize(DIALOG_W, DIALOG_H);
        dialog.setStyle("-fx-background-color: rgba(30,23,17,0.985); " +
                "-fx-border-color: #8a6a2f #3a2618 #3a2618 #c9a24a; -fx-border-width: 2; " +
                "-fx-background-radius: 12; -fx-border-radius: 12; " +
                "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.75), 20, 0.25, 0, 10);");

        Label title = new Label("CROP PORTRAIT");
        title.setFont(Fx.ui(FontWeight.BOLD, 26));
        title.setTextFill(Color.web("#f1e8cc"));
        title.setLayoutX(36);
        title.setLayoutY(16);
        Label hint = mono("DRAG TO MOVE  ·  SLIDER TO ZOOM", 11, Color.web("#c9a24a"), true);
        hint.setLayoutX(38);
        hint.setLayoutY(52);

        Button x = new Button("✕");
        x.setStyle("-fx-background-color: transparent; -fx-text-fill: #f1e8cc; -fx-font-size: 24px;");
        Cursors.handButton(x);
        x.setFocusTraversable(false);
        x.setLayoutX(656);
        x.setLayoutY(6);
        x.setOnAction(e -> { App.sfx("click"); onCancel.run(); });

        Pane viewport = new Pane();
        viewport.setId("crop-viewport");
        viewport.setLayoutX((DIALOG_W - VIEW) / 2.0);
        viewport.setLayoutY(76);
        viewport.setPrefSize(VIEW, VIEW);
        viewport.setMinSize(VIEW, VIEW);
        viewport.setMaxSize(VIEW, VIEW);
        viewport.setStyle("-fx-background-color: #19120c; -fx-border-color: #c8a24a; -fx-border-width: 2; " +
                "-fx-background-radius: 6; -fx-border-radius: 6; " +
                "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.55), 10, 0.2, 0, 4);");
        Rectangle viewportClip = new Rectangle(VIEW, VIEW);
        viewportClip.setArcWidth(12); viewportClip.setArcHeight(12);
        viewport.setClip(viewportClip);
        Cursors.hand(viewport);

        ImageView photo = new ImageView(upload.fx());
        photo.setSmooth(true);
        photo.setPreserveRatio(false);
        photo.setMouseTransparent(true);
        viewport.getChildren().add(photo);

        Runnable sync = () -> {
            double s = base * zoom[0];
            double sw = iw * s, sh = ih * s;
            double maxX = Math.max(0, (sw - VIEW) / 2.0);
            double maxY = Math.max(0, (sh - VIEW) / 2.0);
            zoom[1] = Math.max(-maxX, Math.min(maxX, zoom[1]));
            zoom[2] = Math.max(-maxY, Math.min(maxY, zoom[2]));
            photo.setFitWidth(sw);
            photo.setFitHeight(sh);
            photo.setLayoutX(VIEW / 2.0 + zoom[1] - sw / 2.0);
            photo.setLayoutY(VIEW / 2.0 + zoom[2] - sh / 2.0);
        };
        sync.run();

        Slider slider = new Slider(1.0, 4.0, 1.0);
        slider.setId("crop-slider");
        slider.getStyleClass().add("crop-slider");
        slider.setLayoutX(206);
        slider.setLayoutY(432);
        slider.setPrefWidth(288);
        slider.setFocusTraversable(false);
        Cursors.hand(slider);
        slider.valueProperty().addListener((o, a, b) -> {
            zoom[0] = Math.max(1.0, Math.min(4.0, b.doubleValue()));
            sync.run();
        });

        Label minus = mono("−", 20, Color.web("#f1e8cc"), true);
        minus.setLayoutX(182);
        minus.setLayoutY(426);
        minus.setMouseTransparent(true);
        Label plus = mono("+", 20, Color.web("#f1e8cc"), true);
        plus.setLayoutX(502);
        plus.setLayoutY(426);
        plus.setMouseTransparent(true);

        viewport.setOnMousePressed(e -> {
            if (!e.isPrimaryButtonDown()) return;
            drag[0] = e.getSceneX();
            drag[1] = e.getSceneY();
            drag[2] = zoom[1];
            drag[3] = zoom[2];
            Cursors.hand(viewport);
            e.consume();
        });
        viewport.setOnMouseDragged(e -> {
            zoom[1] = drag[2] + (e.getSceneX() - drag[0]);
            zoom[2] = drag[3] + (e.getSceneY() - drag[1]);
            sync.run();
            e.consume();
        });
        viewport.setOnMouseReleased(e -> {
            Cursors.hand(viewport);
            e.consume();
        });
        viewport.setOnScroll(e -> {
            double z = zoom[0] * (e.getDeltaY() >= 0 ? 1.08 : 1.0 / 1.08);
            slider.setValue(Math.max(1.0, Math.min(4.0, z)));
            e.consume();
        });

        Label status = new Label("");
        status.setId("crop-status");
        status.setFont(Fx.ui(FontWeight.BOLD, 13));
        status.setTextFill(Color.web("#ff9b8a"));
        status.setLayoutX(36);
        status.setLayoutY(462);
        status.setPrefWidth(628);
        status.setAlignment(Pos.CENTER);

        Button cancel = Fx.compactButton("CANCEL", 15, onCancel);
        cancel.setId("crop-cancel");
        cancel.setLayoutX(150);
        cancel.setLayoutY(482);
        cancel.setPrefSize(150, 42);

        Button use = Fx.compactButton("USE THIS PHOTO", 15, () -> { });
        use.getStyleClass().add("btn-red");
        use.setId("crop-use");
        use.setLayoutX(320);
        use.setLayoutY(482);
        use.setPrefSize(230, 42);
        use.setOnAction(e -> {
            App.sfx("click");
            if (use.isDisabled()) return;
            BufferedImage cropped = renderCrop(upload, zoom[0], zoom[1], zoom[2], VIEW, PlayerAvatar.CUSTOM_SIZE);
            use.setDisable(true);
            cancel.setDisable(true);
            status.setTextFill(Color.web("#d8c89a"));
            status.setText("Preparing photo...");
            App.BG.execute(() -> {
                try {
                    String stored = PlayerAvatar.encodeCustomPng(cropped);
                    Platform.runLater(() -> onCropped.accept(stored));
                } catch (Exception ex) {
                    String msg = ex.getMessage() == null || ex.getMessage().isBlank()
                            ? "That image could not be used." : ex.getMessage();
                    Platform.runLater(() -> {
                        use.setDisable(false);
                        cancel.setDisable(false);
                        status.setTextFill(Color.web("#ff9b8a"));
                        status.setText(msg);
                    });
                }
            });
        });

        dialog.getChildren().addAll(title, hint, x, viewport, minus, slider, plus, status, cancel, use);

        StackPane overlay = new StackPane(dialog);
        overlay.setId("crop-overlay");
        overlay.setPrefSize(overlayW, overlayH);
        overlay.setMinSize(overlayW, overlayH);
        overlay.setMaxSize(overlayW, overlayH);
        overlay.setStyle("-fx-background-color: rgba(0,0,0,0.72);");
        overlay.setOnMousePressed(e -> e.consume());
        overlay.setOnMouseClicked(e -> e.consume());
        return overlay;
    }

    /** Renders the current square viewport (pan/zoom applied) into an out x out ARGB image. */
    static BufferedImage renderCrop(PlayerAvatar.Upload upload, double zoom, double dx, double dy,
                                    double viewport, int out) {
        BufferedImage src = upload.image();
        int iw = src.getWidth(), ih = src.getHeight();
        double base = Math.max(viewport / iw, viewport / ih);
        double scale = base * Math.max(1.0, Math.min(4.0, zoom));
        double sw = iw * scale, sh = ih * scale;
        double maxX = Math.max(0, (sw - viewport) / 2.0);
        double maxY = Math.max(0, (sh - viewport) / 2.0);
        double px = Math.max(-maxX, Math.min(maxX, dx));
        double py = Math.max(-maxY, Math.min(maxY, dy));
        double left = viewport / 2.0 + px - sw / 2.0;
        double top = viewport / 2.0 + py - sh / 2.0;
        double sx = -left / scale;
        double sy = -top / scale;
        double ss = viewport / scale;
        int x1 = clamp((int) Math.round(sx), 0, iw - 1);
        int y1 = clamp((int) Math.round(sy), 0, ih - 1);
        int x2 = clamp((int) Math.round(sx + ss), x1 + 1, iw);
        int y2 = clamp((int) Math.round(sy + ss), y1 + 1, ih);
        BufferedImage outImg = new BufferedImage(out, out, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = outImg.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
        g.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
        g.drawImage(src, 0, 0, out, out, x1, y1, x2, y2, null);
        g.dispose();
        return outImg;
    }

    private static int clamp(int v, int lo, int hi) {
        return v < lo ? lo : Math.min(v, hi);
    }

    private static Label mono(String text, double size, Color color, boolean bold) {
        Label l = new Label(text);
        l.setFont(Fx.ui(bold ? FontWeight.BOLD : FontWeight.NORMAL, size));
        l.setTextFill(color);
        return l;
    }
}
