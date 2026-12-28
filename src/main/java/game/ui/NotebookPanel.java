package game.ui;

import game.db.SaveStore;
import game.engine.GameState;
import game.engine.Runner;
import game.engine.Story;
import game.engine.Text;
import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TextArea;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Pane;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.Line;
import javafx.scene.shape.Rectangle;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

import java.util.ArrayList;
import java.util.Map;

/**
 * Vintage detective notebook: leather cover, aged paper, ink notes with tape and stamps,
 * evidence photos, and a ruled page where the player writes their own memo.
 * Everything follows the language chosen in Settings.
 */
public final class NotebookPanel {
    private NotebookPanel() {}

    // ---------------------------------------------------------------- language
    private static String lang() {
        Settings s = Session.settings;
        return s == null || s.lang == null ? "en" : s.lang;
    }
    private static String L(String my, String en, String ja) {
        String l = lang();
        return "my".equals(l) ? my : "ja".equals(l) ? ja : en;
    }
    private static String tx(Text t) { return t == null ? "" : t.get(lang()); }
    /** Description text is required by evidence cards. Fall back across languages, then to the item name. */
    private static String evidenceDescription(Story.Item item) {
        if (item == null) return "";
        if (item.desc != null) {
            String desc = item.desc.get(lang());
            if (desc != null && !desc.isBlank()) return desc;
        }
        if (item.name != null) {
            String name = item.name.get(lang());
            if (name != null && !name.isBlank()) return name;
        }
        return "";
    }
    /** Font per language (Myanmar/Japanese use their own family), optionally bold. */
    private static Font font(double size, boolean bold) {
        Font base = Fx.text(lang(), size);
        return bold ? Font.font(base.getFamily(), FontWeight.BOLD, size) : base;
    }
    /** Source labels of case 1 are plain English strings in the story file; translate the non-name ones here. */
    private static String srcLabel(String src) {
        if (src == null || src.isBlank()) return "";
        return switch (src) {
            case "Medical Report" -> L("ဆေးစာအုပ်", src, "診断書");
            case "Board Deduction" -> L("ဘုတ်အဖြေချုပ်", src, "ボードの推理");
            case "Body" -> L("အလောင်း", src, "遺体");
            case "Burned Letter" -> L("လောင်ကျွမ်းစာ", src, "焼けた手紙");
            case "Corridor" -> L("လမ်းကြောင်း", src, "廊下");
            case "Deutsch Letter" -> L("ဂျာမန်စာ", src, "ドイツ語の手紙");
            case "Handkerchief" -> L("လက်ကိုင်ပုဝါ", src, "ハンカチ");
            case "Luggage" -> L("အထုပ်အပိုး", src, "荷物");
            case "Metal Rod" -> L("သတ္တုတုတ်", src, "金属の棒");
            case "Pocket Watch" -> L("အိတ်ကောက်နာရီ", src, "懐中時計");
            case "Phyo's Phone" -> L("ဖျူ့ဖုန်း", src, "フィヨの携帯");
            default -> src;                       // person names read the same in every language
        };
    }

    // ---------------------------------------------------------------- vintage bits
    /** Red rubber-stamp label (NEW / USED / CASE FILE). */
    private static Label stamp(String text) {
        Label l = new Label(text);
        l.setFont(font(14, true));
        l.setTextFill(Color.web("#a03428", 0.92));
        l.setStyle("-fx-background-color: rgba(160,52,40,0.05); -fx-border-color: rgba(160,52,40,0.85);"
                + " -fx-border-width: 2; -fx-background-radius: 3; -fx-border-radius: 3; -fx-padding: 1 9 1 9;");
        l.setRotate(-8);
        l.setMouseTransparent(true);
        return l;
    }
    /** Semi-transparent tape strip for the corner of a card. */
    private static Rectangle tape(double rotate, Pos align, double dx, double dy) {
        Rectangle t = new Rectangle(46, 14, Color.web("#efe3c0", 0.85));
        t.setStroke(Color.web("#c9b98a", 0.7));
        t.setStrokeWidth(1);
        t.setRotate(rotate);
        t.setMouseTransparent(true);
        StackPane.setAlignment(t, align);
        t.setTranslateX(dx);
        t.setTranslateY(dy);
        return t;
    }

