package org.example.games.connect4.client.ui;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.*;
import javafx.scene.paint.Paint;
import javafx.scene.shape.Circle;
import org.example.games.connect4.core.model.Connect4State;

public final class Connect4View extends StackPane {

    public static final double ELEMENT_SIZE = 70;
    public static final double GRID_GAP = 12;
    public static final double GHOST_RADIUS = 26;

    private final Label statusLabel = new Label();
    private final Label detailLabel = new Label();
    private final Label errorLabel = new Label();

    private final Button[] columnButtons = new Button[Connect4State.COLUMNS];
    private final Circle[][] discs = new Circle[Connect4State.ROWS][Connect4State.COLUMNS];

    private final GridPane controls = new GridPane();
    private final GridPane board = new GridPane();

    private final Circle ghostDisc = new Circle(GHOST_RADIUS);
    private final Pane overlayLayer = new Pane();

    public Connect4View() {
        build();
    }

    private void build() {
        getStyleClass().add("connect4-root");
        String stylesheet = Connect4View.class
                .getResource("/org/example/games/connect4/client/connect4.css")
                .toExternalForm();
        if (!getStylesheets().contains(stylesheet)) {
            getStylesheets().add(stylesheet);
        }

        setMinSize(0, 0);

        BorderPane shell = new BorderPane();
        shell.getStyleClass().add("connect4-shell");
        shell.setPadding(new Insets(20));
        shell.setMinSize(0, 0);

        statusLabel.getStyleClass().add("connect4-status");
        detailLabel.getStyleClass().add("connect4-detail");
        errorLabel.getStyleClass().add("connect4-error");

        VBox header = new VBox(4, statusLabel, detailLabel);
        header.getStyleClass().add("connect4-header");
        header.setAlignment(Pos.CENTER);

        controls.setHgap(GRID_GAP);
        controls.getStyleClass().add("connect4-controls");
        controls.setAlignment(Pos.CENTER);

        for (int column = 0; column < Connect4State.COLUMNS; column++) {
            Button dropButton = new Button("▼");
            dropButton.getStyleClass().add("connect4-drop-button");
            dropButton.setMinWidth(ELEMENT_SIZE);
            dropButton.setPrefWidth(ELEMENT_SIZE);
            dropButton.setMaxWidth(ELEMENT_SIZE);

            columnButtons[column] = dropButton;
            controls.add(dropButton, column, 0);
        }

        board.setHgap(GRID_GAP);
        board.setVgap(GRID_GAP);
        board.getStyleClass().add("connect4-board");
        board.setAlignment(Pos.CENTER);

        for (int row = 0; row < Connect4State.ROWS; row++) {
            for (int column = 0; column < Connect4State.COLUMNS; column++) {
                Circle disc = new Circle(ELEMENT_SIZE / 2.2);
                disc.getStyleClass().addAll("connect4-disc", "disc-empty");
                discs[row][column] = disc;

                StackPane slot = new StackPane(disc);
                slot.getStyleClass().add("connect4-slot");
                slot.setMinSize(ELEMENT_SIZE, ELEMENT_SIZE);
                slot.setPrefSize(ELEMENT_SIZE, ELEMENT_SIZE);
                slot.setMaxSize(ELEMENT_SIZE, ELEMENT_SIZE);

                board.add(slot, column, row);
            }
        }

        VBox gameContent = new VBox(16, controls, board, errorLabel);
        gameContent.setAlignment(Pos.CENTER);

        AutoScalePane scalingPane = new AutoScalePane(gameContent);
        scalingPane.setMinSize(0, 0);

        shell.setTop(header);
        shell.setCenter(scalingPane);

        ghostDisc.setOpacity(0.0);
        overlayLayer.setMouseTransparent(true);

        getChildren().addAll(shell, overlayLayer);
    }

    public Button getColumnButton(int column) {
        return columnButtons[column];
    }

    public Circle getDisc(int row, int column) {
        return discs[row][column];
    }

    public Circle[][] getDiscs() {
        return discs;
    }

    public Pane getOverlayLayer() {
        return overlayLayer;
    }

    public Circle getGhostDisc() {
        return ghostDisc;
    }

    public void setStatusText(String text) {
        statusLabel.setText(text);
    }

    public void setDetailText(String text) {
        detailLabel.setText(text);
    }

    public void setErrorText(String text) {
        errorLabel.setText(text == null ? "" : text);
    }

    public void setControlsDisabled(boolean disabled) {
        for (Button button : columnButtons) {
            button.setDisable(disabled);
        }
    }

    public void setGhostDiscPaint(Paint paint) {
        ghostDisc.setFill(paint);
    }
}