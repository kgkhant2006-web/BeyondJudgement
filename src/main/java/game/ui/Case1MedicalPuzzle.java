package game.ui;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.function.Consumer;
import game.engine.GameState;
import javafx.animation.TranslateTransition;
import javafx.geometry.Rectangle2D;
import javafx.scene.control.Button;
import javafx.scene.effect.DropShadow;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.Pane;
import javafx.scene.paint.Color;
import javafx.scene.shape.Polygon;
import javafx.scene.shape.Rectangle;
import javafx.util.Duration;

/**
 * Case 1: the medical report is torn into strips. Click one strip, then another, to swap them.
 * There is deliberately no hint about which strips are already in the right place.
 */
public final class Case1MedicalPuzzle extends Pane {
    private static final String PAPER_IMAGE = "items/medical_report_paper.png";
    /** Tear lines, as fractions of the picture's height (they run between the rows of text). */
    private static final double[] CUTS = {0, 0.137, 0.222, 0.314, 0.395, 0.466, 0.527, 0.611, 0.708, 0.829, 1};
    private static final int COUNT = CUTS.length - 1;
    private static final double PAGE_H = 620, TOP = 26, GAP = 6;
    private static final String BUTTON = "-fx-background-color: #ede3c8; -fx-text-fill: #5c0f0f; -fx-font-size: 18px;"
            + " -fx-font-weight: bold; -fx-border-color: #6e5d3e; -fx-border-width: 2; -fx-background-radius: 4;"
            + " -fx-border-radius: 4; -fx-padding: 8 22 8 22;";

    private final List<Integer> order = new ArrayList<>(List.of(6, 2, 9, 4, 0, 7, 3, 8, 1, 5));
    private final List<Pane> strips = new ArrayList<>();
    private final List<Rectangle> frames = new ArrayList<>();
    private final Consumer<Boolean> finish;
    private final Button close;
    private final GameState st;
    private final Runnable onChange;
    private double pageW;
    private int picked = -1;
    private boolean solved;
    private boolean sent;

    public Case1MedicalPuzzle(Consumer<Boolean> finish, GameState st, Runnable onChange) {
        this.finish = finish;
        this.st = st;
        this.onChange = onChange;
        restore();
        setPrefSize(App.W, App.H);
        setMinSize(App.W, App.H);
        setMaxSize(App.W, App.H);
        setStyle("-fx-background-color: rgba(24,17,10,0.93);");

        Image paper = Fx.img(PAPER_IMAGE);
        pageW = PAGE_H * paper.getWidth() / paper.getHeight();
        for (int i = 0; i < COUNT; i++) strips.add(makeStrip(paper, i));
        getChildren().addAll(strips);

        close = button("Close", () -> done(solved));
        close.setLayoutX(App.W - 190);
        close.setLayoutY(App.H - 70);
        getChildren().add(close);
        layoutStrips(false);
        solved = isSolved();
        if (solved) { layoutStrips(false); close.setText("Continue"); }
    }

    /** Brings back the order the player left last time. */
    private void restore() {
        String saved = st.puzzleState.get("medreport");
        if (saved == null) return;
        List<Integer> back = new ArrayList<>();
        for (String part : saved.split(",")) back.add(Integer.parseInt(part));
        if (back.size() != COUNT) return;
        order.clear();
        order.addAll(back);
    }

    private void remember() {
        StringBuilder s = new StringBuilder();
        for (int id : order) s.append(s.length() == 0 ? "" : ",").append(id);
        st.puzzleState.put("medreport", s.toString());
        onChange.run();
    }

    private Pane makeStrip(Image paper, int id) {
        double h = (CUTS[id + 1] - CUTS[id]) * PAGE_H;

        ImageView slice = new ImageView(paper);
        slice.setViewport(new Rectangle2D(0, CUTS[id] * paper.getHeight(),
                paper.getWidth(), (CUTS[id + 1] - CUTS[id]) * paper.getHeight()));
        slice.setFitWidth(pageW);
        slice.setFitHeight(h);
        slice.setSmooth(true);
        slice.setClip(torn(id, h));

        Rectangle frame = new Rectangle(-3, -3, pageW + 6, h + 6);
        frame.setFill(Color.TRANSPARENT);
        frame.setStroke(Color.web("#8e1b1b"));
        frame.setStrokeWidth(3);
        frame.setVisible(false);
        frame.setMouseTransparent(true);
        frames.add(frame);

        Pane strip = new Pane(slice, frame);
        strip.setPrefSize(pageW, h);
        strip.setEffect(new DropShadow(8, 0, 3, Color.rgb(0, 0, 0, 0.6)));
        Cursors.hand(strip);
        strip.setOnMouseClicked(e -> { e.consume(); click(id); });
        return strip;
    }

    /** A slightly ragged top and bottom edge, so each piece looks torn. */
    private Polygon torn(int id, double h) {
        int n = 30;
        Polygon p = new Polygon();
        for (int i = 0; i <= n; i++) p.getPoints().addAll(i * pageW / n, (double) ((i * 7 + id * 11) % 3));
        for (int i = n; i >= 0; i--) p.getPoints().addAll(i * pageW / n, h - (i * 5 + id * 7) % 3);
        return p;
    }

    private void click(int id) {
        if (solved || sent) return;
        int at = order.indexOf(id);
        if (picked < 0) {
            picked = at;
            App.sfx("page");
        } else if (picked == at) {
            picked = -1;
            App.sfx("click");
        } else {
            Collections.swap(order, picked, at);
            picked = -1;
            App.sfx("page");
            remember();
            solved = isSolved();
        }
        layoutStrips(true);
        if (solved) showSolved();
    }

    private boolean isSolved() {
        for (int i = 0; i < COUNT; i++) if (order.get(i) != i) return false;
        return true;
    }

    private void layoutStrips(boolean animate) {
        double gap = solved ? 0 : GAP;
        double y = TOP + (solved ? GAP * (COUNT - 1) / 2 : 0);
        double x = (App.W - pageW) / 2;
        for (int slot = 0; slot < COUNT; slot++) {
            int id = order.get(slot);
            Pane strip = strips.get(id);
            boolean selected = picked == slot;
            double from = strip.getLayoutY() + strip.getTranslateY();
            strip.setLayoutX(x + (selected ? 18 : 0));
            strip.setLayoutY(y);
            strip.setTranslateY(0);
            if (animate && Math.abs(from - y) > 1) {
                strip.setTranslateY(from - y);
                TranslateTransition move = new TranslateTransition(Duration.millis(180), strip);
                move.setToY(0);
                move.play();
            }
            frames.get(id).setVisible(selected);
            if (solved) strip.setEffect(null);
            y += (CUTS[id + 1] - CUTS[id]) * PAGE_H + gap;
        }
    }

    private void showSolved() {
        App.sfx("ding");
        close.setText("Continue");
    }

    private Button button(String text, Runnable action) {
        Button b = new Button(text);
        b.setStyle(BUTTON);
        b.setPrefWidth(150);
        b.setFocusTraversable(false);
        Cursors.handButton(b);
        b.setOnAction(e -> { App.sfx("click"); action.run(); });
        return b;
    }

    private void done(boolean ok) {
        if (sent) return;
        sent = true;
        finish.accept(ok);
    }
}
