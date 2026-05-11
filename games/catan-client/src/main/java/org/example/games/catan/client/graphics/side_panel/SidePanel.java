package org.example.games.catan.client.graphics.side_panel;

import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

import java.util.HashMap;
import java.util.Map;


public class SidePanel extends VBox {
    public static final double MIN_WIDTH = 220;
    public static final double PREF_WIDTH = 260;
    public static final double MAX_WIDTH = 340;

    private final VBox playerContainer;
    private final GameLog gameLog;

    private final Map<Integer, PlayerCard> cardMap = new HashMap<>();

    public SidePanel() {
        this.setMinWidth(MIN_WIDTH);
        this.setPrefWidth(PREF_WIDTH);
        this.setMaxWidth(MAX_WIDTH);
        this.setFillWidth(true);
        this.setSpacing(1);
        this.getStyleClass().add("side-panel");

        this.playerContainer = new VBox(1);
        this.playerContainer.getStyleClass().add("player-container");
        this.playerContainer.setFillWidth(true);

        this.gameLog = new GameLog();
        this.gameLog.setMaxWidth(Double.MAX_VALUE);

        VBox.setVgrow(gameLog, Priority.ALWAYS);

        this.getChildren().addAll(playerContainer, gameLog);
    }

    public void addPlayer(int playerId, PlayerCard card) {
        cardMap.put(playerId, card);
        playerContainer.getChildren().add(card);
    }

    public PlayerCard getCardForId(int playerId) {
        return cardMap.get(playerId);
    }

    // METHOD: To send a message to the log
    public void log(String name, String color, String text, String... icons) {
        this.gameLog.addEntry(name, color, text, icons);
    }

    public void logRaw(String message) {
        this.gameLog.addEntry("", "#555555", message);
    }
}
