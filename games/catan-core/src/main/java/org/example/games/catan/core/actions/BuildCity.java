package org.example.games.catan.core.actions;

import org.example.games.catan.core.Settings;
import org.example.games.catan.core.TurnPhase;
import org.example.games.catan.core.models.*;

public class BuildCity implements GameAction {
    private final Vertex target;
    private final Player player;
    private final Bank bank;

    public BuildCity(Vertex target, Player player, Bank bank) {
        this.target = target;
        this.player = player;
        this.bank = bank;
    }

    public Player getPlayer() {
        return player;
    }

    @Override
    public boolean validate() {
        // RULE 1: Must already own a SETTLEMENT here
        // You can't build a city on a blank spot or an opponent's settlement
        if (target.getOwner() == null || !target.getOwner().equals(player)) {
            return false;
        }

        // RULE 2: Must be a Settlement (cannot upgrade a City to a City)
        if (target.getBuildingLevel() != BuildingLevel.SETTLEMENT) {
            return false;
        }

        // RULE 3: Piece Limit (4 Cities max)
        if (player.getCitiesLeft() <= 0) return false;

        // RULE 4: Economic
        // Note: Cities never happen in SETUP, so no need for phase checks here
        return player.hasResources(Settings.CITY_COST);
    }

    @Override
    public void execute() {
        // 1. Pay the price
        ResourceTransfer.playerToBank(player, bank, Settings.CITY_COST);

        // 2. Upgrade the physical building
        target.setBuildingLevel(BuildingLevel.CITY);

        // 3. Piece Management
        player.decrementCitiesLeft();    // Use a city piece
        player.incrementSettlementsLeft(); // Get a settlement piece back!
    }

    @Override
    public String getLogMessage() {
        return "Player " + player.getName() + " build a City";
    }
}
