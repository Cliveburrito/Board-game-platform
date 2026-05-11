package org.example.games.catan.core;

import org.example.games.catan.core.actions.PlayKnight;
import org.example.games.catan.core.actions.RollDice;
import org.example.games.catan.core.commands.GameCommand;
import org.example.games.catan.core.engine.GameEngine;
import org.example.games.catan.core.models.BuildingLevel;
import org.example.games.catan.core.models.DevelopmentCard;
import org.example.games.catan.core.models.DevelopmentCardType;
import org.example.games.catan.core.models.Edge;
import org.example.games.catan.core.models.Player;
import org.example.games.catan.core.models.Resource;
import org.example.games.catan.core.models.Tile;
import org.example.games.catan.core.models.Vertex;
import org.example.games.catan.core.protocol.CommandResult;
import org.example.games.catan.core.protocol.GameSnapshot;
import org.junit.jupiter.api.Test;

import java.util.Map;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import static com.google.common.truth.Truth.assertThat;

class GameEngineFlowTest {

    @Test
    void setupCannotEndTurnBeforeRequiredPlacements() {
        GameEngine engine = GameEngineTestSupport.createEngine(3);
        int currentPlayerId = engine.getCurrentPlayer().getId();

        CommandResult result = engine.handleCommand(new GameCommand.EndTurn(currentPlayerId));

        assertThat(result.accepted()).isFalse();
        assertThat(result.snapshot().currentPhase()).isEqualTo(TurnPhase.SETUP_ROUND_1);
        assertThat(result.errorMessage()).contains("Invalid move");
    }

    @Test
    void setupSettlementThenRoadAllowsTurnAdvance() {
        GameEngine engine = GameEngineTestSupport.createEngine(3);
        GameSnapshot start = engine.buildSnapshot();
        int currentPlayerId = start.currentPlayerId();
        int nextPlayerId = start.players().get(1).id();

        int settlementId = start.buildableSettlementIds().iterator().next();
        CommandResult settlementResult = engine.handleCommand(new GameCommand.BuildSettlement(currentPlayerId, settlementId));

        assertThat(settlementResult.accepted()).isTrue();
        assertThat(settlementResult.snapshot().buildableRoadIds()).isNotEmpty();

        int roadId = settlementResult.snapshot().buildableRoadIds().iterator().next();
        CommandResult roadResult = engine.handleCommand(new GameCommand.BuildRoad(currentPlayerId, roadId));

        assertThat(roadResult.accepted()).isTrue();

        CommandResult endTurnResult = engine.handleCommand(new GameCommand.EndTurn(currentPlayerId));

        assertThat(endTurnResult.accepted()).isTrue();
        assertThat(endTurnResult.snapshot().currentPlayerId()).isEqualTo(nextPlayerId);
        assertThat(endTurnResult.snapshot().currentPhase()).isEqualTo(TurnPhase.SETUP_ROUND_1);
    }

    @Test
    void tradeAcceptThenExecuteSwapsResources() {
        GameEngine engine = GameEngineTestSupport.createEngine(2);
        Player sender = engine.getPlayers().getFirst();
        Player partner = engine.getPlayers().getLast();

        sender.addResource(Resource.WOOD, 2);
        partner.addResource(Resource.BRICK, 1);
        engine.getGameState().setCurrentPhase(TurnPhase.ACTION_PHASE);
        engine.getGameState().setHasRolledDice(true);

        CommandResult proposeResult = engine.handleCommand(new GameCommand.ProposeTrade(
                sender.getId(),
                Map.of(Resource.WOOD, 1),
                Map.of(Resource.BRICK, 1)));

        assertThat(proposeResult.accepted()).isTrue();
        assertThat(proposeResult.snapshot().currentPhase()).isEqualTo(TurnPhase.TRADE_POLLING);
        assertThat(proposeResult.snapshot().activeTradeOffer()).isNotNull();
        int offerId = proposeResult.snapshot().activeTradeOffer().id();

        CommandResult acceptResult = engine.handleCommand(new GameCommand.AcceptTrade(partner.getId(), offerId));

        assertThat(acceptResult.accepted()).isTrue();
        assertThat(acceptResult.snapshot().currentPhase()).isEqualTo(TurnPhase.TRADE_SELECTION);
        assertThat(acceptResult.snapshot().activeTradeOffer().acceptorPlayerIds()).contains(partner.getId());

        CommandResult executeResult = engine.handleCommand(new GameCommand.ExecuteTrade(
                sender.getId(),
                partner.getId(),
                offerId));

        assertThat(executeResult.accepted()).isTrue();
        assertThat(executeResult.snapshot().currentPhase()).isEqualTo(TurnPhase.ACTION_PHASE);
        assertThat(sender.getResourceCount(Resource.WOOD)).isEqualTo(1);
        assertThat(sender.getResourceCount(Resource.BRICK)).isEqualTo(1);
        assertThat(partner.getResourceCount(Resource.WOOD)).isEqualTo(1);
        assertThat(partner.getResourceCount(Resource.BRICK)).isEqualTo(0);
    }

