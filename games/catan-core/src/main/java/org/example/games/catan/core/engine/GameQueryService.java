package org.example.games.catan.core.engine;

import org.example.games.catan.core.Settings;
import org.example.games.catan.core.TurnPhase;
import org.example.games.catan.core.actions.*;
import org.example.games.catan.core.models.*;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.function.Predicate;

final class GameQueryService {
    private final GameState gameState;
    private final Predicate<GameAction> actionAllowed;
    private final TurnFlow turnFlow;

    GameQueryService(GameState gameState, Predicate<GameAction> actionAllowed, TurnFlow turnFlow) {
        this.gameState = gameState;
        this.actionAllowed = actionAllowed;
        this.turnFlow = turnFlow;
    }

    List<Tile> getLegalRobberTiles() {
        if (gameState.getCurrentPhase() != TurnPhase.ROBBER_MOVE) {
            return List.of();
        }

        Player player = gameState.getCurrentPlayer();
        Board board = gameState.getBoard();
        return board.getTileMap().values().stream()
                .map(tile -> new MoveRobber(player, tile, board))
                .filter(action -> actionAllowed.test(action) && action.validate())
                .map(MoveRobber::getTargetTile)
                .toList();
    }

    List<Vertex> getRobberVictims() {
        if (gameState.getCurrentPhase() != TurnPhase.STEALING) {
            return List.of();
        }

        Player thief = gameState.getCurrentPlayer();
        Tile robberTile = gameState.getBoard().getRobberTile();
        return robberTile.getVertices().stream()
                .filter(vertex -> vertex.getOwner() != null)
                .map(vertex -> new StealAction(thief, vertex.getOwner(), vertex))
                .filter(action -> actionAllowed.test(action) && action.validate())
                .map(StealAction::getLocation)
                .toList();
    }

    List<Vertex> getBuildableSettlements() {
        Player player = gameState.getCurrentPlayer();
        Board board = gameState.getBoard();

        if (gameState.getCurrentPhase() == TurnPhase.SETUP_ROUND_1 || gameState.getCurrentPhase() == TurnPhase.SETUP_ROUND_2) {
            if (gameState.getSettlementsPlacedThisTurn() >= 1) {
                return List.of();
            }
            return board.getVertexMap().values().stream()
                    .filter(vertex -> board.isLegalSettlementSpot(vertex, gameState.getPlayers().get(gameState.getCurrentPlayerIndex()), false))
                    .toList();
        }

        if (gameState.getCurrentPhase() != TurnPhase.ACTION_PHASE || !player.hasResources(Settings.SETTLEMENT_COST)) {
            return List.of();
        }

        return board.getVertexMap().values().stream()
                .filter(vertex -> board.isLegalSettlementSpot(vertex, player, true))
                .toList();
    }

    List<Vertex> getUpgradableSettlements() {
        Player player = gameState.getCurrentPlayer();
        if (gameState.getCurrentPhase() != TurnPhase.ACTION_PHASE || !player.hasResources(Settings.CITY_COST)) {
            return List.of();
        }

        return gameState.getBoard().getVertexMap().values().stream()
                .filter(vertex -> vertex.getOwner() != null
                        && vertex.getOwner().equals(player)
                        && vertex.getBuildingLevel() == BuildingLevel.SETTLEMENT)
                .toList();
    }

    List<Edge> getBuildableRoads() {
        Player player = gameState.getCurrentPlayer();
        Board board = gameState.getBoard();

        if (gameState.getCurrentPhase() == TurnPhase.SETUP_ROUND_1) {
            if (gameState.getSettlementsPlacedThisTurn() < 1 || gameState.getRoadsPlacedThisTurn() >= 1) {
                return List.of();
            }
            return board.getEdgeMap().values().stream()
                    .filter(edge -> board.isLegalRoadSpot(edge, player))
                    .toList();
        }

        if (gameState.getCurrentPhase() == TurnPhase.SETUP_ROUND_2) {
            if (gameState.getSettlementsPlacedThisTurn() < 1 || gameState.getRoadsPlacedThisTurn() >= 1) {
                return List.of();
            }
            return board.getEdgesOfVertex(gameState.getLastSettlementPlaced().getLast());
        }

        if (gameState.getCurrentPhase() == TurnPhase.ROAD_BUILDING_PROGRESS) {
            if (gameState.getFreeRoadsPending() <= 0) {
                return List.of();
            }
            return board.getEdgeMap().values().stream()
                    .filter(edge -> board.isLegalRoadSpot(edge, player))
                    .toList();
        }

        if (gameState.getCurrentPhase() != TurnPhase.ACTION_PHASE || !player.hasResources(Settings.ROAD_COST)) {
            return List.of();
        }

        return board.getEdgeMap().values().stream()
                .filter(edge -> board.isLegalRoadSpot(edge, player))
                .toList();
    }

    Set<String> getAvailableActions() {
        Set<String> actions = new HashSet<>();
        Player player = gameState.getCurrentPlayer();
        TurnPhase phase = gameState.getCurrentPhase();

        if (phase == TurnPhase.ACTION_PHASE) {
            // --- Building & Trading ---
            if (player.hasResources(Settings.DEV_COST)) {
                actions.add("BUY_DEV_CARD");
            }
            if (player.getTotalResourceCount() > 0) {
                actions.add("BANK_TRADE");
                actions.add("PLAYER_TRADE");
            }

            // --- Playable Dev Cards ---
            // This set will be empty if player already played a card this turn
            for (DevelopmentCardType type : player.getPlayableDevCardTypes()) {
                actions.add("PLAY_" + type.name().toUpperCase());
            }

            actions.add("END_TURN");
        }

        if (phase == TurnPhase.DICE_ROLL) {
            actions.add("ROLL_DICE");

            // Rule: You can play a Knight BEFORE you roll.
            // We check the specific playable types for a Knight.
            if (player.getPlayableDevCardTypes().contains(DevelopmentCardType.KNIGHT)) {
                actions.add("PLAY_KNIGHT");
            }
        }

        return actions;
    }

    boolean isSetupPhase() {
        return turnFlow.isSetupPhase();
    }

    boolean isWaitingForMandatoryAction() {
        return turnFlow.isWaitingForMandatoryAction();
    }
}
