package game.ui;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.Slider;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Pane;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;

/** Settings: Gameplay / Audio / Display / Language. Everything is English except the language names. */
public final class SettingsPanel {
    private SettingsPanel() {}

    public static Pane create(Runnable onClose) {
        Pane box = new Pane();
        box.getStyleClass().add("panel");
        box.setPrefSize(1000, 560);
        box.setMinSize(1000, 560);
        box.setMaxSize(1000, 560);

        Label title = new Label(UiText.of("SETTINGS"));
        title.setFont(Fx.serif(34));
        title.setTextFill(Color.web("#f1e8cc"));
        title.setLayoutX(44);
        title.setLayoutY(30);
        Button x = new Button("✕");
        x.setStyle("-fx-background-color: transparent; -fx-text-fill: #f1e8cc; -fx-font-size: 28px;");
        x.setFocusTraversable(false);
        Cursors.handButton(x);
        x.setLayoutX(940);
        x.setLayoutY(14);
        x.setOnAction(e -> { App.sfx("click"); onClose.run(); });
        HBox tabs = new HBox(24);
        tabs.setLayoutX(44);
        tabs.setLayoutY(100);
        VBox body = new VBox();
        body.setLayoutX(44);
        body.setLayoutY(160);
        body.setPrefWidth(912);
        box.getChildren().addAll(title, x, tabs, body);

        String[] names = {"GENERAL", "AUDIO", "LANGUAGE"};
        int[] cur = {0};
        Runnable[] draw = new Runnable[1];
        draw[0] = () -> {
            tabs.getChildren().clear();
            for (int i = 0; i < names.length; i++) {
                final int idx = i;
                Button b = new Button(names[i]);
                b.getStyleClass().addAll("tab-btn", idx == cur[0] ? "tab-on" : "tab-off");
                b.setFocusTraversable(false);
                Cursors.handButton(b);
                b.setOnAction(e -> { App.sfx("click"); cur[0] = idx; draw[0].run(); });
                tabs.getChildren().add(b);
            }
            body.getChildren().clear();
            Settings s = Session.settings;
            switch (cur[0]) {
                case 0 -> {
                    body.getChildren().add(seg(UiText.of("Fullscreen  (F11)"), new String[][]{{"off", UiText.of("Off")}, {"on", UiText.of("On")}},
                            () -> s.full ? "on" : "off", v -> { s.full = "on".equals(v); App.applySettings(); }, draw[0]));
                    body.getChildren().add(howToPlayRow(box));
                    body.getChildren().add(backupRow());
                    body.getChildren().add(startOverRow(box));
                }
                case 1 -> {
                    body.getChildren().add(slider(UiText.of("Master volume"), s.master, v -> { s.master = v; App.applySettings(); }));
                    body.getChildren().add(slider(UiText.of("Music volume"), s.music, v -> { s.music = v; App.applySettings(); }));
                    body.getChildren().add(slider(UiText.of("Effects volume"), s.sfx, v -> { s.sfx = v; App.applySettings(); }));
                }
                default -> body.getChildren().add(seg(UiText.of("Dialogue language"), new String[][]{{"en", UiText.of("English")}, {"my", "မြန်မာ"}, {"ja", "日本語"}},
                        () -> s.lang, v -> s.lang = v, draw[0]));
            }
        };
        draw[0].run();
        return box;
    }

    /** Opens the How To Play card on top of this panel (its button closes it again). */
    private static HBox howToPlayRow(Pane box) {
        Button open = new Button(UiText.of("Open"));
        open.getStyleClass().add("btn");
        open.setFocusTraversable(false);
        Cursors.handButton(open);
        open.setOnAction(e -> {
            App.sfx("click");
            Pane[] card = new Pane[1];
            card[0] = HowToPlayPanel.create("Back", () -> box.getChildren().remove(card[0]));
            box.getChildren().add(card[0]);
        });
        HBox r = row(UiText.of("How to play"), new HBox());
        r.getChildren().set(1, new HBox(8, open));
        return r;
    }

