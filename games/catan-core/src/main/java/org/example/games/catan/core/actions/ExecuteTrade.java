package org.example.games.catan.core.actions;

import org.example.games.catan.core.models.Player;
import org.example.games.catan.core.models.ResourceTransfer;
import org.example.games.catan.core.models.TradeOffer;

public class ExecuteTrade implements GameAction {
    private final Player sender;
    private final Player chosenPartner;
    private final TradeOffer offer;

    // Trade execution mutates only model state.
    public ExecuteTrade(Player sender, Player chosenPartner, TradeOffer offer) {
        this.sender = sender;
        this.chosenPartner = chosenPartner;
        this.offer = offer;
    }

    @Override
    public boolean validate() {
        // Validate that both parties STILL have the resources
        return sender.hasResources(offer.getGiving()) && chosenPartner.hasResources(offer.getWanting());
    }

    @Override
    public void execute() {
        ResourceTransfer.playerToPlayer(sender, chosenPartner, offer.getGiving());
        ResourceTransfer.playerToPlayer(chosenPartner, sender, offer.getWanting());
    }

    // Add these getters just in case the controller or UI needs them
    public Player getPlayer() { return sender; }
    public TradeOffer getOffer() { return offer; }

    @Override
    public String getLogMessage() {
        return sender.getName() + " finalized the trade with " + chosenPartner.getName() + "!";
    }
}
