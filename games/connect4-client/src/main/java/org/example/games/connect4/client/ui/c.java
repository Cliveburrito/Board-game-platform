package org.example.games.connect4.client.ui;

import javafx.animation.*;
import javafx.beans.property.*;
import javafx.geometry.Bounds;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.effect.DropShadow;
import javafx.scene.layout.*;
import javafx.scene.paint.*;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Rectangle;
import javafx.util.Duration;
import org.example.games.connect4.client.transport.Connect4RemoteClient;
import org.example.games.connect4.core.model.Connect4Cell;
import org.example.games.connect4.core.model.Connect4State;
import org.example.games.connect4.core.session.Connect4GameSession;
import org.example.platform.protocol.game.connect4.Connect4Snapshot;

import java.util.Random;

public final class c extends StackPane { // Changed to StackPane for overlays

    private final Connect4GameSession session;
    private final Connect4RemoteClient remoteClient;
    private final Circle[][] discs;
    private final Button[] columnButtons;
    private final StringProperty statusText;
    private final StringProperty detailText;
    private final StringProperty errorText;
    private final BooleanProperty busy;
    private final BooleanProperty canPlay;
    private final SimpleObjectProperty<Connect4Snapshot> remoteSnapshot;
    private final Label statusLabel;
    private final Label detailLabel;
    private final Label errorLabel;

    // --- Sexy UI Paints & Effects ---
    private final Paint emptyHolePaint = Color.web("#10141b");
    private final Paint redChipPaint = new RadialGradient(0, 0, 0.3, 0.3, 0.6, true, CycleMethod.NO_CYCLE,
            new Stop(0, Color.web("#ff4e50")), new Stop(1, Color.web("#a6100c")));
    private final Paint yellowChipPaint = new RadialGradient(0, 0, 0.3, 0.3, 0.6, true, CycleMethod.NO_CYCLE,
            new Stop(0, Color.web("#f9d423")), new Stop(1, Color.web("#b8860b")));

    // --- Animation Layers ---
    private final Circle ghostDisc;
    private final Pane overlayLayer;

    public c() {
        this.session = new Connect4GameSession();
        this.remoteClient = null;
        this.discs = new Circle[Connect4State.ROWS][Connect4State.COLUMNS];
        this.columnButtons = new Button[Connect4State.COLUMNS];
        this.statusText = new SimpleStringProperty();
        this.detailText = new SimpleStringProperty();
        this.errorText = new SimpleStringProperty();
        this.busy = new SimpleBooleanProperty(false);
        this.canPlay = new SimpleBooleanProperty(true);
        this.remoteSnapshot = new SimpleObjectProperty<>();
        this.statusLabel = new Label();
        this.detailLabel = new Label();
        this.errorLabel = new Label();

        this.ghostDisc = new Circle(26); // Match CSS radius
        this.ghostDisc.setOpacity(0.0);
        this.overlayLayer = new Pane();
        this.overlayLayer.setMouseTransparent(true); // Don't block clicks

        build();
        applyLocalState(session.state());
    }

    public c(Connect4RemoteClient remoteClient) {
        this.session = null;
        this.remoteClient = remoteClient;
        this.discs = new Circle[Connect4State.ROWS][Connect4State.COLUMNS];
        this.columnButtons = new Button[Connect4State.COLUMNS];
        this.statusText = new SimpleStringProperty();
        this.detailText = new SimpleStringProperty();
        this.errorText = new SimpleStringProperty();
        this.busy = new SimpleBooleanProperty(false);
        this.canPlay = new SimpleBooleanProperty(false);
        this.remoteSnapshot = new SimpleObjectProperty<>();
        this.statusLabel = new Label();
        this.detailLabel = new Label();
        this.errorLabel = new Label();

        this.ghostDisc = new Circle(26);
        this.ghostDisc.setOpacity(0.0);
        this.overlayLayer = new Pane();
        this.overlayLayer.setMouseTransparent(true);

        build();
        connectRemote();
    }

