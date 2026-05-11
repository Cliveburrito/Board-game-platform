package org.example.games.catan.core.actions;


import org.example.games.catan.core.models.DevelopmentCardType;
import org.example.games.catan.core.models.Player;

public class PlayKnight implements GameAction {
    private final Player player;

    public PlayKnight(Player player) {
        this.player = player;
    }

    public Player getPlayer() {
        return player;
    }

    @Override
    public boolean validate() {
        // Catan Rule: Only 1 dev card per turn
        if (player.hasPlayedDevelopmentCardThisTurn()) return false;

        // Check for an "old" Knight (bought in a previous turn)
        return player.getDevelopmentCards().stream()
                .anyMatch(dc -> dc.getType() == DevelopmentCardType.KNIGHT && dc.canBePlayed());
    }

    @Override
    public void execute() {
        // 1. Find the first playable knight and remove/mark it
        player.useDevelopmentCard(DevelopmentCardType.KNIGHT);

        // 2. Set the turn flag
        player.setHasPlayedDevelopmentCardThisTurn(true);

    }

    @Override
    public String getLogMessage() {
        return player.getName() + " played a Knight and is moving the robber!";
    }
}
