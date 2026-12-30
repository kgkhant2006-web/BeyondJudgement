package game.ui;

import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.layout.FlowPane;
import javafx.stage.Stage;

/** Shows every themed card with sample text. */
public class CaseCardPreview extends Application {
    static FlowPane cards() {
        String[][] d = {
            {"1", "The Whisper Path", "A student has been found dead in the school toilet. Search the school, collect evidence and question everyone."},
            {"2", "Night Express", "A businessman is stabbed on a night train trapped by a landslide. Search his compartment and satchel, question six passengers again and again."},
            {"4", "The First Death", "Yangon, 2016. A man is found dead in his flat. Who came to see him?"},
            {"5", "The Second Precept", "Yangon. A painting vanishes on the eve of a private exhibition."},
            {"6", "The Borrowed Promise", "Yangon. A letter and a photograph accuse a respected chairwoman."},
            {"7", "The Price of a Lie", "Sample description."},
            {"8", "The Silent Evening", "Sample description."},
            {"9", "Locked", "This file is sealed."}};
        FlowPane f = new FlowPane(24, 24);
        f.setStyle("-fx-background-color: #0b0c16; -fx-padding: 24;");
        for (String[] c : d) {
            int n = Integer.parseInt(c[0]);
            boolean locked = n == 9;
            f.getChildren().add(CaseCardThemes.card(n, "CASE 00" + n, c[1], c[2],
                    n < 6 ? "COMPLETED" : "NOT COMPLETED", "Ending: Unknown",
                    locked ? "LOCKED" : n < 6 ? "CLOSED" : "OPEN", locked, false, null));
        }
        return f;
    }

    @Override public void start(Stage stage) {
        stage.setScene(new Scene(cards(), 1880, 1270));
        stage.show();
        String out = System.getProperty("shot");
        if (out != null) javafx.application.Platform.runLater(() -> {
            var img = stage.getScene().snapshot(null);
            var b = new java.awt.image.BufferedImage((int) img.getWidth(), (int) img.getHeight(), java.awt.image.BufferedImage.TYPE_INT_ARGB);
            for (int y = 0; y < b.getHeight(); y++)
                for (int x = 0; x < b.getWidth(); x++) b.setRGB(x, y, img.getPixelReader().getArgb(x, y));
            try { javax.imageio.ImageIO.write(b, "png", new java.io.File(out)); } catch (java.io.IOException e) { throw new RuntimeException(e); }
            javafx.application.Platform.exit();
        });
    }

    public static void main(String[] args) { launch(args); }
}
