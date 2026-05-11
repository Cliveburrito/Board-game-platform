package org.example.games.catan.client.graphics.side_panel;

import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import org.kordamp.ikonli.javafx.FontIcon;

public class PlayerCard extends VBox {

    // Keep references so the UI can update from client-side snapshot state.
    private final StatIconView resourceStats;
    private final StatIconView devCardStats;
    private final StatIconView armyStats;
    private final StatIconView roadStats;
    private final Label vpLabel;
    private final String storedColorHex;

    public PlayerCard(String playerName, String colorHex, boolean isActive) {
        this.storedColorHex = colorHex.replace("0x", "#");
        this.setMaxWidth(Double.MAX_VALUE);
        this.getStyleClass().add("player-card");
        if (isActive) {
            this.getStyleClass().add("player-card-active");
        }

        // --- ROW 1: Header (Avatar, Name, VP) ---
        HBox header = new HBox(10);
        header.setAlignment(Pos.CENTER_LEFT);

        // Player Icon
        FontIcon userIcon = new FontIcon("fas-user-circle");
        userIcon.setIconSize(35);
        userIcon.setIconColor(Color.web(colorHex));

        // Name and VP VBox
        VBox nameAndVP = new VBox(2);
        Label name = new Label(playerName.toUpperCase());
        name.setFont(Font.font("Verdana", FontWeight.BOLD, 14));
        name.getStyleClass().add("player-name");
        name.setTextFill(Color.web(storedColorHex));
        name.setMaxWidth(145);
        name.setWrapText(true);

        // Victory Points Row (Star + Number)
        HBox vpRow = new HBox(5);
        vpRow.setAlignment(Pos.CENTER_LEFT);
        FontIcon starIcon = new FontIcon("fas-star");
        starIcon.setIconSize(12);
        starIcon.setIconColor(Color.ORANGE);

        vpLabel = new Label("0"); // Initial VP
        vpLabel.setFont(Font.font("Verdana", FontWeight.BOLD, 13));
        vpLabel.getStyleClass().add("player-vp");
        vpRow.getChildren().addAll(vpLabel, starIcon);

        nameAndVP.getChildren().addAll(name, vpRow);

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        // Online Status / Flag
        FontIcon statusIcon = new FontIcon("fas-circle");
        statusIcon.setIconColor(Color.LIMEGREEN);
        statusIcon.setIconSize(12);

        header.getChildren().addAll(userIcon, nameAndVP, spacer, statusIcon);

        // --- ROW 2: The 4 Big Stat Icons ---
        HBox statsRow = new HBox(6);
        statsRow.setAlignment(Pos.CENTER);
        statsRow.setFillHeight(false);

        // Using our custom StatIconView from previous steps
        resourceStats = new StatIconView("RESOURCES", 0);
        devCardStats = new StatIconView("DEV_CARDS", 0);
        armyStats = new StatIconView("ARMY", 0);
        roadStats = new StatIconView("ROAD", 0);

        statsRow.getChildren().addAll(resourceStats, devCardStats, armyStats, roadStats);

        // --- ROW 3: Resource Grid (Small icons on the right) ---
        // This mirrors the small road/settlement/city counts in your screenshot
        HBox footer = new HBox();
        footer.setAlignment(Pos.BOTTOM_RIGHT);
        footer.getChildren().add(createResourceGrid());

        // Assembly
        this.getChildren().addAll(header, statsRow, footer);
    }

    public StatIconView getResourceStats() {
        return resourceStats;
    }

    public StatIconView getArmyStats() {
        return armyStats;
    }

    public StatIconView getDevCardStats() {
        return devCardStats;
    }

    public StatIconView getRoadStats() {
        return roadStats;
    }


    private GridPane createResourceGrid() {
        GridPane grid = new GridPane();
        grid.setHgap(8);
        grid.setVgap(2);
        grid.setAlignment(Pos.CENTER_RIGHT);

        // You can use Mini versions of StatIconView here or basic ImageViews
        // For now, let's keep it simple as a placeholder
        return grid;
    }

    // --- Helper Methods to update the UI ---
    public void updateStats(int res, int dev, int army, int roads, int vp) {
        resourceStats.setCount(res);
        devCardStats.setCount(dev);
        armyStats.setCount(army);
        roadStats.setCount(roads);
        vpLabel.setText(String.valueOf(vp));
    }

    /**
     * Updates the card's border and glow to show if it's currently this player's turn.
     */
    public void setActiveTurn(boolean active) {
        if (active) {
            if (!getStyleClass().contains("player-card-active")) {
                getStyleClass().add("player-card-active");
            }
        } else {
            getStyleClass().remove("player-card-active");
        }
    }
}
