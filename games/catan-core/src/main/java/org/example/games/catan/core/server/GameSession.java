package org.example.games.catan.core.server;

import org.example.games.catan.core.GameEventListener;
import org.example.games.catan.core.geometry.BoardGeometry;
import org.example.games.catan.core.geometry.BoardGeometryMapper;
import org.example.games.catan.core.commands.GameCommand;
import org.example.games.catan.core.engine.GameEngine;
import org.example.games.catan.core.models.Player;
import org.example.games.catan.core.models.Resource;
import org.example.games.catan.core.protocol.CommandResult;
import org.example.games.catan.core.protocol.GameEvent;
import org.example.games.catan.core.protocol.GameSnapshot;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.time.Instant;

public class GameSession {
    private final UUID sessionId;
    private final GameEngine engine;
    private final BoardGeometry boardGeometry;
    private final Set<Integer> playerIds;
    private final List<GameEventListener> listeners = new ArrayList<>();
    private final List<SessionHistoryEntry> history = new ArrayList<>();

    public GameSession(GameEngine engine) {
        this(UUID.randomUUID(), engine);
    }

    public GameSession(UUID sessionId, GameEngine engine) {
        this.sessionId = sessionId;
        this.engine = engine;
        this.boardGeometry = BoardGeometryMapper.fromBoard(engine.getBoard());
        this.playerIds = engine.getPlayers().stream()
                .map(Player::getId)
                .collect(LinkedHashSet::new, Set::add, Set::addAll);
    }

    public UUID getSessionId() {
        return sessionId;
    }

    public void addListener(GameEventListener listener) {
        listeners.add(listener);
    }

    public GameSnapshot getSnapshot() {
        return engine.buildSnapshot();
    }

    public BoardGeometry getBoardGeometry() {
        return boardGeometry;
    }

    public Set<Integer> getPlayerIds() {
        return Set.copyOf(playerIds);
    }

    public boolean containsPlayer(int playerId) {
        return playerIds.contains(playerId);
    }

    public List<SessionHistoryEntry> getHistory() {
        return List.copyOf(history);
    }

    public CommandResult handleCommand(GameCommand command) {
        CommandResult result = engine.handleCommand(command);
        history.add(new SessionHistoryEntry(
                Instant.now(),
                command,
                result.accepted(),
                result.errorMessage(),
                result.events(),
                result.snapshot()
        ));
        dispatch(result.events());
        return result;
    }

    private void dispatch(List<GameEvent> events) {
        for (GameEvent event : events) {
            if (event instanceof GameEvent.Error(String message1)) {
                listeners.forEach(listener -> listener.onError(message1));
            } else if (event instanceof GameEvent.ActionLogged(String message)) {
                listeners.forEach(listener -> listener.onActionLogged(message));
            } else if (event instanceof GameEvent.SevenRolled) {
                listeners.forEach(GameEventListener::onSevenRolled);
            } else if (event instanceof GameEvent.RollResourceDistributed(
                    int tileId, int playerId, Resource resource, int amount
            )) {
                Player recipient = requirePlayer(playerId);
                listeners.forEach(listener -> listener.onRollResourceDistributed(tileId, recipient, resource, amount));
            } else if (event instanceof GameEvent.ResourceStolen(
                    Resource resource, int thiefPlayerId, int victimPlayerId
            )) {
                Player thief = requirePlayer(thiefPlayerId);
                Player victim = requirePlayer(victimPlayerId);
                listeners.forEach(listener -> listener.onResourceStolen(resource, thief, victim));
            } else if (event instanceof GameEvent.LongestRoadAcquired(int playerId)) {
                Player player = requirePlayer(playerId);
                listeners.forEach(listener -> listener.onLongestRoadAcquire(player));
            } else if (event instanceof GameEvent.LargestArmyAcquired(int playerId)) {
                Player player = requirePlayer(playerId);
                listeners.forEach(listener -> listener.onLargestArmyAcquire(player));
            } else if (event instanceof GameEvent.GameWon(int playerId)) {
                Player player = requirePlayer(playerId);
                listeners.forEach(listener -> listener.onGameWon(player));
            } else if (event instanceof GameEvent.StateUpdated) {
                listeners.forEach(GameEventListener::onStateUpdated);
            }
        }
    }

    private Player requirePlayer(int playerId) {
        return engine.getPlayers().stream()
                .filter(player -> player.getId() == playerId)
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Unknown player id: " + playerId));
    }
}
