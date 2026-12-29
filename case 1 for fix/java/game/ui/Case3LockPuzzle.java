package game.ui;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import javafx.animation.Interpolator;
import javafx.animation.KeyFrame;
import javafx.animation.KeyValue;
import javafx.animation.PauseTransition;
import javafx.animation.Timeline;
import javafx.application.Platform;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.effect.BlurType;
import javafx.scene.effect.DropShadow;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.Pane;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;
import javafx.util.Duration;

/**
 * Case 3: the 4-digit drawer lock on Ma Aye's desk. Code = the fire year (1998) read backwards.
 * Styled as a monochrome pixel close-up: a physical drawer latch, mechanical digit wheels, and
 * pixel feedback. Mouse, wheel, and keyboard all work.
 */
public final class Case3LockPuzzle extends Pane {
    private static final String CODE = "8991";
    private static final double[] WHEEL_X = {630, 729, 828, 927};
    private static final double WHEEL_Y = 196;

    private final int[] digits = new int[4];
    private final Label[] prevLabels = new Label[4];
    private final Label[] curLabels = new Label[4];
    private final Label[] nextLabels = new Label[4];
    private final Rectangle[] windowFrames = new Rectangle[4];
    private final Pane[] wheelColumns = new Pane[4];
    private int active = 0;
    private int attempts = 0;
    private boolean done = false;
    private boolean sent = false;

    private final Pane content = new Pane();
    private Pane drawerFront;
    private final Label status;
    private final Label attemptsLabel;
    private Button openBtn;
    private Button closeBtn;
    private Timeline shake;
    private final Consumer<Boolean> finish;

    public Case3LockPuzzle(Consumer<Boolean> finish) {
        this.finish = finish;
        setPrefSize(App.W, App.H);
        setMinSize(App.W, App.H);
        setMaxSize(App.W, App.H);
        setStyle("-fx-background-color: #050505;");

        Case3PixelUi.backdrop(this);
        content.setPrefSize(App.W, App.H);
        content.setPickOnBounds(false);
        content.getChildren().add(PixelTheme.panel(222, 62, 836, 596));
        getChildren().add(content);

        Label tag = Case3PixelUi.label(tr("အခန်း (၂) // အံဆွဲ", "STAFF ROOM // DRAWER", "2号室 // 引き出し"), 20, Color.BLACK);
        tag.setStyle("-fx-background-color:#f2f2f2; -fx-padding: 3 10 3 10;");
        tag.setLayoutX(255);
        tag.setLayoutY(86);
        content.getChildren().add(tag);

        Pane art = buildDrawerArt();
        art.setLayoutX(265);
        art.setLayoutY(146);
        content.getChildren().add(art);

        boolean en = "en".equals(Case3PixelUi.lang());
        boolean my = "my".equals(Case3PixelUi.lang());
        Pane note = buildClueNote(en, my);
        note.setLayoutX(257);
        note.setLayoutY(my ? 416 : 420);
        content.getChildren().add(note);

        Label flavor = Case3PixelUi.label(
                tr("သော့မရှိ။ ဂဏန်း ၄ လုံးသာ။", "NO KEY. JUST FOUR DIGITS.", "鍵はない。4桁の数字だけ。"),
                en ? 20 : 15, Case3PixelUi.FAINT);
        flavor.setPrefWidth(340);
        flavor.setAlignment(Pos.CENTER);
        flavor.setLayoutX(255);
        flavor.setLayoutY(570);
        content.getChildren().add(flavor);

        // Right column: title, wheels, actions, feedback.
        Label title = Case3PixelUi.label(tr("အံဆွဲသော့", "DRAWER LOCK", "引き出しの錠"), en ? 46 : 34, Case3PixelUi.WHITE);
        title.setLayoutX(620);
        title.setLayoutY(80);
        content.getChildren().add(title);

        Label subtitle = Case3PixelUi.label(
                tr("ဂဏန်း ၄ လုံးပါ သော့ပေါင်း", "4-DIGIT COMBINATION", "4桁の組み合わせ"),
                en ? 19 : 15, Case3PixelUi.DIM);
        subtitle.setLayoutX(622);
        subtitle.setLayoutY(142);
        content.getChildren().add(subtitle);

        Rectangle rule = Case3PixelUi.rect(620, 172, 404, 3, Case3PixelUi.WHITE);
        content.getChildren().add(rule);

        for (int k = 0; k < 4; k++) {
            Pane col = buildWheel(k);
            col.setLayoutX(WHEEL_X[k]);
            col.setLayoutY(WHEEL_Y);
            wheelColumns[k] = col;
            content.getChildren().add(col);
        }

        openBtn = Case3PixelUi.button(tr("ဖွင့်မယ်", "OPEN", "開ける"), true, en ? 28 : 22, this::submit);
        openBtn.setLayoutX(641);
        openBtn.setLayoutY(428);
        openBtn.setPrefSize(170, 50);
        content.getChildren().add(openBtn);

        closeBtn = Case3PixelUi.button(tr("ပိတ်", "CLOSE", "閉じる"), false, en ? 28 : 22, this::close);
        closeBtn.setLayoutX(833);
        closeBtn.setLayoutY(428);
        closeBtn.setPrefSize(170, 50);
        content.getChildren().add(closeBtn);

        Label hint = Case3PixelUi.label(
                tr("မြှား / စခရိုလ် / 0-9 ရိုက်ပါ — ENTER ဖွင့်ရန်",
                        "CLICK ARROWS · SCROLL · TYPE 0-9 — ENTER TO OPEN",
                        "矢印・スクロール・0-9入力 — Enterで開く"),
                en ? 18 : 13, Case3PixelUi.FAINT);
        hint.setWrapText(true);
        hint.setPrefWidth(404);
        hint.setMaxWidth(404);
        hint.setAlignment(Pos.CENTER);
        hint.setTextAlignment(javafx.scene.text.TextAlignment.CENTER);
        hint.setLayoutX(620);
        hint.setLayoutY(494);
        content.getChildren().add(hint);

        status = Case3PixelUi.label(tr("အံဆွဲက သော့ခတ်ထားတယ်။", "The drawer is locked.", "引き出しは施錠されている。"),
                en ? 25 : 20, Case3PixelUi.DIM);
        status.setPrefWidth(404);
        status.setAlignment(Pos.CENTER);
        status.setLayoutX(620);
        status.setLayoutY(538);
        content.getChildren().add(status);

        attemptsLabel = Case3PixelUi.label(attemptsText(0), en ? 19 : 15, Case3PixelUi.FAINT);
        attemptsLabel.setPrefWidth(404);
        attemptsLabel.setAlignment(Pos.CENTER);
        attemptsLabel.setLayoutX(620);
        attemptsLabel.setLayoutY(594);
        content.getChildren().add(attemptsLabel);

        refreshAllWheels();
        setActive(0);
        installKeyboard();
    }

