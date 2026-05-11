package org.example.games.catan.core.engine;

import org.example.games.catan.core.Settings;
import org.example.games.catan.core.TurnPhase;
import org.example.games.catan.core.models.*;
import org.example.games.catan.core.protocol.GameEvent;

import java.util.HashMap;
import java.util.Map;
import java.util.function.Consumer;

final class RollResolver {
    private final GameState gameState;
    private final Consumer<GameEvent> eventSink;
    private final Runnable sevenRolledEmitter;

    RollResolver(GameState gameState, Consumer<GameEvent> eventSink, Runnable sevenRolledEmitter) {
        this.gameState = gameState;
        this.eventSink = eventSink;
        this.sevenRolledEmitter = sevenRolledEmitter;
    }

    void handleDiceResult(int roll) {
        if (roll == 7) {
            sevenRolledEmitter.run();
            setupDiscardPhase();
        } else {
            distributeResources(roll);
            gameState.setCurrentPhase(TurnPhase.ACTION_PHASE);
        }
    }

    private void distributeResources(int roll) {
        for (Tile tile : gameState.getBoard().getTileMap().values()) {
            if (tile.getNumber() == roll && !tile.hasRobber()) {
                Map<Player, Integer> demand = new HashMap<>();
                int totalNeeded = 0;

                for (Vertex vertex : tile.getVertices()) {
                    if (vertex.getOwner() != null) {
                        int amount = vertex.getBuildingLevel() == BuildingLevel.CITY ? 2 : 1;
                        demand.merge(vertex.getOwner(), amount, Integer::sum);
                        totalNeeded += amount;
                    }
                }

                if (gameState.getBank().hasResource(tile.getResource(), totalNeeded)) {
                    demand.forEach((player, amount) -> {
                        gameState.getBank().take(tile.getResource(), amount);
                        player.addResource(tile.getResource(), amount);
                        eventSink.accept(new GameEvent.RollResourceDistributed(
                                tile.getId(),
                                player.getId(),
                                tile.getResource(),
                                amount
                        ));
                    });
                }
            }
        }
    }

    private void setupDiscardPhase() {
        gameState.getPendingDiscards().clear();
        for (Player player : gameState.getPlayers()) {
            if (player.getTotalResourceCount() > Settings.DROP_CARDS_THRESH) {
                gameState.getPendingDiscards().add(player);
            }
        }

        if (!gameState.getPendingDiscards().isEmpty()) {
            gameState.setCurrentPhase(TurnPhase.DISCARDING);
        } else {
            gameState.setCurrentPhase(TurnPhase.ROBBER_MOVE);
        }
    }
}
