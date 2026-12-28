package game.ui;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.function.Consumer;
import javafx.animation.Interpolator;
import javafx.animation.KeyFrame;
import javafx.animation.KeyValue;
import javafx.animation.Timeline;
import javafx.geometry.Pos;
import javafx.geometry.Rectangle2D;
import javafx.scene.Group;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.effect.BlurType;
import javafx.scene.effect.DropShadow;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Pane;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.Polygon;
import javafx.scene.shape.Rectangle;
import javafx.scene.text.TextAlignment;
import javafx.util.Duration;

/**
 * Case 3: put the six torn strips of Ma Aye's ledger page back in order. Click a strip to lift it,
 * then click another strip to swap their places. Styled as a black-and-white pixel evidence board.
 */
public final class Case3LedgerPuzzle extends Pane {
    private static final String[][] LINES = {
        {"ကျောင်းရန်ပုံငွေ စာရင်း — ဝှက်ထားသော မိတ္တူ", "SCHOOL FUND LEDGER - hidden copy", "学校基金台帳 — 隠し控え"},
        {"မီးဘေးပြင်ဆင်ရေးအတွက် ငွေရရှိ", "Money received to repair the fire damage", "火災修繕費を受領"},
        {"ပြင်ဆင်မှု လုံးဝ မလုပ်ခဲ့ပါ", "No repair work was ever done", "修繕は一切行われず"},
        {"ငွေကို A. ထံ လွှဲပြောင်း", "The money was moved to \"A.\"", "金は「A」へ移動"},
        {"စာရွက်အစစ်များကို အခန်း (၀) တွင် ထား", "The true papers are kept in Room 0", "本物の書類はゼロ号室に保管"},
        {"စစ်ဆေးရေးအဖွဲ့ မနက်ဖြန် ရောက်မည် — ဒီည မီးရှို့ရန်", "Auditors come tomorrow - burn them tonight", "明日監査が来る。今夜燃やすこと"}
    };
    private static final double BOARD_X = 348, BOARD_Y = 84, BOARD_W = 896, BOARD_H = 580;
    private static final double STRIP_W = 796, STRIP_H = 76;
    private static final double STRIP_X = BOARD_X + (BOARD_W - STRIP_W) / 2.0;
    private static final double GAP = 7;
    private static final double[] TILT = {-0.26, 0.20, -0.16, 0.28, -0.22, 0.15};

    /** Written straight onto the paper: no box or highlight behind the words. */
    private static final String TEXT_STYLE = "-fx-background-color: transparent; -fx-text-fill: #141414;"
            + " -fx-padding: 0; -fx-border-color: transparent;";

    private final List<Integer> order = new ArrayList<>(List.of(3, 0, 5, 2, 4, 1));
    private final List<Strip> strips = new ArrayList<>();
    private final List<StackPane> pips = new ArrayList<>();
    private final List<Label> pipLabels = new ArrayList<>();
    private final Pane page = new Pane();
    private Label statusLabel;
    private Label countLabel;
    private Button readBtn;
    private Button closeBtn;
    private final StackPane[] stepBadges = new StackPane[2];
    private final Label[] stepNums = new Label[2];
    private final Label[] stepTitles = new Label[2];
    private final Label[] stepDescs = new Label[2];

    private int picked = -1;
    private boolean solved;
    private boolean sent;
    private final Consumer<Boolean> finish;
    private Timeline swapAnim;

    private static final class Strip {
        final int id;
        final Pane node;
        final Label text;
        final Rectangle hoverFrame;
        final Rectangle pickFrame;
        boolean hovered;

        Strip(int id, Pane node, Label text, Rectangle hoverFrame, Rectangle pickFrame) {
            this.id = id;
            this.node = node;
            this.text = text;
            this.hoverFrame = hoverFrame;
            this.pickFrame = pickFrame;
        }
    }

