package org.example.games.catan.core.engine;

import org.example.games.catan.core.LongestRoadCalculator;
import org.example.games.catan.core.Settings;
import org.example.games.catan.core.TurnPhase;
import org.example.games.catan.core.models.Board;
import org.example.games.catan.core.models.GameState;
import org.example.games.catan.core.models.Player;

import java.util.List;
import java.util.function.Consumer;

final class VictoryEvaluator {
    private final GameState gameState;
    private final Consumer<Player> longestRoadEmitter;
    private final Consumer<Player> largestArmyEmitter;
    private final Consumer<Player> gameWonEmitter;

    VictoryEvaluator(
            GameState gameState,
            Consumer<Player> longestRoadEmitter,
            Consumer<Player> largestArmyEmitter,
            Consumer<Player> gameWonEmitter
    ) {
        this.gameState = gameState;
        this.longestRoadEmitter = longestRoadEmitter;
        this.largestArmyEmitter = largestArmyEmitter;
        this.gameWonEmitter = gameWonEmitter;
    }

    void recalculateLongestRoadForAllPlayers() {
        recomputeLongestRoadOwnership();
    }

    void checkLongestRoad(Player player) {
        recomputeLongestRoadOwnership();
    }

    private void recomputeLongestRoadOwnership() {
        Board board = gameState.getBoard();
        Player previousOwner = board.getLongestRoadOwner();
        int maxLength = 0;
        Player candidateOwner = null;
        boolean tiedForMax = false;

        for (Player player : gameState.getPlayers()) {
            int roadLength = LongestRoadCalculator.calculateLongestRoad(player, board);
            player.setLongestRoadLength(roadLength);

            if (roadLength > maxLength) {
                maxLength = roadLength;
                candidateOwner = player;
                tiedForMax = false;
            } else if (roadLength == maxLength && roadLength > 0) {
                tiedForMax = true;
            }
        }

        if (previousOwner != null) {
            previousOwner.setHasLongestRoad(false);
        }

        if (maxLength < Settings.LONGEST_ROAD_THRESH || tiedForMax || candidateOwner == null) {
            board.setLongestRoadOwner(null);
            board.setMaxRoadLength(maxLength);
            return;
        }

        candidateOwner.setHasLongestRoad(true);
        board.setLongestRoadOwner(candidateOwner);
        board.setMaxRoadLength(maxLength);

        if (!candidateOwner.equals(previousOwner)) {
            longestRoadEmitter.accept(candidateOwner);
        }
    }

    void checkLargestArmy(Player player) {
        Board board = gameState.getBoard();
        int armySize = player.getKnightsPlayedCount();
        Player currentOwner = board.getLargestArmyOwner();
        int recordToBeat = currentOwner == null ? 0 : currentOwner.getKnightsPlayedCount();

        if (armySize >= Settings.LARGEST_ARMY_THRESH && (currentOwner == null || armySize > recordToBeat)) {
            if (currentOwner != null) {
                currentOwner.setHasLargestArmy(false);
            }

            player.setHasLargestArmy(true);
            board.setLargestArmyOwner(player);
            largestArmyEmitter.accept(player);
        }
    }

    void checkVictory(List<Player> players, Player currentPlayer) {
        for (Player player : players) {
            if (player.equals(currentPlayer) && player.getTotalVictoryPoints() >= Settings.WINNING_POINT_COUNT) {
                gameState.setWinner(player);
                gameState.setCurrentPhase(TurnPhase.GAME_OVER);
                if (!gameState.isVictoryAnnounced()) {
                    gameState.setVictoryAnnounced(true);
                    gameWonEmitter.accept(player);
                }
                break;
            }
        }
    }
}