    private void build() {
        getStyleClass().add("connect4-root");
        String stylesheet = c.class.getResource("/org/example/games/connect4/client/connect4.css").toExternalForm();
        if (!getStylesheets().contains(stylesheet)) {
            getStylesheets().add(stylesheet);
        }

        BorderPane shell = new BorderPane();
        shell.getStyleClass().add("connect4-shell");
        shell.setPadding(new Insets(20));

        statusLabel.textProperty().bind(statusText);
        statusLabel.getStyleClass().add("connect4-status");

        detailLabel.textProperty().bind(detailText);
        detailLabel.getStyleClass().add("connect4-detail");

        errorLabel.textProperty().bind(errorText);
        errorLabel.getStyleClass().add("connect4-error");

        VBox header = new VBox(4, statusLabel, detailLabel);
        header.getStyleClass().add("connect4-header");
        header.setAlignment(Pos.CENTER);

        // --- 1. PERFECT ALIGNMENT MATH ---
        final double ELEMENT_SIZE = 70;
        final double GRID_GAP = 12;

        GridPane controls = new GridPane();
        controls.setHgap(GRID_GAP);
        controls.getStyleClass().add("connect4-controls");
        controls.setAlignment(Pos.CENTER);

        for (int column = 0; column < Connect4State.COLUMNS; column++) {
            int targetColumn = column;
            Button dropButton = new Button("⬇");
            dropButton.getStyleClass().add("connect4-drop-button");

            // Force exact button size to match the holes
            dropButton.setMinWidth(ELEMENT_SIZE);
            dropButton.setPrefWidth(ELEMENT_SIZE);
            dropButton.setMaxWidth(ELEMENT_SIZE);

            dropButton.setOnMouseEntered(e -> {
                if (!dropButton.isDisabled()) showGhostDisc(dropButton);
            });
            dropButton.setOnMouseExited(e -> ghostDisc.setOpacity(0.0));

            dropButton.disableProperty().bind(busy.or(canPlay.not()));
            dropButton.setOnAction(event -> playColumn(targetColumn));
            columnButtons[column] = dropButton;
            controls.add(dropButton, column, 0);
        }

        GridPane board = new GridPane();
        board.setHgap(GRID_GAP);
        board.setVgap(GRID_GAP);
        board.getStyleClass().add("connect4-board");
        board.setAlignment(Pos.CENTER);

        // --- 2. FIX THICK SIDES ---
        board.setStyle("-fx-padding: 16;");

        for (int row = 0; row < Connect4State.ROWS; row++) {
            for (int column = 0; column < Connect4State.COLUMNS; column++) {
                Circle disc = new Circle(ELEMENT_SIZE / 2.2, emptyHolePaint);
                disc.getStyleClass().add("connect4-disc");
                discs[row][column] = disc;

                StackPane slot = new StackPane(disc);
                slot.getStyleClass().add("connect4-slot");

                // Force exact slot size to match the buttons
                slot.setMinSize(ELEMENT_SIZE, ELEMENT_SIZE);
                slot.setPrefSize(ELEMENT_SIZE, ELEMENT_SIZE);
                slot.setMaxSize(ELEMENT_SIZE, ELEMENT_SIZE);

                board.add(slot, column, row);
            }
        }

        VBox gameContent = new VBox(16, controls, board, errorLabel);
        gameContent.setAlignment(Pos.CENTER);

        javafx.scene.transform.Scale scaleTransform = new javafx.scene.transform.Scale(1, 1, 0, 0);
        gameContent.getTransforms().add(scaleTransform);

        // A basic Pane ignores the size of its children, preventing infinite layout loops!
        javafx.scene.layout.Pane scalingPane = new javafx.scene.layout.Pane(gameContent);

        // CRITICAL: Propagate the ability to shrink all the way up to RoomScreen
        scalingPane.setMinSize(0, 0);
        shell.setMinSize(0, 0);
        this.setMinSize(0, 0);

        // When the Pane resizes (because RoomScreen stretched or shrunk it), recalculate!
        javafx.beans.value.ChangeListener<Number> sizeListener = (observable, oldValue, newValue) -> {
            // Get the unscaled "blueprint" size of the game board
            double contentW = gameContent.prefWidth(-1);
            double contentH = gameContent.prefHeight(-1);

            // Get the actual physical pixels the RoomScreen is giving us right now
            double paneW = scalingPane.getWidth();
            double paneH = scalingPane.getHeight();

            if (paneW <= 0 || paneH <= 0 || contentW <= 0 || contentH <= 0) return;

            // Calculate the perfect scale factor, capped at 100% (1.0)
            double scale = Math.min(paneW / contentW, paneH / contentH);
            scale = Math.min(1.0, scale);

            // Apply the shrink/grow
            scaleTransform.setX(scale);
            scaleTransform.setY(scale);

            // Center the gameboard beautifully inside the available space
            double scaledW = contentW * scale;
            double scaledH = contentH * scale;
            gameContent.setLayoutX((paneW - scaledW) / 2);
            gameContent.setLayoutY((paneH - scaledH) / 2);
        };

        // Listen to the Pane's actual size on the screen
        scalingPane.widthProperty().addListener(sizeListener);
        scalingPane.heightProperty().addListener(sizeListener);

        shell.setTop(header);
        shell.setCenter(scalingPane); // Ditch the Group and StackPane, use the pure scaling pane!

        // Stack the main UI underneath, and the animation layer on top
        overlayLayer.getChildren().add(ghostDisc);
        getChildren().addAll(shell, overlayLayer);

        sceneProperty().addListener((observable, oldScene, newScene) -> {
            if (newScene == null && remoteClient != null) {
                remoteClient.close();
            }
        });
    }