    public Case3LedgerPuzzle(Consumer<Boolean> finish) {
        this.finish = finish;
        setPrefSize(App.W, App.H);
        setMinSize(App.W, App.H);
        setMaxSize(App.W, App.H);
        setStyle("-fx-background-color: #050505;");

        Case3PixelUi.backdrop(this);
        getChildren().add(PixelTheme.panel(34, 84, 286, 580));
        getChildren().add(PixelTheme.panel(BOARD_X, BOARD_Y, BOARD_W, BOARD_H));
        buildSidePanel();
        buildBoard();
        draw();
        updatePanel();
    }

    private void buildSidePanel() {
        boolean en = "en".equals(Case3PixelUi.lang());
        VBox side = new VBox(7);
        side.setLayoutX(54);
        side.setLayoutY(98);
        side.setPrefWidth(242);
        side.setMaxWidth(242);
        side.setPrefHeight(552);
        side.setMinHeight(552);

        Label tag = Case3PixelUi.label(
                tr("အခန်း (၂) // အထောက်အထား", "STAFF ROOM // EVIDENCE", "2号室 // 証拠"),
                en ? 19 : 15, Color.BLACK);
        tag.setStyle("-fx-background-color:#f2f2f2; -fx-text-fill:#000000; -fx-padding: 3 10 3 10;");
        tag.setMaxWidth(Region.USE_PREF_SIZE);

        Label title = Case3PixelUi.wrapLabel(
                tr("စုတ်နေတဲ့ စာရင်းစာရွက်", "THE TORN PAGE", "破れた台帳"),
                en ? 40 : 26, Case3PixelUi.WHITE, 242);
        title.setLineSpacing(-4);

        Label subtitle = Case3PixelUi.wrapLabel(
                tr("မအေး၏ ဝှက်ထားသော စာရင်း", "MA AYE'S HIDDEN LEDGER", "マ・アエの隠し台帳"),
                en ? 19 : 14, Color.web("#bdbdbd"), 242);

        int descSize = en ? 18 : 13;
        HBox step1 = makeStep(0, 1,
                tr("စာရွက်အပိုင်း ရွေးပါ", "PICK UP A STRIP", "紙片を選ぶ"),
                tr("စာရွက်တစ်ခုကို နှိပ်ပါ။", "Click one torn strip.", "破れた紙片を1つクリック。"),
                en, descSize);
        HBox step2 = makeStep(1, 2,
                tr("နေရာလဲလှယ်ပါ", "MAKE THE SWAP", "入れ替える"),
                tr("အခြားတစ်ခုကို နှိပ်ပါ။", "Click a second strip to trade places.", "もう1つクリックで入れ替え。"),
                en, descSize);

        Label progressHead = Case3PixelUi.label(tr("နေရာမှန်", "IN PLACE", "正しい位置"), en ? 20 : 14, Case3PixelUi.WHITE);
        countLabel = Case3PixelUi.label("0 / 6", en ? 22 : 17, Case3PixelUi.WHITE);
        countLabel.setFont(Case3PixelUi.numberFont(en ? 22 : 17));
        Region push = new Region();
        HBox.setHgrow(push, Priority.ALWAYS);
        HBox progressRow = new HBox(progressHead, push, countLabel);
        progressRow.setAlignment(Pos.CENTER_LEFT);
        progressRow.setPrefWidth(242);

        HBox pipRow = new HBox(5);
        pipRow.setAlignment(Pos.CENTER_LEFT);
        for (int i = 0; i < LINES.length; i++) {
            StackPane pip = new StackPane();
            pip.setPrefSize(36, 27);
            pip.setMinSize(36, 27);
            pip.setMaxSize(36, 27);
            Label num = new Label(String.valueOf(i + 1));
            num.setFont(Case3PixelUi.numberFont(18));
            pip.getChildren().add(num);
            pipLabels.add(num);
            pips.add(pip);
            pipRow.getChildren().add(pip);
        }

        statusLabel = Case3PixelUi.wrapLabel("", en ? 19 : 14, Color.web("#bdbdbd"), 242);
        statusLabel.setTextAlignment(TextAlignment.LEFT);
        statusLabel.setPrefHeight(54);
        statusLabel.setMinHeight(54);

        Region spacer = new Region();
        VBox.setVgrow(spacer, Priority.ALWAYS);

        int btnSize = en ? 26 : 17;
        closeBtn = Case3PixelUi.button(tr("ပိတ်", "CLOSE", "閉じる"), false, btnSize, () -> { if (!solved) finishOnce(false); });
        closeBtn.setPrefSize(242, 46);
        closeBtn.setMaxWidth(242);
        readBtn = Case3PixelUi.button(tr("ဖတ်ပြီးပြီ", "I HAVE READ IT", "読んだ"), true, btnSize, () -> finishOnce(true));
        readBtn.setPrefSize(242, 46);
        readBtn.setMaxWidth(242);

        side.getChildren().addAll(tag, title, subtitle, Case3PixelUi.rule(242), step1, step2,
                Case3PixelUi.rule(242), progressRow, pipRow, statusLabel, spacer, closeBtn, readBtn);
        getChildren().add(side);
    }

