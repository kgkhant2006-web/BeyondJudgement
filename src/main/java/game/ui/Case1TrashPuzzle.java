package game.ui;

import game.engine.GameState;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import javafx.geometry.Bounds;
import javafx.geometry.Point2D;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.effect.DropShadow;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.Pane;
import javafx.scene.paint.Color;

/** Case 1: drag the rubbish aside to uncover the knife. Where each piece is left is saved with the game. */
public final class Case1TrashPuzzle extends Pane {
    private static final String KEY = "trash2";

    /** name, x, y, width. Listed from the bottom of the pile to the top; together they hide the knife. */
    private static final Object[][] PIECES = {
        {"paper", 505, 375, 112},
        {"bag", 540, 355, 125},
        {"chips", 600, 325, 130},
        {"banana", 575, 385, 135},
        {"box", 655, 305, 110},
        {"cup", 665, 355, 100},
        {"can", 725, 245, 95},
        {"wrapper", 520, 385, 100},
        {"bottle", 680, 270, 125}
    };

    private final Consumer<Boolean> finish;
    private final GameState st;
    private final Runnable onChange;
    private final List<ImageView> pieces = new ArrayList<>();
    private final ImageView knife;
    private final Button close = new Button("Close");
    private boolean taken;
    private final Label note = new Label("Drag the rubbish aside to see what is underneath.");
    private boolean sent;
    private Point2D grab;

    public Case1TrashPuzzle(Consumer<Boolean> finish, GameState st, Runnable onChange) {
        this.finish = finish;
        this.st = st;
        this.onChange = onChange;
        setPrefSize(App.W, App.H);
        setMinSize(App.W, App.H);
        setMaxSize(App.W, App.H);
        setStyle("-fx-background-color: #1d1838;");

        ImageView bin = new ImageView(Fx.img("img/trashcan_overview.jpg"));
        bin.setFitWidth(App.W);
        bin.setFitHeight(App.H);
        getChildren().add(bin);

        knife = view("items/trash_knife.png", 520, 266, 276);
        Cursors.hand(knife);
        knife.setOnMouseClicked(e -> { e.consume(); takeKnife(); });
        getChildren().add(knife);

        for (Object[] p : PIECES) {
            String name = (String) p[0];
            ImageView v = view("items/trash_" + name + ".png", (int) p[1], (int) p[2], (int) p[3]);
            v.setId(name);
            makeDraggable(v);
            pieces.add(v);
        }
        restore();
        getChildren().addAll(pieces);

        note.setStyle("-fx-background-color: rgba(10,8,20,0.82); -fx-text-fill: #efe9ff; -fx-font-size: 18px;"
                + " -fx-padding: 8 18 8 18; -fx-background-radius: 4;");
        note.setLayoutX(24);
        note.setLayoutY(App.H - 60);
        note.setMouseTransparent(true);

        close.setStyle("-fx-background-color: #ede3c8; -fx-text-fill: #5c0f0f; -fx-font-size: 18px; -fx-font-weight: bold;");
        close.setPrefWidth(140);
        close.setFocusTraversable(false);
        Cursors.handButton(close);
        close.setLayoutX(App.W - 170);
        close.setLayoutY(App.H - 62);
        close.setOnAction(e -> { App.sfx("click"); done(taken); });
        getChildren().addAll(note, close);
    }

    private ImageView view(String path, double x, double y, double width) {
        Image img = Fx.img(path);
        ImageView v = new ImageView(img);
        v.setPreserveRatio(true);
        v.setFitWidth(width);
        v.setLayoutX(x);
        v.setLayoutY(y);
        v.setEffect(new DropShadow(9, 0, 4, Color.rgb(0, 0, 0, 0.6)));
        return v;
    }

    private void makeDraggable(ImageView v) {
        Cursors.hand(v);
        v.setOnMousePressed(e -> {
            Point2D at = sceneToLocal(e.getSceneX(), e.getSceneY());
            grab = at.subtract(v.getLayoutX(), v.getLayoutY());
            v.toFront();
            App.sfx("page");
            e.consume();
        });
        v.setOnMouseDragged(e -> {
            Point2D to = sceneToLocal(e.getSceneX(), e.getSceneY()).subtract(grab);
            Bounds b = v.getBoundsInLocal();
            v.setLayoutX(Math.max(0, Math.min(App.W - b.getWidth(), to.getX())));
            v.setLayoutY(Math.max(0, Math.min(App.H - b.getHeight(), to.getY())));
            e.consume();
        });
        v.setOnMouseReleased(e -> { remember(); e.consume(); });
        v.setOnMouseClicked(e -> e.consume());
    }

    /** The knife can be picked up only when very little of it is still hidden. */
    private void takeKnife() {
        if (taken) return;
        if (hiddenShare() > 0.15) {
            note.setText("Something is still covering it. Move more rubbish.");
            return;
        }
        taken = true;
        knife.setVisible(false);          // the rest of the rubbish stays in the bin
        note.setText("You picked up the knife.");
        close.setText("Continue");
        App.sfx("ding");
    }

    /** How much of the knife's own picture (not its rectangle) has rubbish lying over it. */
    private double hiddenShare() {
        int total = 0, hidden = 0;
        Image img = knife.getImage();
        for (int y = 0; y < img.getHeight(); y += 6) {
            for (int x = 0; x < img.getWidth(); x += 6) {
                if (!solid(img, x, y)) continue;
                total++;
                double scale = knife.getFitWidth() / img.getWidth();
                double px = knife.getLayoutX() + x * scale, py = knife.getLayoutY() + y * scale;
                for (ImageView v : pieces) {
                    Image over = v.getImage();
                    double s = v.getFitWidth() / over.getWidth();
                    int ox = (int) Math.floor((px - v.getLayoutX()) / s), oy = (int) Math.floor((py - v.getLayoutY()) / s);
                    if (ox >= 0 && oy >= 0 && ox < over.getWidth() && oy < over.getHeight() && solid(over, ox, oy)) {
                        hidden++;
                        break;
                    }
                }
            }
        }
        return total == 0 ? 0 : (double) hidden / total;
    }

    private static boolean solid(Image img, int x, int y) {
        return (img.getPixelReader().getArgb(x, y) >>> 24) > 40;
    }

    /** Saves every piece's place, bottom of the pile first. */
    private void remember() {
        StringBuilder s = new StringBuilder();
        for (javafx.scene.Node n : getChildren()) {
            if (n.getId() == null) continue;
            s.append(n.getId()).append(',').append(n.getLayoutX()).append(',').append(n.getLayoutY()).append(';');
        }
        st.puzzleState.put(KEY, s.toString());
        onChange.run();
    }

    private void restore() {
        String saved = st.puzzleState.get(KEY);
        if (saved == null) return;
        for (String entry : saved.split(";")) {
            String[] part = entry.split(",");
            for (ImageView v : new ArrayList<>(pieces)) {
                if (!v.getId().equals(part[0])) continue;
                v.setLayoutX(Double.parseDouble(part[1]));
                v.setLayoutY(Double.parseDouble(part[2]));
                pieces.remove(v);
                pieces.add(v);
            }
        }
    }

    private void done(boolean ok) {
        if (sent) return;
        sent = true;
        finish.accept(ok);
    }
}
