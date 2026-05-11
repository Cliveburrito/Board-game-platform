package org.example.games.catan.client.graphics;

import javafx.animation.Animation;
import javafx.animation.KeyFrame;
import javafx.animation.KeyValue;
import javafx.animation.Timeline;
import javafx.scene.Group;
import javafx.scene.Node;
import javafx.scene.effect.Glow;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.util.Duration;
import org.example.games.catan.core.models.BuildingLevel;
import org.example.games.catan.core.protocol.GameSnapshot;

public class VertexView extends Group {

    private final int vertexId;
    private final Circle highlightCircle;
    private Node buildingNode;

    // Timelines
    private final Timeline pulse;
    private Timeline stealPulse; // NEW: Specific timeline for the building

    private final Glow glow;
    private BuildingLevel currentLevel = BuildingLevel.EMPTY;

    public VertexView(int vertexId, double radius) {
        this.vertexId = vertexId;

        // --- Build Highlight Circle ---
        highlightCircle = new Circle(radius * 0.1);
        glow = new Glow(0.0);
        highlightCircle.setEffect(glow);
        highlightCircle.setFill(Color.TRANSPARENT);
        highlightCircle.setStroke(Color.PALETURQUOISE);
        highlightCircle.setStrokeWidth(3);


        pulse = new Timeline(
                new KeyFrame(Duration.ZERO,
                        new KeyValue(glow.levelProperty(), 0.2),
                        new KeyValue(highlightCircle.scaleXProperty(), 1.0),
                        new KeyValue(highlightCircle.scaleYProperty(), 1.0)
                ),
                new KeyFrame(Duration.seconds(0.8),
                        new KeyValue(glow.levelProperty(), 1.4),
                        new KeyValue(highlightCircle.scaleXProperty(), 1.2),
                        new KeyValue(highlightCircle.scaleYProperty(), 1.2)
                )
        );
        pulse.setCycleCount(Animation.INDEFINITE);
        pulse.setAutoReverse(true);

        highlightCircle.setOnMouseEntered(e -> highlightCircle.setFill(Color.web("#ffffff55")));
        highlightCircle.setOnMouseExited(e -> highlightCircle.setFill(Color.WHITE));

        getChildren().add(highlightCircle);
        setVisible(false);

        refresh(null, playerId -> null);
    }

    public int getVertexId() {
        return vertexId;
    }

    public void refresh(GameSnapshot.VertexSnapshot vertexSnapshot,
                        java.util.function.IntFunction<GameSnapshot.PlayerSnapshot> playerLookup) {

        // Stop any active steal pulse and reset
        if (stealPulse != null) {
            stealPulse.stop();
            stealPulse = null;
        }

        if (buildingNode != null) {
            getChildren().remove(buildingNode);
            buildingNode = null;
        }

        currentLevel = vertexSnapshot != null ? vertexSnapshot.buildingLevel() : BuildingLevel.EMPTY;
        BuildingLevel level = currentLevel;
        if (level == BuildingLevel.EMPTY) {
            return;
        }

        setHighlight(false);
        setVisible(true);

        if (vertexSnapshot != null && vertexSnapshot.ownerPlayerId() != null) {
            GameSnapshot.PlayerSnapshot owner = playerLookup.apply(vertexSnapshot.ownerPlayerId());
            String playerColor = owner != null ? owner.color() : "#808080";

            if (level == BuildingLevel.SETTLEMENT) {
                buildingNode = new SettlementView(playerColor);
            } else if (level == BuildingLevel.CITY) {
                buildingNode = new CityView(playerColor);
            }
        }

        if (buildingNode != null) {
            double offset = (level == BuildingLevel.CITY) ? -20 : -12;
            buildingNode.setLayoutX(offset);
            buildingNode.setLayoutY(offset);
            getChildren().add(buildingNode);
        }
    }

    public void setHighlight(boolean active) {
        if (currentLevel != BuildingLevel.EMPTY) {
            setVisible(true);
            highlightCircle.setVisible(false);
            pulse.stop();
            return;
        }

        setVisible(active);
        highlightCircle.setVisible(active);

        if (active) pulse.play();
        else pulse.stop();
    }

    /**
     * NEW: Toggles a slow, threatening "breathing" scale animation on the building itself.
     */
    public void setStealHighlight(boolean active) {
        if (buildingNode == null) return;

        if (active) {
            // Create a slow pulse that scales the building 20% larger
            if (stealPulse != null) stealPulse.stop();

            stealPulse = new Timeline(
                    new KeyFrame(Duration.ZERO,
                            new KeyValue(buildingNode.scaleXProperty(), 1.0),
                            new KeyValue(buildingNode.scaleYProperty(), 1.0)
                    ),
                    new KeyFrame(Duration.seconds(0.7), // Slower, more ominous
                            new KeyValue(buildingNode.scaleXProperty(), 1.25),
                            new KeyValue(buildingNode.scaleYProperty(), 1.25)
                    )
            );
            stealPulse.setCycleCount(Animation.INDEFINITE);
            stealPulse.setAutoReverse(true);
            stealPulse.play();

            // Optional: Give it a "hand" cursor so they know it's clickable
            buildingNode.setStyle("-fx-cursor: hand;");

        } else {
            if (stealPulse != null) {
                stealPulse.stop();
                stealPulse = null;
            }
            // Snap back to normal size
            buildingNode.setScaleX(1.0);
            buildingNode.setScaleY(1.0);
            buildingNode.setStyle("-fx-cursor: default;");
        }
    }
}