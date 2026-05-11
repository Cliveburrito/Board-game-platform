package org.example.games.catan.core.engine;

import org.example.games.catan.core.actions.*;
import org.example.games.catan.core.Dice;
import org.example.games.catan.core.Settings;
import org.example.games.catan.core.TurnPhase;
import org.example.games.catan.core.commands.GameCommand;
import org.example.games.catan.core.models.*;
import org.example.games.catan.core.protocol.CommandResult;
import org.example.games.catan.core.protocol.GameEvent;
import org.example.games.catan.core.protocol.GameSnapshot;

import java.util.*;

public class GameEngine implements TurnContext {
    private final GameState gameState;
    private final TurnFlow turnFlow;
    private final TradeFlow tradeFlow;
    private final RollResolver rollResolver;
    private final VictoryEvaluator victoryEvaluator;
    private final BuildingResolver buildingResolver;
    private final ActionPolicy actionPolicy;
    private final GameQueryService queryService;
    private final GameSnapshotFactory snapshotFactory;
    private List<GameEvent> activeProtocolEvents;

    public GameEngine(Board board, List<Player> players, Bank bank) {
        this.gameState = new GameState(board, players, bank, new DevelopmentCardDeck(), new Dice());
        this.turnFlow = new TurnFlow(gameState);
        this.tradeFlow = new TradeFlow(gameState, message -> emitActionLogged(message, activeProtocolEvents));
        this.rollResolver = new RollResolver(gameState, this::emitEvent, this::emitSevenRolled);
        this.victoryEvaluator = new VictoryEvaluator(gameState, this::emitLongestRoadAcquire, this::emitLargestArmyAcquire, this::emitGameWon);
        this.buildingResolver = new BuildingResolver(gameState, turnFlow, victoryEvaluator);
        this.actionPolicy = new ActionPolicy(gameState);
        this.queryService = new GameQueryService(gameState, actionPolicy::isAllowed, turnFlow);
        this.snapshotFactory = new GameSnapshotFactory(gameState, queryService);
        gameState.resetTurnTrackers();
    }

    public Board getBoard() {
        return gameState.getBoard();
    }

    public GameState getGameState() {
        return gameState;
    }