    @Test
    void discardingCompletesIntoRobberMove() {
        GameEngine engine = GameEngineTestSupport.createEngine(2);
        Player currentPlayer = engine.getCurrentPlayer();

        currentPlayer.addResource(Resource.WOOD, 2);
        currentPlayer.addResource(Resource.BRICK, 2);
        engine.getGameState().setCurrentPhase(TurnPhase.DISCARDING);
        engine.getGameState().getPendingDiscards().add(currentPlayer);
        engine.getGameState().setHasRolledDice(true);

        CommandResult result = engine.handleCommand(new GameCommand.DropCards(
                currentPlayer.getId(),
                Map.of(Resource.WOOD, 1, Resource.BRICK, 1)));

        assertThat(result.accepted()).isTrue();
        assertThat(result.snapshot().pendingDiscardPlayerIds()).isEmpty();
        assertThat(result.snapshot().currentPhase()).isEqualTo(TurnPhase.ROBBER_MOVE);
    }

    @Test
    void buildableRoadsFollowSetupThenRoadBuildingProgressQueries() {
        GameEngine engine = GameEngineTestSupport.createEngine(3);
        GameSnapshot start = engine.buildSnapshot();
        int currentPlayerId = start.currentPlayerId();

        assertThat(start.buildableSettlementIds()).isNotEmpty();
        assertThat(start.buildableRoadIds()).isEmpty();

        int settlementId = start.buildableSettlementIds().iterator().next();
        CommandResult settlementResult = engine.handleCommand(new GameCommand.BuildSettlement(currentPlayerId, settlementId));

        assertThat(settlementResult.snapshot().buildableRoadIds()).isNotEmpty();
    }

    @Test
    void blockedByOpponentSettlementRoadIsNotAdvertisedAsBuildable() {
        GameEngine engine = GameEngineTestSupport.createEngine(3);
        Player currentPlayer = engine.getCurrentPlayer();
        Player blockingPlayer = engine.getPlayers().get(1);

        Vertex blockedVertex = engine.getBoard().getVertexMap().values().stream()
                .filter(vertex -> engine.getBoard().getEdgesOfVertex(vertex).size() >= 2)
                .findFirst()
                .orElseThrow();
        Edge ownedRoad = engine.getBoard().getEdgesOfVertex(blockedVertex).get(0);
        Edge blockedCandidate = engine.getBoard().getEdgesOfVertex(blockedVertex).get(1);

        ownedRoad.setOwner(currentPlayer);
        ownedRoad.paveRoad(currentPlayer);
        blockedVertex.setOwner(blockingPlayer);
        blockedVertex.setBuildingLevel(BuildingLevel.SETTLEMENT);
        currentPlayer.addResources(Settings.ROAD_COST);
        engine.getGameState().setCurrentPhase(TurnPhase.ACTION_PHASE);
        engine.getGameState().setHasRolledDice(true);

        GameSnapshot snapshot = engine.buildSnapshot();
        CommandResult attempt = engine.handleCommand(new GameCommand.BuildRoad(
                currentPlayer.getId(),
                blockedCandidate.getId()));

        assertThat(snapshot.buildableRoadIds()).doesNotContain(blockedCandidate.getId());
        assertThat(attempt.accepted()).isFalse();
    }

    @Test
    void cannotPlayKnightAfterAlreadyPlayingDevelopmentCardThisTurn() {
        GameEngine engine = GameEngineTestSupport.createEngine(2);
        Player currentPlayer = engine.getCurrentPlayer();

        currentPlayer.addDevelopmentCard(playableKnight());
        currentPlayer.setHasPlayedDevelopmentCardThisTurn(true);
        engine.getGameState().setCurrentPhase(TurnPhase.ACTION_PHASE);

        CommandResult result = engine.handleCommand(new GameCommand.PlayKnight(currentPlayer.getId()));

        assertThat(result.accepted()).isFalse();
        assertThat(currentPlayer.getKnightsPlayedCount()).isEqualTo(0);
    }

    @Test
    void availableActionsHideKnightAfterPlayerAlreadyUsedDevCardThisTurn() {
        GameEngine engine = GameEngineTestSupport.createEngine(2);
        Player currentPlayer = engine.getCurrentPlayer();

        currentPlayer.addDevelopmentCard(playableKnight());
        currentPlayer.setHasPlayedDevelopmentCardThisTurn(true);
        engine.getGameState().setCurrentPhase(TurnPhase.ACTION_PHASE);

        assertThat(engine.getAvailableActions()).doesNotContain("PLAY_KNIGHT");
    }

    @Test
    void buyingDevelopmentCardReturnsCostToBank() {
        GameEngine engine = GameEngineTestSupport.createEngine(2);
        Player currentPlayer = engine.getCurrentPlayer();
        int playerId = currentPlayer.getId();

        currentPlayer.addResources(Settings.DEV_COST);
        engine.getGameState().setCurrentPhase(TurnPhase.ACTION_PHASE);
        engine.getGameState().setHasRolledDice(true);

        int wheatBefore = engine.getBank().getResourceCount(Resource.WHEAT);
        int sheepBefore = engine.getBank().getResourceCount(Resource.SHEEP);
        int oreBefore = engine.getBank().getResourceCount(Resource.ORE);

        CommandResult result = engine.handleCommand(new GameCommand.BuyDevelopmentCard(playerId));

        assertThat(result.accepted()).isTrue();
        assertThat(engine.getBank().getResourceCount(Resource.WHEAT)).isEqualTo(wheatBefore + 1);
        assertThat(engine.getBank().getResourceCount(Resource.SHEEP)).isEqualTo(sheepBefore + 1);
        assertThat(engine.getBank().getResourceCount(Resource.ORE)).isEqualTo(oreBefore + 1);
        assertThat(currentPlayer.getResourceCount(Resource.WHEAT)).isEqualTo(0);
        assertThat(currentPlayer.getResourceCount(Resource.SHEEP)).isEqualTo(0);
        assertThat(currentPlayer.getResourceCount(Resource.ORE)).isEqualTo(0);
    }

