package game.ui;

import javafx.geometry.Pos;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.control.Label;
import javafx.scene.layout.Pane;
import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;
import javafx.scene.text.TextAlignment;

/** Themed case file cards. Case 003 keeps its own card. Base size is 440 x 600. */
public final class CaseCardThemes {
    private CaseCardThemes() { }

    private record Theme(String bg, String edge, String ink, String accent, String font, String footer) { }

    private static Theme theme(int n) {
        return switch (n) {
            case 1 -> new Theme("#1f3d32", "#8a6238", "#eef3e6", "#f4dd8a", "Comic Sans MS", "SCHOOL RECORD // 001");
            case 2 -> new Theme("#14233f", "#c9a85c", "#eaf0ff", "#ffcf6b", "Consolas", "TICKET STUB // 002");
            case 4 -> new Theme("#cfc3a4", "#6e1a17", "#231a14", "#8c1f1a", "Courier New", "POLICE FILE 2016 // 004");
            case 5 -> new Theme("#17131a", "#b8933f", "#efe6d2", "#d9b45a", "Georgia", "GALLERY CATALOGUE // 005");
            case 6 -> new Theme("#e4cfa6", "#7a5530", "#3a2715", "#8e2f25", "Palatino Linotype", "PRIVATE LETTER // 006");
            case 7 -> new Theme("#231c2e", "#9a6fb0", "#f0e8f6", "#d7a6ec", "Georgia", "SWORN STATEMENT // 007");
            case 8 -> new Theme("#2b1d1a", "#c2703a", "#f6e6d4", "#f29a4a", "Georgia", "EVENING REPORT // 008");
            default -> new Theme("#1b1d22", "#555b66", "#aeb4bf", "#7d8594", "Consolas", String.format("SEALED // %03d", n));
        };
    }

    /**
     * Builds one card. All visible words come from the caller, so English and Myanmar both work.
     * onOpen may be null. Locked cards show art for a sealed file and ignore clicks.
     */
    public static Pane card(int number, String caseLabel, String title, String description,
                            String status, String ending, String stamp, boolean locked,
                            boolean myanmar, Runnable onOpen) {
        Theme t = theme(locked ? 0 : number);
        String footer = locked ? String.format("SEALED // %03d", number) : t.footer();
        String font = myanmar ? Fx.cssFont("my") : "-fx-font-family: '" + t.font() + "';";

        Canvas c = new Canvas(440, 600);
        GraphicsContext g = c.getGraphicsContext2D();
        box(g, 8, 8, 432, 592, "#000000");
        box(g, 0, 0, 432, 592, t.edge());
        box(g, 7, 7, 418, 578, t.bg());
        texture(g, number, t);
        for (int x = 28; x < 404; x += 16) box(g, x, 142, 10, 4, t.accent());
        g.save();
        g.translate(28, 330);
        art(g, locked ? 0 : number);
        g.restore();
        g.setStroke(Color.web(t.accent()));
        g.setLineWidth(3);
        g.strokeRect(28, 330, 376, 164);

        Pane p = new Pane(c);
        p.setPrefSize(440, 600);
        p.setMinSize(440, 600);
        p.setMaxSize(440, 600);

        p.getChildren().addAll(
                text(caseLabel, 28, 24, 376, 28, 18, t.accent(), font),
                fitted(title, 28, 56, 376, 82, 34, t.ink(), font + "-fx-font-weight: bold;"),
                fitted(description, 28, 158, 376, 160, 20, t.ink(), font),
                fitted(status, 28, 496, 230, 34, 14, t.accent(), font),
                fitted(ending, 28, 530, 230, 34, 14, t.ink(), font),
                text(footer, 28, 568, 250, 20, 12, t.accent(), "-fx-font-family: 'Consolas';"));

        Label s = new Label(stamp);
        s.setStyle(font + "-fx-font-size: 24px; -fx-font-weight: bold; -fx-text-fill: " + t.accent()
                + "; -fx-border-color: " + t.accent() + "; -fx-border-width: 4;");
        s.setAlignment(Pos.CENTER);
        s.setTextAlignment(TextAlignment.CENTER);
        StackPane holder = new StackPane(s);
        holder.setId("case-file-stamp");
        holder.setLayoutX(268);
        holder.setLayoutY(508);
        holder.setPrefSize(136, 52);
        holder.setRotate(-6);
        p.getChildren().add(holder);

        if (locked) p.setOpacity(0.65);
        else if (onOpen != null) {
            p.setStyle("-fx-cursor: hand;");
            p.setOnMouseClicked(e -> onOpen.run());
            p.setOnMouseEntered(e -> p.setTranslateY(-8));
            p.setOnMouseExited(e -> p.setTranslateY(0));
        }
        return p;
    }