    private Pane buildDrawerArt() {
        Pane art = new Pane();
        art.setPrefSize(320, 236);
        art.setMinSize(320, 236);
        art.setMaxSize(320, 236);

        // Cabinet carcass and the dark cavity behind the drawer.
        art.getChildren().add(Case3PixelUi.framed(2, 2, 316, 192, Color.web("#0e0e0e"), Case3PixelUi.WHITE, 4));
        art.getChildren().add(Case3PixelUi.framed(11, 11, 298, 174, Color.web("#040404"), Color.web("#3a3a3a"), 2));

        // Feet.
        art.getChildren().add(Case3PixelUi.framed(36, 192, 26, 22, Color.web("#171717"), Case3PixelUi.WHITE, 3));
        art.getChildren().add(Case3PixelUi.framed(258, 192, 26, 22, Color.web("#171717"), Case3PixelUi.WHITE, 3));

        // Papers and a key waiting inside — revealed when the drawer slides open.
        art.getChildren().add(Case3PixelUi.rect(34, 23, 150, 8, Case3PixelUi.WHITE));
        art.getChildren().add(Case3PixelUi.rect(28, 35, 112, 6, Case3PixelUi.WHITE));
        art.getChildren().add(Case3PixelUi.framed(196, 19, 16, 16, Color.BLACK, Case3PixelUi.WHITE, 3));
        art.getChildren().add(Case3PixelUi.rect(212, 24, 40, 6, Case3PixelUi.WHITE));
        art.getChildren().add(Case3PixelUi.rect(240, 30, 5, 8, Case3PixelUi.WHITE));
        art.getChildren().add(Case3PixelUi.rect(231, 30, 5, 8, Case3PixelUi.WHITE));

        Pane front = new Pane();
        front.setId("drawerFront");
        front.setPrefSize(300, 172);
        front.setLayoutX(10);
        front.setLayoutY(14);
        front.setEffect(new DropShadow(BlurType.ONE_PASS_BOX, Color.rgb(0, 0, 0, 0.8), 0, 0, 5, 6));

        front.getChildren().add(Case3PixelUi.framed(2, 2, 296, 168, Color.web("#1d1d1d"), Case3PixelUi.WHITE, 4));
        front.getChildren().add(Case3PixelUi.framed(13, 13, 274, 146, Color.TRANSPARENT, Color.web("#5e5e5e"), 2));
        // Wood grain.
        front.getChildren().add(Case3PixelUi.rect(28, 30, 52, 3, Color.web("#3d3d3d")));
        front.getChildren().add(Case3PixelUi.rect(220, 30, 52, 3, Color.web("#3d3d3d")));
        front.getChildren().add(Case3PixelUi.rect(29, 136, 62, 3, Color.web("#3d3d3d")));
        front.getChildren().add(Case3PixelUi.rect(209, 136, 62, 3, Color.web("#3d3d3d")));
        // Handle.
        front.getChildren().add(Case3PixelUi.rect(104, 28, 10, 30, Case3PixelUi.WHITE));
        front.getChildren().add(Case3PixelUi.rect(186, 28, 10, 30, Case3PixelUi.WHITE));
        front.getChildren().add(Case3PixelUi.rect(100, 38, 100, 11, Case3PixelUi.WHITE));
        front.getChildren().add(Case3PixelUi.rect(116, 41, 68, 5, Color.web("#1d1d1d")));
        // Padlock icon on the lock plate.
        front.getChildren().add(Case3PixelUi.framed(122, 78, 56, 60, Color.web("#070707"), Case3PixelUi.WHITE, 3));
        front.getChildren().add(Case3PixelUi.rect(138, 90, 5, 12, Case3PixelUi.WHITE));
        front.getChildren().add(Case3PixelUi.rect(143, 86, 14, 5, Case3PixelUi.WHITE));
        front.getChildren().add(Case3PixelUi.rect(157, 90, 5, 12, Case3PixelUi.WHITE));
        front.getChildren().add(Case3PixelUi.rect(132, 99, 36, 27, Case3PixelUi.WHITE));
        front.getChildren().add(Case3PixelUi.rect(148, 105, 4, 8, Color.web("#070707")));
        front.getChildren().add(Case3PixelUi.rect(145, 111, 10, 7, Color.web("#070707")));
        art.getChildren().add(front);
        drawerFront = front;
        return art;
    }

