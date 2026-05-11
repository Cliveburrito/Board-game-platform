package org.example.games.catan.core.protocol;

import org.example.games.catan.core.models.Resource;

public sealed interface GameEvent permits
        GameEvent.Error,
        GameEvent.ActionLogged,
        GameEvent.SevenRolled,
        GameEvent.RollResourceDistributed,
        GameEvent.ResourceStolen,
        GameEvent.LongestRoadAcquired,
        GameEvent.LargestArmyAcquired,
        GameEvent.GameWon,
        GameEvent.StateUpdated {

    record Error(String message) implements GameEvent {}
    record ActionLogged(String message) implements GameEvent {}
    record SevenRolled() implements GameEvent {}
    record RollResourceDistributed(int tileId, int playerId, Resource resource, int amount) implements GameEvent {}
    record ResourceStolen(Resource resource, int thiefPlayerId, int victimPlayerId) implements GameEvent {}
    record LongestRoadAcquired(int playerId) implements GameEvent {}
    record LargestArmyAcquired(int playerId) implements GameEvent {}
    record GameWon(int playerId) implements GameEvent {}
    record StateUpdated() implements GameEvent {}
}
