package org.example.games.catan.client.graphics;

import javafx.animation.ScaleTransition;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;
import javafx.util.Duration;

public class BuildInfoView extends StackPane {
    private String color;
    private final ImageView imageView;

    public BuildInfoView(String color) {
        this.color = color;
        Image image = TextureLoader.getInfoBuild(color);
        this.imageView = new ImageView(image);
        imageView.setFitHeight(100);

        imageView.setPreserveRatio(true);
        getChildren().add(imageView);

        ScaleTransition grow = new ScaleTransition(Duration.millis(100), this);

        setOnMouseEntered(e -> {
            grow.setToX(2);
            grow.setToY(2);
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

    public void refresh(String color) {
        if (!this.color.equalsIgnoreCase(color)) {
            this.color = color;
            imageView.setImage(TextureLoader.getInfoBuild(color));
        }
    }
}
