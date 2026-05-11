package org.example.games.catan.client.graphics;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import org.example.games.catan.client.GameClientFacade;
import org.example.games.catan.core.commands.GameCommand;
import org.example.games.catan.core.models.Resource;
import org.example.games.catan.core.protocol.GameSnapshot;

import java.util.HashMap;
import java.util.Map;

public class DiscardOverlay extends VBox {
    private final GameClientFacade clientFacade;
    private final GameSnapshot.PlayerSnapshot player;
    private final int requiredDropCount;
    private final Map<Resource, Integer> selectedToDrop = new HashMap<>();

    private final Label statusLabel;
    private final Button confirmButton;

    public DiscardOverlay(GameClientFacade clientFacade, GameSnapshot.PlayerSnapshot player) {
        this.clientFacade = clientFacade;
        this.player = player;
        this.requiredDropCount = player.resources().values().stream().mapToInt(Integer::intValue).sum() / 2;

        setAlignment(Pos.CENTER);
        getStyleClass().add("discard-overlay");
        setMaxSize(560, 520);

        Label title = new Label("The Robber Strikes!");
        title.getStyleClass().add("discard-title");

        Label subtitle = new Label("Choose exactly " + requiredDropCount + " cards to discard.");
        subtitle.getStyleClass().add("discard-subtitle");

        statusLabel = new Label();
        statusLabel.getStyleClass().add("discard-status");

        FlowPane resourceRows = new FlowPane();
        resourceRows.setAlignment(Pos.CENTER);
        resourceRows.getStyleClass().add("discard-grid");
        resourceRows.setPrefWrapLength(450);

        for (Resource res : Resource.values()) {
            if (res != Resource.DESERT && player.resources().getOrDefault(res, 0) > 0) {
                selectedToDrop.put(res, 0);
                resourceRows.getChildren().add(createResourceCard(res));
            }
        }

        confirmButton = new Button("Confirm Discard");
        confirmButton.getStyleClass().add("discard-confirm-button");
        confirmButton.setDisable(true);
        confirmButton.setOnAction(e -> {
            clientFacade.send(new GameCommand.DropCards(player.id(), new HashMap<>(selectedToDrop)));
        });

        getChildren().addAll(title, subtitle, statusLabel, resourceRows, confirmButton);
        updateStatus();
    }

    public int getPlayerId() {
        return player.id();
    }

    private VBox createResourceCard(Resource res) {
        VBox card = new VBox(10);
        card.setAlignment(Pos.CENTER);
        card.getStyleClass().add("discard-card");

        ResourceForTrade icon = new ResourceForTrade(res);
        icon.setFitWidth(52);
        icon.setPreserveRatio(true);

        Label nameLabel = new Label(res.name());
        nameLabel.getStyleClass().add("discard-card-name");

        Label haveLabel = new Label("Have: " + player.resources().getOrDefault(res, 0));
        haveLabel.getStyleClass().add("discard-card-have");

        Label countLabel = new Label("0");
        countLabel.getStyleClass().add("discard-count-badge");

        Button minusBtn = new Button("−");
        minusBtn.getStyleClass().add("discard-adjust-button");
        Button plusBtn = new Button("+");
        plusBtn.getStyleClass().add("discard-adjust-button");

        minusBtn.setOnAction(e -> {
            int current = selectedToDrop.get(res);
            if (current > 0) {
                selectedToDrop.put(res, current - 1);
                countLabel.setText(String.valueOf(current - 1));
                updateStatus();
            }
        });

        plusBtn.setOnAction(e -> {
            int current = selectedToDrop.get(res);
            if (current < player.resources().getOrDefault(res, 0) && getTotalSelected() < requiredDropCount) {
                selectedToDrop.put(res, current + 1);
                countLabel.setText(String.valueOf(current + 1));
                updateStatus();
            }
        });

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        HBox adjustRow = new HBox(8, minusBtn, countLabel, plusBtn);
        adjustRow.setAlignment(Pos.CENTER);
        adjustRow.setPadding(new Insets(2, 0, 0, 0));

        card.getChildren().addAll(icon, nameLabel, haveLabel, adjustRow, spacer);
        return card;
    }

    private int getTotalSelected() {
        return selectedToDrop.values().stream().mapToInt(Integer::intValue).sum();
    }

    private void updateStatus() {
        int total = getTotalSelected();
        int remaining = requiredDropCount - total;
        statusLabel.setText(remaining == 0
                ? "Ready to discard."
                : "Choose " + remaining + " more card" + (remaining == 1 ? "" : "s") + ".");

        confirmButton.setDisable(total != requiredDropCount);
    }
}
