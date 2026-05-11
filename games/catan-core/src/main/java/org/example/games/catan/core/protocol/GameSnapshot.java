package org.example.games.catan.core.protocol;

import org.example.games.catan.core.TurnPhase;
import org.example.games.catan.core.models.BuildingLevel;
import org.example.games.catan.core.models.DevelopmentCardType;
import org.example.games.catan.core.models.Resource;

import java.util.List;
import java.util.Map;
import java.util.Set;

public record GameSnapshot(
        TurnPhase currentPhase,
        int currentPlayerId,
        Integer winnerPlayerId,
        boolean setupPhase,
        int settlementsPlacedThisTurn,
        int roadsPlacedThisTurn,
        boolean hasRolledDice,
        boolean hasPlayedDevCard,
        int freeRoadsPending,
        int dice1,
        int dice2,
        boolean waitingForMandatoryAction,
        Set<String> availableActions,
        Set<Integer> buildableSettlementIds,
        Set<Integer> upgradableSettlementIds,
        Set<Integer> buildableRoadIds,
        Set<Integer> legalRobberTileIds,
        Set<Integer> robberVictimVertexIds,
        List<PlayerSnapshot> players,
        List<TileSnapshot> tiles,
        List<VertexSnapshot> vertices,
        List<EdgeSnapshot> edges,
        BankSnapshot bank,
        TradeOfferSnapshot activeTradeOffer,
        List<Integer> pendingDiscardPlayerIds,
        Integer currentTradeRespondentId
) {
    public record PlayerSnapshot(
            int id,
            String name,
            String color,
            Map<Resource, Integer> resources,
            Map<Resource, Integer> tradeRatios,
            List<DevelopmentCardType> developmentCards,
            int settlementsLeft,
            int citiesLeft,
            int roadsLeft,
            int victoryPoints,
            int totalVictoryPoints,
            int knightsPlayedCount,
            int longestRoadLength,
            boolean playedDevelopmentCardThisTurn,
            boolean hasLongestRoad,
            boolean hasLargestArmy
    ) {}

    public record TileSnapshot(
            int id,
            int row,
            int col,
            int number,
            Resource resource,
            boolean hasRobber,
            List<Integer> vertexIds
    ) {}

    public record VertexSnapshot(
            int id,
            Integer ownerPlayerId,
            BuildingLevel buildingLevel,
            Resource portResource,
            Integer portRate,
            List<Integer> adjacentTileIds
    ) {}

    public record EdgeSnapshot(
            int id,
            Integer ownerPlayerId,
            boolean hasRoad,
            List<Integer> adjacentTileIds,
            int vertexAId,
            int vertexBId
    ) {}

    public record BankSnapshot(
            Map<Resource, Integer> resources,
            int remainingDevelopmentCards
    ) {}

    public record TradeOfferSnapshot(
            int id,
            int senderPlayerId,
            Map<Resource, Integer> giving,
            Map<Resource, Integer> wanting,
            List<Integer> acceptorPlayerIds
    ) {}
}