    private HBox makeStep(int idx, int num, String titleText, String descText, boolean en, int descSize) {
        StackPane badge = new StackPane();
        badge.setPrefSize(32, 32);
        badge.setMinSize(32, 32);
        badge.setMaxSize(32, 32);
        Label number = new Label(String.valueOf(num));
        number.setFont(Case3PixelUi.numberFont(22));
        badge.getChildren().add(number);
        stepBadges[idx] = badge;
        stepNums[idx] = number;

        Label title = Case3PixelUi.label(titleText, en ? 23 : 16, Case3PixelUi.DIM);
        Label desc = Case3PixelUi.wrapLabel(descText, descSize, Case3PixelUi.FAINT, 198);
        stepTitles[idx] = title;
        stepDescs[idx] = desc;

        VBox words = new VBox(0, title, desc);
        words.setMaxWidth(198);
        words.setPrefWidth(198);
        HBox row = new HBox(10, badge, words);
        row.setAlignment(Pos.TOP_LEFT);
        return row;
    }

    private void buildBoard() {
        for (int i = 0; i < LINES.length; i++) {
            strips.add(makeStrip(i));
            page.getChildren().add(strips.get(i).node);
        }
        page.setLayoutX(STRIP_X);
        page.setPickOnBounds(false);
        getChildren().add(page);
    }

    private Strip makeStrip(int id) {
        Pane node = new Pane();
        node.setPrefSize(STRIP_W, STRIP_H);
        node.setMinSize(STRIP_W, STRIP_H);
        node.setMaxSize(STRIP_W, STRIP_H);
        node.setPickOnBounds(true);
        Cursors.hand(node);
        node.setEffect(new DropShadow(BlurType.ONE_PASS_BOX, Color.rgb(0, 0, 0, 0.82), 0, 0, 4, 5));

        Polygon silhouette = tornShape(id);
        silhouette.setFill(Case3PixelUi.PAPER);
        silhouette.setSmooth(false);
        node.getChildren().add(silhouette);

        Image ledger = Fx.img("img/c3_ledger.jpg");
        if (ledger != null) {
            ImageView slice = new ImageView(ledger);
            double iw = ledger.getWidth(), ih = ledger.getHeight();
            slice.setViewport(new Rectangle2D(0, ih * id / LINES.length, iw, ih / LINES.length));
            slice.setFitWidth(STRIP_W);
            slice.setFitHeight(STRIP_H);
            slice.setOpacity(0.50);
            Rectangle wash = Case3PixelUi.rect(0, 0, STRIP_W, STRIP_H, Color.rgb(241, 239, 231, 0.55));
            Group art = new Group(slice, wash);
            art.setClip(tornShape(id));
            art.setMouseTransparent(true);
            node.getChildren().add(art);
        }

        Label text = new Label(tr(LINES[id][0], LINES[id][1], LINES[id][2]));
        text.setFont(Case3PixelUi.ledgerFont(id == 0));
        text.setTextFill(Case3PixelUi.INK);
        text.setStyle(TEXT_STYLE);
        text.setMouseTransparent(true);
        StackPane holder = new StackPane(text);
        holder.setPrefSize(STRIP_W, STRIP_H);
        holder.setLayoutX(0);
        holder.setLayoutY(0);
        holder.setPickOnBounds(false);
        holder.setMouseTransparent(true);
        node.getChildren().add(holder);

        Rectangle hoverFrame = Case3PixelUi.framed(-3, -3, STRIP_W + 6, STRIP_H + 6,
                Color.TRANSPARENT, Case3PixelUi.WHITE, 2);
        hoverFrame.setVisible(false);
        hoverFrame.setMouseTransparent(true);
        Rectangle pickFrame = Case3PixelUi.framed(-5, -5, STRIP_W + 10, STRIP_H + 10,
                Color.TRANSPARENT, Case3PixelUi.WHITE, 3);
        pickFrame.setVisible(false);
        pickFrame.setMouseTransparent(true);
        node.getChildren().addAll(hoverFrame, pickFrame);

        Strip s = new Strip(id, node, text, hoverFrame, pickFrame);
        node.setOnMouseEntered(e -> {
            s.hovered = true;
            refreshStripStyle(s);
        });
        node.setOnMouseExited(e -> {
            s.hovered = false;
            refreshStripStyle(s);
        });
        node.setOnMouseClicked(e -> click(id));
        return s;
    }