    /** Destructive: wipe every save file and start the whole game again (behind a confirm card). */
    private static HBox startOverRow(Pane box) {
        Button del = new Button(UiText.of("Delete progress"));
        del.getStyleClass().addAll("btn", "btn-red");
        del.setFocusTraversable(false);
        Cursors.handButton(del);
        del.setOnAction(e -> { App.sfx("click"); showWipeConfirm(box); });
        HBox r = row(UiText.of("Start over"), new HBox());
        r.getChildren().set(1, new HBox(8, del));
        return r;
    }

    /** Dark overlay + confirm card: export first, delete everything, or cancel. */
    private static void showWipeConfirm(Pane box) {
        StackPane shade = new StackPane();
        shade.setPrefSize(1000, 560);
        shade.setMinSize(1000, 560);
        shade.setMaxSize(1000, 560);
        shade.setStyle("-fx-background-color: rgba(0,0,0,0.72);");
        shade.setOnMouseClicked(e -> e.consume());

        VBox card = new VBox(18);
        card.getStyleClass().add("panel");
        card.setAlignment(Pos.TOP_LEFT);
        card.setPadding(new Insets(26, 32, 26, 32));
        card.setPrefWidth(700);
        card.setMinWidth(700);
        card.setMaxWidth(700);
        card.setMaxHeight(Region.USE_PREF_SIZE);

        Label title = new Label(UiText.of("DELETE ALL PROGRESS?"));
        title.setFont(Fx.serif(28));
        title.setTextFill(Color.web("#f1e8cc"));
        title.setMinHeight(Region.USE_PREF_SIZE);

        Label body = Fx.label("Your detective, every solved case, your notebook, career records, ranks, badges "
                + "and all automatic backups will be deleted, and the game will start again from the beginning.\n\n"
                + "This cannot be undone. Export a backup first if you might want your progress back.",
                17, Color.web("#d8c89a"));
        body.setWrapText(true);
        body.setPrefWidth(636);
        body.setMaxWidth(636);
        body.setMinHeight(Region.USE_PREF_SIZE);

        Button export = new Button(UiText.of("Export first"));
        Button wipe = new Button(UiText.of("Delete everything"));
        Button cancel = new Button(UiText.of("Cancel"));
        for (Button b : new Button[]{export, wipe, cancel}) {
            b.setFocusTraversable(false);
            Cursors.handButton(b);
        }
        export.getStyleClass().add("btn");
        wipe.getStyleClass().addAll("btn", "btn-red");
        cancel.getStyleClass().add("btn");
        export.setPrefWidth(175);
        wipe.setPrefWidth(240);
        cancel.setPrefWidth(140);

        export.setOnAction(e -> { App.sfx("click"); exportBackup(); });
        cancel.setOnAction(e -> { App.sfx("click"); box.getChildren().remove(shade); });
        wipe.setOnAction(e -> {
            App.sfx("click");
            box.getChildren().remove(shade);
            App.BG.execute(() -> {
                String err = game.db.Db.wipeAll();
                javafx.application.Platform.runLater(() -> {
                    if (err != null) { info("Could not delete the save:\n" + err); return; }
                    App.startFresh();
                });
            });
        });

        HBox actions = new HBox(12, export, wipe, cancel);
        actions.setAlignment(Pos.CENTER_RIGHT);

        card.getChildren().addAll(title, body, actions);
        shade.getChildren().add(card);
        box.getChildren().add(shade);
    }

    /** Export / import the whole save (progress, notes, settings) as one file. */
    private static HBox backupRow() {
        Button exp = new Button(UiText.of("Export"));
        Button imp = new Button(UiText.of("Import"));
        for (Button b : new Button[]{exp, imp}) { b.getStyleClass().add("btn"); b.setFocusTraversable(false); Cursors.handButton(b); }
        exp.setOnAction(e -> { App.sfx("click"); exportBackup(); });
        imp.setOnAction(e -> { App.sfx("click"); importBackup(); });
        HBox r = row(UiText.of("Backup your save"), new HBox());
        r.getChildren().set(1, new HBox(8, exp, imp));
        return r;
    }

