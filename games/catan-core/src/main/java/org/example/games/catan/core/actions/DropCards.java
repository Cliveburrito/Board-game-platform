package org.example.games.catan.core.actions;

import org.example.games.catan.core.models.Player;
import org.example.games.catan.core.models.Resource;

import java.util.Map;

public class DropCards implements GameAction {
    private final Player player;
    private final Map<Resource, Integer> cardsToDrop;
    private final int requiredCount;

    public DropCards(Player player, Map<Resource, Integer> cardsToDrop) {
        this.player = player;
        this.cardsToDrop = cardsToDrop;
        // Logic: Calculate how many they were supposed to drop (Total / 2)
        this.requiredCount = player.getTotalResourceCount() / 2;
    }

    public Player getPlayer() {
        return player;
    }

    @Override
    public boolean validate() {
        // 1. Check if the player actually has the cards they are trying to drop
        if (!player.hasResources(cardsToDrop)) return false;

        // 2. Check if the amount they selected is correct
        int totalSelected = cardsToDrop.values().stream().mapToInt(i -> i).sum();
        return totalSelected == requiredCount;
    }

    @Override
    public void execute() {
        player.spendResources(cardsToDrop);
    }

    @Override
    public String getLogMessage() {
        return player.getName() + " discarded " + requiredCount + " cards.";
    }

    public Map<Resource, Integer> getCardsToDrop() {
        return cardsToDrop;
    }
}