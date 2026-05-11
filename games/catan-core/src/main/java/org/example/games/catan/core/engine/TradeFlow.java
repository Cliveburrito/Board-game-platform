package org.example.games.catan.core.engine;

import org.example.games.catan.core.TurnPhase;
import org.example.games.catan.core.models.GameState;
import org.example.games.catan.core.models.Player;

import java.util.function.Consumer;

final class TradeFlow {
    private final GameState gameState;
    private final Consumer<String> actionLogEmitter;

    TradeFlow(GameState gameState, Consumer<String> actionLogEmitter) {
        this.gameState = gameState;
        this.actionLogEmitter = actionLogEmitter;
    }

    void setupTradePolling() {
        gameState.getPendingTradeRespondents().clear();
        for (Player player : gameState.getPlayers()) {
            if (!player.equals(gameState.getCurrentPlayer())) {
                gameState.getPendingTradeRespondents().add(player);
            }
        }

        gameState.setCurrentPhase(TurnPhase.TRADE_POLLING);
        advanceTradePoll();
    }

    void advanceTradePoll() {
        gameState.setCurrentTradeRespondent(gameState.getPendingTradeRespondents().poll());

        if (gameState.getCurrentTradeRespondent() == null) {
            if (gameState.getActiveTradeOffer().getAcceptors().isEmpty()) {
                actionLogEmitter.accept("No one accepted the trade.");
                clearActiveTradeOffer();
                gameState.setCurrentPhase(TurnPhase.ACTION_PHASE);
            } else {
                gameState.setCurrentPhase(TurnPhase.TRADE_SELECTION);
            }
        }
    }

    void clearActiveTradeOffer() {
        gameState.setActiveTradeOffer(null);
        gameState.getTradeRefusals().clear();
    }
}
