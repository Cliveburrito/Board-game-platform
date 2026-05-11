package org.example.games.catan.client.graphics;

import javafx.animation.ScaleTransition;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.util.Duration;
import org.example.games.catan.core.Settings;
import org.example.games.catan.core.models.Player;
import org.example.games.catan.core.protocol.GameSnapshot;

public class PieceContainerView extends VBox {

    private final HBox roadRow = new HBox(8);
    private final HBox settlementRow = new HBox(8);
    private final HBox cityRow = new HBox(8);

    private final Label roadCountLabel = new Label(String.valueOf(Settings.INITIAL_ROADS));
    private final Label settlementCountLabel = new Label(String.valueOf(Settings.INITIAL_SETTLEMENTS));
    private final Label cityCountLabel = new Label(String.valueOf(Settings.INITIAL_CITIES));

    private final ScaleTransition roadPulse = new ScaleTransition(Duration.millis(150), roadCountLabel);
    private final ScaleTransition settlementPulse = new ScaleTransition(Duration.millis(150), settlementCountLabel);
    private final ScaleTransition cityPulse = new ScaleTransition(Duration.millis(150), cityCountLabel);

    private String currentColor = null;

    public PieceContainerView() {
        setSpacing(8);
        setAlignment(Pos.CENTER_LEFT);

        styleCountLabel(roadCountLabel);
        styleCountLabel(settlementCountLabel);
        styleCountLabel(cityCountLabel);

        setupPulse(roadPulse);
        setupPulse(settlementPulse);
        setupPulse(cityPulse);

        roadRow.setAlignment(Pos.CENTER_LEFT);
        settlementRow.setAlignment(Pos.CENTER_LEFT);
        cityRow.setAlignment(Pos.CENTER_LEFT);

        getChildren().addAll(settlementRow, cityRow, roadRow);
    }

    public void refresh(Player player) {

        rebuildRows(player.getColor());

        updateCount(roadCountLabel, player.getRoadsLeft(), roadPulse);
        updateCount(settlementCountLabel, player.getSettlementsLeft(), settlementPulse);
        updateCount(cityCountLabel, player.getCitiesLeft(), cityPulse);
    }

    public void refresh(GameSnapshot.PlayerSnapshot player) {
        rebuildRows(player.color());

        updateCount(roadCountLabel, player.roadsLeft(), roadPulse);
        updateCount(settlementCountLabel, player.settlementsLeft(), settlementPulse);
        updateCount(cityCountLabel, player.citiesLeft(), cityPulse);
    }

    private void rebuildRows(String color) {

        roadRow.getChildren().setAll(roadCountLabel, new RoadView(color));
        settlementRow.getChildren().setAll(settlementCountLabel, new SettlementView(color));
        cityRow.getChildren().setAll(cityCountLabel, new CityView(color));
    }

    private void styleCountLabel(Label label) {
        label.setStyle("""
            -fx-font-weight: bold;
            -fx-text-fill: white;
            -fx-font-size: 14;
            -fx-background-color: rgba(0,0,0,0.7);
            -fx-background-radius: 5;
            -fx-padding: 2 5 2 5;
        """);
    }

    private void setupPulse(ScaleTransition pulse) {
        pulse.setFromX(1.0);
        pulse.setFromY(1.0);
        pulse.setToX(1.2);
        pulse.setToY(1.2);
        pulse.setCycleCount(2);
        pulse.setAutoReverse(true);
    }

    private void updateCount(Label label, int newCount, ScaleTransition pulse) {
        int oldCount = Integer.parseInt(label.getText());
        label.setText(String.valueOf(newCount));

        if (newCount > oldCount) {
            pulse.playFromStart();
        }
    }
}
