package org.example.games.catan.core.actions;

import org.example.games.catan.core.models.Player;
import org.example.games.catan.core.models.TradeOffer;

public class CancelTrade implements GameAction {
    private final Player sender;
    private final TradeOffer offer;

    public CancelTrade(Player sender, TradeOffer offer) {
        this.sender = sender;
        this.offer = offer;
    }

    public Player getPlayer() { return sender; }
    public TradeOffer getOffer() { return offer; }

    @Override
    public boolean validate() {
        return sender.equals(offer.getSender());
    }

    @Override
    public void execute() {
        // Intentionally empty!
        // No resources are moved. The Controller will see this action
        // and know it needs to clean up the UI phase.
    }

    @Override
    public String getLogMessage() {
        return sender.getName() + " canceled the trade.";
    }
}