    public CommandResult handleCommand(GameCommand command) {
        Objects.requireNonNull(command, "command");

        return switch (command) {
            case GameCommand.RollDice rollDice ->
                    executeAction(new RollDice(requirePlayer(rollDice.playerId()), getDice()));
            case GameCommand.EndTurn endTurn -> executeAction(new EndTurn(requirePlayer(endTurn.playerId()), this));
            case GameCommand.BuildRoad buildRoad -> executeAction(new BuildRoad(
                    getCurrentPhase(),
                    requireEdge(buildRoad.edgeId()),
                    requirePlayer(buildRoad.playerId()),
                    getBoard(),
                    getBank()));
            case GameCommand.BuildSettlement buildSettlement -> executeAction(new BuildSettlement(
                    getCurrentPhase(),
                    requireVertex(buildSettlement.vertexId()),
                    requirePlayer(buildSettlement.playerId()),
                    getBoard(),
                    getBank()));
            case GameCommand.BuildCity buildCity -> executeAction(new BuildCity(
                    requireVertex(buildCity.vertexId()),
                    requirePlayer(buildCity.playerId()),
                    getBank()));
            case GameCommand.MoveRobber moveRobber -> executeAction(new MoveRobber(
                    requirePlayer(moveRobber.playerId()),
                    requireTile(moveRobber.tileId()),
                    getBoard()));
            case GameCommand.StealResource stealResource -> executeAction(new StealAction(
                    requirePlayer(stealResource.robberId()),
                    requirePlayer(stealResource.victimId()),
                    requireVertex(stealResource.vertexId())));
            case GameCommand.DropCards dropCards -> executeAction(new DropCards(
                    requirePlayer(dropCards.playerId()),
                    new HashMap<>(dropCards.cardsToDrop())));
            case GameCommand.BankTrade bankTrade -> executeAction(new BankTrade(
                    requirePlayer(bankTrade.playerId()),
                    bankTrade.give(),
                    bankTrade.receive(),
                    getBank()));
            case GameCommand.BuyDevelopmentCard buyDevelopmentCard -> executeAction(new BuyDevelopmentCard(
                    requirePlayer(buyDevelopmentCard.playerId()),
                    getDeck(),
                    getBank()));
            case GameCommand.PlayKnight playKnight ->
                    executeAction(new PlayKnight(requirePlayer(playKnight.playerId())));
            case GameCommand.PlayRoadBuilding playRoadBuilding ->
                    executeAction(new PlayRoadBuilding(requirePlayer(playRoadBuilding.playerId())));
            case GameCommand.PlayMonopoly playMonopoly -> executeAction(new PlayMonopoly(
                    requirePlayer(playMonopoly.playerId()),
                    getPlayers(),
                    playMonopoly.resource()));
            case GameCommand.PlayYearOfPlenty playYearOfPlenty -> executeAction(new PlayYearOfPlenty(
                    requirePlayer(playYearOfPlenty.playerId()),
                    playYearOfPlenty.firstResource(),
                    playYearOfPlenty.secondResource(),
                    getBank()));
            case GameCommand.ProposeTrade proposeTrade -> executeAction(new ProposeTrade(
                    requirePlayer(proposeTrade.playerId()),
                    new HashMap<>(proposeTrade.giving()),
                    new HashMap<>(proposeTrade.wanting())));
            case GameCommand.AcceptTrade acceptTrade -> executeAction(new AcceptTrade(
                    requirePlayer(acceptTrade.playerId()),
                    requireTradeOffer(acceptTrade.tradeOfferId())));
            case GameCommand.DeclineTrade declineTrade -> executeAction(new DeclineTrade(
                    requirePlayer(declineTrade.playerId()),
                    requireTradeOffer(declineTrade.tradeOfferId())));
            case GameCommand.ExecuteTrade executeTrade -> executeAction(new ExecuteTrade(
                    requirePlayer(executeTrade.playerId()),
                    requirePlayer(executeTrade.partnerId()),
                    requireTradeOffer(executeTrade.tradeOfferId())));
            case GameCommand.CancelTrade cancelTrade -> executeAction(new CancelTrade(
                    requirePlayer(cancelTrade.playerId()),
                    requireTradeOffer(cancelTrade.tradeOfferId())));
            default -> throw new IllegalArgumentException("Unsupported command: " + command.getClass().getName());
        };
    }

    private Player requirePlayer(int playerId) {
        return getPlayers().stream()
                .filter(player -> player.getId() == playerId)
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Unknown player id: " + playerId));
    }

    private Vertex requireVertex(int vertexId) {
        Vertex vertex = getBoard().getVertexById(vertexId);
        if (vertex == null) {
            throw new IllegalArgumentException("Unknown vertex id: " + vertexId);
        }
        return vertex;
    }

    private Edge requireEdge(int edgeId) {
        Edge edge = getBoard().getEdgeById(edgeId);
        if (edge == null) {
            throw new IllegalArgumentException("Unknown edge id: " + edgeId);
        }
        return edge;
    }

    private Tile requireTile(int tileId) {
        Tile tile = getBoard().getTileById(tileId);
        if (tile == null) {
            throw new IllegalArgumentException("Unknown tile id: " + tileId);
        }
        return tile;
    }

    private TradeOffer requireTradeOffer(int tradeOfferId) {
        TradeOffer offer = getActiveTradeOffer();
        if (offer == null || offer.getId() != tradeOfferId) {
            throw new IllegalArgumentException("Unknown trade offer id: " + tradeOfferId);
        }
        return offer;
    }
    
        // ==========================================
        // 1. THE ACTION HANDLER
        // ==========================================
    