    // ---------------------------------------------------------------- panel
    public static Pane create(Runner runner, Runnable onClose, Runnable onReview) {
        return create(runner, null, onClose, onReview);
    }

    public static Pane create(Runner runner, String caseId, Runnable onClose, Runnable onReview) {
        final GameState st = runner.st;
        final Story story = runner.story;
        final String cid;
        if (caseId != null && !caseId.isBlank()) cid = caseId;
        else {
            game.content.CaseDefinition def = game.content.CaseRegistry.defaultCase();
            cid = def == null ? "case1" : def.id;
        }
        Pane box = new Pane();
        // dark leather cover
        box.setStyle("-fx-background-color: linear-gradient(to bottom, #3e2c1a, #241708);"
                + " -fx-border-color: #170d04; -fx-border-width: 3;"
                + " -fx-background-radius: 12; -fx-border-radius: 12;"
                + " -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.7), 18, 0.4, 0, 6);");
        box.setPrefSize(1000, 600);
        box.setMinSize(1000, 600);
        box.setMaxSize(1000, 600);

        // aged paper page (fold crease + coffee rings baked into the texture)
        ImageView paper = new ImageView(Fx.img("assets/achievement/theme/paper_report.png"));
        paper.setPreserveRatio(false);
        paper.setFitWidth(976);
        paper.setFitHeight(576);
        paper.setLayoutX(12);
        paper.setLayoutY(12);
        paper.setMouseTransparent(true);

        // double ruled frame around the page
        Rectangle frame1 = new Rectangle(26, 26, 948, 548);
        frame1.setFill(Color.TRANSPARENT);
        frame1.setStroke(Color.web("#8a6a3a"));
        frame1.setStrokeWidth(1.5);
        frame1.setMouseTransparent(true);
        Rectangle frame2 = new Rectangle(32, 32, 936, 536);
        frame2.setFill(Color.TRANSPARENT);
        frame2.setStroke(Color.web("#c9a24a", 0.8));
        frame2.setStrokeWidth(0.8);
        frame2.setMouseTransparent(true);

        // paperclip holding the page
        ImageView clip = new ImageView(Fx.img("assets/achievement/theme/paperclip.png"));
        clip.setPreserveRatio(true);
        clip.setFitWidth(52);
        clip.setLayoutX(34);
        clip.setLayoutY(2);
        clip.setRotate(-16);
        clip.setMouseTransparent(true);

        // header: title + ink flourish + CASE FILE stamp
        Label title = new Label(L("စုံထောက်၏ မှတ်တမ်း", "DETECTIVE NOTEBOOK", "探偵のノート"));
        title.setFont(font(30, true));
        title.setTextFill(Color.web("#3a2a14"));
        title.setLayoutX(64);
        title.setLayoutY(32);
        // Measure the text itself: Label.getWidth() is 0 before the label is in a scene.
        javafx.scene.text.Text measure = new javafx.scene.text.Text(title.getText());
        measure.setFont(title.getFont());
        double fx = 64 + Math.max(measure.getLayoutBounds().getWidth(), 40) + 18;
        Line under1 = new Line(fx, 58, fx + 150, 58);
        under1.setStroke(Color.web("#8a6a3a"));
        under1.setStrokeWidth(1.5);
        Rectangle diamond = new Rectangle(8, 8, Color.web("#8a6a3a"));
        diamond.setRotate(45);
        diamond.setLayoutX(fx + 158);
        diamond.setLayoutY(54);
        diamond.setMouseTransparent(true);
        Line under2 = new Line(fx + 174, 58, fx + 230, 58);
        under2.setStroke(Color.web("#8a6a3a"));
        under2.setStrokeWidth(1.5);
        Label caseFile = stamp(L("အမှုဖိုင်", "CASE FILE", "事件ファイル"));
        caseFile.setRotate(-4);
        caseFile.setLayoutX(756);
        caseFile.setLayoutY(36);

        Label x = new Label("✕");
        x.setFont(font(17, true));
        x.setTextFill(Color.web("#f1e8cc"));
        x.setStyle("-fx-background-color: #3a2a14; -fx-background-radius: 50%; -fx-padding: 4 11 4 11;");
        x.setFocusTraversable(false);
        Cursors.hand(x);
        x.setLayoutX(936);
        x.setLayoutY(26);
        final TextArea memo = new TextArea();
        final Runnable close = () -> {
            final String t = memo.getText();
            final int pid = Session.pid;
            App.BG.execute(() -> SaveStore.setMemo(pid, cid, t));
            App.sfx("click");
            onClose.run();
        };
        x.setOnMouseClicked(e -> close.run());

        Pane content = new Pane();
        content.setLayoutX(44);
        content.setLayoutY(132);
        content.setPrefSize(912, 440);

        HBox tabs = new HBox(18);
        tabs.setLayoutX(56);
        tabs.setLayoutY(88);
        Button t1 = tab(L("မှတ်စု", "Notebook", "ノート"));
        Button t2 = tab(L("အထောက်အထား", "Evidence", "証拠"));
        Button t3 = tab(L("ကိုယ်ပိုင်မှတ်စု", "My Notes", "自分メモ"));
        tabs.getChildren().addAll(t1, t2, t3);
        Button[] all = {t1, t2, t3};

        Pane memoPage = memoPage(memo);
        memoPage.setPrefSize(912, 436);

        final int pid = Session.pid;
        App.BG.execute(() -> {
            String m = SaveStore.getMemo(pid, cid);
            if (m != null) Platform.runLater(() -> { if (memo.getText().isEmpty()) memo.setText(m); });
        });

        t1.setOnAction(e -> { App.sfx("click"); select(all, t1); content.getChildren().setAll(notes(runner, story, st, content, onReview)); });
        t2.setOnAction(e -> { App.sfx("click"); select(all, t2); content.getChildren().setAll(evidence(story, st, content)); });
        t3.setOnAction(e -> { App.sfx("click"); select(all, t3); content.getChildren().setAll(memoPage); });
        t1.fire();

        box.getChildren().addAll(paper, frame1, frame2, clip, title, under1, diamond, under2, caseFile, x, tabs, content);
        return box;
    }

