package game.ui;

import javafx.animation.PauseTransition;
import javafx.animation.TranslateTransition;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Cursor;
import javafx.scene.control.Button;
import javafx.scene.image.WritableImage;
import javafx.scene.input.ClipboardContent;
import javafx.scene.input.Dragboard;
import javafx.scene.input.TransferMode;
import javafx.scene.control.Label;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Pane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.text.Text;
import javafx.scene.text.TextFlow;
import javafx.util.Duration;

import java.util.*;
import java.util.function.Consumer;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Case 2 clue puzzle (word collecting, like "Confidential Killings"): the underlined words of the old newspaper can be collected.
 * The word bank holds exactly as many words as the fact sentence has blanks (9), so the player has to decide which underlined
 * words are the real facts and which are look-alike decoys. Collected words are dragged (or tapped) into the blanks.
 * Only a correct sentence is written into the notebook. Edit ARTICLE / SENTENCE / ANSWERS to change the puzzle; "[word]" marks a collectable word.
 */
public final class NewspaperPuzzle extends Pane {

    static final String HEADLINE = "BUSINESSMAN FREED";
    static final String PAPER = "THE RANGOON MORNING POST";
    /** Words in [brackets] are underlined and can be collected: the real facts and the look-alike decoys. */
    static final String ARTICLE =
            "Businessman U [Kyaw] [Zin] walked out of the [Rangoon] [court] yesterday, cleared by a [jury] of the charge that he [kidnapped] "
          + "[six]-year-old [Mya] [Mya] [Thein], only daughter of the respected [Thein] family. The child was taken from her [nanny] outside her "
          + "school and held for [ransom]. The family paid, yet the little girl was found [dead] three weeks later. "
          + "Some papers had first reported that she was [murdered], and the trial itself lasted [seven] days. "
          + "The [prosecutor] told reporters that the evidence was strong, but the [judge] called it unproven. "
          + "A crowd cried shame as the [court] set him [free]. Witness [Daw] [Win] [Zaw] said only that the man was [freed] too soon.";
    /** Sentence with {} blanks; ANSWERS fill them in order. */
    static final String[] SENTENCE = {"U ", "{}", " ", "{}", " ", "{}", " little ", "{}", " ", "{}", " ", "{}", ", aged ", "{}", ". The ", "{}", " set him ", "{}", "."};
    static final String[] ANSWERS = {"Kyaw", "Zin", "kidnapped", "Mya", "Mya", "Thein", "six", "court", "free"};
    /** The bank holds exactly as many words as there are blanks. */
    static final int BANK_MAX = ANSWERS.length;

    private static final Pattern TOKEN = Pattern.compile("\\[([A-Za-z]+)\\]|[A-Za-z]+");
    private static final Color INK = Color.web("#2b251a"), LINK = Color.web("#1d3b6e"), TAKEN = Color.web("#9b1c1c");

    /** One collected word (every tapped occurrence in the article is its own word). */
    private static final class Chip { final String text; final Text source; int slot = -1; Chip(String t, Text s) { text = t; source = s; } }

    private final Consumer<Boolean> finish;
    private final List<Chip> bank = new ArrayList<>();
    private final Map<Text, Chip> taken = new HashMap<>();
    private final List<Label> slots = new ArrayList<>();
    private final Chip[] filled = new Chip[ANSWERS.length];
    private final boolean[] locked = new boolean[ANSWERS.length];
    private final FlowPane bankPane = new FlowPane(8, 8);
    private final Label bankTitle = new Label();
    private final Label status = new Label();
    private boolean done;
    private Chip dragging;

    private String lang() { return Session.settings == null || Session.settings.lang == null ? "en" : Session.settings.lang; }
    private String L(String my, String en, String ja) { return "my".equals(lang()) ? my : "ja".equals(lang()) ? ja : en; }

    public NewspaperPuzzle(Consumer<Boolean> finish) { this(finish, null, null, null, null); }