    private void connectRemote() {
        busy.set(true);
        statusText.set("Connecting to hosted game...");
        detailText.set("Subscribing to live game updates.");
        errorText.set("");
        remoteClient.connect(snapshot -> {
            applyRemoteSnapshot(snapshot);
            busy.set(false);
            errorText.set("");
        }, message -> {
            errorText.set(message);
            busy.set(false);
        });
    }

    private void playColumn(int column) {
        if (remoteClient == null) {
            session.playColumn(column);
            applyLocalState(session.state());
            return;
        }
        busy.set(true);
        errorText.set("");
        try {
            Connect4Snapshot snapshot = remoteClient.dropDisc(column);
            applyRemoteSnapshot(snapshot);
        } catch (RuntimeException exception) {
            errorText.set(exception.getMessage());
        } finally {
            busy.set(false);
        }
    }

    private void applyLocalState(Connect4State state) {
        for (int row = 0; row < Connect4State.ROWS; row++) {
            for (int column = 0; column < Connect4State.COLUMNS; column++) {
                paintDisc(discs[row][column], state.cellAt(row, column).name(), row);
            }
        }

        ghostDisc.setFill(state.currentPlayer() == Connect4Cell.RED ? redChipPaint : yellowChipPaint);

        if (state.winner() != Connect4Cell.EMPTY) {
            triggerWinState(state.winner().name());
            return;
        }
        if (state.draw()) {
            statusText.set("Draw");
            detailText.set("No more moves available.");
            canPlay.set(false);
            return;
        }

        statusText.set("Current turn: " + state.currentPlayer());
        detailText.set("Local sandbox mode.");
        canPlay.set(true);
    }

    private void applyRemoteSnapshot(Connect4Snapshot snapshot) {
        remoteSnapshot.set(snapshot);
        for (int row = 0; row < Connect4State.ROWS; row++) {
            for (int column = 0; column < Connect4State.COLUMNS; column++) {
                paintDisc(discs[row][column], snapshot.board().get(row).get(column), row);
            }
        }

        ghostDisc.setFill(snapshot.currentPlayer().equals("RED") ? redChipPaint : yellowChipPaint);

        if (!"EMPTY".equals(snapshot.winner())) {
            triggerWinState(snapshot.winner());
            return;
        }
        if (snapshot.draw()) {
            statusText.set("Draw");
            detailText.set("Hosted game complete.");
            canPlay.set(false);
            return;
        }

        String playerDisc = snapshot.yourDisc();
        boolean yourTurn = !"EMPTY".equals(playerDisc) && playerDisc.equals(snapshot.currentPlayer());
        statusText.set(yourTurn ? "Your move" : snapshot.currentPlayer() + " to move");
        detailText.set("You are " + playerDisc + " in this room.");
        canPlay.set(remoteClient == null || yourTurn);
    }

    // --- ANIMATION METHODS ---

