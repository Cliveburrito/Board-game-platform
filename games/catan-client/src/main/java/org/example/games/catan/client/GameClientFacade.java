package org.example.games.catan.client;

import org.example.games.catan.core.GameEventListener;
import org.example.games.catan.core.TurnPhase;
import org.example.games.catan.core.geometry.BoardGeometry;
import org.example.games.catan.core.models.Resource;
import org.example.games.catan.core.protocol.CommandResult;
import org.example.games.catan.core.protocol.GameSnapshot;

import java.util.List;
import java.util.Set;

public class GameClientFacade {
    private final GameTransport transport;
    private final ClientGameState clientGameState;

    public GameClientFacade(GameTransport transport) {
        this.transport = transport;
        this.clientGameState = new ClientGameState();
        this.clientGameState.applySnapshot(transport.getSnapshot());
    }

    public void addListener(GameEventListener listener) {
        transport.addListener(listener);
    }

    public CommandResult send(org.example.games.catan.core.commands.GameCommand command) {
        CommandResult result = transport.send(command);
        clientGameState.applyCommandResult(result);
        return result;
    }

    public void refreshFromEngine() {
        clientGameState.applySnapshot(transport.getSnapshot());
    }

    public ClientGameState getClientGameState() {
        return clientGameState;
    }

    public GameSnapshot getSnapshot() {
        return clientGameState.getSnapshot();
    }

    public BoardGeometry getBoardGeometry() {
        return transport.getBoardGeometry();
    }

    public int getDice1() {
        return clientGameState.getSnapshot() != null ? clientGameState.getSnapshot().dice1() : 0;
    }

    public int getDice2() {
        return clientGameState.getSnapshot() != null ? clientGameState.getSnapshot().dice2() : 0;
    }

    public TurnPhase getCurrentPhase() {
        return clientGameState.getSnapshot() != null ? clientGameState.getSnapshot().currentPhase() : null;
    }

    public boolean isWaitingForMandatoryAction() {
        return clientGameState.getSnapshot() != null && clientGameState.getSnapshot().waitingForMandatoryAction();
    }

    public Set<String> getAvailableActions() {
        return clientGameState.getSnapshot() != null ? clientGameState.getSnapshot().availableActions() : Set.of();
    }

    public GameSnapshot.PlayerSnapshot getCurrentPlayer() {
        return clientGameState.getPlayer(clientGameState.getCurrentPlayerId());
    }

    public int getCurrentPlayerId() {
        return clientGameState.getCurrentPlayerId();
    }

    public int getLocalPlayerId() {
        return transport.getLocalPlayerId();
    }

    public boolean isLocalPlayersTurn() {
        return getCurrentPlayerId() == getLocalPlayerId();
    }

    public GameSnapshot.PlayerSnapshot getLocalPlayer() {
        return clientGameState.getPlayer(getLocalPlayerId());
    }

    public List<GameSnapshot.PlayerSnapshot> getPlayers() {
        return List.copyOf(clientGameState.getPlayers());
    }

    public GameSnapshot.PlayerSnapshot getPlayer(int playerId) {
        return clientGameState.getPlayer(playerId);
    }

    public GameSnapshot.TileSnapshot getTileSnapshot(int tileId) {
        return clientGameState.getTile(tileId);
    }

    public GameSnapshot.VertexSnapshot getVertexSnapshot(int vertexId) {
        return clientGameState.getVertex(vertexId);
    }

    public GameSnapshot.EdgeSnapshot getEdgeSnapshot(int edgeId) {
        return clientGameState.getEdge(edgeId);
    }

    public GameSnapshot.TradeOfferSnapshot getActiveTradeOfferSnapshot() {
        return clientGameState.getActiveTradeOffer();
    }

    public GameSnapshot.PlayerSnapshot getCurrentTradeRespondent() {
        return clientGameState.getCurrentTradeRespondent();
    }

    public List<GameSnapshot.PlayerSnapshot> getPendingDiscardPlayers() {
        return clientGameState.getPendingDiscardPlayers();
    }

    public List<GameSnapshot.PlayerSnapshot> getTradeAcceptors() {
        return clientGameState.getTradeAcceptors();
    }

    public boolean canCurrentTradeRespondentAffordActiveOffer() {
        GameSnapshot.PlayerSnapshot respondent = getCurrentTradeRespondent();
        GameSnapshot.TradeOfferSnapshot offer = getActiveTradeOfferSnapshot();
        if (respondent == null || offer == null) {
            return false;
        }
        for (var entry : offer.wanting().entrySet()) {
            if (respondent.resources().getOrDefault(entry.getKey(), 0) < entry.getValue()) {
                return false;
            }
        }
        return true;
    }

    public int getCurrentPlayerTradeRatio(Resource resource) {
        GameSnapshot.PlayerSnapshot currentPlayer = getCurrentPlayer();
        return currentPlayer != null ? currentPlayer.tradeRatios().getOrDefault(resource, 4) : 4;
    }

    public int getLocalPlayerTradeRatio(Resource resource) {
        GameSnapshot.PlayerSnapshot localPlayer = getLocalPlayer();
        return localPlayer != null ? localPlayer.tradeRatios().getOrDefault(resource, 4) : 4;
    }

    public Set<Integer> getBuildableSettlementIds() {
        return clientGameState.getSnapshot() != null ? clientGameState.getSnapshot().buildableSettlementIds() : Set.of();
    }

    public Set<Integer> getUpgradableSettlementIds() {
        return clientGameState.getSnapshot() != null ? clientGameState.getSnapshot().upgradableSettlementIds() : Set.of();
    }

    public Set<Integer> getBuildableRoadIds() {
        return clientGameState.getSnapshot() != null ? clientGameState.getSnapshot().buildableRoadIds() : Set.of();
    }

    public Set<Integer> getLegalRobberTileIds() {
        return clientGameState.getSnapshot() != null ? clientGameState.getSnapshot().legalRobberTileIds() : Set.of();
    }

    public Set<Integer> getRobberVictimVertexIds() {
        return clientGameState.getSnapshot() != null ? clientGameState.getSnapshot().robberVictimVertexIds() : Set.of();
    }
}