    public NewspaperPuzzle(Consumer<Boolean> finish, game.engine.Story story, game.engine.GameState gs, Runnable onHintProgress, String caseId) {
        this.finish = finish;
        setPrefSize(App.W, App.H);
        setStyle("-fx-background-color: rgba(0,0,0,0.92);");

        Label title = new Label(L("သတင်းစာ - စကားလုံးများ စုဆောင်းပါ", "NEWSPAPER - COLLECT THE WORDS", "新聞 - 言葉を集めよう"));
        title.setFont(Fx.serif(30)); title.setTextFill(Color.web("#e6dfd0")); title.setLayoutX(40); title.setLayoutY(10);
        Label help = new Label(L("မျဉ်းသားထားတဲ့ စကားလုံးတွေကို နှိပ်ပြီး စုပါ (" + BANK_MAX + " လုံးပဲ ရမယ်)။ ပြီးရင် စကားလုံးကို ဆွဲပြီး အောက်ကဝါကျရဲ့ နေရာလွတ်ထဲ ထည့်ပါ။ စကားလုံးမှားတွေ ပါတယ်။",
                "Tap the underlined words to collect them (your bank holds only " + BANK_MAX + "). Then drag a word into the blanks of the fact sentence. Some underlined words are decoys.",
                "下線の言葉をタップして集めよう（バンクは" + BANK_MAX + "語まで）。集めた言葉を下の文の空欄にドラッグ。紛らわしい言葉に注意。"));
        help.setFont(Fx.serif(15)); help.setTextFill(Color.web("#bdb4a0")); help.setLayoutX(42); help.setLayoutY(52);
        help.setMaxWidth(1060); help.setWrapText(true);

        // ---- the paper
        VBox paper = new VBox(8);
        paper.setPadding(new Insets(14, 20, 14, 20));
        paper.setLayoutX(40); paper.setLayoutY(100); paper.setPrefSize(770, 380); paper.setMaxSize(770, 380);
        paper.setStyle("-fx-background-color: #ddd0a8; -fx-border-color: #6b5a30; -fx-border-width: 3; -fx-background-radius: 3;");
        Label pn = new Label(PAPER); pn.setFont(Font.font("Georgia", FontWeight.BOLD, 14)); pn.setTextFill(Color.web("#5a4a2a"));
        Label hl = new Label(HEADLINE); hl.setFont(Font.font("Georgia", FontWeight.BOLD, 32)); hl.setTextFill(Color.web("#1d1a14"));
        TextFlow body = new TextFlow(); body.setLineSpacing(5); body.setPrefWidth(730);
        Matcher m = TOKEN.matcher(ARTICLE);
        int pos = 0;
        while (m.find()) {
            if (m.start() > pos) body.getChildren().add(plain(ARTICLE.substring(pos, m.start())));
            if (m.group(1) != null) body.getChildren().add(word(m.group(1))); else body.getChildren().add(plain(m.group()));
            pos = m.end();
        }
        if (pos < ARTICLE.length()) body.getChildren().add(plain(ARTICLE.substring(pos)));
        paper.getChildren().addAll(pn, hl, body);

        // ---- word bank
        VBox bankBox = new VBox(10);
        bankBox.setPadding(new Insets(14, 16, 14, 16));
        bankBox.setLayoutX(830); bankBox.setLayoutY(100); bankBox.setPrefSize(410, 380); bankBox.setMaxSize(410, 380);
        bankBox.setStyle("-fx-background-color: rgba(30,23,17,0.95); -fx-border-color: #4a3d2c; -fx-border-width: 2;");
        bankTitle.setFont(Fx.serif(22)); bankTitle.setTextFill(Color.web("#f1e8cc"));
        Label bankHelp = new Label(L("စကားလုံးကို ဆွဲပြီး နေရာလွတ်ထဲ ထည့်ပါ (သို့) နှိပ်ပါ။ × နဲ့ ဖယ်ရှားနိုင်တယ်။",
                "Drag a word into a blank (or tap it). Use × to throw a word away.", "言葉を空欄にドラッグ（またはタップ）。×で捨てられる。"));
        bankHelp.setFont(Fx.serif(14)); bankHelp.setTextFill(Color.web("#bdb4a0")); bankHelp.setWrapText(true); bankHelp.setMaxWidth(370);
        bankPane.setPrefWrapLength(370);
        bankBox.getChildren().addAll(bankTitle, bankHelp, bankPane);

        // ---- sentence
        VBox sentBox = new VBox(8);
        sentBox.setPadding(new Insets(10, 18, 10, 18));
        sentBox.setLayoutX(40); sentBox.setLayoutY(490); sentBox.setPrefSize(1200, 132); sentBox.setMaxSize(1200, 132);
        sentBox.setStyle("-fx-background-color: rgba(20,14,8,0.9); -fx-border-color: #6b5a30; -fx-border-width: 2;");
        Label st = new Label(L("မှတ်စုထဲ ရေးမယ့် အချက်အလက်", "FACT FOR YOUR NOTEBOOK", "ノートに記録する事実"));
        st.setFont(Fx.serif(15)); st.setTextFill(Color.web("#ffd166"));
        FlowPane sentence = new FlowPane(0, 6); sentence.setAlignment(Pos.CENTER_LEFT); sentence.setPrefWrapLength(1160);
        int k = 0;
        for (String part : SENTENCE) {
            if ("{}".equals(part)) { sentence.getChildren().add(slot(k)); k++; }
            else { Label t = new Label(part); t.setFont(Fx.serif(24)); t.setTextFill(Color.web("#f1e8cc")); sentence.getChildren().add(t); }
        }
        sentBox.getChildren().addAll(st, sentence);

        status.setFont(Fx.serif(20)); status.setTextFill(Color.web("#ffd166")); status.setLayoutX(40); status.setLayoutY(630); status.setPrefWidth(1200);
        Button check = Fx.button(L("စစ်ဆေးမယ်", "Check", "確認"), this::check);
        check.setLayoutX(40); check.setLayoutY(672);
        Button clear = Fx.button(L("ရှင်းမယ်", "Clear blanks", "空欄をクリア"), this::clearBlanks);
        clear.setLayoutX(170); clear.setLayoutY(672);
        Button close = Fx.button(L("ပိတ်မယ်", "Close", "閉じる"), () -> { if (!done) { done = true; finish.accept(false); } });
        close.setLayoutX(App.W - 130); close.setLayoutY(20);

        getChildren().addAll(title, help, paper, bankBox, sentBox, status, check, clear, close);
        if (story != null && gs != null) {
            Button hints = HintPanel.embeddedButton(this, "puzzle_newspaper", caseId == null ? "case2" : caseId, story, gs, onHintProgress);
            hints.setPrefWidth(120); hints.setPrefHeight(34);
            hints.setLayoutX(App.W - 265); hints.setLayoutY(20);
            getChildren().add(hints);
        }
        refreshBank();
        setStatus(L("မျဉ်းသားထားတဲ့ စကားလုံးတွေကို နှိပ်ပြီး စုပါ။", "Tap the underlined words that matter.", "大事そうな下線の言葉をタップしよう。"));
    }