    @Test
    void buildingCityReturnsCostToBankAndUpgradesSettlement() {
        GameEngine engine = GameEngineTestSupport.createEngine(2);
        Player currentPlayer = engine.getCurrentPlayer();
        Vertex ownedSettlement = engine.getBoard().getVertexMap().values().stream().findFirst().orElseThrow();

        ownedSettlement.setOwner(currentPlayer);
        ownedSettlement.setBuildingLevel(BuildingLevel.SETTLEMENT);
        currentPlayer.decrementSettlementsLeft();
        currentPlayer.addVictoryPoints(Settings.SETTLEMENT_POINT_VAL);
        currentPlayer.addResources(Settings.CITY_COST);
        engine.getGameState().setCurrentPhase(TurnPhase.ACTION_PHASE);
        engine.getGameState().setHasRolledDice(true);

        int oreBefore = engine.getBank().getResourceCount(Resource.ORE);
        int wheatBefore = engine.getBank().getResourceCount(Resource.WHEAT);

        CommandResult result = engine.handleCommand(new GameCommand.BuildCity(currentPlayer.getId(), ownedSettlement.getId()));

        assertThat(result.accepted()).isTrue();
        assertThat(ownedSettlement.getBuildingLevel()).isEqualTo(BuildingLevel.CITY);
        assertThat(engine.getBank().getResourceCount(Resource.ORE)).isEqualTo(oreBefore + 3);
        assertThat(engine.getBank().getResourceCount(Resource.WHEAT)).isEqualTo(wheatBefore + 2);
        assertThat(currentPlayer.getTotalVictoryPoints()).isEqualTo(Settings.CITY_POINT_VAL);
    }

    @Test
    void bankTradePreservesResourceTotals() {
        GameEngine engine = GameEngineTestSupport.createEngine(2);
        Player currentPlayer = engine.getCurrentPlayer();
        currentPlayer.addResource(Resource.WOOD, 4);
        engine.getGameState().setCurrentPhase(TurnPhase.ACTION_PHASE);
        engine.getGameState().setHasRolledDice(true);

        int totalWoodBefore = totalResourceCount(engine, Resource.WOOD);
        int totalBrickBefore = totalResourceCount(engine, Resource.BRICK);

        CommandResult result = engine.handleCommand(new GameCommand.BankTrade(
                currentPlayer.getId(),
                Resource.WOOD,
                Resource.BRICK));

        assertThat(result.accepted()).isTrue();
        assertThat(totalResourceCount(engine, Resource.WOOD)).isEqualTo(totalWoodBefore);
        assertThat(totalResourceCount(engine, Resource.BRICK)).isEqualTo(totalBrickBefore);
        assertThat(currentPlayer.getResourceCount(Resource.WOOD)).isEqualTo(0);
        assertThat(currentPlayer.getResourceCount(Resource.BRICK)).isEqualTo(1);
    }

    @Test
    void discardingOnSevenReturnsCardsToBank() {
        GameEngine engine = GameEngineTestSupport.createEngine(2);
        Player currentPlayer = engine.getCurrentPlayer();

        currentPlayer.addResource(Resource.WHEAT, 2);
        currentPlayer.addResource(Resource.WOOD, 2);
        currentPlayer.addResource(Resource.BRICK, 2);
        currentPlayer.addResource(Resource.SHEEP, 2);
        engine.getGameState().setCurrentPhase(TurnPhase.DISCARDING);
        engine.getGameState().getPendingDiscards().add(currentPlayer);
        engine.getGameState().setHasRolledDice(true);

        int wheatBefore = engine.getBank().getResourceCount(Resource.WHEAT);
        int woodBefore = engine.getBank().getResourceCount(Resource.WOOD);

        CommandResult result = engine.handleCommand(new GameCommand.DropCards(
                currentPlayer.getId(),
                Map.of(Resource.WHEAT, 2, Resource.WOOD, 2)));

        assertThat(result.accepted()).isTrue();
        assertThat(engine.getBank().getResourceCount(Resource.WHEAT)).isEqualTo(wheatBefore + 2);
        assertThat(engine.getBank().getResourceCount(Resource.WOOD)).isEqualTo(woodBefore + 2);
        assertThat(currentPlayer.getResourceCount(Resource.WHEAT)).isEqualTo(0);
        assertThat(currentPlayer.getResourceCount(Resource.WOOD)).isEqualTo(0);
    }