    private static Button tab(String t) {
        Button b = new Button(t);
        b.getStyleClass().add("nb-tab");
        b.setFocusTraversable(false);
        b.setFont(font(20, true));
        b.setStyle(Fx.cssFont(lang()));
        Cursors.handButton(b);
        return b;
    }

    private static void select(Button[] all, Button on) {
        for (Button b : all) b.getStyleClass().remove("nb-tab-on");
        on.getStyleClass().add("nb-tab-on");
    }

    // ---------------------------------------------------------------- notebook (clues)
    private static Pane notes(Runner runner, Story story, GameState st, Pane content, Runnable onReview) {
        VBox list = new VBox(12);
        list.setPadding(new Insets(10, 8, 8, 8));
        if (st.notes.isEmpty()) list.getChildren().add(emptyLabel(L(
                "မှတ်စု မရှိသေးပါ။ လူတွေနှင့် စကားပြောပြီး နေရာများကို စစ်ကြည့်ပါ။",
                "No clues yet. Talk to people and examine the scene.",
                "手がかりはまだありません。人に話を聞き、現場を調べましょう。")));
        for (Map.Entry<String, Boolean> en : new ArrayList<>(st.notes.entrySet())) {
            Story.Note n = story.notes.get(en.getKey());
            if (n == null) continue;
            boolean fresh = !en.getValue();
            Label text = new Label(tx(n.text));
            text.setWrapText(true);
            text.setMaxWidth(640);
            text.setFont(font(23, false));
            text.setTextFill(Color.web("#241d10"));
            // Once the player has the "k_not_home" hint, add a single strikethrough line to the
            // "t_k_unsure" hint. Nothing is removed/hidden; the note stays visible underneath the line.
            // (JavaFX Labeled has no -fx-strikethrough; use one thin overlay line instead.)
            javafx.scene.Node noteText = text;
            if (en.getKey().equals("t_k_unsure") && st.notes.containsKey("k_not_home")) {
                javafx.scene.layout.StackPane struck = new javafx.scene.layout.StackPane(text);
                javafx.scene.shape.Rectangle strike = new javafx.scene.shape.Rectangle();
                strike.setHeight(1.5);                       // single horizontal line
                strike.setMouseTransparent(true);            // note stays readable; line doesn't block
                strike.setFill(text.getTextFill());          // line color follows note color
                strike.widthProperty().bind(text.widthProperty().multiply(0.98));
                struck.getChildren().add(strike);            // added last: drawn over, not removing, the note
                noteText = struck;
            }
            String src = srcLabel(n.src);
            Label srcLabel = new Label(src.isEmpty() ? "" : "— " + src);
            srcLabel.setFont(font(14, false));
            srcLabel.setTextFill(Color.web("#7a6a4a"));
            VBox row = new VBox(3, noteText, srcLabel);
            HBox line = new HBox(14, row);
            line.setAlignment(Pos.CENTER_LEFT);
            if (n.phone && Fx.exists("items/phone_contact.png")) {
                Button call = Fx.button(L("ဖုန်းခေါ်ရန် 09xxxxx", "Call 09xxxxx", "09xxxxxに電話"), () -> showContact(content));
                call.setStyle(Fx.cssFont(lang()));
                line.getChildren().add(call);
            }
            line.setPadding(new Insets(10, 16, 12, 14));
            StackPane card = new StackPane(line);
            card.getStyleClass().add("nb-card");
            card.setMaxWidth(Double.MAX_VALUE);
            card.getChildren().addAll(tape(-45, Pos.TOP_LEFT, 8, -5), tape(45, Pos.TOP_RIGHT, -8, -5));
            if (fresh) {
                Label s = stamp(L("အသစ်", "NEW", "新着"));
                StackPane.setAlignment(s, Pos.TOP_RIGHT);
                s.setTranslateX(-16);
                s.setTranslateY(9);
                card.getChildren().add(s);
            }
            list.getChildren().add(card);
            st.notes.put(en.getKey(), true);       // everything shown here counts as read
        }
        ScrollPane sp = new ScrollPane(list);
        sp.setFitToWidth(true);
        sp.setPrefSize(912, 380);
        sp.setStyle("-fx-background: transparent; -fx-background-color: transparent;");
        Button review = Fx.button(L("အဓိက အရိပ်အမြွက် ဖွင့်ရန်", "Unlock Major Hint", "重要ヒントを開く"), onReview);
        review.getStyleClass().add("btn-red");
        review.setStyle(Fx.cssFont(lang()));
        // Once the language puzzle has granted the letter + completed review flow, this button is no longer clickable.
        review.setDisable(!runner.reviewReady() || st.flags.contains("completed_final_puzzle"));
        review.setLayoutY(390);
        review.setLayoutX(0);
        Label hint = new Label(runner.reviewReady()
                ? L("အချက်အလက် လုံလောက်ပါပြီ။ သုံးသပ်ချက်ဖြင့် အဖြေရှာပါ။",
                    "You have enough clues. Review them to reach the conclusion.",
                    "十分な手がかりがあります。整理して結論へ進め。")
                : L("အဓိက အချက်အလက်အားလုံးကို စုဆောင်းပြီးမှ သုံးသပ်ချက်ကို ဖွင့်နိုင်မည်။",
                    "Collect every key clue to unlock the review.",
                    "重要な手がかりをすべて集めると、レビューが解放されます。"));
        hint.setFont(font(16, false));
        hint.setTextFill(Color.web("#6b5f44"));
        hint.setWrapText(true);
        hint.setMaxWidth(600);
        hint.setLayoutX(300);
        hint.setLayoutY(398);   // right of the Review button so it does not touch it
        return new Pane(sp, review, hint);
    }