    public void handleAction(GameAction action) {
        executeAction(action);
    }

    private CommandResult executeAction(GameAction action) {
        List<GameEvent> events = new ArrayList<>();
        activeProtocolEvents = events;
        try {
            if (!actionPolicy.isAllowed(action)) {
                emitError("Not your turn, or wrong phase!", events);
                return CommandResult.rejected("Not your turn, or wrong phase!", events, buildSnapshot());
            }

            if (action.validate()) {
                action.execute(); // Performs the logic

                // State Transitions
                if (action instanceof RollDice roll) {
                    gameState.setHasRolledDice(true);
                    rollResolver.handleDiceResult(roll.getResult());
                } else if (action instanceof BuildSettlement bs) {
                    buildingResolver.handleSettlementBuilt(bs);
                } else if (action instanceof BuildCity) {
                    buildingResolver.handleCityBuilt();
                } else if (action instanceof BuildRoad) {
                    buildingResolver.handleRoadBuilt();
                } else if (action instanceof DropCards dc) {
                    turnFlow.handlePlayerDiscard(dc);
                } else if (action instanceof MoveRobber) {
                    turnFlow.handleRobberMoved();
                } else if (action instanceof StealAction steal) {
                    gameState.setCurrentPhase(turnFlow.getPostSpecialActionPhase());
                    emitResourceStolen(steal.getStolenResource(), steal.getRobber(), steal.getVictim(), events);
                } else if (action instanceof PlayKnight) {
                    gameState.setCurrentPhase(TurnPhase.ROBBER_MOVE);
                    victoryEvaluator.checkLargestArmy(getCurrentPlayer());
                } else if (action instanceof PlayRoadBuilding) {
                    turnFlow.beginRoadBuilding();
                } else if (action instanceof ProposeTrade pt) {
                    gameState.setActiveTradeOffer(pt.getOffer());
                    gameState.getTradeRefusals().clear();
                    tradeFlow.setupTradePolling();
                } else if (action instanceof AcceptTrade || action instanceof DeclineTrade) {
                    tradeFlow.advanceTradePoll();
                } else if (action instanceof CancelTrade) {
                    tradeFlow.clearActiveTradeOffer();
                    gameState.setCurrentPhase(TurnPhase.ACTION_PHASE);
                } else if (action instanceof ExecuteTrade) {
                    tradeFlow.clearActiveTradeOffer();
                    gameState.setCurrentPhase(TurnPhase.ACTION_PHASE);
                }
                victoryEvaluator.checkVictory(getPlayers(), getCurrentPlayer());

                emitActionLogged(action.getLogMessage(), events);
                sync(events);

                return CommandResult.accepted(events, buildSnapshot());
            } else {
                emitError("Invalid move! Not enough resources or illegal spot.", events);
                return CommandResult.rejected("Invalid move! Not enough resources or illegal spot.", events, buildSnapshot());
            }
        } finally {
            activeProtocolEvents = null;
        }
    }
        // ==========================================
        // LISTENER METHODS
        // ==========================================
    
    private void sync(List<GameEvent> events) {
        events.add(new GameEvent.StateUpdated());
    }
    
        // ==========================================
        // 2. TURN & PHASE MANAGEMENT
        // ==========================================
    
    public void advanceTurn() {
        turnFlow.advanceTurn();
    }
    
        // ==========================================
        // 6. PUBLIC GETTERS
        // ==========================================
    
    public Player getCurrentPlayer() { return gameState.getCurrentPlayer(); }
    public TurnPhase getCurrentPhase() { return gameState.getCurrentPhase(); }
    public Dice getDice() { return gameState.getDice(); }
    
    
        public boolean isSetupPhase() {
        return turnFlow.isSetupPhase();
        }
    
        // Used by EndTurnAction to ensure they did their mandatory setup step
        public boolean hasCompletedSetupRequirements() {
        return turnFlow.hasCompletedSetupRequirements();
    }