    @Test
    void yearOfPlentyPreservesTotalResourcesAndConsumesCard() {
        GameEngine engine = GameEngineTestSupport.createEngine(2);
        Player currentPlayer = engine.getCurrentPlayer();
        int playerId = currentPlayer.getId();

        currentPlayer.addDevelopmentCard(playableCard(DevelopmentCardType.YEAR_OF_PLENTY));
        engine.getGameState().setCurrentPhase(TurnPhase.ACTION_PHASE);
        engine.getGameState().setHasRolledDice(true);

        int totalWheatBefore = totalResourceCount(engine, Resource.WHEAT);
        int totalOreBefore = totalResourceCount(engine, Resource.ORE);

        CommandResult result = engine.handleCommand(new GameCommand.PlayYearOfPlenty(
                playerId,
                Resource.WHEAT,
                Resource.ORE));

        assertThat(result.accepted()).isTrue();
        assertThat(totalResourceCount(engine, Resource.WHEAT)).isEqualTo(totalWheatBefore);
        assertThat(totalResourceCount(engine, Resource.ORE)).isEqualTo(totalOreBefore);
        assertThat(currentPlayer.getResourceCount(Resource.WHEAT)).isEqualTo(1);
        assertThat(currentPlayer.getResourceCount(Resource.ORE)).isEqualTo(1);
        assertThat(currentPlayer.hasPlayedDevelopmentCardThisTurn()).isTrue();
    }

    @Test
    void monopolyTransfersAllTargetResourcesWithoutChangingTotals() {
        GameEngine engine = GameEngineTestSupport.createEngine(3);
        Player currentPlayer = engine.getCurrentPlayer();
        Player secondPlayer = engine.getPlayers().get(1);
        Player thirdPlayer = engine.getPlayers().get(2);

        currentPlayer.addDevelopmentCard(playableCard(DevelopmentCardType.MONOPOLY));
        secondPlayer.addResource(Resource.WHEAT, 2);
        thirdPlayer.addResource(Resource.WHEAT, 3);
        engine.getGameState().setCurrentPhase(TurnPhase.ACTION_PHASE);
        engine.getGameState().setHasRolledDice(true);

        int totalWheatBefore = playerResourceTotal(engine, Resource.WHEAT);

        CommandResult result = engine.handleCommand(new GameCommand.PlayMonopoly(currentPlayer.getId(), Resource.WHEAT));

        assertThat(result.accepted()).isTrue();
        assertThat(playerResourceTotal(engine, Resource.WHEAT)).isEqualTo(totalWheatBefore);
        assertThat(currentPlayer.getResourceCount(Resource.WHEAT)).isEqualTo(5);
        assertThat(secondPlayer.getResourceCount(Resource.WHEAT)).isEqualTo(0);
        assertThat(thirdPlayer.getResourceCount(Resource.WHEAT)).isEqualTo(0);
    }

    @Test
    void tradePollingWithOnlyDeclinesReturnsToActionPhaseAndClearsOffer() {
        GameEngine engine = GameEngineTestSupport.createEngine(3);
        Player sender = engine.getPlayers().getFirst();
        Player second = engine.getPlayers().get(1);
        Player third = engine.getPlayers().get(2);

        sender.addResource(Resource.WOOD, 1);
        second.addResource(Resource.BRICK, 1);
        third.addResource(Resource.BRICK, 1);
        engine.getGameState().setCurrentPhase(TurnPhase.ACTION_PHASE);
        engine.getGameState().setHasRolledDice(true);

        CommandResult proposeResult = engine.handleCommand(new GameCommand.ProposeTrade(
                sender.getId(),
                Map.of(Resource.WOOD, 1),
                Map.of(Resource.BRICK, 1)));
        int offerId = proposeResult.snapshot().activeTradeOffer().id();

        CommandResult firstDecline = engine.handleCommand(new GameCommand.DeclineTrade(second.getId(), offerId));
        assertThat(firstDecline.accepted()).isTrue();
        assertThat(firstDecline.snapshot().currentPhase()).isEqualTo(TurnPhase.TRADE_POLLING);

        CommandResult secondDecline = engine.handleCommand(new GameCommand.DeclineTrade(third.getId(), offerId));

        assertThat(secondDecline.accepted()).isTrue();
        assertThat(secondDecline.snapshot().currentPhase()).isEqualTo(TurnPhase.ACTION_PHASE);
        assertThat(secondDecline.snapshot().activeTradeOffer()).isNull();
    }

