package org.example.games.catan.core.actions;

import org.example.games.catan.core.models.Board;
import org.example.games.catan.core.models.Player;
import org.example.games.catan.core.models.Tile;

public class MoveRobber implements GameAction {
    private final Tile targetTile;
    private final Player actor;
    private final Board board;
    private Tile oldTile; // For undo/logging purposes

    public MoveRobber(Player actor, Tile targetTile, Board board) {
        this.actor = actor;
        this.targetTile = targetTile;
        this.board = board;
    }
    public Tile getTargetTile() { return targetTile; }
    public Player getPlayer() {
        return actor;
    }

    @Override
    public boolean validate() {
        // 1. Logic: You MUST move the robber to a DIFFERENT tile
        if (targetTile.hasRobber()) return false;

        // 2. Logic: You usually can't move it to the Desert (unless it's already there)
        // This is a house rule check, standard Catan allows Desert moves.

        return true;
    }

    @Override
    public void execute() {
        // 1. Find the old tile and remove the robber
        for (Tile t : board.getTileMap().values()) {
            if (t.hasRobber()) {
                this.oldTile = t;
                t.setRobber(false);
                break;
            }
        }

        // 2. Place on the new tile
        targetTile.setRobber(true);
    }

    @Override
    public String getLogMessage() {
        return actor.getName() + " moved the robber to " + targetTile.getResource();
    }
}