    private Pane buildClueNote(boolean en, boolean my) {
        double h = en ? 104 : my ? 112 : 104;
        Pane note = new Pane();
        note.setPrefSize(332, h);
        note.setMinSize(332, h);
        note.setMaxSize(332, h);
        note.setRotate(-1.4);
        note.getChildren().add(Case3PixelUi.rect(7, 7, 332, h, Color.rgb(0, 0, 0, 0.78)));
        Rectangle paper = Case3PixelUi.rect(0, 0, 332, h, Color.web("#ece9dd"));
        paper.setStroke(Case3PixelUi.INK);
        paper.setStrokeWidth(2);
        note.getChildren().add(paper);
        note.getChildren().add(Case3PixelUi.rect(0, 0, 8, h, Case3PixelUi.INK));
        Label lead = Case3PixelUi.label(tr("ပြက္ခဒိန် မှတ်စု", "CALENDAR NOTE", "暦のメモ"), en ? 18 : 15, Color.web("#555555"));
        lead.setLayoutX(20);
        lead.setLayoutY(en ? 7 : 2);
        note.getChildren().add(lead);
        Label txt = Case3PixelUi.wrapLabel(
                tr("“သော့ = မီးနှစ်၊ နောက်ပြန်ဖတ်”", "\"Lock = the year of the fire, read it backwards.\"", "「錠＝火事の年、逆から読む」"),
                en ? 20 : 14, Case3PixelUi.INK, 296);
        txt.setLayoutX(20);
        txt.setLayoutY(en ? 30 : my ? 40 : 31);
        note.getChildren().add(txt);
        return note;
    }

