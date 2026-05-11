package org.example.games.catan.core.actions;

import org.example.games.catan.core.models.Bank;
import org.example.games.catan.core.models.Player;
import org.example.games.catan.core.models.Resource;
import org.example.games.catan.core.models.ResourceTransfer;

import java.util.Map;

public class BankTrade implements GameAction {
    private final Player player;
    private final Resource give;
    private final Resource receive;
    private final Bank bank;

    public BankTrade(Player player, Resource give, Resource receive, Bank bank) {
        this.player = player;
        this.give = give;
        this.receive = receive;
        this.bank = bank;
    }

    public Player getPlayer() {
        return player;
    }

    @Override
    public boolean validate() {
        // 1. Determine what this player is ALLOWED to trade at
        int requiredRate = player.getTradeRatio(give);

        // 2. Check if player has enough resources to satisfy that rate
        if (player.getResourceCount(give) < requiredRate) return false;

        // 3. Check if bank has the resource they want
        return bank.hasResource(receive, 1);
    }

    @Override
    public void execute() {
        int rate = player.getTradeRatio(give);

        ResourceTransfer.playerToBank(player, bank, Map.of(give, rate));
        ResourceTransfer.bankToPlayer(bank, player, receive, 1);
    }

    @Override
    public String getLogMessage() {
        int rate = player.getTradeRatio(give);
        return "Player " + player.getName() + " traded with the bank " + rate + " " + give + " for " + receive + ".";
    }
}
