package org.example.games.connect4.client.ui;

import javafx.scene.control.Button;
import javafx.scene.effect.DropShadow;
import javafx.scene.paint.*;
import javafx.scene.shape.Circle;
import org.example.games.connect4.client.transport.Connect4RemoteClient;
import org.example.games.connect4.core.model.Connect4Cell;
import org.example.games.connect4.core.model.Connect4State;
import org.example.games.connect4.core.session.Connect4GameSession;
import org.example.platform.protocol.game.connect4.Connect4Snapshot;

public final class Connect4Controller implements AutoCloseable {

    private final Connect4View view;
    private final Connect4Animator animator;

    private final Connect4GameSession session;
    private final Connect4RemoteClient remoteClient;

    private boolean busy;
    private boolean canPlay;

    private final Paint emptyHolePaint = Color.web("#10141b");
    private final Paint redChipPaint = new RadialGradient(
            0, 0, 0.3, 0.3, 0.6, true, CycleMethod.NO_CYCLE,
            new Stop(0, Color.web("#ff4e50")),
            new Stop(1, Color.web("#a6100c"))
    );
    private final Paint yellowChipPaint = new RadialGradient(
            0, 0, 0.3, 0.3, 0.6, true, CycleMethod.NO_CYCLE,
            new Stop(0, Color.web("#f9d423")),
            new Stop(1, Color.web("#b8860b"))
    );

    public static Connect4Controller local(Connect4View view) {
        return new Connect4Controller(view, new Connect4GameSession(), null);
    }

    public static Connect4Controller remote(Connect4View view, Connect4RemoteClient remoteClient) {
        return new Connect4Controller(view, null, remoteClient);
    }

    private Connect4Controller(
            Connect4View view,
            Connect4GameSession session,
            Connect4RemoteClient remoteClient
    ) {
        this.view = view;
        this.animator = new Connect4Animator(view);
        this.session = session;
        this.remoteClient = remoteClient;
        this.busy = false;
        this.canPlay = remoteClient == null;
    }

    public void initialize() {
        bindInteractions();

        if (isLocalMode()) {
            applyLocalState(session.state());
        } else {
            connectRemote();
        }

        refreshControls();
    }

    private void bindInteractions() {
        for (int column = 0; column < Connect4State.COLUMNS; column++) {
            final int targetColumn = column;
            Button dropButton = view.getColumnButton(column);

            dropButton.setOnAction(event -> playColumn(targetColumn));

            dropButton.setOnMouseEntered(event -> {
                if (!dropButton.isDisabled()) {
                    animator.showGhostDisc(dropButton, currentGhostPaint());
                }
            });

            dropButton.setOnMouseExited(event -> animator.hideGhostDisc());
        }
    }

    private boolean isLocalMode() {
        return remoteClient == null;
    }

    private void connectRemote() {
        busy = true;
        view.setStatusText("Connecting to hosted game...");
        view.setDetailText("Subscribing to live game updates.");
        view.setErrorText("");
        refreshControls();

        remoteClient.connect(snapshot -> {
            applyRemoteSnapshot(snapshot);
            busy = false;
            view.setErrorText("");
            refreshControls();
        }, message -> {
            busy = false;
            view.setErrorText(message);
            refreshControls();
        });
    }

    private void playColumn(int column) {
        if (busy || !canPlay) {
            return;
        }

        if (isLocalMode()) {
            session.playColumn(column);
            applyLocalState(session.state());
            refreshControls();
            return;
        }

        busy = true;
        view.setErrorText("");
        refreshControls();

        try {
            Connect4Snapshot snapshot = remoteClient.dropDisc(column);
            applyRemoteSnapshot(snapshot);
        } catch (RuntimeException exception) {
            view.setErrorText(exception.getMessage());
        } finally {
            busy = false;
            refreshControls();
        }
    }

    private void applyLocalState(Connect4State state) {
        for (int row = 0; row < Connect4State.ROWS; row++) {
            for (int column = 0; column < Connect4State.COLUMNS; column++) {
                paintDisc(view.getDisc(row, column), state.cellAt(row, column).name(), row);
            }
        }

        view.setGhostDiscPaint(state.currentPlayer() == Connect4Cell.RED ? redChipPaint : yellowChipPaint);

        if (state.winner() != Connect4Cell.EMPTY) {
            triggerWinState(state.winner().name());
            return;
        }

        if (state.draw()) {
            view.setStatusText("Draw");
            view.setDetailText("No more moves available.");
            canPlay = false;
            animator.hideGhostDisc();
            return;
        }

        view.setStatusText("Current turn: " + state.currentPlayer());
        view.setDetailText("Local sandbox mode.");
        canPlay = true;
    }

    private void applyRemoteSnapshot(Connect4Snapshot snapshot) {
        for (int row = 0; row < Connect4State.ROWS; row++) {
            for (int column = 0; column < Connect4State.COLUMNS; column++) {
                paintDisc(view.getDisc(row, column), snapshot.board().get(row).get(column), row);
            }
        }

        view.setGhostDiscPaint(snapshot.currentPlayer().equals("RED") ? redChipPaint : yellowChipPaint);

        if (!"EMPTY".equals(snapshot.winner())) {
            triggerWinState(snapshot.winner());
            return;
        }

        if (snapshot.draw()) {
            view.setStatusText("Draw");
            view.setDetailText("Hosted game complete.");
            canPlay = false;
            animator.hideGhostDisc();
            return;
        }

        String playerDisc = snapshot.yourDisc();
        boolean yourTurn = !"EMPTY".equals(playerDisc) && playerDisc.equals(snapshot.currentPlayer());

        view.setStatusText(yourTurn ? "Your move" : snapshot.currentPlayer() + " to move");
        view.setDetailText("You are " + playerDisc + " in this room.");
        canPlay = yourTurn;
    }

    private Paint currentGhostPaint() {
        Paint fill = view.getGhostDisc().getFill();
        return fill == null ? redChipPaint : fill;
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

        boolean wasEmpty = currentPaint == null || currentPaint == emptyHolePaint;
        boolean isNowEmpty = newPaint == emptyHolePaint;

        if (wasEmpty && !isNowEmpty) {
            disc.setFill(newPaint);
            animator.animateDiscDrop(disc, rowDepth);
        } else if (isNowEmpty) {
            disc.setFill(emptyHolePaint);
            animator.clearDiscEffects(disc);
        } else {
            disc.setFill(newPaint);
            animator.setDiscOccupiedEffect(disc);
        }
    }

    private void triggerWinState(String winner) {
        view.setStatusText(winner + " WINS!");
        view.setDetailText("Game complete.");
        canPlay = false;
        animator.hideGhostDisc();

        Color winningColor = winner.equals("RED")
                ? Color.web("#ff4e50")
                : Color.web("#f9d423");

        animator.fireConfetti(winningColor);
    }

    private void refreshControls() {
        view.setControlsDisabled(busy || !canPlay);
    }

    @Override
    public void close() {
        if (remoteClient != null) {
            remoteClient.close();
        }
    }
}