    private Text plain(String s) { Text t = new Text(s); t.setFont(Font.font("Georgia", 20)); t.setFill(INK); return t; }

    private Text word(String w) {
        Text t = new Text(w); style(t, false); t.setCursor(Cursor.HAND);
        t.setOnMouseEntered(e -> { if (!taken.containsKey(t)) t.setFill(Color.web("#0b5cd6")); });
        t.setOnMouseExited(e -> style(t, taken.containsKey(t)));
        t.setOnMouseClicked(e -> toggle(t, w));
        return t;
    }

    /** Collectable words are always underlined (blue ink); collected ones turn bold dark red. */
    private void style(Text t, boolean on) {
        t.setUnderline(true);
        t.setFill(on ? TAKEN : LINK);
        t.setFont(on ? Font.font("Georgia", FontWeight.BOLD, 20) : Font.font("Georgia", 20));
    }

    private void toggle(Text src, String shown) {
        if (done) return;
        Chip c = taken.get(src);
        if (c != null) { discard(c); return; }
        if (bank.size() >= BANK_MAX) { App.sfx("error"); setStatus(L("စကားလုံးအိတ် ပြည့်နေပြီ (" + BANK_MAX + " လုံး)။ တစ်ခုခု ဖယ်ပါ။", "Your word bank is full (" + BANK_MAX + " words). Throw one away first.", "単語バンクがいっぱい（" + BANK_MAX + "語）。先に一つ捨てよう。")); return; }
        App.sfx("page");
        Chip n = new Chip(shown, src);
        bank.add(n); taken.put(src, n); style(src, true);
        setStatus("");
        refreshBank();
    }

