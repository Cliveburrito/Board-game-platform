package org.example.games.catan.core.actions;

import org.example.games.catan.core.TurnPhase;
import org.example.games.catan.core.models.Player;

public class KnightOrDice implements GameAction {
    private final Player player;
    private final TurnPhase phase;

    public KnightOrDice(Player player, TurnPhase phase) {
        this.player = player;
        this.phase = phase;
    }

    public Player getPlayer() {
        return player;
    }

    @Override
    public boolean validate() {
        if(!phase.equals(TurnPhase.DICE_ROLL)) {
            return false;
        }
        return true;
    }

    @Override
    public void execute() {

    }

    @Override
    public String getLogMessage() {
        return "";
    }
}
