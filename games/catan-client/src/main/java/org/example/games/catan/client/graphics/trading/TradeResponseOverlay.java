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
import org.example.games.catan.core.protocol.GameSnapshot;
import org.kordamp.ikonli.javafx.FontIcon;

import java.util.Map;

public class TradeResponseOverlay extends StackPane {

    public TradeResponseOverlay(GameClientFacade clientFacade, Runnable onClose) {
        GameSnapshot.TradeOfferSnapshot offer = clientFacade.getActiveTradeOfferSnapshot();
        GameSnapshot.PlayerSnapshot respondent = clientFacade.getCurrentTradeRespondent();
        if (offer == null || respondent == null) {
            return;
        }

        // --- Main Container (Shrunk down) ---
        VBox mainBox = new VBox(15); // Tighter spacing (was 20)
        mainBox.setPadding(new Insets(15)); // Smaller padding (was 30)
        mainBox.setMaxWidth(270);
        mainBox.setMaxHeight(190);
        mainBox.getStyleClass().addAll("overlay-card", "trade-response-overlay");

        // --- Center Display ---
        HBox tradeVisuals = new HBox(15); // Tighter spacing (was 30)
        tradeVisuals.setAlignment(Pos.CENTER);

        // LEFT: What YOU GIVE
        VBox youGiveBox = new VBox(5);
        youGiveBox.setAlignment(Pos.CENTER);
        Label giveLabel = new Label("You give");
        giveLabel.getStyleClass().add("trade-response-label");
        youGiveBox.getChildren().add(giveLabel);
        HBox giveIcons = buildIconCluster(offer.wanting());
        youGiveBox.getChildren().add(giveIcons);

        // MIDDLE: Arrows (Smaller)
        VBox arrows = new VBox(2);
        arrows.setAlignment(Pos.CENTER);
        FontIcon arrowRight = new FontIcon("fas-arrow-right");
        arrowRight.setIconColor(Color.valueOf("#b22222")); // Dark Red
        arrowRight.setIconSize(16); // Was 30
        FontIcon arrowLeft = new FontIcon("fas-arrow-left");
        arrowLeft.setIconColor(Color.valueOf("#228b22")); // Dark Green
        arrowLeft.setIconSize(16); // Was 30
        arrows.getChildren().addAll(arrowRight, arrowLeft);

        // RIGHT: What YOU GET
        VBox youGetBox = new VBox(5);
        youGetBox.setAlignment(Pos.CENTER);
        Label getLabel = new Label("You get"); // Shortened text
        getLabel.getStyleClass().add("trade-response-label");
        youGetBox.getChildren().add(getLabel);
        HBox getIcons = buildIconCluster(offer.giving());
        youGetBox.getChildren().add(getIcons);

        tradeVisuals.getChildren().addAll(youGiveBox, arrows, youGetBox);

        // --- Bottom Buttons (Compact) ---
        HBox buttons = new HBox(10); // Tighter spacing (was 40)
        buttons.setAlignment(Pos.CENTER);

        Button acceptBtn = new Button("Accept");
        acceptBtn.getStyleClass().add("overlay-button-primary");
        acceptBtn.setOnAction(e -> {
            clientFacade.send(new GameCommand.AcceptTrade(
                    respondent.id(),
                    offer.id()));
            onClose.run();
        });

        // Disable Accept if they can't afford it
        if (!clientFacade.canCurrentTradeRespondentAffordActiveOffer()) {
            acceptBtn.setDisable(true);
            acceptBtn.setText("Can't Afford");
        }

        Button refuseBtn = new Button("Refuse");
        refuseBtn.getStyleClass().add("overlay-button-danger");
        refuseBtn.setOnAction(e -> {
            clientFacade.send(new GameCommand.DeclineTrade(
                    respondent.id(),
                    offer.id()));
            onClose.run();
        });

        // We can safely hide counteroffer for now to save space, or keep it small
        // Button counterBtn = new Button("Counter");
        // counterBtn.setStyle("-fx-background-color: #ffff4d; -fx-text-fill: black; " + btnBaseStyle);
        // counterBtn.setDisable(true);

        buttons.getChildren().addAll(acceptBtn, refuseBtn);

        mainBox.getChildren().addAll(tradeVisuals, buttons);
        mainBox.setAlignment(Pos.CENTER);

        this.getChildren().add(mainBox);
        this.setAlignment(Pos.CENTER_LEFT);
    }

    private HBox buildIconCluster(Map<Resource, Integer> items) {
        HBox cluster = new HBox(-12); // Tighter overlap for smaller images (was -20)
        cluster.setAlignment(Pos.CENTER);

        for (Map.Entry<Resource, Integer> entry : items.entrySet()) {
            if (entry.getValue() > 0) {
                StackPane badge = new StackPane();
                badge.getStyleClass().add("overlay-resource-token");
                ImageView img = new ResourceForTrade((entry.getKey()));
                img.setFitWidth(30); // Shrunk from 60
                img.setPreserveRatio(true);

                Label countLabel = new Label(String.valueOf(entry.getValue()));
                countLabel.getStyleClass().add("overlay-token-label");
                countLabel.setStyle("-fx-background-color: rgba(255,255,255,0.92); -fx-background-radius: 10; -fx-padding: 1 5;");

                StackPane.setAlignment(countLabel, Pos.BOTTOM_CENTER);
                StackPane.setMargin(countLabel, new Insets(0, 0, -5, 0)); // Adjusted for smaller height

                badge.getChildren().addAll(img, countLabel);
                cluster.getChildren().add(badge);
            }
        }
        return cluster;
    }
}
