package game.ui;

import game.content.CaseDefinition;
import game.content.CaseRegistry;
import game.db.EndingStore;
import game.db.SaveStore;
import game.engine.history.CaseEndingRecord;
import game.engine.history.EndingHistory;
import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.image.ImageView;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;

/** The detective's journal of closed files: which ending each case reached. Read-only. */
public final class EndingHistoryScreen extends Screen {
    private static final Color INK = Color.web("#1d1a14");
    private static final Color FADED = Color.web("#6b5f44");
    private static final Color RED = Color.web("#a02020");

    private final VBox entries = new VBox(14);

    public EndingHistoryScreen() {
        ImageView bg = new ImageView(Fx.bg("img/detective_office.jpg"));
        bg.setFitWidth(App.W);
        bg.setFitHeight(App.H);
        Rectangle shade = new Rectangle(App.W, App.H, Color.rgb(3, 5, 14, 0.86));
        Label title = new Label("ENDING HISTORY");
        title.setFont(Fx.serif(48));
        title.setStyle("-fx-font-size: 48px;");     // the style sheet would otherwise shrink it on some visits
        title.setTextFill(Color.web("#f1e8cc"));
        title.setLayoutX(70);
        title.setLayoutY(34);
        Label hint = Fx.label("How each file was closed. A newer ending replaces the current one; older ones stay listed.", 17, Color.web("#c9b98a"));
        hint.setLayoutX(74);
        hint.setLayoutY(104);
        Button back = Fx.button("Case Files", () -> App.show(new CaseScreen()));
        back.setPrefWidth(190);
        back.setLayoutX(App.W - 190 - 70);
        back.setLayoutY(48);

        entries.setPadding(new Insets(20, 30, 20, 30));
        entries.setPrefWidth(1110);
        entries.setStyle("-fx-background-color: #f1e8cc;");
        ScrollPane page = new ScrollPane(entries);
        page.setLayoutX(70);
        page.setLayoutY(155);
        page.setPrefSize(1140, 530);
        page.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        page.setFocusTraversable(false);
        page.setStyle("-fx-background: #f1e8cc; -fx-background-color: #f1e8cc;");
        getChildren().addAll(bg, shade, title, hint, back, page);

        final int pid = Session.pid;
        App.BG.execute(() -> {
            List<CaseEndingRecord> all = EndingStore.all(pid);
            Set<String> solved = SaveStore.solvedCases(pid);
            Platform.runLater(() -> show(all, solved));
        });
    }

    private void show(List<CaseEndingRecord> all, Set<String> solved) {
        Map<String, CaseEndingRecord> current = EndingHistory.currentAll(all);
        entries.getChildren().clear();
        for (CaseDefinition def : CaseRegistry.get().all()) {
            if (def.file == null || EndingHistoryScreen.class.getResource(def.file) == null) continue;
            List<CaseEndingRecord> mine = new ArrayList<>();
            for (CaseEndingRecord r : all) if (r.caseId().equals(def.id)) mine.add(r);
            boolean done = solved.contains(def.id);
            boolean known = def.available || done || !mine.isEmpty();     // an unreleased file keeps its name hidden

            CaseEndingRecord now = current.get(def.id);
            Label head = text(def.label() + "  -  " + (known ? def.title : "Not yet released"), 20, INK);
            head.setStyle("-fx-font-weight: bold;");
            Label state = text(done ? "COMPLETED" : "NOT COMPLETED", 15, done ? RED : FADED);
            Label ending = text("Ending: " + (now == null ? "Unknown"
                    : now.endingTitle() + "   (" + now.typeLabel() + ", " + now.completedAt() + ")"), 18, INK);
            VBox box = new VBox(3, head, state, ending);
            for (CaseEndingRecord r : mine)
                if (!r.equals(now))
                    box.getChildren().add(text((r.completed() ? "Earlier:  " : "Attempt:  ") + r.endingTitle()
                            + "   (" + r.typeLabel() + ", " + r.completedAt() + ")", 14, FADED));
            box.setPadding(new Insets(0, 0, 10, 0));
            box.setStyle("-fx-border-color: #c9bb93; -fx-border-width: 0 0 2 0;");
            entries.getChildren().add(box);
        }
    }

    private static Label text(String s, double size, Color color) {
        Label l = Fx.label(s, size, color);
        l.setWrapText(true);
        l.setMaxWidth(1040);
        return l;
    }

    @Override public void key(KeyEvent e) {
        super.key(e);
        if (e.getCode() == KeyCode.ESCAPE) App.show(new CaseScreen());
    }
}
