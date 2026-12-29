package game.ui;

import game.engine.Story;

import javafx.animation.FadeTransition;
import javafx.animation.PauseTransition;
import javafx.animation.ScaleTransition;
import javafx.animation.SequentialTransition;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.image.ImageView;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.util.Duration;

/** Looks closely at one object, fades to black and shows the next case's title. A click moves on. */
public final class TeaserScreen extends Screen {
    private final Runnable next;
    private final SequentialTransition play;
    private boolean left;

    public TeaserScreen(Story.Teaser teaser, Runnable next) {
        this.next = next;
        setStyle("-fx-background-color: #000000;");
        ImageView object = new ImageView(Fx.img(teaser.img));
        object.setPreserveRatio(true);
        object.setFitHeight(360);
        object.setLayoutX((App.W - 360 * object.getImage().getWidth() / object.getImage().getHeight()) / 2);
        object.setLayoutY((App.H - 360) / 2.0);

        Label number = new Label(teaser.number);
        number.setFont(Fx.serif(30));
        number.setStyle("-fx-font-size: 30px;");
        number.setTextFill(Color.web("#CCCCCC"));
        Label title = new Label(teaser.title);
        title.setFont(Fx.serif(46));
        title.setStyle("-fx-font-size: 46px;");
        title.setTextFill(Color.web("#C6A66B"));
        VBox card = new VBox(18, number, title);
        card.setAlignment(Pos.CENTER);
        card.setPrefSize(App.W, App.H);
        card.setOpacity(0);
        getChildren().addAll(object, card);

        ScaleTransition closer = new ScaleTransition(Duration.seconds(3.5), object);
        closer.setToX(1.6);
        closer.setToY(1.6);
        FadeTransition black = new FadeTransition(Duration.seconds(1.5), object);
        black.setToValue(0);
        FadeTransition name = new FadeTransition(Duration.seconds(1.5), card);
        name.setToValue(1);
        play = new SequentialTransition(closer, black, name, new PauseTransition(Duration.seconds(3.5)));
        play.setOnFinished(e -> skip());
        play.play();
        setOnMouseClicked(e -> skip());
    }

    private void skip() {
        if (left) return;
        left = true;
        play.stop();
        next.run();
    }
}
