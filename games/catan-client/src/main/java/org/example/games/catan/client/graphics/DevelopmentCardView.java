package org.example.games.catan.client.graphics;

import javafx.animation.ScaleTransition;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.Pane;
import javafx.scene.layout.StackPane;
import javafx.util.Duration;
import org.example.games.catan.core.models.DevelopmentCard;
import org.example.games.catan.core.models.DevelopmentCardType;

public class DevelopmentCardView extends StackPane {
    private final DevelopmentCard card;

    public DevelopmentCard getCard() {
        return card;
    }

    public DevelopmentCardView(DevelopmentCard card) {
        this.card = card;
        initialize(TextureLoader.getDevelopmentCard(card.getType()));
    }

    public DevelopmentCardView(DevelopmentCardType cardType) {
        this.card = null;
        initialize(TextureLoader.getDevelopmentCard(cardType));
    }

    private void initialize(Image image) {
        ImageView view = new ImageView(image);
        view.setFitHeight(100); // Nice large size

        view.setPreserveRatio(true);
        getChildren().add(view);

        // Hover Effect: Scale up and lift
        ScaleTransition grow = new ScaleTransition(Duration.millis(100), this);

        setOnMouseEntered(e -> {
            grow.setToX(1.45);
            grow.setToY(1.45);
            setTranslateY(-30);
            grow.playFromStart();
        });

        setOnMouseExited(e -> {
            grow.setToX(1.0);
            grow.setToY(1.0);
            setTranslateY(0);
            grow.playFromStart();
        });
    }
}
