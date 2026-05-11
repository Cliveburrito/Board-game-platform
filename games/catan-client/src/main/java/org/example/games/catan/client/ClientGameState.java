package org.example.games.catan.client;

import org.example.games.catan.core.protocol.CommandResult;
import org.example.games.catan.core.protocol.GameSnapshot;

import java.util.*;

public class ClientGameState {
    private GameSnapshot snapshot;
    private final Map<Integer, GameSnapshot.PlayerSnapshot> playersById = new LinkedHashMap<>();
    private final Map<Integer, GameSnapshot.TileSnapshot> tilesById = new LinkedHashMap<>();
    private final Map<Integer, GameSnapshot.VertexSnapshot> verticesById = new LinkedHashMap<>();
    private final Map<Integer, GameSnapshot.EdgeSnapshot> edgesById = new LinkedHashMap<>();

    public void applySnapshot(GameSnapshot snapshot) {
        this.snapshot = Objects.requireNonNull(snapshot, "snapshot");
        playersById.clear();
        tilesById.clear();
        verticesById.clear();
        edgesById.clear();
        for (GameSnapshot.PlayerSnapshot player : snapshot.players()) {
            playersById.put(player.id(), player);
        }
        for (GameSnapshot.TileSnapshot tile : snapshot.tiles()) {
            tilesById.put(tile.id(), tile);
        }
        for (GameSnapshot.VertexSnapshot vertex : snapshot.vertices()) {
            verticesById.put(vertex.id(), vertex);
        }
        for (GameSnapshot.EdgeSnapshot edge : snapshot.edges()) {
            edgesById.put(edge.id(), edge);
        }
    }

    public void applyCommandResult(CommandResult commandResult) {
        if (commandResult != null && commandResult.snapshot() != null) {
            applySnapshot(commandResult.snapshot());
        }
    }

    public boolean isInitialized() {
        return snapshot != null;
    }

    public GameSnapshot getSnapshot() {
        return snapshot;
    }

    public Collection<GameSnapshot.PlayerSnapshot> getPlayers() {
        return List.copyOf(playersById.values());
    }

    public GameSnapshot.PlayerSnapshot getPlayer(int playerId) {
        return playersById.get(playerId);
    }

    public GameSnapshot.TileSnapshot getTile(int tileId) {
        return tilesById.get(tileId);
    }

    public GameSnapshot.VertexSnapshot getVertex(int vertexId) {
        return verticesById.get(vertexId);
    }

    public GameSnapshot.EdgeSnapshot getEdge(int edgeId) {
        return edgesById.get(edgeId);
    }

    public Integer getCurrentPlayerId() {
        return snapshot != null ? snapshot.currentPlayerId() : null;
    }

    public GameSnapshot.TradeOfferSnapshot getActiveTradeOffer() {
        return snapshot != null ? snapshot.activeTradeOffer() : null;
    }

    public GameSnapshot.PlayerSnapshot getCurrentTradeRespondent() {
        return snapshot != null && snapshot.currentTradeRespondentId() != null
                ? getPlayer(snapshot.currentTradeRespondentId())
                : null;
    }

    public List<GameSnapshot.PlayerSnapshot> getPendingDiscardPlayers() {
        if (snapshot == null) {
            return List.of();
        }
        return snapshot.pendingDiscardPlayerIds().stream()
                .map(this::getPlayer)
                .filter(Objects::nonNull)
                .toList();
    }

    public List<GameSnapshot.PlayerSnapshot> getTradeAcceptors() {
        if (snapshot == null || snapshot.activeTradeOffer() == null) {
            return List.of();
        }
        return snapshot.activeTradeOffer().acceptorPlayerIds().stream()
                .map(this::getPlayer)
                .filter(Objects::nonNull)
                .toList();
    }
}