    private static Label text(String s, double x, double y, double w, double h, double size, String color, String style) {
        Label l = new Label(s);
        l.setLayoutX(x);
        l.setLayoutY(y);
        l.setMinSize(w, h);
        l.setPrefSize(w, h);
        l.setMaxSize(w, h);
        l.setWrapText(true);
        l.setAlignment(Pos.TOP_LEFT);
        l.setStyle(style + "-fx-font-size: " + size + "px; -fx-text-fill: " + color + ";");
        return l;
    }

    /** Shrinks the font until the wrapped text fits its box, so nothing ends in "..." (including tall Myanmar lines). */
    private static Label fitted(String s, double x, double y, double w, double h, double size, String color, String style) {
        if (s == null || s.isEmpty()) return text(s, x, y, w, h, size, color, style);
        Label probe = new Label(s);
        probe.setMinWidth(w);
        probe.setPrefWidth(w);
        probe.setMaxWidth(w);
        probe.setWrapText(true);
        probe.setAlignment(Pos.TOP_LEFT);
        probe.setStyle(style + "-fx-font-size: " + size + "px; -fx-text-fill: " + color + ";");
        new javafx.scene.Scene(new javafx.scene.Group(probe));
        probe.applyCss();
        double fs = size;
        while (fs > 9 && probe.prefHeight(w) > h - 2) {
            fs -= 1;
            probe.setStyle(style + "-fx-font-size: " + fs + "px; -fx-text-fill: " + color + ";");
            probe.applyCss();
        }
        return text(s, x, y, w, h, fs, color, style);
    }

    private static void box(GraphicsContext g, double x, double y, double w, double h, String color) {
        g.setFill(Color.web(color));
        g.fillRect(x, y, w, h);
    }

    private static void texture(GraphicsContext g, int n, Theme t) {
        java.util.Random r = new java.util.Random(n * 31L);
        g.setFill(Color.web(t.ink(), 0.10));
        for (int i = 0; i < 260; i++) g.fillRect(8 + r.nextInt(103) * 4, 8 + r.nextInt(143) * 4, 4, 4);
    }

