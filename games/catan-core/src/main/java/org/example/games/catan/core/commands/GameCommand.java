package org.example.games.catan.core.commands;

import org.example.games.catan.core.models.Resource;

import java.util.Map;

public sealed interface GameCommand permits
        GameCommand.RollDice,
        GameCommand.EndTurn,
        GameCommand.BuildRoad,
        GameCommand.BuildSettlement,
        GameCommand.BuildCity,
        GameCommand.MoveRobber,
        GameCommand.StealResource,
        GameCommand.DropCards,
        GameCommand.BankTrade,
        GameCommand.BuyDevelopmentCard,
        GameCommand.PlayKnight,
        GameCommand.PlayRoadBuilding,
        GameCommand.PlayMonopoly,
        GameCommand.PlayYearOfPlenty,
        GameCommand.ProposeTrade,
        GameCommand.AcceptTrade,
        GameCommand.DeclineTrade,
        GameCommand.ExecuteTrade,
        GameCommand.CancelTrade {

    record RollDice(int playerId) implements GameCommand {}
    record EndTurn(int playerId) implements GameCommand {}
    record BuildRoad(int playerId, int edgeId) implements GameCommand {}
    record BuildSettlement(int playerId, int vertexId) implements GameCommand {}
    record BuildCity(int playerId, int vertexId) implements GameCommand {}
    record MoveRobber(int playerId, int tileId) implements GameCommand {}
    record StealResource(int robberId, int victimId, int vertexId) implements GameCommand {}
    record DropCards(int playerId, Map<Resource, Integer> cardsToDrop) implements GameCommand {}
    record BankTrade(int playerId, Resource give, Resource receive) implements GameCommand {}
    record BuyDevelopmentCard(int playerId) implements GameCommand {}
    record PlayKnight(int playerId) implements GameCommand {}
    record PlayRoadBuilding(int playerId) implements GameCommand {}
    record PlayMonopoly(int playerId, Resource resource) implements GameCommand {}
    record PlayYearOfPlenty(int playerId, Resource firstResource, Resource secondResource) implements GameCommand {}
    record ProposeTrade(int playerId, Map<Resource, Integer> giving, Map<Resource, Integer> wanting) implements GameCommand {}
    record AcceptTrade(int playerId, int tradeOfferId) implements GameCommand {}
    record DeclineTrade(int playerId, int tradeOfferId) implements GameCommand {}
    record ExecuteTrade(int playerId, int partnerId, int tradeOfferId) implements GameCommand {}
    record CancelTrade(int playerId, int tradeOfferId) implements GameCommand {}
}
