package org.example.games.catan.client.graphics;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import org.example.games.catan.client.GameClientFacade;
import org.example.games.catan.core.commands.GameCommand;
import org.example.games.catan.core.models.Resource;

public class BankTradeOverlay extends StackPane {

    private Resource resourceToGive = null;
    private Resource resourceToReceive = null;
    private final GameClientFacade clientFacade;

    public BankTradeOverlay(GameClientFacade clientFacade, Runnable onClose) {
        this.clientFacade = clientFacade;

        // --- Main Container (Matches Player Trade Aesthetic) ---
        VBox mainBox = new VBox(10);
        mainBox.setPadding(new Insets(15));
        mainBox.setMaxWidth(250);
        mainBox.setMaxHeight(300);
        mainBox.getStyleClass().addAll("overlay-card", "bank-trade-overlay");

        // --- ROW 1: WHAT TO GIVE ---
        VBox giveSection = new VBox(5);
        giveSection.setAlignment(Pos.CENTER);
        Label giveLabel = new Label("Give to Bank / Port");
        giveLabel.getStyleClass().add("overlay-section-title");
        HBox giveBox = new HBox(5);
        giveBox.setAlignment(Pos.CENTER);
        giveSection.getChildren().addAll(giveLabel, giveBox);

        // --- ROW 2: WHAT TO RECEIVE ---
        VBox receiveSection = new VBox(5);
        receiveSection.setAlignment(Pos.CENTER);
        Label receiveLabel = new Label("Receive (1)");
        receiveLabel.getStyleClass().add("overlay-section-title");
        HBox receiveBox = new HBox(5);
        receiveBox.setAlignment(Pos.CENTER);
        receiveSection.getChildren().addAll(receiveLabel, receiveBox);

        // --- ROW 3: CONTROLS ---
        HBox controlBox = new HBox(10);
        controlBox.setAlignment(Pos.CENTER);

        Button confirmBtn = new Button("Trade");
        confirmBtn.getStyleClass().add("overlay-button-success");
        confirmBtn.setDisable(true);

        Button cancelBtn = new Button("Cancel");
        cancelBtn.getStyleClass().add("overlay-button-danger");

        // --- POPULATE RESOURCE ICONS ---
        for (Resource res : Resource.values()) {
            if (res == Resource.DESERT || res == Resource.WILDCARD) continue;

            int cost = clientFacade.getLocalPlayerTradeRatio(res);
            boolean canAfford = clientFacade.getLocalPlayer().resources().getOrDefault(res, 0) >= cost;

            // Give Buttons (Shows the ratio, e.g., 4:1)
            VBox giveIconBtn = createResIcon(res, cost + ":1", canAfford);
            giveIconBtn.setOnMouseClicked(e -> {
                if (!canAfford) return; // Ignore clicks if they can't afford it

                resourceToGive = res;
                giveBox.getChildren().forEach(n -> n.getStyleClass().removeAll("overlay-token-active-give", "overlay-token-active-receive"));
                giveBox.getChildren().forEach(n -> {
                    if (!n.getStyleClass().contains("overlay-token-dim")) {
                        n.getStyleClass().add("overlay-token-dim");
                    }
                });
                giveIconBtn.getStyleClass().remove("overlay-token-dim");
                giveIconBtn.getStyleClass().add("overlay-token-active-give");
                checkTradeValidity(confirmBtn);
            });
            giveBox.getChildren().add(giveIconBtn);

            // Receive Buttons (Always 1)
            VBox recIconBtn = createResIcon(res, "+1", true);
            recIconBtn.setOnMouseClicked(e -> {
                resourceToReceive = res;
                receiveBox.getChildren().forEach(n -> n.getStyleClass().removeAll("overlay-token-active-give", "overlay-token-active-receive"));
                receiveBox.getChildren().forEach(n -> {
                    if (!n.getStyleClass().contains("overlay-token-dim")) {
                        n.getStyleClass().add("overlay-token-dim");
                    }
                });
                recIconBtn.getStyleClass().remove("overlay-token-dim");
                recIconBtn.getStyleClass().add("overlay-token-active-receive");
                checkTradeValidity(confirmBtn);
            });
            receiveBox.getChildren().add(recIconBtn);
        }

        // --- ACTIONS ---
        cancelBtn.setOnAction(e -> onClose.run());

        confirmBtn.setOnAction(e -> {
            clientFacade.send(new GameCommand.BankTrade(clientFacade.getLocalPlayerId(), resourceToGive, resourceToReceive));
            onClose.run();
        });

        controlBox.getChildren().addAll(cancelBtn, confirmBtn);
        mainBox.getChildren().addAll(giveSection, receiveSection, controlBox);
        mainBox.setAlignment(Pos.CENTER);

        this.getChildren().add(mainBox);
        this.setAlignment(Pos.CENTER_LEFT   );
    }

    private void checkTradeValidity(Button confirmBtn) {
        // Must select both, AND they can't be the same resource
        if (resourceToGive != null && resourceToReceive != null && resourceToGive != resourceToReceive) {
            confirmBtn.setDisable(false);
        } else {
            confirmBtn.setDisable(true);
        }
    }

    private VBox createResIcon(Resource res, String labelText, boolean isAvailable) {
        VBox box = new VBox(2);
        box.setAlignment(Pos.CENTER);
        box.setPadding(new Insets(2));
        box.getStyleClass().add("overlay-resource-token");
        if (isAvailable) {
            box.getStyleClass().add("overlay-token-dim");
        } else {
            box.setOpacity(0.25);
        }

        ImageView icon = new ResourceForTrade(res);
        icon.setFitWidth(25); // Sleek size
        icon.setPreserveRatio(true);

        Label lbl = new Label(labelText);
        lbl.getStyleClass().add("overlay-token-label");

        box.getChildren().addAll(icon, lbl);
        return box;
    }
}