    /** Throws a collected word away (also from its blank) and un-highlights it in the article. */
    private void discard(Chip c) {
        if (c.slot >= 0 && !locked[c.slot]) { filled[c.slot] = null; int s = c.slot; c.slot = -1; refreshSlot(s); }
        if (c.slot >= 0) return;           // a locked (correct) word cannot be thrown away
        bank.remove(c); taken.remove(c.source); style(c.source, false);
        refreshBank();
    }

    private void refreshBank() {
        bankTitle.setText(L("စကားလုံးအိတ်", "WORD BANK", "単語バンク") + "  " + bank.size() + " / " + BANK_MAX);
        bankPane.getChildren().clear();
        for (Chip c : bank) {
            if (c.slot >= 0) continue;     // already placed in a blank
            Label w = new Label(c.text); w.setFont(Fx.serif(20)); w.setTextFill(Color.web("#1d1a14"));
            Label x = new Label("×"); x.setFont(Font.font("Arial", FontWeight.BOLD, 20)); x.setTextFill(Color.web("#7a1d1d")); x.setCursor(Cursor.HAND);
            HBox chip = new HBox(8, w, x); chip.setAlignment(Pos.CENTER_LEFT); chip.setPadding(new Insets(4, 10, 4, 10)); chip.setCursor(Cursor.OPEN_HAND);
            chip.setStyle("-fx-background-color: #e8dcae; -fx-border-color: #6b5a30; -fx-background-radius: 4; -fx-border-radius: 4;");
            chip.setOnMouseClicked(ev -> { if (ev.isStillSincePress()) place(c); });
            x.setOnMouseClicked(ev -> { ev.consume(); App.sfx("click"); discard(c); });
            chip.setOnDragDetected(ev -> {
                if (done) return;
                dragging = c;
                Dragboard db = chip.startDragAndDrop(TransferMode.MOVE);
                ClipboardContent cc = new ClipboardContent(); cc.putString(c.text); db.setContent(cc);
                try { WritableImage img = chip.snapshot(null, null); db.setDragView(img, img.getWidth() / 2, img.getHeight() / 2); } catch (Exception ignore) { }
                ev.consume();
            });
            chip.setOnDragDone(ev -> dragging = null);
            bankPane.getChildren().add(chip);
        }
    }

    private Label slot(int i) {
        Label l = new Label(); l.setMinSize(92, 38); l.setAlignment(Pos.CENTER); l.setFont(Fx.serif(24)); l.setCursor(Cursor.HAND);
        l.setPadding(new Insets(0, 6, 0, 6));
        FlowPane.setMargin(l, new Insets(0, 4, 0, 4));
        l.setOnMouseClicked(e -> { if (!done && !locked[i] && filled[i] != null) { App.sfx("click"); unplace(i); } });
        l.setOnDragOver(e -> { if (!done && !locked[i] && dragging != null) e.acceptTransferModes(TransferMode.MOVE); e.consume(); });
        l.setOnDragEntered(e -> { if (!done && !locked[i] && dragging != null) l.setStyle(slotStyle(true)); });
        l.setOnDragExited(e -> refreshSlot(i));
        l.setOnDragDropped(e -> {
            boolean ok = false;
            if (!done && !locked[i] && dragging != null) { putInSlot(dragging, i); ok = true; }
            e.setDropCompleted(ok); e.consume();
        });
        slots.add(l); refreshSlot(i); return l;
    }

