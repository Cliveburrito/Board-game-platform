package org.example.games.catan.core.actions;

import org.example.games.catan.core.Dice;
import org.example.games.catan.core.models.Player;

public class RollDice implements GameAction {
    private final Player player;
    private final Dice dice;
    private int result;

    public RollDice(Player player, Dice dice) {
        this.player = player;
        this.dice = dice;
    }

    @Override
    public boolean validate() {
        // Validation: The Controller should only allow this during TurnPhase.DICE_ROLL
        return true;
    }

    @Override
    public void execute() {
        // Use your existing Dice class
        this.result = dice.roll();
    }

    public int getResult() {
        return result;
    }

    public Player getPlayer() {
        return player;
    }

    @Override
    public String getLogMessage() {
        return player.getName() + " rolled a " + result + " (" + dice.getDice1() + "+" + dice.getDice2() + ")";
    }
}
