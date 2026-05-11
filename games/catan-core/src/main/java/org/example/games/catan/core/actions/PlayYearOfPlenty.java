package org.example.games.catan.core.actions;

import org.example.games.catan.core.models.Bank;
import org.example.games.catan.core.models.DevelopmentCardType;
import org.example.games.catan.core.models.Player;
import org.example.games.catan.core.models.Resource;
import org.example.games.catan.core.models.ResourceTransfer;

public class PlayYearOfPlenty implements GameAction {
    private final Player player;
    private final Resource firstResource;
    private final Resource secondResource;
    private final Bank bank;

    public PlayYearOfPlenty(Player player, Resource first, Resource second, Bank bank) {
        this.player = player;
        this.firstResource = first;
        this.secondResource = second;
        this.bank = bank;
    }

    public Player getPlayer() {
        return player;
    }

    @Override
    public boolean validate() {
        // 1. One dev card per turn rule
        if (player.hasPlayedDevelopmentCardThisTurn()) return false;

        // 2. Supply Check: Does the bank actually have these cards?
        if (firstResource == secondResource) {
            if (!bank.hasResource(firstResource, 2)) return false;
        } else {
            if (!bank.hasResource(firstResource, 1)) return false;
            if (!bank.hasResource(secondResource, 1)) return false;
        }

        // 3. Inventory Check: Does the player have a playable YOP card?
        return player.getDevelopmentCards().stream()
                .anyMatch(dc -> dc.getType() == DevelopmentCardType.YEAR_OF_PLENTY && dc.canBePlayed());
    }

    @Override
    public void execute() {
        // 1. Take from Bank (Decrements bank supply)
        ResourceTransfer.bankToPlayer(bank, player, firstResource, 1);
        ResourceTransfer.bankToPlayer(bank, player, secondResource, 1);

        // 3. Mark the card as used and lock the turn
        // Ensure your player.useDevelopmentCard(type) marks it as used internally
        player.useDevelopmentCard(DevelopmentCardType.YEAR_OF_PLENTY);
        player.setHasPlayedDevelopmentCardThisTurn(true);
    }

    @Override
    public String getLogMessage() {
        return player.getName() + " used Year of Plenty for " + firstResource + " and " + secondResource + ".";
    }
}