    @Test
    void cancelTradeFromSelectionClearsOfferAndReturnsToActionPhase() {
        GameEngine engine = GameEngineTestSupport.createEngine(3);
        Player sender = engine.getPlayers().getFirst();

        sender.addResource(Resource.WOOD, 1);
        engine.getPlayers().get(1).addResource(Resource.BRICK, 1);
        engine.getPlayers().get(2).addResource(Resource.BRICK, 1);
        engine.getGameState().setCurrentPhase(TurnPhase.ACTION_PHASE);
        engine.getGameState().setHasRolledDice(true);

        CommandResult proposeResult = engine.handleCommand(new GameCommand.ProposeTrade(
                sender.getId(),
                Map.of(Resource.WOOD, 1),
                Map.of(Resource.BRICK, 1)));
        int offerId = proposeResult.snapshot().activeTradeOffer().id();
        int firstRespondentId = proposeResult.snapshot().currentTradeRespondentId();
        CommandResult acceptResult = engine.handleCommand(new GameCommand.AcceptTrade(firstRespondentId, offerId));

        assertThat(acceptResult.accepted()).isTrue();
        assertThat(acceptResult.snapshot().currentPhase()).isEqualTo(TurnPhase.TRADE_POLLING);

        int secondRespondentId = acceptResult.snapshot().currentTradeRespondentId();
        CommandResult finalPollResult = engine.handleCommand(new GameCommand.DeclineTrade(secondRespondentId, offerId));

        assertThat(finalPollResult.accepted()).isTrue();
        assertThat(finalPollResult.snapshot().currentPhase()).isEqualTo(TurnPhase.TRADE_SELECTION);

        CommandResult cancelResult = engine.handleCommand(new GameCommand.CancelTrade(sender.getId(), offerId));

        assertThat(cancelResult.accepted()).isTrue();
        assertThat(cancelResult.snapshot().currentPhase()).isEqualTo(TurnPhase.ACTION_PHASE);
        assertThat(cancelResult.snapshot().activeTradeOffer()).isNull();
    }

    @Test
    void robberVictimQueryIncludesOnlyOpponentsWithResources() {
        GameEngine engine = GameEngineTestSupport.createEngine(3);
        Player robber = engine.getCurrentPlayer();
        Player emptyVictim = engine.getPlayers().get(1);
        Player loadedVictim = engine.getPlayers().get(2);

        Tile targetTile = engine.getBoard().getTileMap().values().stream()
                .filter(tile -> !tile.hasRobber())
                .findFirst()
                .orElseThrow();
        Vertex selfVertex = targetTile.getVertices().get(0);
        Vertex emptyVertex = targetTile.getVertices().get(1);
        Vertex loadedVertex = targetTile.getVertices().get(2);

        selfVertex.setOwner(robber);
        emptyVertex.setOwner(emptyVictim);
        loadedVertex.setOwner(loadedVictim);
        loadedVictim.addResource(Resource.WOOD, 1);
        engine.getBoard().getRobberTile().setRobber(false);
        targetTile.setRobber(true);
        engine.getGameState().setCurrentPhase(TurnPhase.STEALING);
        engine.getGameState().setHasRolledDice(true);

        GameSnapshot snapshot = engine.buildSnapshot();

        assertThat(snapshot.robberVictimVertexIds()).containsExactly(loadedVertex.getId());
    }

    @Test
    void movingRobberToTileWithoutVictimsReturnsToActionPhase() {
        GameEngine engine = GameEngineTestSupport.createEngine(2);
        Player currentPlayer = engine.getCurrentPlayer();
        Tile emptyTarget = engine.getBoard().getTileMap().values().stream()
                .filter(tile -> !tile.hasRobber())
                .filter(tile -> tile.getVertices().stream().allMatch(vertex -> vertex.getOwner() == null))
                .findFirst()
                .orElseThrow();

        engine.getGameState().setCurrentPhase(TurnPhase.ROBBER_MOVE);
        engine.getGameState().setHasRolledDice(true);

        CommandResult result = engine.handleCommand(new GameCommand.MoveRobber(currentPlayer.getId(), emptyTarget.getId()));

        assertThat(result.accepted()).isTrue();
        assertThat(result.snapshot().currentPhase()).isEqualTo(TurnPhase.ACTION_PHASE);
    }

    @Test
    void largestArmyTransfersWhenAnotherPlayerExceedsCurrentOwner() {
        GameEngine engine = GameEngineTestSupport.createEngine(2);
        Player first = engine.getPlayers().getFirst();
        Player second = engine.getPlayers().getLast();

        first.addDevelopmentCard(playableKnight());
        first.addDevelopmentCard(playableKnight());
        first.addDevelopmentCard(playableKnight());
        for (int i = 0; i < 3; i++) {
            engine.getGameState().setCurrentPlayerIndex(0);
            engine.getGameState().setCurrentPhase(TurnPhase.ACTION_PHASE);
            first.setHasPlayedDevelopmentCardThisTurn(false);
            engine.handleAction(new PlayKnight(first));
        }

        second.addDevelopmentCard(playableKnight());
        second.addDevelopmentCard(playableKnight());
        second.addDevelopmentCard(playableKnight());
        second.addDevelopmentCard(playableKnight());
        for (int i = 0; i < 4; i++) {
            engine.getGameState().setCurrentPlayerIndex(1);
            engine.getGameState().setCurrentPhase(TurnPhase.ACTION_PHASE);
            second.setHasPlayedDevelopmentCardThisTurn(false);
            engine.handleAction(new PlayKnight(second));
        }

        assertThat(first.hasLargestArmy()).isFalse();
        assertThat(second.hasLargestArmy()).isTrue();
    }

