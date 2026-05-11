package org.example.games.catan.core;

import org.example.games.catan.core.models.Player;
import org.example.games.catan.core.models.Resource;

public interface GameEventListener {
    void onStateUpdated(); // General refresh for board and dashboard
    void onActionLogged(String message); // For the game history log
    void onError(String message); // For illegal move popups
    void onSevenRolled();
    void onRollResourceDistributed(int tileId, Player recipient, Resource resource, int amount);
    void onResourceStolen(Resource stolenResource, Player thief, Player victim);
    void onLongestRoadAcquire(Player player);
    void onLargestArmyAcquire(Player player);
    void onGameWon(Player winner);
}