    public TradeOffer getActiveTradeOffer() { return gameState.getActiveTradeOffer(); }
    public Set<Player> getPendingDiscards() { return gameState.getPendingDiscards(); }
    public DevelopmentCardDeck getDeck() { return gameState.getDeck(); }
    public Bank getBank() { return gameState.getBank();}
    public List<Player> getPlayers() { return gameState.getPlayers(); }


    public void postTradeOffer(TradeOffer offer) {
        gameState.setActiveTradeOffer(offer);
    }

    public void clearTradeOffer(TradeOffer offer) {
        if (gameState.getActiveTradeOffer() != null && gameState.getActiveTradeOffer().equals(offer)) {
            gameState.setActiveTradeOffer(null);
            gameState.getTradeRefusals().clear();
        }
    }

    public void removeActiveOffer(TradeOffer offer) {
        if (gameState.getActiveTradeOffer() != null && gameState.getActiveTradeOffer().equals(offer)) {
            gameState.setActiveTradeOffer(null);
            gameState.getTradeRefusals().clear();
        }
    }
    
        public boolean isWaitingForMandatoryAction() {
        return turnFlow.isWaitingForMandatoryAction();
    }

    public void recordTradeRefusal(TradeOffer offer, Player refuser) {
        gameState.getTradeRefusals().computeIfAbsent(offer, k -> new HashSet<>()).add(refuser);
    }

    public boolean allPlayersRefused(TradeOffer offer) {
        Set<Player> refused = gameState.getTradeRefusals().getOrDefault(offer, Collections.emptySet());
        int required = Math.max(0, getPlayers().size() - 1);
        return refused.size() >= required;
    }

        public List<Vertex> getBuildableSettlements() {
        return queryService.getBuildableSettlements();
    }
    
        public List<Vertex> getUpgradableSettlements() {
        return queryService.getUpgradableSettlements();
        }
    
        public List<Edge> getBuildableRoads() {
        return queryService.getBuildableRoads();
    }
    
        public Set<String> getAvailableActions() {
        return queryService.getAvailableActions();
        }

    public List<Tile> getLegalRobberTiles() {
        return queryService.getLegalRobberTiles();
    }

    public List<Vertex> getRobberVictims() {
        return queryService.getRobberVictims();
    }
    
    // Add a getter so your UI knows whose turn it is to click "Accept/Decline"
    public Player getCurrentTradeRespondent() {
        return gameState.getCurrentTradeRespondent();
    }

    public GameSnapshot buildSnapshot() {
        return snapshotFactory.buildSnapshot();
    }

    private void emitError(String message, List<GameEvent> events) {
        events.add(new GameEvent.Error(message));
    }

    private void emitActionLogged(String message, List<GameEvent> events) {
        events.add(new GameEvent.ActionLogged(message));
    }

    private void emitSevenRolled() {
        if (activeProtocolEvents != null) {
            activeProtocolEvents.add(new GameEvent.SevenRolled());
        }
    }

    private void emitResourceStolen(Resource resource, Player thief, Player victim, List<GameEvent> events) {
        events.add(new GameEvent.ResourceStolen(resource, thief.getId(), victim.getId()));
    }

    private void emitEvent(GameEvent event) {
        if (activeProtocolEvents != null) {
            activeProtocolEvents.add(event);
        }
    }

    private void emitLongestRoadAcquire(Player player) {
        if (activeProtocolEvents != null) {
            activeProtocolEvents.add(new GameEvent.LongestRoadAcquired(player.getId()));
        }
    }

    private void emitLargestArmyAcquire(Player player) {
        if (activeProtocolEvents != null) {
            activeProtocolEvents.add(new GameEvent.LargestArmyAcquired(player.getId()));
        }
    }

    private void emitGameWon(Player player) {
        if (activeProtocolEvents != null) {
            activeProtocolEvents.add(new GameEvent.GameWon(player.getId()));
        }
    }
}