    /** Pixel art panel, 376 x 164. */
    private static void art(GraphicsContext g, int n) {
        java.util.Random r = new java.util.Random(n * 97L);
        switch (n) {
            case 1 -> { // school corridor and classroom door
                box(g, 0, 0, 376, 164, "#2a4a3d");
                box(g, 0, 120, 376, 44, "#5b4a36");
                for (int x = 0; x < 376; x += 32) box(g, x, 120 + (x / 32 % 2) * 22, Math.min(32, 376 - x), 22, "#6d5a42");
                for (int i = 0; i < 3; i++) {
                    box(g, 18 + i * 62, 28, 46, 46, "#cfe0c8");
                    box(g, 39 + i * 62, 28, 4, 46, "#3b2f22");
                    box(g, 18 + i * 62, 49, 46, 4, "#3b2f22");
                }
                box(g, 260, 20, 76, 100, "#7a5230");
                box(g, 272, 32, 52, 34, "#10201a");
                box(g, 314, 76, 8, 8, "#f4dd8a");
            }
            case 2 -> { // night train in rain
                box(g, 0, 0, 376, 164, "#0b1530");
                box(g, 0, 58, 376, 76, "#27344f");
                box(g, 0, 58, 376, 8, "#8c2f2b");
                for (int x = 14; x < 360; x += 60) {
                    box(g, x, 78, 40, 34, "#ffcf6b");
                    box(g, x + 18, 78, 4, 34, "#27344f");
                }
                box(g, 140, 92, 12, 20, "#141c30");
                for (int x = 24; x < 360; x += 60) box(g, x, 134, 20, 12, "#05070f");
                box(g, 0, 146, 376, 5, "#9aa3b5");
                g.setFill(Color.web("#9fc3ff", 0.55));
                for (int i = 0; i < 130; i++) {
                    int x = r.nextInt(370), y = r.nextInt(152);
                    g.fillRect(x, y, 2, 6);
                    g.fillRect(x - 2, y + 6, 2, 6);
                }
            }
            case 4 -> { // flat door left ajar
                box(g, 0, 0, 376, 164, "#4d463a");
                box(g, 0, 136, 376, 28, "#2f2a23");
                box(g, 134, 14, 108, 126, "#1e1812");
                box(g, 148, 24, 82, 114, "#f3d991");
                box(g, 148, 24, 58, 114, "#5a3a28");
                box(g, 156, 34, 42, 38, "#48301f");
                box(g, 156, 82, 42, 46, "#48301f");
                box(g, 194, 78, 7, 7, "#d9b45a");
                g.setFill(Color.web("#f3d991", 0.35));
                g.fillPolygon(new double[]{206, 230, 286, 214}, new double[]{138, 138, 164, 164}, 4);
                for (int x = 0; x < 376; x += 24) box(g, x, 148, 14, 8, "#d8b12c");
            }
            case 5 -> { // empty frame under a spotlight
                box(g, 0, 0, 376, 164, "#211a27");
                g.setFill(Color.web("#fff1c4", 0.16));
                g.fillPolygon(new double[]{170, 206, 300, 76}, new double[]{0, 0, 164, 164}, 4);
                box(g, 118, 28, 140, 104, "#b8933f");
                box(g, 126, 36, 124, 88, "#6f561f");
                box(g, 134, 44, 108, 72, "#2e2435");
                box(g, 164, 62, 48, 36, "#3a2f42");
                box(g, 168, 140, 40, 10, "#d9d2c0");
                for (int x : new int[]{40, 328}) {
                    box(g, x, 92, 8, 56, "#b8933f");
                    box(g, x - 4, 86, 16, 8, "#d9b45a");
                }
                box(g, 48, 100, 280, 4, "#8e2f3a");
            }
            case 6 -> { // torn photograph and wax seal
                box(g, 0, 0, 376, 164, "#8a6b47");
                box(g, 46, 22, 116, 122, "#f4ead2");
                box(g, 58, 34, 104, 88, "#9d8a6b");
                box(g, 92, 52, 32, 32, "#4c3d2c");
                box(g, 76, 86, 64, 36, "#4c3d2c");
                for (int y = 22; y < 144; y += 8) box(g, 162 - (y / 8 % 3) * 8, y, 28, 8, "#8a6b47");
                box(g, 214, 40, 124, 84, "#f4ead2");
                for (int y = 52; y < 92; y += 10) box(g, 226, y, 100, 3, "#7a5530");
                box(g, 254, 100, 40, 40, "#8e2f25");
                box(g, 246, 108, 56, 24, "#8e2f25");
                box(g, 264, 110, 20, 20, "#c2564a");
            }
            case 7 -> { // cracked mask
                box(g, 0, 0, 376, 164, "#171121");
                box(g, 140, 24, 96, 90, "#e6dcef");
                box(g, 156, 114, 64, 24, "#e6dcef");
                box(g, 156, 60, 22, 14, "#171121");
                box(g, 198, 60, 22, 14, "#171121");
                box(g, 170, 116, 36, 6, "#9a6fb0");
                for (int i = 0; i < 11; i++) box(g, 188 + (i % 2) * 8, 24 + i * 8, 6, 10, "#171121");
            }
            case 8 -> { // sunset over rooftops
                box(g, 0, 0, 376, 164, "#5b2f35");
                box(g, 0, 76, 376, 88, "#a4513a");
                box(g, 156, 52, 64, 64, "#f29a4a");
                for (int x = 0; x < 376; x += 47) {
                    int h = 34 + r.nextInt(42);
                    box(g, x, 164 - h, 44, h, "#1d1210");
                    box(g, x + 16, 176 - h, 8, 8, "#f6d27a");
                }
            }
            default -> { // sealed file
                box(g, 0, 0, 376, 164, "#111318");
                box(g, 160, 68, 56, 52, "#555b66");
                box(g, 168, 40, 8, 30, "#7d8594");
                box(g, 200, 40, 8, 30, "#7d8594");
                box(g, 176, 32, 24, 8, "#7d8594");
                box(g, 184, 84, 8, 20, "#111318");
            }
        }
    }
}
