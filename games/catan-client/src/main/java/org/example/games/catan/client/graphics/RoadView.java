package org.example.games.catan.client.graphics;

import javafx.geometry.Rectangle2D;
import javafx.scene.image.ImageView;
import javafx.scene.layout.Pane;

public class RoadView extends Pane {
    private static final double CELL_SIZE = 200;
    private final ImageView sprite;

    public RoadView(String clr) {
        String color = ExtractHumanColor.getColor(clr);
        sprite = new ImageView(TextureLoader.getItems());

        int row = getColorRow(color);
        int col = getColorColumn(color);

        double x = col * CELL_SIZE;
        double y = row * CELL_SIZE;

        sprite.setViewport(new Rectangle2D(x, y, CELL_SIZE, CELL_SIZE));

        double displaySize = 30;

        sprite.setFitWidth(displaySize);
        sprite.setPreserveRatio(true);

        getChildren().add(sprite);
    }

    private int getColorColumn(String color) {
        return switch (color.toUpperCase()) {
            case "RED", "WHITE" -> 0;
            case "BLUE", "BROWN" -> 3;
            default -> throw new IllegalArgumentException("FALSE");
        };
    }

    private int getColorRow(String color) {
        return switch (color.toUpperCase()) {
            case "RED", "BROWN" -> 3;
            case "WHITE", "BLUE" -> 4;
            default -> 0;
        };
    }
}

