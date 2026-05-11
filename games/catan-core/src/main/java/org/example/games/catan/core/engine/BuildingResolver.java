package org.example.games.catan.core.engine;

import org.example.games.catan.core.Settings;
import org.example.games.catan.core.actions.BuildSettlement;
import org.example.games.catan.core.models.*;

final class BuildingResolver {
    private final GameState gameState;
    private final TurnFlow turnFlow;
    private final VictoryEvaluator victoryEvaluator;

    BuildingResolver(GameState gameState, TurnFlow turnFlow, VictoryEvaluator victoryEvaluator) {
        this.gameState = gameState;
        this.turnFlow = turnFlow;
        this.victoryEvaluator = victoryEvaluator;
    }

    void handleSettlementBuilt(BuildSettlement action) {
        gameState.setSettlementsPlacedThisTurn(gameState.getSettlementsPlacedThisTurn() + 1);
        gameState.getCurrentPlayer().addVictoryPoints(Settings.SETTLEMENT_POINT_VAL);
        gameState.getLastSettlementPlaced().add(action.getTarget());

        Vertex vertex = action.getTarget();
        Player player = action.getPlayer();

        if (vertex.isPort()) {
            Port port = vertex.getPort();
            if (!port.isWildcard()) {
                player.updateTradeRatio(port.getResource(), 2);
            } else {
                for (Resource resource : Resource.values()) {
                    player.updateTradeRatio(resource, 3);
                }
            }
        }

        victoryEvaluator.recalculateLongestRoadForAllPlayers();
    }

    void handleCityBuilt() {
        gameState.getCurrentPlayer().addVictoryPoints(Settings.CITY_POINT_VAL - Settings.SETTLEMENT_POINT_VAL);
    }

    void handleRoadBuilt() {
        gameState.setRoadsPlacedThisTurn(gameState.getRoadsPlacedThisTurn() + 1);

        if (gameState.getCurrentPhase() == org.example.games.catan.core.TurnPhase.ROAD_BUILDING_PROGRESS) {
            gameState.setFreeRoadsPending(gameState.getFreeRoadsPending() - 1);
            if (gameState.getFreeRoadsPending() <= 0) {
                gameState.setCurrentPhase(turnFlow.getPostSpecialActionPhase());
            }
        }

        victoryEvaluator.checkLongestRoad(gameState.getCurrentPlayer());
    }
}
