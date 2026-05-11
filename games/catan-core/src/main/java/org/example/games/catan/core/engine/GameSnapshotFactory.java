package org.example.games.catan.core.engine;

import org.example.games.catan.core.models.*;
import org.example.games.catan.core.protocol.GameSnapshot;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

final class GameSnapshotFactory {
    private final GameState gameState;
    private final GameQueryService queryService;

    GameSnapshotFactory(GameState gameState, GameQueryService queryService) {
        this.gameState = gameState;
        this.queryService = queryService;
    }

    GameSnapshot buildSnapshot() {
        List<GameSnapshot.PlayerSnapshot> players = gameState.getPlayers().stream()
                .map(player -> new GameSnapshot.PlayerSnapshot(
                        player.getId(),
                        player.getName(),
                        player.getColor(),
                        Map.copyOf(player.getResources()),
                        Map.copyOf(player.getTradeRatios()),
                        player.getDevelopmentCards().stream().map(DevelopmentCard::getType).toList(),
                        player.getSettlementsLeft(),
                        player.getCitiesLeft(),
                        player.getRoadsLeft(),
                        player.getVictoryPoints(),
                        player.getTotalVictoryPoints(),
                        player.getKnightsPlayedCount(),
                        player.getLongestRoadLength(),
                        player.hasPlayedDevelopmentCardThisTurn(),
                        player.hasLongestRoad(),
                        player.hasLargestArmy()))
                .toList();

        List<GameSnapshot.TileSnapshot> tiles = gameState.getBoard().getTileMap().values().stream()
                .map(tile -> new GameSnapshot.TileSnapshot(
                        tile.getId(),
                        tile.getRow(),
                        tile.getCol(),
                        tile.getNumber(),
                        tile.getResource(),
                        tile.hasRobber(),
                        tile.getVertices().stream().map(Vertex::getId).toList()))
                .toList();

        List<GameSnapshot.VertexSnapshot> vertices = gameState.getBoard().getVertexMap().values().stream()
                .map(vertex -> new GameSnapshot.VertexSnapshot(
                        vertex.getId(),
                        vertex.getOwner() != null ? vertex.getOwner().getId() : null,
                        vertex.getBuildingLevel(),
                        vertex.isPort() ? vertex.getPort().getResource() : null,
                        vertex.isPort() ? vertex.getPort().getRate() : null,
                        vertex.getAdjacentTiles().stream().map(Tile::getId).toList()))
                .toList();

        List<GameSnapshot.EdgeSnapshot> edges = gameState.getBoard().getEdgeMap().values().stream()
                .map(edge -> new GameSnapshot.EdgeSnapshot(
                        edge.getId(),
                        edge.getOwner() != null ? edge.getOwner().getId() : null,
                        edge.hasRoad(),
                        edge.getAdjacentTiles().stream().map(Tile::getId).toList(),
                        edge.getPathKey().getV1().getId(),
                        edge.getPathKey().getV2().getId()))
                .toList();

        Map<Resource, Integer> bankResources = new EnumMap<>(Resource.class);
        for (Resource resource : Resource.values()) {
            if (resource != Resource.DESERT && resource != Resource.WILDCARD) {
                bankResources.put(resource, gameState.getBank().getResourceCount(resource));
            }
        }

        TradeOffer activeOffer = gameState.getActiveTradeOffer();
        GameSnapshot.TradeOfferSnapshot offerSnapshot = activeOffer == null ? null : new GameSnapshot.TradeOfferSnapshot(
                activeOffer.getId(),
                activeOffer.getSender().getId(),
                Map.copyOf(activeOffer.getGiving()),
                Map.copyOf(activeOffer.getWanting()),
                activeOffer.getAcceptors().stream().map(Player::getId).toList());

        Set<String> availableActions = Set.copyOf(queryService.getAvailableActions());
        List<Vertex> buildableSettlements = queryService.getBuildableSettlements();
        List<Vertex> upgradableSettlements = queryService.getUpgradableSettlements();
        List<Edge> buildableRoads = queryService.getBuildableRoads();
        List<Tile> legalRobberTiles = queryService.getLegalRobberTiles();
        List<Vertex> robberVictims = queryService.getRobberVictims();

        return new GameSnapshot(
                gameState.getCurrentPhase(),
                gameState.getCurrentPlayer().getId(),
                gameState.getWinner() != null ? gameState.getWinner().getId() : null,
                queryService.isSetupPhase(),
                gameState.getSettlementsPlacedThisTurn(),
                gameState.getRoadsPlacedThisTurn(),
                gameState.hasRolledDice(),
                gameState.getCurrentPlayer().hasPlayedDevelopmentCardThisTurn(),
                gameState.getFreeRoadsPending(),
                gameState.getDice().getDice1(),
                gameState.getDice().getDice2(),
                queryService.isWaitingForMandatoryAction(),
                availableActions,
                buildableSettlements.stream().map(Vertex::getId).collect(Collectors.toSet()),
                upgradableSettlements.stream().map(Vertex::getId).collect(Collectors.toSet()),
                buildableRoads.stream().map(Edge::getId).collect(Collectors.toSet()),
                legalRobberTiles.stream().map(Tile::getId).collect(Collectors.toSet()),
                robberVictims.stream().map(Vertex::getId).collect(Collectors.toSet()),
                players,
                tiles,
                vertices,
                edges,
                new GameSnapshot.BankSnapshot(Map.copyOf(bankResources), gameState.getDeck().getRemainingCount()),
                offerSnapshot,
                gameState.getPendingDiscards().stream().map(Player::getId).toList(),
                gameState.getCurrentTradeRespondent() != null ? gameState.getCurrentTradeRespondent().getId() : null
        );
    }
}
