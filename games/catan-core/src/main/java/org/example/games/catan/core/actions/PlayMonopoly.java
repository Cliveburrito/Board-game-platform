package org.example.games.catan.core.actions;

import org.example.games.catan.core.actions.GameAction;
import org.example.games.catan.core.models.DevelopmentCardType;
import org.example.games.catan.core.models.Player;
import org.example.games.catan.core.models.Resource;
import org.example.games.catan.core.models.ResourceTransfer;

import java.util.List;

public class PlayMonopoly implements GameAction {
    private final Player actor;
    private final List<Player> allPlayers;
    private final Resource targetResource;
    private int totalStolen = 0;

    public PlayMonopoly(Player actor, List<Player> allPlayers, Resource targetResource) {
        this.actor = actor;
        this.allPlayers = allPlayers;
        this.targetResource = targetResource;
    }

    public Player getPlayer() {
        return actor;
    }

    @Override
    public boolean validate() {
        // 1. One dev card per turn rule
        if (actor.hasPlayedDevelopmentCardThisTurn()) return false;

        // 2. Check if actor actually owns an "old" playable Monopoly card
        return actor.getDevelopmentCards().stream()
                .anyMatch(dc -> dc.getType() == DevelopmentCardType.MONOPOLY && dc.canBePlayed());
    }

    @Override
    public void execute() {
        for (Player victim : allPlayers) {
            if (victim.equals(actor)) continue; // Don't steal from yourself!

            // Get how many of the target resource the victim has
            int count = victim.getResourceCount(targetResource);

            if (count > 0) {
                ResourceTransfer.playerToPlayer(victim, actor, targetResource, count);
                totalStolen += count;
            }
        }

        // 3. Cleanup: Use the card and set the turn flag
        actor.useDevelopmentCard(DevelopmentCardType.MONOPOLY);
        actor.setHasPlayedDevelopmentCardThisTurn(true);
    }

    @Override
    public String getLogMessage() {
        return actor.getName() + " played Monopoly and took " +
                totalStolen + " " + targetResource + " from everyone!";
    }
}