    private static Polygon tornShape(int id) {
        int n = 44;
        double step = STRIP_W / n;
        double[] pts = new double[4 * (n + 1)];
        int p = 0;
        for (int i = 0; i <= n; i++) {
            pts[p++] = i * step;
            pts[p++] = 1.0 + ((i * 7 + id * 11) % 4);
        }
        for (int i = n; i >= 0; i--) {
            pts[p++] = i * step;
            pts[p++] = STRIP_H - 1.0 - ((i * 5 + id * 7) % 4);
        }
        Polygon poly = new Polygon(pts);
        poly.setSmooth(false);
        return poly;
    }

    private void click(int id) {
        if (solved || sent) return;
        int at = order.indexOf(id);
        if (at < 0) return;
        if (picked < 0) {
            picked = at;
            App.sfx("page");
            draw();
            updatePanel();
            return;
        }
        if (picked == at) {
            picked = -1;
            App.sfx("click");
            draw();
            updatePanel();
            return;
        }

        int from = picked;
        int idA = order.get(from), idB = order.get(at);
        picked = -1;
        Collections.swap(order, from, at);
        boolean complete = true;
        for (int i = 0; i < order.size(); i++) {
            if (order.get(i) != i) { complete = false; break; }
        }
        if (complete) {
            solved = true;
            App.sfx("ding");
            draw();
            updatePanel();
            return;
        }
        App.sfx("page");
        draw();
        Strip sa = strips.get(idA), sb = strips.get(idB);
        double dA = (from - at) * (STRIP_H + GAP);
        double dB = (at - from) * (STRIP_H + GAP);
        sa.node.setTranslateY(dA);
        sb.node.setTranslateY(dB);
        swapAnim = new Timeline(
                new KeyFrame(Duration.ZERO,
                        new KeyValue(sa.node.translateYProperty(), dA),
                        new KeyValue(sb.node.translateYProperty(), dB)),
                new KeyFrame(Duration.millis(190),
                        new KeyValue(sa.node.translateYProperty(), 0, Interpolator.EASE_BOTH),
                        new KeyValue(sb.node.translateYProperty(), 0, Interpolator.EASE_BOTH)));
        swapAnim.setOnFinished(e -> swapAnim = null);
        swapAnim.playFromStart();
        updatePanel();
    }

    private void refreshStripStyle(Strip s) {
        s.text.setStyle(TEXT_STYLE);
        if (solved) {
            s.hoverFrame.setVisible(false);
            s.pickFrame.setVisible(false);
            return;
        }
        boolean selected = picked >= 0 && order.get(picked) == s.id;
        s.pickFrame.setVisible(selected);
        s.hoverFrame.setVisible(!selected && s.hovered);
    }

