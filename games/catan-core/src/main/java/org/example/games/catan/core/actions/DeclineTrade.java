package org.example.games.catan.core.actions;

import org.example.games.catan.core.models.Player;
import org.example.games.catan.core.models.TradeOffer;

public class DeclineTrade implements GameAction {
    private final Player refuser;
    private final TradeOffer offer;

    // No Controller!
    public DeclineTrade(Player refuser, TradeOffer offer) {
        this.refuser = refuser;
        this.offer = offer;
    }

    @Override
    public boolean validate() {
        return !refuser.equals(offer.getSender());
    }

    @Override
    public void execute() {
        // Pure model mutation. No controller needed.
        offer.setResponse(refuser, false);
    }

    public Player getPlayer() { return refuser; }
    public TradeOffer getOffer() { return offer; }

    @Override
    public String getLogMessage() { return refuser.getName() + " declined the trade."; }
}