    private Pane buildWheel(int k) {
        Pane col = new Pane();
        col.setPrefSize(86, 196);
        col.setMinSize(86, 196);
        col.setMaxSize(86, 196);

        Pane up = arrowButton(true, k);
        up.setLayoutX(0);
        up.setLayoutY(0);
        col.getChildren().add(up);

        Pane window = new Pane();
        window.setPrefSize(86, 108);
        window.setMinSize(86, 108);
        window.setMaxSize(86, 108);
        window.setLayoutX(0);
        window.setLayoutY(44);
        Cursors.hand(window);

        Rectangle frame = Case3PixelUi.framed(2, 2, 82, 104, Color.web("#050505"), Case3PixelUi.FAINT, 3);
        windowFrames[k] = frame;
        window.getChildren().add(frame);
        // Mechanical wheel notches and guide ticks.
        window.getChildren().add(Case3PixelUi.rect(6, 31, 7, 2, Color.web("#3d3d3d")));
        window.getChildren().add(Case3PixelUi.rect(73, 31, 7, 2, Color.web("#3d3d3d")));
        window.getChildren().add(Case3PixelUi.rect(6, 77, 7, 2, Color.web("#3d3d3d")));
        window.getChildren().add(Case3PixelUi.rect(73, 77, 7, 2, Color.web("#3d3d3d")));
        window.getChildren().add(Case3PixelUi.rect(0, 51, 4, 6, Case3PixelUi.WHITE));
        window.getChildren().add(Case3PixelUi.rect(82, 51, 4, 6, Case3PixelUi.WHITE));

        prevLabels[k] = Case3PixelUi.label("0", 19, Case3PixelUi.FAINT);
        nextLabels[k] = Case3PixelUi.label("0", 19, Case3PixelUi.FAINT);
        curLabels[k] = Case3PixelUi.label("0", 60, Case3PixelUi.WHITE);
        for (Label l : new Label[]{prevLabels[k], curLabels[k], nextLabels[k]}) {
            l.setFont(Case3PixelUi.numberFont(l == curLabels[k] ? 60 : 19));
            l.setPrefWidth(86);
            l.setMinWidth(86);
            l.setMaxWidth(86);
            l.setAlignment(Pos.CENTER);
            l.setMouseTransparent(true);
        }
        prevLabels[k].setLayoutX(0);
        prevLabels[k].setLayoutY(1);
        curLabels[k].setLayoutX(0);
        curLabels[k].setLayoutY(20);
        nextLabels[k].setLayoutX(0);
        nextLabels[k].setLayoutY(83);
        window.getChildren().addAll(prevLabels[k], curLabels[k], nextLabels[k]);

        window.setOnMouseClicked(e -> {
            if (done) return;
            setActive(k);
            App.sfx("click");
        });
        col.getChildren().add(window);

        Pane down = arrowButton(false, k);
        down.setLayoutX(0);
        down.setLayoutY(158);
        col.getChildren().add(down);

        col.setOnScroll(e -> {
            if (done) return;
            adjust(k, e.getDeltaY() > 0 ? 1 : -1);
            e.consume();
        });
        return col;
    }

    private Pane arrowButton(boolean up, int k) {
        Pane p = new Pane();
        p.setPrefSize(86, 38);
        p.setMinSize(86, 38);
        p.setMaxSize(86, 38);
        Cursors.hand(p);
        Rectangle bg = Case3PixelUi.framed(1.5, 1.5, 83, 35, Color.BLACK, Color.web("#9a9a9a"), 3);
        p.getChildren().add(bg);
        int[] widths = up ? new int[]{8, 16, 24, 32} : new int[]{32, 24, 16, 8};
        List<Rectangle> parts = new ArrayList<>();
        for (int i = 0; i < widths.length; i++) {
            double w = widths[i], h = 4;
            Rectangle r = Case3PixelUi.rect((86 - w) / 2.0, 11 + i * 4, w, h, Case3PixelUi.WHITE);
            parts.add(r);
            p.getChildren().add(r);
        }
        p.setOnMouseEntered(e -> {
            if (done) return;
            bg.setFill(Case3PixelUi.WHITE);
            bg.setStroke(Case3PixelUi.WHITE);
            for (Rectangle r : parts) r.setFill(Color.BLACK);
        });
        p.setOnMouseExited(e -> {
            bg.setFill(Color.BLACK);
            bg.setStroke(Color.web("#9a9a9a"));
            for (Rectangle r : parts) r.setFill(Case3PixelUi.WHITE);
        });
        p.setOnMouseClicked(e -> {
            if (done) return;
            adjust(k, up ? 1 : -1);
            e.consume();
        });
        return p;
    }