    private static Label emptyLabel(String text) {
        Label l = new Label(text);
        l.setFont(font(19, false));
        l.setTextFill(Color.web("#7a6a4a"));
        l.setWrapText(true);
        l.setMaxWidth(700);
        return l;
    }

    private static void showContact(Pane content) {
        Pane shade = new Pane();
        shade.setPrefSize(912, 440);
        shade.setStyle("-fx-background-color: rgba(0,0,0,0.92);");
        Cursors.hand(shade);
        ImageView v = new ImageView(Fx.img("items/phone_contact.png"));
        v.setPreserveRatio(true);
        v.setFitHeight(430);
        v.setLayoutX((912 - v.getBoundsInLocal().getWidth()) / 2);
        v.setLayoutY(5);
        shade.getChildren().add(v);
        shade.setOnMouseClicked(e -> content.getChildren().remove(shade));
        content.getChildren().add(shade);
    }

    // ---------------------------------------------------------------- evidence
    private static Pane evidence(Story story, GameState st, Pane content) {
        VBox list = new VBox(12);
        list.setPadding(new Insets(10, 8, 8, 8));
        if (st.inventory.isEmpty()) list.getChildren().add(emptyLabel(L(
                "အထောက်အထား မရသေးပါ။", "No evidence collected yet.", "証拠はまだありません。")));
        for (String id : st.inventory) {
            Story.Item it = story.items.get(id);
            if (it == null) continue;
            ImageView v = new ImageView(Fx.img(it.img));
            v.setPreserveRatio(true);
            v.setFitHeight(84);
            v.setFitWidth(104);
            // photo tucked into the page with a strip of tape
            StackPane photo = new StackPane(v);
            photo.setStyle("-fx-background-color: #fdfaf2; -fx-padding: 6;"
                    + " -fx-background-radius: 2; -fx-border-color: #d8c9a0; -fx-border-width: 1;"
                    + " -fx-effect: dropshadow(gaussian, rgba(40,28,10,0.5), 6, 0.3, 2, 2);");
            photo.setRotate(-1.5);
            Rectangle photoTape = new Rectangle(52, 15, Color.web("#efe3c0", 0.9));
            photoTape.setStroke(Color.web("#c9b98a", 0.7));
            photoTape.setStrokeWidth(1);
            photoTape.setRotate(-4);
            photoTape.setMouseTransparent(true);
            StackPane.setAlignment(photoTape, Pos.TOP_CENTER);
            photoTape.setTranslateY(-7);
            photo.getChildren().add(photoTape);

            Label name = new Label(tx(it.name));
            name.setFont(font(24, true));
            name.setTextFill(Color.web("#2a1f10"));
            Label desc = new Label(evidenceDescription(it));
            desc.setWrapText(true);
            desc.setMaxWidth(620);
            desc.setFont(font(16, false));
            desc.setTextFill(Color.web("#5c5239"));
            HBox row = new HBox(18, photo, new VBox(4, name, desc));
            row.setAlignment(Pos.CENTER_LEFT);
            row.setPadding(new Insets(12, 16, 12, 14));
            StackPane card = new StackPane(row);
            card.getStyleClass().add("nb-card");
            card.setMaxWidth(Double.MAX_VALUE);
            card.getChildren().addAll(tape(-45, Pos.TOP_LEFT, 8, -5), tape(45, Pos.TOP_RIGHT, -8, -5));
            if (st.used.contains(id)) {
                Label s = stamp(L("သုံးပြီး", "USED", "使用済"));
                s.setRotate(7);
                StackPane.setAlignment(s, Pos.TOP_RIGHT);
                s.setTranslateX(-16);
                s.setTranslateY(9);
                card.getChildren().add(s);
            }
            list.getChildren().add(card);
        }
        ScrollPane sp = new ScrollPane(list);
        sp.setFitToWidth(true);
        sp.setPrefSize(912, 436);
        sp.setStyle("-fx-background: transparent; -fx-background-color: transparent;");
        return new Pane(sp);
    }