    private void showGhostDisc(Button hoveredButton) {
        Bounds boundsInScene = hoveredButton.localToScene(hoveredButton.getBoundsInLocal());
        Bounds overlayBounds = overlayLayer.sceneToLocal(boundsInScene);

        ghostDisc.setTranslateX(overlayBounds.getMinX() + (overlayBounds.getWidth() / 2));
        ghostDisc.setTranslateY(overlayBounds.getMinY() - 30); // Float just above the button

        TranslateTransition bob = new TranslateTransition(Duration.millis(800), ghostDisc);
        bob.setByY(8);
        bob.setAutoReverse(true);
        bob.setCycleCount(Animation.INDEFINITE);

        ghostDisc.setOpacity(0.5);
        bob.play();
    }

    private void paintDisc(Circle disc, String token, int rowDepth) {
        Paint currentPaint = disc.getFill();
        Paint newPaint;
        String newClass;

        switch (token) {
            case "RED" -> {
                newPaint = redChipPaint;
                newClass = "disc-red";
            }
            case "YELLOW" -> {
                newPaint = yellowChipPaint;
                newClass = "disc-yellow";
            }
            default -> {
                newPaint = emptyHolePaint;
                newClass = "disc-empty";
            }
        }

        disc.getStyleClass().removeAll("disc-red", "disc-yellow", "disc-empty");
        disc.getStyleClass().add(newClass);

        if (currentPaint == emptyHolePaint && newPaint != emptyHolePaint) {
            // GRAVITY DROP
            disc.setFill(newPaint);
            disc.setEffect(new DropShadow(8, Color.BLACK));

            double dropDistance = -500 + (rowDepth * 80);

            TranslateTransition fall = new TranslateTransition(Duration.millis(350), disc);
            fall.setFromY(dropDistance);
            fall.setToY(0);
            fall.setInterpolator(Interpolator.EASE_IN);

            TranslateTransition bounceUp = new TranslateTransition(Duration.millis(100), disc);
            bounceUp.setByY(-15);
            bounceUp.setInterpolator(Interpolator.EASE_OUT);

            TranslateTransition settle = new TranslateTransition(Duration.millis(100), disc);
            settle.setByY(15);
            settle.setInterpolator(Interpolator.EASE_IN);

            new SequentialTransition(fall, bounceUp, settle).play();
            ghostDisc.setOpacity(0.0);
        } else if (newPaint == emptyHolePaint) {
            disc.setFill(emptyHolePaint);
            disc.setEffect(null); // CSS handles the inner shadow for empty slots
            disc.setTranslateY(0);
        } else {
            disc.setFill(newPaint);
            disc.setEffect(new DropShadow(8, Color.BLACK));
        }
    }

    private void triggerWinState(String winner) {
        statusText.set(winner + " WINS!");
        detailText.set("Game complete.");
        canPlay.set(false);
        ghostDisc.setOpacity(0.0);
        fireConfetti(winner.equals("RED") ? Color.web("#ff4e50") : Color.web("#f9d423"));
    }

    private void fireConfetti(Color winningColor) {
        Random rand = new Random();
        Color[] colors = {winningColor, Color.WHITE, Color.web("#66c0f4"), Color.GOLD};

        for (int i = 0; i < 150; i++) {
            Rectangle piece = new Rectangle(8 + rand.nextInt(6), 4 + rand.nextInt(4));
            piece.setFill(colors[rand.nextInt(colors.length)]);

            piece.setTranslateX(getWidth() / 2);
            piece.setTranslateY(50);
            overlayLayer.getChildren().add(piece);

            double randomX = (rand.nextDouble() - 0.5) * 1200;
            double randomY = rand.nextDouble() * 800 + 200;

            TranslateTransition fall = new TranslateTransition(Duration.seconds(1.5 + rand.nextDouble() * 2), piece);
            fall.setByX(randomX);
            fall.setByY(randomY);

            RotateTransition spin = new RotateTransition(Duration.seconds(0.5 + rand.nextDouble()), piece);
            spin.setByAngle(360 * (1 + rand.nextInt(3)));
            spin.setCycleCount(Animation.INDEFINITE);

            FadeTransition fade = new FadeTransition(Duration.seconds(1), piece);
            fade.setDelay(Duration.seconds(1.5));
            fade.setToValue(0);

            ParallelTransition pt = new ParallelTransition(fall, spin, fade);
            pt.setOnFinished(e -> overlayLayer.getChildren().remove(piece));
            pt.play();
        }
    }
}