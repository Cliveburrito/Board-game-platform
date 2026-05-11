package org.example.games.catan.core.actions;

import org.example.games.catan.core.models.DevelopmentCardType;
import org.example.games.catan.core.models.Player;

public class PlayRoadBuilding implements GameAction {
    private final Player player;

    public PlayRoadBuilding(Player player) {
        this.player = player;
    }

    public Player getPlayer() {
        return player;
    }

    @Override
    public boolean validate() {
        // 1. One dev card per turn rule
        if (player.hasPlayedDevelopmentCardThisTurn()) return false;

        // 2. Do they have enough road pieces left in their inventory?
        if (player.getRoadsLeft() < 1) return false;

        // 3. Check for the playable card
        return player.getDevelopmentCards().stream()
                .anyMatch(dc -> dc.getType() == DevelopmentCardType.ROAD_BUILDING && dc.canBePlayed());
    }

    @Override
    public void execute() {
        // Use the card and mark the turn flag
        player.useDevelopmentCard(DevelopmentCardType.ROAD_BUILDING);
        player.setHasPlayedDevelopmentCardThisTurn(true);

        // We don't build the roads here! We tell the game to enter a "Special Mode"
    }


    @Override
    public String getLogMessage() {
        return "";
    }
}
