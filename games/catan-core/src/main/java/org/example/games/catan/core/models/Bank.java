package org.example.games.catan.core.models;

import org.example.games.catan.core.Settings;
import java.util.HashMap;
import java.util.Map;

public class Bank {
    // Finite supply: Catan has exactly 19 cards of each resource
    private final Map<Resource, Integer> supply = new HashMap<>();
    private final DevelopmentCardDeck devCardDeck;

    public Bank() {
        // Initialize supply based on standard Catan rules (19 of each)
        for (Resource r : Resource.values()) {
            if (r != Resource.DESERT && r != Resource.WILDCARD) {
                supply.put(r, 19);
            }
        }
        this.devCardDeck = new DevelopmentCardDeck();
    }

    // --- RESOURCE MANAGEMENT ---

    public boolean hasResource(Resource r, int amount) {
        return supply.getOrDefault(r, 0) >= amount;
    }

    /**
     * Used when a player rolls a number or plays Year of Plenty.
     * Decrements the bank's stock.
     */
    public void take(Resource r, int amount) {
        int current = supply.getOrDefault(r, 0);
        supply.put(r, Math.max(0, current - amount));
    }

    /**
     * Used when a player builds or trades with the bank.
     * Increments the bank's stock.
     */
    public void give(Resource r, int amount) {
        supply.merge(r, amount, Integer::sum);
    }

    public void give(Map<Resource, Integer> resources) {
        resources.forEach(this::give);
    }

    // --- DEVELOPMENT CARD MANAGEMENT ---

    public DevelopmentCardType drawDevCard() {
        return devCardDeck.drawCard();
    }

    public int getRemainingDevCards() {
        return devCardDeck.getRemainingCount();
    }

    // --- GETTERS ---

    public int getResourceCount(Resource r) {
        return supply.getOrDefault(r, 0);
    }
}