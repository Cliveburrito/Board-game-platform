package org.example.games.catan.core.models;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class TradeOffer {
    private final Player sender;
    private final Map<Resource, Integer> giving;
    private final Map<Resource, Integer> wanting;
    private final Map<Player, Boolean> responses = new HashMap<>();
    private final int id; // Useful for GUI tracking

    public TradeOffer(int id, Player sender, Map<Resource, Integer> giving, Map<Resource, Integer> wanting) {
        this.id = id;
        this.sender = sender;
        this.giving = giving;
        this.wanting = wanting;
    }



    public Player getSender() {
        return sender;
    }

    public void setResponse(Player p, boolean accepted) {
        responses.put(p, accepted);
    }

    public List<Player> getAcceptors() {
        return responses.entrySet().stream()
                .filter(Map.Entry::getValue)
                .map(Map.Entry::getKey)
                .toList();
    }

    public int getId() {
        return id;
    }
    // Getters for the UI to display "Player 1 offers 2 Wood for 1 Brick"
    public Map<Resource, Integer> getGiving() {
        return giving;
    }

    public Map<Resource, Integer> getWanting() {
        return wanting;
    }
}
