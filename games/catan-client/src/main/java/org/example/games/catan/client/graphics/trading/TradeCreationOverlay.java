package org.example.games.catan.client.graphics.trading;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import org.example.games.catan.client.GameClientFacade;
import org.example.games.catan.core.commands.GameCommand;
import org.example.games.catan.client.graphics.ResourceForTrade;
import org.example.games.catan.client.graphics.TextureLoader;
import org.example.games.catan.core.models.Resource;
import org.kordamp.ikonli.javafx.FontIcon;

import java.util.HashMap;
import java.util.Map;

public class TradeCreationOverlay extends StackPane {

    private final Map<Resource, Integer> giving = new HashMap<>();
    private final Map<Resource, Integer> wanting = new HashMap<>();
    private final GameClientFacade clientFacade;

    public TradeCreationOverlay(GameClientFacade clientFacade, Runnable onClose) {
        this.clientFacade = clientFacade;

        // --- Main Container (MASSIVELY SHRUNK) ---
        VBox mainBox = new VBox(8); // Tighter spacing (was 15)
        mainBox.setPadding(new Insets(10)); // Smaller padding (was 20)
        mainBox.setMaxWidth(210);
        mainBox.setMaxHeight(360);
        mainBox.getStyleClass().addAll("overlay-card", "trade-creation-overlay");

        // --- Header (Smaller Font) ---
        HBox header = new HBox(40); // Tighter spacing (was 100)
        header.setAlignment(Pos.CENTER);
        Label giveLabel = new Label("Give");
        Label receiveLabel = new Label("Want"); // "Want" is shorter than "Receive"
        giveLabel.getStyleClass().add("overlay-section-title");
        receiveLabel.getStyleClass().add("overlay-section-title");
        header.getChildren().addAll(giveLabel, receiveLabel);

        // --- The 5 Resource Rows ---
        VBox rowsContainer = new VBox(5); // Tighter spacing between rows (was 10)
        for (Resource res : Resource.values()) {
            if (res == Resource.DESERT || res == Resource.WILDCARD) continue;
            rowsContainer.getChildren().add(createResourceRow(res));
        }

        // --- Bottom Buttons (Smaller and compact) ---
        HBox buttonStrip = new HBox(10);
        buttonStrip.setAlignment(Pos.CENTER);

        Button proposeBtn = new Button("Offer"); // Short text (was "Propose Trade")
        proposeBtn.getStyleClass().add("overlay-button-success");
        proposeBtn.setOnAction(e -> {
            clientFacade.send(new GameCommand.ProposeTrade(
                    clientFacade.getLocalPlayerId(),
                    new HashMap<>(giving),
                    new HashMap<>(wanting)));
            onClose.run();
        });

        Button cancelBtn = new Button("X"); // Simple Close button
        cancelBtn.getStyleClass().add("overlay-button-danger");
        cancelBtn.setOnAction(e -> onClose.run());

        buttonStrip.getChildren().addAll(cancelBtn, proposeBtn);

        mainBox.getChildren().addAll(header, rowsContainer, buttonStrip);
        mainBox.setAlignment(Pos.TOP_CENTER);

        this.getChildren().add(mainBox);
        this.setAlignment(Pos.CENTER_LEFT); // Center internal VBox in the StackPane
    }

    private HBox createResourceRow(Resource res) {
        HBox row = new HBox(15); // Tighter spacing (was 40)
        row.setAlignment(Pos.CENTER);

        // LEFT SIDE (Give)
        StackPane giveIcon = buildResourceBadge(res, giving, true);

        // RIGHT SIDE (Want)
        StackPane receiveIcon = buildResourceBadge(res, wanting, false);

        row.getChildren().addAll(giveIcon, receiveIcon);
        return row;
    }

    private StackPane buildResourceBadge(Resource res, Map<Resource, Integer> map, boolean isGiveSide) {
        StackPane container = new StackPane();
        container.setPrefSize(60, 45); // Set tiny fixed size to constrain overlap
        container.getStyleClass().add("overlay-resource-token");

        // The Resource Image (MASSIVELY SHRUNK)
        ImageView img = new ResourceForTrade(res);
        img.setFitWidth(30); // Was 60
        img.setPreserveRatio(true);
        img.setOpacity(0.4); // Starts dimmer

        // The Quantity Badge (Smaller circle and font)
        Label countLabel = new Label("0");
        countLabel.getStyleClass().add("overlay-token-label");
        countLabel.setStyle("-fx-background-color: rgba(255,255,255,0.92); -fx-background-radius: 10; -fx-padding: 1 5;");
        countLabel.setVisible(false);

        // The Add Arrow (Smaller icon)
        FontIcon arrow = new FontIcon(isGiveSide ? "fas-arrow-right" : "fas-arrow-left");
        arrow.setIconColor(isGiveSide ? Color.valueOf("#b22222") : Color.valueOf("#228b22")); // Firebrick and ForestGreen
        arrow.setIconSize(14); // Was 20
        arrow.setOpacity(0.6);

        // Right side arrow needs careful alignment so it doesn't block the number
        StackPane.setAlignment(arrow, isGiveSide ? Pos.CENTER_LEFT : Pos.CENTER_RIGHT);
        StackPane.setAlignment(countLabel, Pos.BOTTOM_CENTER);

        // Clicking logic
        container.setOnMouseClicked(e -> {
            // Right click = remove, Left click = add
            if (e.getButton() == javafx.scene.input.MouseButton.SECONDARY) {
                int current = map.getOrDefault(res, 0);
                if (current > 0) map.put(res, current - 1);
            } else {
                map.put(res, map.getOrDefault(res, 0) + 1);
            }

            // Update visuals
            int count = map.getOrDefault(res, 0);
            if (count > 0) {
                img.setOpacity(1.0);
                arrow.setOpacity(1.0);
                countLabel.setText(String.valueOf(count));
                countLabel.setVisible(true);
                container.getStyleClass().remove("overlay-token-dim");
            } else {
                img.setOpacity(0.4);
                arrow.setOpacity(0.6);
                countLabel.setVisible(false);
                if (!container.getStyleClass().contains("overlay-token-dim")) {
                    container.getStyleClass().add("overlay-token-dim");
                }
            }
        });

        container.getStyleClass().add("overlay-token-dim");

        container.getChildren().addAll(img, arrow, countLabel);
        return container;
    }
}