    private double topFor(double gap) {
        double total = LINES.length * STRIP_H + (LINES.length - 1) * gap;
        return BOARD_Y + (BOARD_H - total) / 2.0;
    }

    private void draw() {
        if (swapAnim != null) {
            swapAnim.stop();
            swapAnim = null;
        }
        double gap = solved ? 0 : GAP;
        double top = topFor(gap);
        page.setLayoutY(top);
        for (int slot = 0; slot < order.size(); slot++) {
            int id = order.get(slot);
            Strip s = strips.get(id);
            boolean selected = !solved && picked >= 0 && order.get(picked) == id;
            s.node.setTranslateY(0);
            s.node.setLayoutX(selected ? 10 : 0);
            s.node.setLayoutY(slot * (STRIP_H + gap));
            s.node.setRotate(solved ? 0 : (selected ? -0.8 : TILT[id]));
            if (selected) s.node.toFront();
            refreshStripStyle(s);
        }
    }

    private void updatePanel() {
        boolean en = "en".equals(Case3PixelUi.lang());
        int correct = 0;
        for (int i = 0; i < LINES.length; i++) {
            boolean ok = order.get(i) == i;
            if (ok) correct++;
            pips.get(i).setStyle(ok
                    ? "-fx-background-color:#f2f2f2; -fx-border-color:#f2f2f2; -fx-border-width:2;"
                    : "-fx-background-color:#000000; -fx-border-color:#666666; -fx-border-width:2;");
            pipLabels.get(i).setTextFill(ok ? Color.BLACK : Color.web("#888888"));
        }
        countLabel.setText(correct + " / 6");

        styleStep(0, !solved && picked < 0);
        styleStep(1, !solved && picked >= 0);

        if (solved) {
            statusLabel.setText(tr("စာရင်းစာရွက် ပြန်ပြည့်စုံသွားပြီ။", "The ledger is whole again.", "台帳が元に戻った。"));
            statusLabel.setTextFill(Case3PixelUi.WHITE);
        } else if (picked >= 0) {
            statusLabel.setText(tr("မြှောက်ထားပြီး — အခြားတစ်ခုကို နှိပ်ပါ။",
                    "Strip lifted — click another to swap.", "選択中 — もう1つクリックで入れ替え。"));
            statusLabel.setTextFill(Case3PixelUi.WHITE);
        } else {
            statusLabel.setText(tr("စာရွက်တစ်ခုကို နှိပ်ပြီး မြှောက်ပါ။",
                    "Click a strip to lift it.", "紙片をクリックして持ち上げる。"));
            statusLabel.setTextFill(Color.web("#bdbdbd"));
        }

        readBtn.setVisible(solved);
        readBtn.setManaged(solved);
        closeBtn.setVisible(!solved);
        closeBtn.setManaged(!solved);
    }

    private void styleStep(int idx, boolean active) {
        if (active) {
            stepBadges[idx].setStyle("-fx-background-color:#f2f2f2; -fx-border-color:#f2f2f2; -fx-border-width:2;");
            stepNums[idx].setTextFill(Color.BLACK);
            stepTitles[idx].setTextFill(Case3PixelUi.WHITE);
            stepDescs[idx].setTextFill(Color.web("#bdbdbd"));
        } else {
            stepBadges[idx].setStyle("-fx-background-color:#000000; -fx-border-color:#555555; -fx-border-width:2;");
            stepNums[idx].setTextFill(Color.web("#777777"));
            stepTitles[idx].setTextFill(Color.web("#777777"));
            stepDescs[idx].setTextFill(Color.web("#666666"));
        }
    }

    private void finishOnce(boolean ok) {
        if (sent) return;
        sent = true;
        finish.accept(ok);
    }

    static String tr(String my, String en, String ja) {
        return Case3PixelUi.tr(my, en, ja);
    }
}