    private static void exportBackup() {
        javafx.stage.FileChooser fc = new javafx.stage.FileChooser();
        fc.setTitle(UiText.of("Export backup"));
        fc.setInitialFileName("BeyondJudgement_backup_" + java.time.LocalDate.now() + ".db");
        fc.getExtensionFilters().add(new javafx.stage.FileChooser.ExtensionFilter("Beyond Judgement backup (*.db)", "*.db"));
        java.io.File f = fc.showSaveDialog(App.stage());
        if (f == null) return;
        App.saveSettings();                                    // make sure the latest settings are in the file first
        App.BG.execute(() -> {
            String err = null;
            try { game.db.Backup.exportTo(f.toPath()); } catch (Exception ex) { err = ex.getMessage(); }
            final String e2 = err;
            javafx.application.Platform.runLater(() -> info(e2 == null ? "Backup saved:\n" + f.getName() : "Backup failed:\n" + e2));
        });
    }

    private static void importBackup() {
        javafx.stage.FileChooser fc = new javafx.stage.FileChooser();
        fc.setTitle(UiText.of("Import backup"));
        fc.getExtensionFilters().add(new javafx.stage.FileChooser.ExtensionFilter("Beyond Judgement backup (*.db)", "*.db"));
        java.io.File f = fc.showOpenDialog(App.stage());
        if (f == null) return;
        App.BG.execute(() -> {
            String problem = game.db.Backup.check(f.toPath());
            javafx.application.Platform.runLater(() -> {
                if (problem != null) { info(problem); return; }
                javafx.scene.control.Alert a = new javafx.scene.control.Alert(javafx.scene.control.Alert.AlertType.CONFIRMATION,
                        "Replace your current progress with this backup?\nYour current save is kept as backup/before_import.db.",
                        javafx.scene.control.ButtonType.OK, javafx.scene.control.ButtonType.CANCEL);
                a.setHeaderText(UiText.of("Import backup"));
                if (a.showAndWait().orElse(javafx.scene.control.ButtonType.CANCEL) != javafx.scene.control.ButtonType.OK) return;
                App.BG.execute(() -> {
                    String err = null;
                    try { game.db.Backup.importFrom(f.toPath()); } catch (Exception ex) { err = ex.getMessage(); }
                    final String e2 = err;
                    javafx.application.Platform.runLater(() -> { if (e2 != null) info("Import failed:\n" + e2); else App.reloadAfterImport(); });
                });
            });
        });
    }

    private static void info(String text) {
        javafx.scene.control.Alert a = new javafx.scene.control.Alert(javafx.scene.control.Alert.AlertType.INFORMATION, text);
        a.setHeaderText(null);
        a.showAndWait();
    }

    private interface Getter { String get(); }
    private interface Setter { void set(String v); }
    private interface IntSetter { void set(int v); }

    private static HBox row(String label, Region control) {
        Label l = Fx.label(label, 22, Color.web("#d8c89a"));
        l.setPrefWidth(340);
        HBox r = new HBox(24, l, control);
        r.setAlignment(Pos.CENTER_LEFT);
        r.setPadding(new Insets(14, 0, 14, 0));
        r.getStyleClass().add("row-sep");
        return r;
    }

    private static HBox seg(String label, String[][] options, Getter get, Setter set, Runnable redraw) {
        HBox opts = new HBox(8);
        for (String[] o : options) {
            Button b = new Button(o[1]);
            b.getStyleClass().add("btn");
            b.setStyle(Fx.cssFont(o[0]));          // inline family beats .btn CSS (Myanmar/Japanese need their own font)
            if (o[0].equals(get.get())) b.getStyleClass().add("btn-on");
            b.setFocusTraversable(false);
            Cursors.handButton(b);
            b.setOnAction(e -> { App.sfx("click"); set.set(o[0]); redraw.run(); });
            opts.getChildren().add(b);
        }
        HBox r = row(label, new HBox());
        r.getChildren().set(1, opts);
        return r;
    }

    private static HBox slider(String label, int value, IntSetter set) {
        Slider sl = new Slider(0, 100, value);
        sl.setPrefWidth(320);
        Cursors.hand(sl);
        Label val = Fx.label(String.valueOf(value), 20, Color.WHITE);
        val.setPrefWidth(40);
        sl.valueProperty().addListener((o, a, b) -> { int v = (int) Math.round(b.doubleValue()); val.setText(String.valueOf(v)); set.set(v); });
        HBox holder = new HBox(24, sl, val);
        holder.setAlignment(Pos.CENTER_LEFT);
        HBox r = row(label, new HBox());
        r.getChildren().set(1, holder);
        return r;
    }
}
