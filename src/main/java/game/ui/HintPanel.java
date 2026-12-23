package game.ui;

import game.engine.GameState;
import game.engine.HintTier;
import game.engine.HintSelector;
import game.engine.ProgressiveHint;
import game.engine.Story;
import game.engine.Text;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.image.ImageView;
import javafx.scene.layout.Pane;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;

import java.util.ArrayList;
import java.util.List;

/** Conditional, progressive, three-language hints. Existing investigation state is never changed. */
public final class HintPanel {
    private HintPanel() {}

    private static String defaultCaseId() {
        game.content.CaseDefinition def = game.content.CaseRegistry.defaultCase();
        return def == null ? "case1" : def.id;
    }

    public static Pane create(Story story, GameState st, Runnable onClose) {
        return createScoped(defaultCaseId(), story, st, null, onClose, () -> { });
    }

    public static Pane create(String caseId, Story story, GameState st, Runnable onClose, Runnable onProgressChanged) {
        return createScoped(caseId, story, st, null, onClose, onProgressChanged);
    }

    /** Reusable full puzzle / Detective Board hints. {@code scope=null} shows case + current scene hints. */
    public static Pane createScoped(String caseId, Story story, GameState st, String scope,
                                   Runnable onClose, Runnable onProgressChanged) {
        Fx.loadFonts();
        String safeCase = caseId == null || caseId.isBlank() ? defaultCaseId() : caseId;
        Runnable close = onClose == null ? () -> { } : onClose;
        Runnable progress = onProgressChanged == null ? () -> { } : onProgressChanged;
        GameState state = st == null ? new GameState() : st;

        Pane box = new Pane();
        box.setId("hint-panel");
        box.setPrefSize(900, 600); box.setMinSize(900, 600); box.setMaxSize(900, 600);
        // Vintage notebook: dark leather cover with an aged paper page inside.
        box.setStyle("-fx-background-color: linear-gradient(to bottom, #3e2c1a, #241708);"
                + " -fx-border-color: #170d04; -fx-border-width: 3;"
                + " -fx-background-radius: 12; -fx-border-radius: 12;"
                + " -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.7), 18, 0.4, 0, 6);");

        String paperAsset = "assets/achievement/theme/paper_report.png";
        if (Fx.exists(paperAsset)) {
            ImageView paper = new ImageView(Fx.img(paperAsset));
            paper.setPreserveRatio(false);
            paper.setFitWidth(876); paper.setFitHeight(576);
            paper.setLayoutX(12); paper.setLayoutY(12);
            paper.setMouseTransparent(true);
            box.getChildren().add(paper);
        } else {
            Rectangle paper = new Rectangle(12, 12, 876, 576);
            paper.setFill(Color.web("#efe5c8"));
            paper.setMouseTransparent(true);
            box.getChildren().add(paper);
        }
        Rectangle frame1 = new Rectangle(26, 26, 848, 548);
        frame1.setFill(Color.TRANSPARENT); frame1.setStroke(Color.web("#8a6a3a")); frame1.setStrokeWidth(1.5); frame1.setMouseTransparent(true);
        Rectangle frame2 = new Rectangle(32, 32, 836, 536);
        frame2.setFill(Color.TRANSPARENT); frame2.setStroke(Color.web("#c9a24a", 0.8)); frame2.setStrokeWidth(0.8); frame2.setMouseTransparent(true);
        box.getChildren().addAll(frame1, frame2);

        Label title = textLabel(ui("title"), 30, Color.web("#3a2a14"));
        title.setLayoutX(52); title.setLayoutY(22); title.setPrefWidth(660); title.setWrapText(true);
        Label stamp = textLabel(ui("hints"), 13, Color.web("#a03428"));
        stamp.setStyle("-fx-border-color: #a03428; -fx-border-width: 2; -fx-padding: 3 9 3 9;"
                + " -fx-background-color: rgba(160,52,40,0.05); -fx-background-radius: 3; -fx-border-radius: 3;");
        stamp.setRotate(-6);
        stamp.setLayoutX(706); stamp.setLayoutY(32);
        stamp.setMouseTransparent(true);
        Button x = new Button("✕");
        x.setStyle("-fx-background-color: #3a2a14; -fx-text-fill: #f1e8cc; -fx-font-size: 18px;"
                + " -fx-background-radius: 50%; -fx-padding: 4 11 4 11;");
        x.setFocusTraversable(false); x.setLayoutX(826); x.setLayoutY(26);
        Cursors.handButton(x);
        x.setOnAction(e -> { App.sfx("click"); close.run(); });

        VBox list = new VBox(11);
        list.setPadding(new Insets(4, 14, 12, 4));
        list.setFillWidth(true);
        list.setMaxWidth(Double.MAX_VALUE);
        Runnable[] rebuild = new Runnable[1];
        rebuild[0] = () -> rebuildList(list, safeCase, state, scope, rebuild[0], progress);

        ScrollPane sp = new ScrollPane(list);
        sp.setFitToWidth(true); sp.setPrefSize(820, 500); sp.setLayoutX(40); sp.setLayoutY(76);
        sp.setStyle("-fx-background: transparent; -fx-background-color: transparent;");
        VBox.setVgrow(sp, Priority.ALWAYS);
        rebuild[0].run();
        box.getChildren().addAll(title, stamp, x, sp);
        return box;
    }

