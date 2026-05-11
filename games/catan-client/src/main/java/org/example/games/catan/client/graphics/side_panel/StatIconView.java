package org.example.games.catan.client.graphics.side_panel;

import javafx.geometry.Point2D;
import javafx.geometry.Pos;
import javafx.geometry.Rectangle2D;
import javafx.scene.effect.ColorAdjust;
    import javafx.scene.control.Label;
import javafx.scene.image.ImageView;
import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import org.example.games.catan.client.graphics.TextureLoader;

public class StatIconView extends StackPane {
    private static final double CELL_SIZE = 200;
    private static final double ICON_SIZE = 34;
    private static final double VIEW_WIDTH = 50;
    private static final double VIEW_HEIGHT = 52;

    private final ImageView iconView;
    private final Label countLabel;
    private final ColorAdjust grayscaleEffect = new ColorAdjust();
    private final String baseStatName;

    public StatIconView(String statName, int initialValue) {
        this.baseStatName = statName.toUpperCase();

        // 1. Constrain container size
        this.setMaxSize(VIEW_WIDTH, VIEW_HEIGHT);
        this.setMinSize(VIEW_WIDTH, VIEW_HEIGHT);
        this.setPrefSize(VIEW_WIDTH, VIEW_HEIGHT);

        // 2. Setup the Icon
        this.iconView = new ImageView(TextureLoader.getItems());
        this.iconView.setFitHeight(ICON_SIZE);
        this.iconView.setPreserveRatio(true);
        updateIconViewport(baseStatName);

        this.countLabel = new Label();
        this.countLabel.setFont(Font.font("Verdana", FontWeight.BOLD, 13));
        this.countLabel.setTextFill(Color.WHITE);
        this.countLabel.getStyleClass().add("stat-count");
        this.countLabel.setMinWidth(22);
        this.countLabel.setAlignment(Pos.CENTER);

        // 4. Layout
        this.getChildren().addAll(iconView, countLabel);
        StackPane.setAlignment(iconView, Pos.TOP_CENTER);
        StackPane.setAlignment(countLabel, Pos.BOTTOM_CENTER);

        setCount(initialValue);
    }

    public void setCount(int value) {
        if (value <= 0) {
            countLabel.setText("");
            countLabel.setVisible(false);

            grayscaleEffect.setSaturation(-1.0);
            grayscaleEffect.setBrightness(-0.2);
            iconView.setEffect(grayscaleEffect);
            iconView.setOpacity(0.5);
        } else {
            countLabel.setText(String.valueOf(value));
            countLabel.setVisible(true);

            iconView.setEffect(null);
            iconView.setOpacity(1.0);
        }
    }

    public void incrementCount() {
        String value = countLabel.getText();
        int i = value == null || value.isBlank() ? 0 : Integer.parseInt(value);
        setCount(i + 1);
    }

    public void setAchievementActive(boolean hasAchievement) {
        if (hasAchievement) {
            // Shift viewport to the special achievement icons
            if (baseStatName.equals("ROAD")) updateIconViewport("LONGEST_ROAD");
            if (baseStatName.equals("ARMY")) updateIconViewport("LARGEST_ARMY");
        } else {
            // Shift viewport BACK to the standard icons!
            if (baseStatName.equals("ROAD")) updateIconViewport("ROAD");
            if (baseStatName.equals("ARMY")) updateIconViewport("ARMY");
        }
    }

    private void updateIconViewport(String statKey) {
        Point2D grid = getColRow(statKey);
        iconView.setViewport(new Rectangle2D(
                grid.getX() * CELL_SIZE,
                grid.getY() * CELL_SIZE,
                CELL_SIZE,
                CELL_SIZE
        ));
    }

    private Point2D getColRow(String statName) {
        return switch (statName) {
            case "RESOURCES" -> new Point2D(0, 2);
            case "DEV_CARDS" -> new Point2D(1, 2);
            case "ARMY" -> new Point2D(2, 2);
            case "ROAD" -> new Point2D(3, 2);
            case "LARGEST_ARMY" -> new Point2D(4, 2);
            case "LONGEST_ROAD" -> new Point2D(5, 2);
            default -> new Point2D(0, 0);
        };
    }
}