    @Test
    void longestRoadTransfersWhenAnotherPlayerBuildsLongerRoad() {
        GameEngine engine = GameEngineTestSupport.createEngine(2);
        Player first = engine.getPlayers().getFirst();
        Player second = engine.getPlayers().getLast();

        List<Edge> firstPath = findSimplePath(engine, 5, Set.of());
        claimEdges(first, firstPath.subList(0, 4));
        first.addResources(Settings.ROAD_COST);
        engine.getGameState().setCurrentPlayerIndex(0);
        engine.getGameState().setCurrentPhase(TurnPhase.ACTION_PHASE);
        engine.getGameState().setHasRolledDice(true);
        CommandResult firstResult = engine.handleCommand(new GameCommand.BuildRoad(first.getId(), firstPath.get(4).getId()));

        assertThat(firstResult.accepted()).isTrue();
        assertThat(first.hasLongestRoad()).isTrue();
        assertThat(second.hasLongestRoad()).isFalse();

        List<Edge> secondPath = findSimplePath(engine, 6, new HashSet<>(firstPath));
        claimEdges(second, secondPath.subList(0, 5));
        second.addResources(Settings.ROAD_COST);
        engine.getGameState().setCurrentPlayerIndex(1);
        engine.getGameState().setCurrentPhase(TurnPhase.ACTION_PHASE);
        engine.getGameState().setHasRolledDice(true);
        CommandResult secondResult = engine.handleCommand(new GameCommand.BuildRoad(second.getId(), secondPath.get(5).getId()));

        assertThat(secondResult.accepted()).isTrue();
        assertThat(first.hasLongestRoad()).isFalse();
        assertThat(second.hasLongestRoad()).isTrue();
        assertThat(engine.getBoard().getLongestRoadOwner()).isEqualTo(second);
    }

    @Test
    void longestRoadBecomesUnassignedWhenCurrentOwnerIsInterrupted() {
        GameEngine engine = GameEngineTestSupport.createEngine(2);
        Player first = engine.getPlayers().getFirst();
        Player second = engine.getPlayers().getLast();

        List<Edge> firstPath = findSimplePath(engine, 5, Set.of());
        claimEdges(first, firstPath.subList(0, 4));
        first.addResources(Settings.ROAD_COST);
        engine.getGameState().setCurrentPlayerIndex(0);
        engine.getGameState().setCurrentPhase(TurnPhase.ACTION_PHASE);
        engine.getGameState().setHasRolledDice(true);
        CommandResult roadResult = engine.handleCommand(new GameCommand.BuildRoad(first.getId(), firstPath.get(4).getId()));

        assertThat(roadResult.accepted()).isTrue();
        assertThat(first.hasLongestRoad()).isTrue();

        Vertex blockingVertex = findBlockableInteriorVertex(engine, firstPath);
        Edge connectorEdge = engine.getBoard().getEdgesOfVertex(blockingVertex).stream()
                .filter(edge -> !firstPath.contains(edge))
                .findFirst()
                .orElseThrow();
        connectorEdge.paveRoad(second);
        second.addResources(Settings.SETTLEMENT_COST);
        engine.getGameState().setCurrentPlayerIndex(1);
        engine.getGameState().setCurrentPhase(TurnPhase.ACTION_PHASE);
        engine.getGameState().setHasRolledDice(true);

        CommandResult settlementResult = engine.handleCommand(new GameCommand.BuildSettlement(second.getId(), blockingVertex.getId()));

        assertThat(settlementResult.accepted()).isTrue();
        assertThat(first.hasLongestRoad()).isFalse();
        assertThat(second.hasLongestRoad()).isFalse();
        assertThat(engine.getBoard().getLongestRoadOwner()).isNull();
    }

    @Test
    void rollingDiceDistributesResourcesToAdjacentSettlement() {
        GameEngine engine = GameEngineTestSupport.createEngine(2);
        Player currentPlayer = engine.getCurrentPlayer();
        Tile productiveTile = engine.getBoard().getTileMap().values().stream()
                .filter(tile -> tile.getResource() != Resource.DESERT)
                .filter(tile -> tile.getVertices().stream().allMatch(vertex -> vertex.getOwner() == null))
                .findFirst()
                .orElseThrow();
        Vertex settlementVertex = productiveTile.getVertices().getFirst();

        settlementVertex.setOwner(currentPlayer);
        settlementVertex.setBuildingLevel(org.example.games.catan.core.models.BuildingLevel.SETTLEMENT);
        engine.getGameState().setCurrentPhase(TurnPhase.DICE_ROLL);

        int before = currentPlayer.getResourceCount(productiveTile.getResource());
        engine.handleAction(new RollDice(currentPlayer, new FixedDice(productiveTile.getNumber())));

        assertThat(currentPlayer.getResourceCount(productiveTile.getResource())).isEqualTo(before + 1);
        assertThat(engine.getCurrentPhase()).isEqualTo(TurnPhase.ACTION_PHASE);
    }