    /** Reusable embedded hints for puzzles. */
    public static Button embeddedButton(Pane host, String scope, String caseId, Story story, GameState st,
                                        Runnable onProgressChanged) {
        Button hints = Fx.button(ui("hints"), () -> { });
        hints.setStyle(Fx.cssFont(lang()));
        hints.setFocusTraversable(false);
        Runnable progressChanged = onProgressChanged == null ? () -> { } : onProgressChanged;
        hints.setOnAction(e -> {
            App.sfx("click");
            javafx.scene.layout.StackPane shade = new javafx.scene.layout.StackPane();
            shade.setPrefSize(App.W, App.H); shade.setMinSize(App.W, App.H); shade.setMaxSize(App.W, App.H);
            shade.setStyle("-fx-background-color: rgba(0,0,0,0.72);");
            shade.setOnMouseClicked(ev -> ev.consume()); shade.setOnMousePressed(ev -> ev.consume());
            if (st != null) st.recordHintOpen();
            try { progressChanged.run(); } catch (RuntimeException ignored) { }
            Pane panel = createScoped(caseId == null || caseId.isBlank() ? defaultCaseId() : caseId, story, st, scope,
                    () -> { }, progressChanged);
            // Replace the placeholder close action installed by createScoped.
            Button close = findCloseButton(panel);
            if (close != null) close.setOnAction(ev -> {
                App.sfx("click"); host.getChildren().remove(shade);
                try { progressChanged.run(); } catch (RuntimeException ignored) { }
            });
            shade.getChildren().add(panel);
            host.getChildren().add(shade);
        });
        return hints;
    }

    private static Button findCloseButton(Pane panel) {
        for (var node : panel.getChildren()) if (node instanceof Button b && "✕".equals(b.getText())) return b;
        return null;
    }

    private static void rebuildList(VBox list, String caseId, GameState st, String scope,
                                    Runnable rebuild, Runnable progressChanged) {
        list.getChildren().clear();
        list.getChildren().add(textLabel(ui("basics"), 15, Color.web("#a03428")));
        for (Text basic : basics()) list.getChildren().add(line("•  " + tr(basic), Color.web("#3a2a14"), 16));
        list.getChildren().add(textLabel(ui("progressive"), 15, Color.web("#a03428")));

        String currentScene = st.scene;
        List<ProgressiveHint> hints = new ArrayList<>();
        if (scope == null) {
            hints.addAll(HintSelector.available(st, caseId, "case", currentScene));
            hints.addAll(HintSelector.available(st, caseId, "scene", currentScene));
        } else {
            hints.addAll(HintSelector.available(st, caseId, scope, currentScene));
        }

        // No hint id may render twice; stable ids are also persistence keys.
        java.util.Set<String> rendered = new java.util.LinkedHashSet<>();
        int number = 1;
        for (ProgressiveHint h : hints) {
            if (h == null || !rendered.add(h.id)) continue;
            list.getChildren().add(hintBlock(h, st, number++, rebuild, progressChanged));
        }
        if (rendered.isEmpty()) list.getChildren().add(line(uiText("empty"), Color.web("#776447"), 16));
    }

