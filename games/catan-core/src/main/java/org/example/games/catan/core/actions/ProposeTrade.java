package org.example.games.catan.core.actions;

import org.example.games.catan.core.models.Player;
import org.example.games.catan.core.models.Resource;
import org.example.games.catan.core.models.TradeOffer;
import java.util.Map;

public class ProposeTrade implements GameAction {
    private final Player sender;
    private final Map<Resource, Integer> giving;
    private final Map<Resource, Integer> wanting;
    private final TradeOffer offer;

    // Trade proposal mutates only model state.
    public ProposeTrade(Player sender, Map<Resource, Integer> giving, Map<Resource, Integer> wanting) {
        this.sender = sender;
        this.giving = giving;
        this.wanting = wanting;
        this.offer = new TradeOffer(System.identityHashCode(this), sender, giving, wanting);
    }

    @Override
    public boolean validate() {
        return sender.hasResources(giving);
    }

    @Override
    public void execute() {
        // DOES NOTHING! Just holding the offer is enough.
        // We leave the state management to the Controller.
    }

    public TradeOffer getOffer() { return offer; }
    public Player getPlayer() { return sender; }

    @Override
    public String getLogMessage() { return sender.getName() + " proposed a trade."; }
}