    private void installKeyboard() {
        setFocusTraversable(true);
        addEventFilter(MouseEvent.MOUSE_PRESSED, e -> requestFocus());
        sceneProperty().addListener((obs, oldScene, newScene) -> {
            if (newScene != null) Platform.runLater(() -> {
                if (getScene() == newScene) requestFocus();
            });
        });
        addEventHandler(KeyEvent.KEY_PRESSED, e -> {
            if (done) return;
            String text = e.getText();
            if (text != null && text.length() == 1 && text.charAt(0) >= '0' && text.charAt(0) <= '9') {
                setActive(active);
                digits[active] = text.charAt(0) - '0';
                refreshWheel(active);
                clearStatus();
                App.sfx("click");
                active = Math.min(3, active + 1);
                setActive(active);
                e.consume();
                return;
            }
            KeyCode code = e.getCode();
            if (code == KeyCode.UP) {
                adjust(active, 1);
                e.consume();
            } else if (code == KeyCode.DOWN) {
                adjust(active, -1);
                e.consume();
            } else if (code == KeyCode.LEFT) {
                setActive(Math.max(0, active - 1));
                App.sfx("click");
                e.consume();
            } else if (code == KeyCode.RIGHT) {
                setActive(Math.min(3, active + 1));
                App.sfx("click");
                e.consume();
            } else if (code == KeyCode.ENTER) {
                submit();
                e.consume();
            }
        });
    }

    private void setActive(int k) {
        active = Math.max(0, Math.min(3, k));
        for (int i = 0; i < 4; i++) {
            boolean on = i == active;
            windowFrames[i].setStroke(on ? Case3PixelUi.WHITE : Color.web("#666666"));
            windowFrames[i].setStrokeWidth(on ? 4 : 3);
            Color side = on ? Color.web("#a8a8a8") : Case3PixelUi.FAINT;
            prevLabels[i].setTextFill(side);
            nextLabels[i].setTextFill(side);
        }
    }

    private void adjust(int k, int delta) {
        if (done) return;
        setActive(k);
        digits[k] = (digits[k] + delta + 10) % 10;
        refreshWheel(k);
        clearStatus();
        App.sfx("click");
    }

    private void refreshWheel(int k) {
        prevLabels[k].setText(String.valueOf((digits[k] + 9) % 10));
        curLabels[k].setText(String.valueOf(digits[k]));
        nextLabels[k].setText(String.valueOf((digits[k] + 1) % 10));
    }

    private void refreshAllWheels() {
        for (int k = 0; k < 4; k++) refreshWheel(k);
    }

    private void clearStatus() {
        if (done) return;
        status.setText(tr("အံဆွဲက သော့ခတ်ထားတယ်။", "The drawer is locked.", "引き出しは施錠されている。"));
        status.setTextFill(Case3PixelUi.DIM);
    }

    private String attemptsText(int n) {
        return tr("အကြိမ်: " + n, "ATTEMPTS: " + n, "試行: " + n);
    }

    private void submit() {
        if (done) return;
        String got = "" + digits[0] + digits[1] + digits[2] + digits[3];
        if (CODE.equals(got)) success();
        else fail();
    }

    private void fail() {
        attempts++;
        attemptsLabel.setText(attemptsText(attempts));
        status.setText(tr("မပွင့်ဘူး...", "It does not move...", "開かない…"));
        status.setTextFill(Case3PixelUi.WHITE);
        App.sfx("error");
        if (shake != null) shake.stop();
        shake = new Timeline(
                new KeyFrame(Duration.ZERO, new KeyValue(content.translateXProperty(), 0)),
                new KeyFrame(Duration.millis(55), new KeyValue(content.translateXProperty(), -9)),
                new KeyFrame(Duration.millis(115), new KeyValue(content.translateXProperty(), 8)),
                new KeyFrame(Duration.millis(175), new KeyValue(content.translateXProperty(), -5)),
                new KeyFrame(Duration.millis(230), new KeyValue(content.translateXProperty(), 4)),
                new KeyFrame(Duration.millis(280), new KeyValue(content.translateXProperty(), 0)));
        shake.playFromStart();
    }

    private void success() {
        done = true;
        status.setText(tr("ကလစ်ခနဲ... အံဆွဲပွင့်သွားတယ်။", "Click. The drawer opens.", "カチリ。引き出しが開く。"));
        status.setTextFill(Case3PixelUi.WHITE);
        openBtn.setDisable(true);
        closeBtn.setDisable(true);
        App.sfx("ding");
        Timeline open = new Timeline(
                new KeyFrame(Duration.millis(520), new KeyValue(drawerFront.translateYProperty(), 32, Interpolator.EASE_OUT)));
        open.play();
        PauseTransition wait = new PauseTransition(Duration.millis(1050));
        wait.setOnFinished(e -> {
            // The overlay may have been closed while the drawer animation played.
            if (getParent() != null) finish.accept(true);
        });
        wait.play();
    }

    private void close() {
        if (done || sent) return;
        sent = true;
        finish.accept(false);
    }

    static String tr(String my, String en, String ja) {
        return Case3PixelUi.tr(my, en, ja);
    }
}