    private static VBox hintBlock(ProgressiveHint h, GameState st, int number,
                                  Runnable rebuild, Runnable progressChanged) {
        VBox block = new VBox(8);
        block.setPadding(new Insets(10, 14, 12, 14));
        block.setMaxWidth(Double.MAX_VALUE);
        // A taped notebook card: cream paper, thin brown edge, red ink margin on the left.
        block.setStyle("-fx-background-color: linear-gradient(to bottom, #f7f0da, #efe5c8);"
                + " -fx-border-color: #b9a06a #b9a06a #b9a06a #a03428; -fx-border-width: 1 1 1 3;"
                + " -fx-background-radius: 3; -fx-border-radius: 3;"
                + " -fx-effect: dropshadow(gaussian, rgba(40,28,10,0.40), 6, 0.2, 2, 2);");

        String titleText = tr(h.title);
        if (titleText.isBlank()) titleText = h.id;
        Label heading = textLabel(number + ".  " + titleText, 17, Color.web("#241d10"));
        heading.setWrapText(true); heading.setMaxWidth(730);
        block.getChildren().add(heading);

        int revealed = HintSelector.revealed(st, h);
        int total = h.tiers == null ? 0 : h.tiers.size();
        Label progress = textLabel(uiText("level") + revealed + " / " + total, 12, Color.web("#776447"));
        block.getChildren().add(progress);

        for (int i = 0; i < revealed && i < total; i++) {
            HintTier tier = h.tiers.get(i);
            if (tier == null || tier.text == null) continue;
            Label revealedLine = line("•  " + tr(tier.text), Color.web("#2a2116"), 17);
            revealedLine.setStyle(revealedLine.getStyle()
                    + "; -fx-background-color: rgba(201,162,74,0.20); -fx-border-color: transparent transparent transparent #a03428;"
                    + " -fx-border-width: 0 0 0 2; -fx-padding: 7 10 7 10;");
            block.getChildren().add(revealedLine);
        }

        if (revealed < total) {
            HintTier next = h.tiers.get(revealed);
            Button reveal = Fx.button(revealed == 0 ? uiText("reveal") : uiText("revealMore"), () -> { });
            reveal.setStyle(Fx.cssFont(lang()));
            reveal.setFocusTraversable(false); reveal.setDisable(!HintSelector.canRevealNext(st, h));
            reveal.setOpacity(HintSelector.canRevealNext(st, h) ? 1.0 : 0.45);
            reveal.setOnAction(e -> {
                if (HintSelector.revealNext(st, h)) {
                    st.recordHintActivation();   // only an actual revealed hint counts, not opening the menu
                    App.sfx("page");
                    try { progressChanged.run(); } catch (RuntimeException ignored) { /* hints remain usable if saving fails */ }
                    rebuild.run();
                }
            });
            block.getChildren().add(reveal);
            if (!HintSelector.canRevealNext(st, h) && next != null) {
                String reason = tr(next.locked);
                if (reason.isBlank()) {
                    reason = uiText("locked");
                    if (next.when != null && !next.when.isBlank()) reason += "\n" + uiText("condition") + " " + next.when;
                }
                Label locked = line(reason, Color.web("#7a6a4a"), 14);
                block.getChildren().add(locked);
            }
        } else if (revealed == total && total > 0) {
            Label done = line(uiText("all"), Color.web("#2f5a1f"), 14);
            block.getChildren().add(done);
        }
        return block;
    }

