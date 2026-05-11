package org.example.games.catan.core.actions;

import org.example.games.catan.core.TurnPhase;
import org.example.games.catan.core.engine.TurnContext;
import org.example.games.catan.core.models.Player;

public class EndTurn implements GameAction {
    private final Player player;
    private final TurnContext turnContext;

    public EndTurn(Player player, TurnContext turnContext) {
        this.player = player;
        this.turnContext = turnContext;
    }

    public Player getPlayer() {
        return player;
    }

    @Override
    public boolean validate() {
        // 1. Check Mandatory Setup Rules
        if (turnContext.isSetupPhase()) {
            // Controller knows if this specific player has placed their 1 building and 1 road
            if (turnContext.hasCompletedSetupRequirements()) {
                return false;
            }
        }

        // 2. Check Mandatory Main Game Rules
        if (turnContext.getCurrentPhase() == TurnPhase.DICE_ROLL) {
            // You cannot skip your turn without rolling the dice!
            return false;
        }

        // 3. Check for unfinished "Sub-Phases"
        // If a 7 was rolled and people are still discarding, or the robber hasn't moved.
        if (turnContext.isWaitingForMandatoryAction()) {
            return false;
        }

        return true;
    }

    @Override
    public void execute() {
        // 1. Cleanup the Player State
        player.migrateNewDevCards(); // Move cards bought this turn to 'playable'
        player.setHasPlayedDevelopmentCardThisTurn(false);
        player.makeAllDevelopmentCardsPlayable();

        // 2. Hand off the logic to the Controller's state machine
        turnContext.advanceTurn();
    }

    @Override
    public String getLogMessage() {
        return player.getName() + " ended their turn.";
    }
}