    @Test
    void rollingDiceWithInsufficientBankSupplyPaysNoOne() {
        GameEngine engine = GameEngineTestSupport.createEngine(2);
        Player currentPlayer = engine.getPlayers().getFirst();
        Player otherPlayer = engine.getPlayers().getLast();
        Tile productiveTile = engine.getBoard().getTileMap().values().stream()
                .filter(tile -> tile.getResource() != Resource.DESERT)
                .findFirst()
                .orElseThrow();

        Vertex firstVertex = productiveTile.getVertices().get(0);
        Vertex secondVertex = productiveTile.getVertices().get(1);
        firstVertex.setOwner(currentPlayer);
        firstVertex.setBuildingLevel(org.example.games.catan.core.models.BuildingLevel.SETTLEMENT);
        secondVertex.setOwner(otherPlayer);
        secondVertex.setBuildingLevel(org.example.games.catan.core.models.BuildingLevel.SETTLEMENT);

        engine.getBank().take(productiveTile.getResource(), 18);
        engine.getGameState().setCurrentPhase(TurnPhase.DICE_ROLL);

        engine.handleAction(new RollDice(currentPlayer, new FixedDice(productiveTile.getNumber())));

        assertThat(currentPlayer.getResourceCount(productiveTile.getResource())).isEqualTo(0);
        assertThat(otherPlayer.getResourceCount(productiveTile.getResource())).isEqualTo(0);
    }

    @Test
    void repeatedKnightPlaysGrantLargestArmy() {
        GameEngine engine = GameEngineTestSupport.createEngine(2);
        Player currentPlayer = engine.getCurrentPlayer();
        currentPlayer.addDevelopmentCard(playableKnight());
        currentPlayer.addDevelopmentCard(playableKnight());
        currentPlayer.addDevelopmentCard(playableKnight());

        for (int i = 0; i < 3; i++) {
            engine.getGameState().setCurrentPhase(TurnPhase.ACTION_PHASE);
            currentPlayer.setHasPlayedDevelopmentCardThisTurn(false);
            engine.handleAction(new PlayKnight(currentPlayer));
        }

        assertThat(currentPlayer.hasLargestArmy()).isTrue();
        assertThat(currentPlayer.getKnightsPlayedCount()).isEqualTo(3);
    }

    @Test
    void reachingWinningPointsEndsTheGame() {
        GameEngine engine = GameEngineTestSupport.createEngine(2);
        GameSnapshot start = engine.buildSnapshot();
        int currentPlayerId = start.currentPlayerId();
        Player currentPlayer = engine.getCurrentPlayer();

        currentPlayer.addVictoryPoints(9);
        int settlementId = start.buildableSettlementIds().iterator().next();

        CommandResult result = engine.handleCommand(new GameCommand.BuildSettlement(currentPlayerId, settlementId));

        assertThat(result.accepted()).isTrue();
        assertThat(result.snapshot().winnerPlayerId()).isEqualTo(currentPlayerId);
        assertThat(result.snapshot().currentPhase()).isEqualTo(TurnPhase.GAME_OVER);
    }

    @Test
    void secondSetupSettlementGrantsStartingResourcesFromAdjacentTiles() {
        GameEngine engine = GameEngineTestSupport.createEngine(2);
        GameSnapshot start = engine.buildSnapshot();
        int currentPlayerId = start.currentPlayerId();
        int settlementId = start.buildableSettlementIds().iterator().next();
        Vertex target = engine.getBoard().getVertexById(settlementId);
        Map<Resource, Integer> bankBefore = new java.util.EnumMap<>(Resource.class);
        for (Resource resource : Resource.values()) {
            bankBefore.put(resource, engine.getBank().getResourceCount(resource));
        }

        engine.getGameState().setCurrentPhase(TurnPhase.SETUP_ROUND_2);

        CommandResult result = engine.handleCommand(new GameCommand.BuildSettlement(currentPlayerId, settlementId));

        long expectedResources = target.getAdjacentTiles().stream()
                .filter(tile -> tile.getResource() != Resource.DESERT)
                .count();
        Map<Resource, Long> expectedBankDrops = target.getAdjacentTiles().stream()
                .filter(tile -> tile.getResource() != Resource.DESERT)
                .collect(java.util.stream.Collectors.groupingBy(
                        Tile::getResource,
                        () -> new java.util.EnumMap<>(Resource.class),
                        java.util.stream.Collectors.counting()));
        assertThat(result.accepted()).isTrue();
        assertThat(engine.getCurrentPlayer().getTotalResourceCount()).isEqualTo((int) expectedResources);
        for (Map.Entry<Resource, Long> entry : expectedBankDrops.entrySet()) {
            assertThat(engine.getBank().getResourceCount(entry.getKey()))
                    .isEqualTo(bankBefore.get(entry.getKey()) - entry.getValue().intValue());
        }
    }

