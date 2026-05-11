package org.example.games.catan.client.graphics.trading;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import org.example.games.catan.client.GameClientFacade;
import org.example.games.catan.core.commands.GameCommand;
import org.example.games.catan.core.protocol.GameSnapshot;

public class TradeSelectionOverlay extends StackPane {

    public TradeSelectionOverlay(GameClientFacade clientFacade, Runnable onClose) {

        VBox mainBox = new VBox(10);
        mainBox.setPadding(new Insets(15));
        mainBox.setMaxWidth(220);
        mainBox.getStyleClass().addAll("overlay-card", "trade-selection-overlay");

        Label header = new Label("Choose Partner:");
        header.getStyleClass().add("overlay-section-title");
        mainBox.getChildren().add(header);

        // 1. Get everyone who said "YES"
        var acceptors = clientFacade.getTradeAcceptors();
        GameSnapshot.TradeOfferSnapshot tradeOffer = clientFacade.getActiveTradeOfferSnapshot();
        if (tradeOffer == null) {
            return;
        }

        for (GameSnapshot.PlayerSnapshot partner : acceptors) {
            // Create a button for each willing player
            Button pBtn = new Button("Trade with " + partner.name());
            pBtn.setMaxWidth(Double.MAX_VALUE);

            pBtn.getStyleClass().add("overlay-button-primary");
            pBtn.setStyle("-fx-background-color: " + partner.color() + ";");

            pBtn.setOnAction(e -> {
                // Fire the final execution!
                clientFacade.send(new GameCommand.ExecuteTrade(
                        clientFacade.getLocalPlayerId(),
                        partner.id(),
                        tradeOffer.id()));
                onClose.run();
            });
            mainBox.getChildren().add(pBtn);
        }

        // 2. Add a Cancel option if they changed their mind
        Button cancelBtn = new Button("Cancel Trade");
        cancelBtn.setMaxWidth(Double.MAX_VALUE);
        cancelBtn.getStyleClass().add("overlay-button-danger");
        cancelBtn.setOnAction(e -> {
            clientFacade.send(new GameCommand.CancelTrade(
                    clientFacade.getLocalPlayerId(),
                    tradeOffer.id()));
            onClose.run();
        });
        mainBox.getChildren().add(cancelBtn);

        this.getChildren().add(mainBox);
        this.setAlignment(Pos.CENTER);
    }
}