    private String slotStyle(boolean hot) {
        return "-fx-border-color: transparent transparent " + (hot ? "#ffd166" : "#c9b27a") + " transparent; -fx-border-width: 0 0 3 0; -fx-background-color: rgba(255,255,255," + (hot ? "0.18" : "0.06") + ");";
    }

    private void refreshSlot(int i) {
        Label l = slots.get(i);
        l.setText(filled[i] == null ? "" : filled[i].text);
        l.setTextFill(locked[i] ? Color.web("#8fe39a") : Color.web("#ffd166"));
        l.setStyle(slotStyle(false));
    }

    /** Puts a collected word into a blank; a word already sitting there goes back to the bank. */
    private void putInSlot(Chip c, int i) {
        if (c.slot >= 0) { filled[c.slot] = null; int old = c.slot; c.slot = -1; refreshSlot(old); }
        Chip prev = filled[i];
        if (prev != null) prev.slot = -1;
        filled[i] = c; c.slot = i;
        App.sfx("click");
        refreshSlot(i); refreshBank(); setStatus("");
    }

    private void unplace(int i) {
        Chip c = filled[i]; if (c == null) return;
        c.slot = -1; filled[i] = null; refreshSlot(i); refreshBank();
    }

    /** Tap on a bank word: goes into the next empty blank. */
    private void place(Chip c) {
        if (done) return;
        for (int i = 0; i < filled.length; i++) if (filled[i] == null) { putInSlot(c, i); return; }
        App.sfx("error"); setStatus(L("နေရာလွတ်မရှိတော့ဘူး။ ဖြည့်ပြီးသား စကားလုံးကို နှိပ်ပြီး ပြန်ထုတ်ပါ။", "No blank left. Tap a filled blank to take its word back.", "空欄がない。入れた言葉をタップすると戻せる。"));
    }

    private void clearBlanks() {
        if (done) return;
        App.sfx("click");
        for (int i = 0; i < filled.length; i++) if (!locked[i] && filled[i] != null) unplace(i);
        setStatus("");
    }

    private void check() {
        if (done) return;
        for (Chip f : filled) if (f == null) { App.sfx("error"); setStatus(L("နေရာလွတ်အားလုံး အရင်ဖြည့်ပါ။", "Fill every blank first.", "先にすべての空欄を埋めよう。")); return; }
        boolean allOk = true;
        for (int i = 0; i < ANSWERS.length; i++) {
            if (filled[i].text.equalsIgnoreCase(ANSWERS[i])) locked[i] = true; else allOk = false;
        }
        for (int i = 0; i < slots.size(); i++) refreshSlot(i);
        if (allOk) {
            done = true; App.sfx("ding");
            setStatus(L("မှန်တယ်! အချက်အလက်ကို မှတ်စုထဲ ရေးလိုက်ပြီ။", "Correct! The fact is written into your notebook.", "正解！事実がノートに記録された。"));
            PauseTransition p = new PauseTransition(Duration.seconds(1.6)); p.setOnFinished(e -> finish.accept(true)); p.play();
        } else {
            App.sfx("error");
            setStatus(L("မှန်တဲ့ စကားလုံးတွေ ကျန်ခဲ့ပြီး မှားတာတွေ အိတ်ထဲ ပြန်ရောက်သွားတယ်။ ပြန်စဉ်းစားပါ။", "The right words stay; the wrong ones went back to your bank. Think again.", "正しい言葉は残り、間違いはバンクに戻った。もう一度考えよう。"));
            PauseTransition p = new PauseTransition(Duration.millis(700));
            p.setOnFinished(e -> { for (int i = 0; i < filled.length; i++) if (!locked[i] && filled[i] != null) unplace(i); });
            p.play();
            TranslateTransition t = new TranslateTransition(Duration.millis(70), slots.get(0).getParent()); t.setByX(8); t.setCycleCount(6); t.setAutoReverse(true); t.play();
        }
    }

    private void setStatus(String s) { status.setText(s); }
}