    @Test
    void roadBuildingCardEntersFreeRoadPhaseAndDoesNotChargeResources() {
        GameEngine engine = GameEngineTestSupport.createEngine(2);
        Player currentPlayer = engine.getCurrentPlayer();
        GameSnapshot start = engine.buildSnapshot();
        int playerId = start.currentPlayerId();

        int settlementId = start.buildableSettlementIds().iterator().next();
        CommandResult settlementResult = engine.handleCommand(new GameCommand.BuildSettlement(playerId, settlementId));
        int roadId = settlementResult.snapshot().buildableRoadIds().iterator().next();
        engine.handleCommand(new GameCommand.BuildRoad(playerId, roadId));

        currentPlayer.addDevelopmentCard(playableCard(DevelopmentCardType.ROAD_BUILDING));
        currentPlayer.addResource(Resource.WOOD, 1);
        currentPlayer.addResource(Resource.BRICK, 1);
        engine.getGameState().setCurrentPhase(TurnPhase.ACTION_PHASE);
        engine.getGameState().setHasRolledDice(true);

        CommandResult cardResult = engine.handleCommand(new GameCommand.PlayRoadBuilding(playerId));

        assertThat(cardResult.accepted()).isTrue();
        assertThat(cardResult.snapshot().currentPhase()).isEqualTo(TurnPhase.ROAD_BUILDING_PROGRESS);
        assertThat(cardResult.snapshot().freeRoadsPending()).isEqualTo(2);

        int woodBefore = currentPlayer.getResourceCount(Resource.WOOD);
        int brickBefore = currentPlayer.getResourceCount(Resource.BRICK);
        int freeRoadId = cardResult.snapshot().buildableRoadIds().iterator().next();
        CommandResult freeRoadResult = engine.handleCommand(new GameCommand.BuildRoad(playerId, freeRoadId));

        assertThat(freeRoadResult.accepted()).isTrue();
        assertThat(currentPlayer.getResourceCount(Resource.WOOD)).isEqualTo(woodBefore);
        assertThat(currentPlayer.getResourceCount(Resource.BRICK)).isEqualTo(brickBefore);
        assertThat(freeRoadResult.snapshot().freeRoadsPending()).isEqualTo(1);
    }

    @Test
    void outOfTurnBuildRoadIsRejectedByActionPolicy() {
        GameEngine engine = GameEngineTestSupport.createEngine(3);
        GameSnapshot start = engine.buildSnapshot();
        int currentPlayerId = start.currentPlayerId();
        int wrongPlayerId = start.players().get(1).id();
        int settlementId = start.buildableSettlementIds().iterator().next();
        CommandResult settlementResult = engine.handleCommand(new GameCommand.BuildSettlement(currentPlayerId, settlementId));
        int roadId = settlementResult.snapshot().buildableRoadIds().iterator().next();

        CommandResult result = engine.handleCommand(new GameCommand.BuildRoad(wrongPlayerId, roadId));

        assertThat(result.accepted()).isFalse();
        assertThat(result.errorMessage()).contains("Not your turn");
    }

    private static DevelopmentCard playableKnight() {
        return playableCard(DevelopmentCardType.KNIGHT);
    }

    private static int totalResourceCount(GameEngine engine, Resource resource) {
        return engine.getBank().getResourceCount(resource) + playerResourceTotal(engine, resource);
    }

    private static int playerResourceTotal(GameEngine engine, Resource resource) {
        return engine.getPlayers().stream()
                .mapToInt(player -> player.getResourceCount(resource))
                .sum();
    }

    private static void claimEdges(Player player, List<Edge> edges) {
        for (Edge edge : edges) {
            edge.paveRoad(player);
        }
    }

    private static List<Edge> findSimplePath(GameEngine engine, int length, Set<Edge> forbidden) {
        for (Vertex vertex : engine.getBoard().getVertexMap().values()) {
            List<Edge> path = findSimplePathFrom(engine, vertex, length, forbidden, new HashSet<>(), new ArrayList<>());
            if (path != null) {
                return path;
            }
        }
        throw new IllegalStateException("No simple path of length " + length + " found");
    }

    private static List<Edge> findSimplePathFrom(
            GameEngine engine,
            Vertex current,
            int remaining,
            Set<Edge> forbidden,
            Set<Edge> visited,
            List<Edge> path
    ) {
        if (remaining == 0) {
            return List.copyOf(path);
        }

        for (Edge edge : engine.getBoard().getEdgesOfVertex(current)) {
            if (forbidden.contains(edge) || visited.contains(edge)) {
                continue;
            }
            Vertex next = edge.getOppositeVertex(current);
            visited.add(edge);
            path.add(edge);
            List<Edge> found = findSimplePathFrom(engine, next, remaining - 1, forbidden, visited, path);
            if (found != null) {
                return found;
            }
            path.removeLast();
            visited.remove(edge);
        }

        return null;
    }

    private static Vertex findBlockableInteriorVertex(GameEngine engine, List<Edge> roadPath) {
        for (int i = 0; i < roadPath.size() - 1; i++) {
            Vertex shared = sharedVertex(roadPath.get(i), roadPath.get(i + 1));
            if (shared == null || engine.getBoard().getEdgesOfVertex(shared).size() < 3) {
                continue;
            }
            if (engine.getBoard().getEdgesOfVertex(shared).stream().anyMatch(edge -> !roadPath.contains(edge))) {
                return shared;
            }
        }
        throw new IllegalStateException("No blockable interior vertex found");
    }

    private static Vertex sharedVertex(Edge first, Edge second) {
        Vertex firstA = first.getPathKey().getV1();
        Vertex firstB = first.getPathKey().getV2();
        if (second.isConnectedTo(firstA)) {
            return firstA;
        }
        if (second.isConnectedTo(firstB)) {
            return firstB;
        }
        return null;
    }

    private static DevelopmentCard playableCard(DevelopmentCardType type) {
        DevelopmentCard card = new DevelopmentCard(type);
        card.setPlayable(true);
        return card;
    }

    private static final class FixedDice extends Dice {
        private final int total;

        private FixedDice(int total) {
            this.total = total;
        }

        @Override
        public int roll() {
            return total;
        }
    }
}
