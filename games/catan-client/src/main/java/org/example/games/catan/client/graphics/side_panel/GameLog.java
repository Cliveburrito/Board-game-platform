package org.example.games.catan.client.graphics.side_panel;

import javafx.geometry.Insets;
import javafx.scene.control.ScrollPane;
import javafx.scene.image.ImageView;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.text.Text;
import javafx.scene.text.TextFlow;
import org.example.games.catan.client.graphics.TextureLoader;

public class GameLog extends ScrollPane {
    private final VBox logContent;

    public GameLog() {
        this.setFitToWidth(true);
        this.setHbarPolicy(ScrollBarPolicy.NEVER);
        this.setMinHeight(140);
        this.getStyleClass().add("game-log");

        logContent = new VBox();
        logContent.getStyleClass().add("game-log-content");
        this.setContent(logContent);

        // Auto-scroll to bottom when a new message is added
        logContent.heightProperty().addListener((obs, oldVal, newVal) -> this.setVvalue(1.0));
    }

    public void addEntry(String playerName, String playerColor, String action, String... iconNames) {
        TextFlow row = new TextFlow();
        row.setPadding(new Insets(5, 10, 5, 10));
        row.prefWidthProperty().bind(widthProperty().subtract(24));
        row.maxWidthProperty().bind(widthProperty().subtract(24));
        row.getStyleClass().add(logContent.getChildren().size() % 2 == 0 ? "log-entry-even" : "log-entry-odd");

        if (!playerName.isEmpty()) {
            Text nameText = new Text(playerName + ": ");
            nameText.setFont(Font.font("Verdana", FontWeight.BOLD, 13));
            nameText.setFill(Color.web(playerColor));
            row.getChildren().add(nameText);
        }

        Text actionText = new Text(action + " ");
        actionText.setFont(Font.font("Verdana", 13));
        actionText.getStyleClass().add(playerName.isEmpty() ? "log-system-text" : "log-action-text");

        row.getChildren().add(actionText);

        for (String iconName : iconNames) {
            row.getChildren().add(createLogIcon(iconName));
        }

        logContent.getChildren().add(row);
    }

    private ImageView createLogIcon(String name) {
        // Reuse your existing TextureLoader logic here!
        ImageView iv = new ImageView(TextureLoader.getItems());
        // ... set viewport based on name ...
        iv.setFitHeight(16);
        iv.setPreserveRatio(true);
        return iv;
    }
}
