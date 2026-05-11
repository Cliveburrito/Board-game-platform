package org.example.games.catan.core.actions;

import org.example.games.catan.core.Settings;
import org.example.games.catan.core.TurnPhase;
import org.example.games.catan.core.models.*;

public class BuildSettlement implements GameAction {
    private final TurnPhase phase;
    private final Vertex target;
    private final Player player;
    private final Board board;
    private final Bank bank;

    public BuildSettlement(TurnPhase phase, Vertex target, Player player, Board board, Bank bank) {
        this.phase = phase;
        this.target = target;
        this.player = player;
        this.board = board;
        this.bank = bank;
    }

    public Vertex getTarget() {
        return target;
    }

    public Player getPlayer() {
        return player;
    }

    @Override
    public boolean validate() {
        // RULE 1: Occupancy
        if (target.getOwner() != null) return false;

        // RULE 2: Piece Limit (Settlements left?)
        // Assuming you add a count to Player or calculate from board
        if (player.getSettlementsLeft() <= 0) return false;

        // RULE 3: Economic (BGA hides spots if you're broke)
        if (phase != TurnPhase.SETUP_ROUND_1 && phase != TurnPhase.SETUP_ROUND_2) {
            if (!player.hasResources(Settings.SETTLEMENT_COST)) return false;
        }

        // RULE 4: Distance Rule (The neighbors)
        for (Edge edge : board.getEdgeMap().values()) {
            if (edge.isConnectedTo(target)) {
                Vertex neighbor = edge.getOppositeVertex(target);
                if (neighbor.getOwner() != null) return false;
            }
        }

        // RULE 5: Connectivity (Roads required after Setup)
        if (phase != TurnPhase.SETUP_ROUND_1 && phase != TurnPhase.SETUP_ROUND_2) {
            if (!isConnectedToOwnRoad()) {
                return false;
            }
        }
        return true;
    }

    @Override
    public void execute() {
        target.setOwner(player);
        target.setBuildingLevel(BuildingLevel.SETTLEMENT);

        // If it's the second setup round, distribute the "Starting Loot"
        if (phase == TurnPhase.SETUP_ROUND_2) {
            for (Tile tile : target.getAdjacentTiles()) {
                if (tile.getResource() != Resource.DESERT) {
                    ResourceTransfer.bankToPlayer(bank, player, tile.getResource(), 1);
                }
            }
        } else if (phase == TurnPhase.ACTION_PHASE) {
            ResourceTransfer.playerToBank(player, bank, Settings.SETTLEMENT_COST);
        }
        player.decrementSettlementsLeft();
    }

    @Override
    public String getLogMessage() {
        return "Player " + player.getName() + " build a settlement.";
    }

    private boolean isConnectedToOwnRoad() {
        // 1. Get all edges on the board
        for (Edge edge : board.getEdgeMap().values()) {
            // 2. Is this specific edge one of the current player's roads?
            if (edge.hasRoad() && edge.getOwner().equals(player)) {
                // 3. Does this road physically touch the vertex we want to build on?
                if (edge.isConnectedTo(target)) {
                    return true; // Found a connection!
                }
            }
        }
        return false;
    }
}
