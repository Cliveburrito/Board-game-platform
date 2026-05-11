package org.example.games.catan.client;

import java.util.ArrayList;
import java.util.List;
import org.example.games.catan.client.transport.CatanRemoteClient;
import org.example.games.catan.core.GameEventListener;
import org.example.games.catan.core.commands.GameCommand;
import org.example.games.catan.core.geometry.BoardGeometry;
import org.example.games.catan.core.models.Player;
import org.example.games.catan.core.models.Resource;
import org.example.games.catan.core.protocol.CommandResult;
import org.example.games.catan.core.protocol.GameEvent;
import org.example.games.catan.core.protocol.GameSnapshot;
import org.example.games.catan.core.protocol.HostedCatanSnapshot;

public final class RemoteGameTransport implements GameTransport {

    private final CatanRemoteClient remoteClient;
    private final List<GameEventListener> listeners = new ArrayList<>();
    private GameSnapshot snapshot;
    private BoardGeometry boardGeometry;

    public RemoteGameTransport(CatanRemoteClient remoteClient) {
        this.remoteClient = remoteClient;
        apply(remoteClient.fetchSnapshot());
    }

    public void connect() {
        remoteClient.connect(remoteSnapshot -> {
            apply(remoteSnapshot);
            dispatch(List.of(new GameEvent.StateUpdated()));
        }, message -> dispatch(List.of(new GameEvent.Error(message))));
    }

    @Override
    public void addListener(GameEventListener listener) {
        listeners.add(listener);
    }

    @Override
    public CommandResult send(GameCommand command) {
        try {
            HostedCatanSnapshot remoteSnapshot = remoteClient.send(command);
            apply(remoteSnapshot);
            CommandResult result = CommandResult.accepted(List.of(new GameEvent.StateUpdated()), snapshot);
            dispatch(result.events());
            return result;
        } catch (RuntimeException exception) {
            String message = exception.getMessage() == null || exception.getMessage().isBlank()
                    ? exception.getClass().getSimpleName()
                    : exception.getMessage();
            CommandResult result = CommandResult.rejected(message, List.of(new GameEvent.Error(message)), snapshot);
            dispatch(result.events());
            return result;
        }
    }

    @Override
    public GameSnapshot getSnapshot() {
        return snapshot;
    }

    @Override
    public BoardGeometry getBoardGeometry() {
        return boardGeometry;
    }

    @Override
    public int getLocalPlayerId() {
        return remoteClient.localPlayerId();
    }

    public void close() {
        remoteClient.close();
    }

    private void apply(HostedCatanSnapshot remoteSnapshot) {
        this.snapshot = remoteSnapshot.snapshot();
        this.boardGeometry = remoteSnapshot.boardGeometry();
    }

    private void dispatch(List<GameEvent> events) {
        for (GameEvent event : events) {
            if (event instanceof GameEvent.Error(String message)) {
                listeners.forEach(listener -> listener.onError(message));
            } else if (event instanceof GameEvent.ActionLogged(String message)) {
                listeners.forEach(listener -> listener.onActionLogged(message));
            } else if (event instanceof GameEvent.SevenRolled) {
                listeners.forEach(GameEventListener::onSevenRolled);
            } else if (event instanceof GameEvent.RollResourceDistributed(
                    int tileId, int playerId, Resource resource, int amount
            )) {
                Player recipient = playerFromSnapshot(playerId);
                listeners.forEach(listener -> listener.onRollResourceDistributed(tileId, recipient, resource, amount));
            } else if (event instanceof GameEvent.ResourceStolen(
                    Resource resource, int thiefPlayerId, int victimPlayerId
            )) {
                Player thief = playerFromSnapshot(thiefPlayerId);
                Player victim = playerFromSnapshot(victimPlayerId);
                listeners.forEach(listener -> listener.onResourceStolen(resource, thief, victim));
            } else if (event instanceof GameEvent.LongestRoadAcquired(int playerId)) {
                Player player = playerFromSnapshot(playerId);
                listeners.forEach(listener -> listener.onLongestRoadAcquire(player));
            } else if (event instanceof GameEvent.LargestArmyAcquired(int playerId)) {
                Player player = playerFromSnapshot(playerId);
                listeners.forEach(listener -> listener.onLargestArmyAcquire(player));
            } else if (event instanceof GameEvent.GameWon(int playerId)) {
                Player player = playerFromSnapshot(playerId);
                listeners.forEach(listener -> listener.onGameWon(player));
            } else if (event instanceof GameEvent.StateUpdated) {
                listeners.forEach(GameEventListener::onStateUpdated);
            }
        }
    }

    private Player playerFromSnapshot(int playerId) {
        if (snapshot != null) {
            for (GameSnapshot.PlayerSnapshot player : snapshot.players()) {
                if (player.id() == playerId) {
                    return new Player(player.id(), player.name(), player.color());
                }
            }
        }
        return new Player(playerId, "Player " + playerId, "0xffffffff");
    }
}
