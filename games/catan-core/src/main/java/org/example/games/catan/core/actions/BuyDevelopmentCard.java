package org.example.games.catan.core.actions;

import org.example.games.catan.core.Settings;
import org.example.games.catan.core.models.Bank;
import org.example.games.catan.core.models.DevelopmentCard;
import org.example.games.catan.core.models.DevelopmentCardDeck;
import org.example.games.catan.core.models.DevelopmentCardType;
import org.example.games.catan.core.models.Player;
import org.example.games.catan.core.models.ResourceTransfer;

public class BuyDevelopmentCard implements GameAction {
    private final Player player;
    private final DevelopmentCardDeck deck;
    private final Bank bank;
    private DevelopmentCardType drawnCard; // Store what was drawn for the log

    public BuyDevelopmentCard(Player player, DevelopmentCardDeck deck, Bank bank) {
        this.player = player;
        this.deck = deck;
        this.bank = bank;
    }

    public Player getPlayer() {
        return player;
    }

    @Override
    public boolean validate() {
        // 1. Economic check
        if (!player.hasResources(Settings.DEV_COST)) return false;

        // 2. Supply check
        if (deck.getRemainingCount() <= 0) return false;

        return true;
    }

    @Override
    public void execute() {
        // 1. Pay the bank
        ResourceTransfer.playerToBank(player, bank, Settings.DEV_COST);

        // 2. Draw the card
        this.drawnCard = deck.drawCard();

        // 3. Add to player inventory (as a 'new' card so they can't play it yet)
        player.addDevelopmentCard(new DevelopmentCard(drawnCard));
    }

    @Override
    public String getLogMessage() {
        return "Player " + player.getName() + " draws a card.";
    }

    public String getPrivateLogMessage() {
        return "You drew a " + drawnCard.name();
    }
}
