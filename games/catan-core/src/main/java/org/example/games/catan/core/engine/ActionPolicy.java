package org.example.games.catan.core.engine;

import org.example.games.catan.core.TurnPhase;
import org.example.games.catan.core.actions.*;
import org.example.games.catan.core.models.GameState;
import org.example.games.catan.core.models.Player;
import org.example.games.catan.core.models.TradeOffer;

final class ActionPolicy {
    private final GameState gameState;

    ActionPolicy(GameState gameState) {
        this.gameState = gameState;
    }

    boolean isAllowed(GameAction action) {
        if (gameState.getWinner() != null) {
            return false;
        }

        if (action instanceof DropCards drop) {
            return gameState.getCurrentPhase() == TurnPhase.DISCARDING
                    && gameState.getPendingDiscards().contains(drop.getPlayer());
        }
        if (action instanceof MoveRobber move) {
            return gameState.getCurrentPhase() == TurnPhase.ROBBER_MOVE && isCurrentPlayer(move.getPlayer());
        }
        if (action instanceof StealAction steal) {
            return gameState.getCurrentPhase() == TurnPhase.STEALING && isCurrentPlayer(steal.getRobber());
        }
        if (action instanceof RollDice roll) {
            return gameState.getCurrentPhase() == TurnPhase.DICE_ROLL && isCurrentPlayer(roll.getPlayer());
        }
        if (action instanceof KnightOrDice knightOrDice) {
            return gameState.getCurrentPhase() == TurnPhase.DICE_ROLL && isCurrentPlayer(knightOrDice.getPlayer());
        }
        if (action instanceof PlayKnight playKnight) {
            return (gameState.getCurrentPhase() == TurnPhase.DICE_ROLL || gameState.getCurrentPhase() == TurnPhase.ACTION_PHASE)
                    && isCurrentPlayer(playKnight.getPlayer());
        }
        if (action instanceof PlayMonopoly playMonopoly) {
            return gameState.getCurrentPhase() == TurnPhase.ACTION_PHASE && isCurrentPlayer(playMonopoly.getPlayer());
        }
        if (action instanceof PlayYearOfPlenty playYearOfPlenty) {
            return gameState.getCurrentPhase() == TurnPhase.ACTION_PHASE && isCurrentPlayer(playYearOfPlenty.getPlayer());
        }
        if (action instanceof PlayRoadBuilding playRoadBuilding) {
            return gameState.getCurrentPhase() == TurnPhase.ACTION_PHASE && isCurrentPlayer(playRoadBuilding.getPlayer());
        }
        if (action instanceof BuildRoad buildRoad) {
            if (!isCurrentPlayer(buildRoad.getPlayer())) {
                return false;
            }
            if (gameState.getCurrentPhase() == TurnPhase.ROAD_BUILDING_PROGRESS) {
                return gameState.getFreeRoadsPending() > 0;
            }
            return gameState.getCurrentPhase() == TurnPhase.SETUP_ROUND_1
                    || gameState.getCurrentPhase() == TurnPhase.SETUP_ROUND_2
                    || gameState.getCurrentPhase() == TurnPhase.ACTION_PHASE;
        }
        if (action instanceof BuildSettlement buildSettlement) {
            if (!isCurrentPlayer(buildSettlement.getPlayer())) {
                return false;
            }
            if (gameState.getCurrentPhase() == TurnPhase.SETUP_ROUND_1 || gameState.getCurrentPhase() == TurnPhase.SETUP_ROUND_2) {
                return gameState.getSettlementsPlacedThisTurn() < 1;
            }
            return gameState.getCurrentPhase() == TurnPhase.ACTION_PHASE;
        }
        if (action instanceof BuildCity buildCity) {
            return gameState.getCurrentPhase() == TurnPhase.ACTION_PHASE && isCurrentPlayer(buildCity.getPlayer());
        }
        if (action instanceof BuyDevelopmentCard buyDevelopmentCard) {
            return gameState.getCurrentPhase() == TurnPhase.ACTION_PHASE && isCurrentPlayer(buyDevelopmentCard.getPlayer());
        }
        if (action instanceof BankTrade bankTrade) {
            return gameState.getCurrentPhase() == TurnPhase.ACTION_PHASE && isCurrentPlayer(bankTrade.getPlayer());
        }
        if (action instanceof ProposeTrade proposeTrade) {
            return gameState.getCurrentPhase() == TurnPhase.ACTION_PHASE && isCurrentPlayer(proposeTrade.getPlayer());
        }
        if (action instanceof AcceptTrade acceptTrade) {
            return gameState.getCurrentPhase() == TurnPhase.TRADE_POLLING
                    && isOfferActive(acceptTrade.getOffer())
                    && acceptTrade.getPlayer().equals(gameState.getCurrentTradeRespondent());
        }
        if (action instanceof DeclineTrade declineTrade) {
            return gameState.getCurrentPhase() == TurnPhase.TRADE_POLLING
                    && isOfferActive(declineTrade.getOffer())
                    && declineTrade.getPlayer().equals(gameState.getCurrentTradeRespondent());
        }
        if (action instanceof ExecuteTrade executeTrade) {
            return gameState.getCurrentPhase() == TurnPhase.TRADE_SELECTION
                    && isCurrentPlayer(executeTrade.getPlayer());
        }
        if (action instanceof CancelTrade cancelTrade) {
            return (gameState.getCurrentPhase() == TurnPhase.TRADE_SELECTION
                    || gameState.getCurrentPhase() == TurnPhase.TRADE_POLLING)
                    && isCurrentPlayer(cancelTrade.getPlayer())
                    && isOfferActive(cancelTrade.getOffer());
        }
        if (action instanceof EndTurn endTurn) {
            return isCurrentPlayer(endTurn.getPlayer());
        }

        return true;
    }

    private boolean isCurrentPlayer(Player player) {
        return player != null && player.equals(gameState.getCurrentPlayer());
    }

    private boolean isOfferActive(TradeOffer offer) {
        return gameState.getActiveTradeOffer() != null && gameState.getActiveTradeOffer().equals(offer);
    }
}