    // ---------------------------------------------------------------- my notes (writing)
    /** Dark slate writing surface with a fine gold frame and handwriting ink (deliberately not paper). */
    private static Pane memoPage(TextArea memo) {
        final double w = 912, h = 436;
        Pane page = new Pane();
        page.setStyle("-fx-background-color: linear-gradient(to bottom, #262b33, #14171c);"
                + " -fx-border-color: #0b0d11; -fx-border-width: 1;"
                + " -fx-background-radius: 4; -fx-border-radius: 4;"
                + " -fx-effect: innershadow(gaussian, rgba(0,0,0,0.85), 26, 0.35, 0, 6);");
        page.setPrefSize(w, h);
        page.setMinSize(w, h);
        page.setMaxSize(w, h);

        // gold double frame with a small diamond at each corner
        Rectangle frameOuter = new Rectangle(14, 14, w - 28, h - 28);
        frameOuter.setFill(Color.TRANSPARENT);
        frameOuter.setStroke(Color.web("#c9a24a", 0.62));
        frameOuter.setStrokeWidth(1.4);
        frameOuter.setArcWidth(8);
        frameOuter.setArcHeight(8);
        frameOuter.setMouseTransparent(true);
        Rectangle frameInner = new Rectangle(21, 21, w - 42, h - 42);
        frameInner.setFill(Color.TRANSPARENT);
        frameInner.setStroke(Color.web("#c9a24a", 0.22));
        frameInner.setStrokeWidth(0.9);
        frameInner.setArcWidth(4);
        frameInner.setArcHeight(4);
        frameInner.setMouseTransparent(true);
        page.getChildren().addAll(frameOuter, frameInner);
        double[][] corners = {{14, 14}, {w - 14, 14}, {14, h - 14}, {w - 14, h - 14}};
        for (double[] c : corners) {
            Rectangle d = new Rectangle(7, 7, Color.web("#c9a24a", 0.9));
            d.setRotate(45);
            d.setLayoutX(c[0] - 3.5);
            d.setLayoutY(c[1] - 3.5);
            d.setMouseTransparent(true);
            page.getChildren().add(d);
        }

        memo.setPrefSize(w, h);
        memo.setMinSize(w, h);
        memo.setMaxSize(w, h);
        memo.setLayoutX(0);
        memo.setLayoutY(0);
        memo.setWrapText(true);
        memo.setFocusTraversable(true);
        memo.getStyleClass().add("nb-memo");
        // English gets a handwriting face; Myanmar/Japanese use the language font so glyphs stay clean.
        Font memoFont = "en".equals(lang()) ? Fx.hand(21) : Fx.text(lang(), 21);
        memo.setFont(memoFont);
        memo.setPromptText(L("ဤနေရာတွင် သင့်အကြံကို ရေးပါ...",
                "Write your own thoughts here...",
                "ここに自分の考えを書いてください..."));
        memo.setStyle("-fx-background-color: transparent; -fx-border-color: transparent;"
                + " -fx-text-fill: #efe7d2; -fx-prompt-text-fill: #7d7869; -fx-padding: 30 34 26 34;"
                + " -fx-font-family: '" + memoFont.getFamily() + "';");
        page.getChildren().add(memo);
        return page;
    }
}
