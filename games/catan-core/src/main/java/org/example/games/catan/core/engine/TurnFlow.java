package org.example.games.catan.core.engine;

import org.example.games.catan.core.TurnPhase;
import org.example.games.catan.core.actions.DropCards;
import org.example.games.catan.core.models.GameState;
import org.example.games.catan.core.models.Player;
import org.example.games.catan.core.models.Tile;
import org.example.games.catan.core.models.Vertex;

final class TurnFlow {
    private final GameState gameState;

    TurnFlow(GameState gameState) {
        this.gameState = gameState;
    }

    void advanceTurn() {
        int playerCount = gameState.getPlayers().size();
        gameState.resetTurnTrackers();

        switch (gameState.getCurrentPhase()) {
            case SETUP_ROUND_1 -> {
                if (gameState.getCurrentPlayerIndex() < playerCount - 1) {
                    gameState.setCurrentPlayerIndex(gameState.getCurrentPlayerIndex() + 1);
                } else {
                    gameState.setCurrentPhase(TurnPhase.SETUP_ROUND_2);
                }
            }
            case SETUP_ROUND_2 -> {
                if (gameState.getCurrentPlayerIndex() > 0) {
                    gameState.setCurrentPlayerIndex(gameState.getCurrentPlayerIndex() - 1);
                } else {
                    gameState.setCurrentPhase(TurnPhase.DICE_ROLL);
                }
            }
            default -> {
                gameState.setCurrentPlayerIndex((gameState.getCurrentPlayerIndex() + 1) % playerCount);
                gameState.setCurrentPhase(TurnPhase.DICE_ROLL);
                gameState.getCurrentPlayer().makeAllDevelopmentCardsPlayable();
                gameState.getCurrentPlayer().resetTurnFlags();
            }
        }
    }

    void handlePlayerDiscard(DropCards action) {
        gameState.getBank().give(action.getCardsToDrop());
        gameState.getPendingDiscards().remove(action.getPlayer());
        if (gameState.getPendingDiscards().isEmpty()) {
            gameState.setCurrentPhase(TurnPhase.ROBBER_MOVE);
        }
    }

    void handleRobberMoved() {
        Tile tile = gameState.getBoard().getRobberTile();
        boolean hasVictim = tile.getVertices().stream()
                .map(Vertex::getOwner)
                .anyMatch(owner -> owner != null
                        && !owner.equals(gameState.getCurrentPlayer())
                        && owner.getTotalResourceCount() > 0);

        gameState.setCurrentPhase(hasVictim ? TurnPhase.STEALING : getPostSpecialActionPhase());
    }

    void beginRoadBuilding() {
        gameState.setFreeRoadsPending(Math.min(2, gameState.getCurrentPlayer().getRoadsLeft()));
        gameState.setCurrentPhase(TurnPhase.ROAD_BUILDING_PROGRESS);
    }

    boolean isWaitingForMandatoryAction() {
        if (isSetupPhase()) {
            return hasCompletedSetupRequirements();
        }
        if (!gameState.hasRolledDice()) {
            return true;
        }
        return gameState.getCurrentPhase() == TurnPhase.DISCARDING
                || gameState.getCurrentPhase() == TurnPhase.ROBBER_MOVE
                || gameState.getCurrentPhase() == TurnPhase.STEALING
                || gameState.getCurrentPhase() == TurnPhase.ROAD_BUILDING_PROGRESS;
    }

    boolean isSetupPhase() {
        return gameState.getCurrentPhase() == TurnPhase.SETUP_ROUND_1
                || gameState.getCurrentPhase() == TurnPhase.SETUP_ROUND_2;
    }

    boolean hasCompletedSetupRequirements() {
        return gameState.getSettlementsPlacedThisTurn() < 1 || gameState.getRoadsPlacedThisTurn() < 1;
    }

    TurnPhase getPostSpecialActionPhase() {
        return gameState.hasRolledDice() ? TurnPhase.ACTION_PHASE : TurnPhase.DICE_ROLL;
    }
}
