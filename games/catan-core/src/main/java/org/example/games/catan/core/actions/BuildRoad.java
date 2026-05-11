package org.example.games.catan.core.actions;

import org.example.games.catan.core.Settings;
import org.example.games.catan.core.TurnPhase;
import org.example.games.catan.core.models.Bank;
import org.example.games.catan.core.models.Board;
import org.example.games.catan.core.models.Edge;
import org.example.games.catan.core.models.Player;
import org.example.games.catan.core.models.ResourceTransfer;

public class BuildRoad implements GameAction{
    private final TurnPhase phase;
    private final Edge target;
    private final Player player;
    private final Board board;
    private final Bank bank;

    public BuildRoad(TurnPhase phase, Edge target, Player player, Board board, Bank bank) {
        this.phase = phase;
        this.target = target;
        this.player = player;
        this.board = board;
        this.bank = bank;
    }

    public Player getPlayer() {
        return player;
    }

    @Override
    public boolean validate() {
        // RULE 1: Occupancy
        if (target.getOwner() != null) return false;

        // RULE 2: Piece Limit
        if (player.getRoadsLeft() <= 0) return false;

        // RULE 3: Economic
        if (phase != TurnPhase.SETUP_ROUND_1 &&
                phase != TurnPhase.SETUP_ROUND_2 &&
                phase != TurnPhase.ROAD_BUILDING_PROGRESS) {
            if (!player.hasResources(Settings.ROAD_COST)) return false;
        }

        // RULE 4: Connectivity
        return board.isLegalRoadSpot(target, player);
    }

    @Override
    public void execute() {
        target.setOwner(player);
        target.paveRoad(player);

        if(phase == TurnPhase.ACTION_PHASE) {
            ResourceTransfer.playerToBank(player, bank, Settings.ROAD_COST);
        }

        player.decrementRoadsLeft();
    }

    @Override
    public String getLogMessage() {
        return "Player " + player.getName() + " build a road";
    }
}
