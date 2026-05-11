package org.example.games.catan.core.actions;

import org.example.games.catan.core.models.Player;
import org.example.games.catan.core.models.TradeOffer;

public class AcceptTrade implements GameAction {
    private final Player acceptor;
    private final TradeOffer offer;

    public AcceptTrade(Player acceptor, TradeOffer offer) {
        this.acceptor = acceptor;
        this.offer = offer;

    }

    public Player getPlayer() {
        return acceptor;
    }

    public TradeOffer getOffer() {
        return offer;
    }

    @Override
    public boolean validate() {
        // 1. Can't accept your own trade
        if (acceptor.equals(offer.getSender())) return false;

        // 2. Does the acceptor have what the sender wants?
        if (!acceptor.hasResources(offer.getWanting())) return false;

        // 3. Does the sender STILL have what they offered?
        // (Important: They might have built something while waiting!)
        return offer.getSender().hasResources(offer.getGiving());
    }

    @Override
    public void execute() {
        // Just record that this player said YES.
        // The controller will advance the poll automatically.
        offer.setResponse(acceptor, true);
    }

    @Override
    public String getLogMessage() {
        return acceptor.getName() + " accepted " + offer.getSender().getName() + "'s trade!";
    }
}
