package org.example.games.catan.core.models;

import java.util.Map;

public final class ResourceTransfer {
    private ResourceTransfer() {}

    public static void playerToBank(Player player, Bank bank, Map<Resource, Integer> resources) {
        player.spendResources(resources);
        bank.give(resources);
    }

    public static void bankToPlayer(Bank bank, Player player, Resource resource, int amount) {
        bank.take(resource, amount);
        player.addResource(resource, amount);
    }

    public static void playerToPlayer(Player from, Player to, Map<Resource, Integer> resources) {
        from.spendResources(resources);
        to.addResources(resources);
    }

    public static void playerToPlayer(Player from, Player to, Resource resource, int amount) {
        playerToPlayer(from, to, Map.of(resource, amount));
    }
}