    private static List<Text> basics() {
        return List.of(
                T("နေရာမရွေးနှိပ်ပြီး စာတစ်ကြောင်းဆီ ဆက်ဖတ်ပါ၊ သို့မဟုတ် Space / Enter နှိပ်ပါ။ Back (သို့မဟုတ် Backspace) နှိပ်ပြီး တစ်ကြောင်းနောက်သို့ ပြန်သွားပါ။",
                        "Click anywhere or press Space / Enter to read the next line. The Back button (or Backspace) goes back a line.",
                        "どこかをクリックするか Space / Enter で次の行へ進みます。Back（または Backspace）で一行戻ります。"),
                T("တံခါးနှင့်ပစ္စည်းများကို နှိပ်၍ အသုံးပြုပါ။ အမည်များကို မောက်စ်ဖြင့်ညွှန်၍ကြည့်ပါ။ အမည်မပါသောအရာများလည်းရှိသည်။",
                        "Click doors and objects in a room to use them. Hover to see their names (some things have no name: look carefully).",
                        "部屋のドアや物をクリックして使います。マウスを合わせると名前を見られます（名前のないものもあります）。"),
                T("စာရင်းအောက်ခြေက ပစ္စည်းကို လူသို့မဟုတ်ပစ္စည်းတစ်ခုပေါ်သို့ ဆွဲချ၍ အသုံးပြုပါ။ ပစ္စည်းနှိပ်၍ ကြည့်နိုင်သည်။",
                        "Drag an item from the bar at the bottom onto a person or an object to use it. Click an item to look at it.",
                        "画面下の一覧から人物や物へドラッグして使います。物をクリックして確認することもできます。"),
                T("Notebook (N) ဖွင့်ပြီး အရာရှိမှတ်စုများကိုဖတ်ပါ။ အဓိကအရာရှိမှတ်စုများရှိပြီးပါက Unlock Major Hint နှိပ်ပါ။",
                        "Open the Notebook (N) to read your clues. When you have every key clue, press Unlock Major Hint.",
                        "Notebook（N）を開いて手がかりを読みます。重要な手がかりが揃ったら Unlock Major Hint を押します。"),
                T("Esc = pause၊ H = hotspot outlines ပြ/ဖျောက်၊ F11 = fullscreen။",
                        "Esc = pause, H = show hotspot outlines, F11 = fullscreen.",
                        "Esc = ポーズ、H = ホットスポット枠表示、F11 = フルスクリーン。"));
    }

    private static String uiText(String key) { return tr(ui(key)); }
    private static String ui(String key) { return tr(uiText3(key)); }
    private static Text uiText3(String key) {
        return switch (key) {
            case "title" -> T("စုံထောက်၏ အရိပ်အမြွက်များ", "DETECTIVE'S HINTS", "刑事のヒント");
            case "hints" -> T("အရိပ်အမြွက်", "Hints", "ヒント");
            case "basics" -> T("အခြေခံ", "HOW TO PLAY", "基本操作");
            case "progressive" -> T("အဆင့်ဆင့် အရိပ်အမြွက်များ", "PROGRESSIVE HINTS", "段階的なヒント");
            case "reveal" -> T("အရိပ်အမြွက် ကြည့်ရန်", "Show next hint", "次のヒントを見る");
            case "revealMore" -> T("ပိုအသေးစိတ် ကြည့်ရန်", "Reveal next detail", "さらに詳しく見る");
            case "locked" -> T("လက်ရှိအခြေအနေတွင် ဤအဆင့်မဖွင့်ရသေးပါ။", "This level isn't ready yet. Keep investigating.", "この段階はまだ開いていません。調査を続けてください。");
            case "condition" -> T("ဖွင့်ရန်လိုအပ်ချက်:", "Condition:", "条件:");
            case "all" -> T("ရရှိနိုင်သော အရိပ်အမြွက်အားလုံး ပြီးပါပြီ။", "All available hints shown.", "利用できるヒントをすべて表示しました。");
            case "empty" -> T("လက်ရှိအခြေအနေအတွက် အသစ်မဖွင့်ရသေးပါ။ ဆက်စုံစမ်းစစ်ဆေးပါ။", "No hints are ready for this moment. Keep investigating.", "今の段階では新しいヒントがありません。調査を続けてください。");
            case "level" -> T("အဆင့် ", "Level ", "レベル ");
            default -> T("", "", "");
        };
    }
    private static String tr(Text t) { return t == null ? "" : t.get(lang()); }
    private static String tr(String s) { return s == null ? "" : s; }
    private static String lang() {
        if (Session.settings == null || Session.settings.lang == null) return "en";
        return switch (Session.settings.lang) { case "my", "ja" -> Session.settings.lang; default -> "en"; };
    }
    private static Text T(String my, String en, String ja) { Text t = new Text(); t.my=my; t.en=en; t.ja=ja; return t; }

    private static Label textLabel(String text, double size, Color color) {
        Label l = new Label(text); l.setWrapText(true); l.setTextFill(color); l.setFont(Fx.text(lang(), Fx.big(size))); return l;
    }
    private static Label line(String text, Color c, double size) {
        Label l = textLabel(text, size, c); l.setWrapText(true); l.setMaxWidth(760); l.setMinHeight(Region.USE_COMPUTED_SIZE); l.setAlignment(Pos.TOP_LEFT); return l;
    }
}
