package org.example.games.catan.core.models;

import org.example.games.catan.core.Dice;
import org.example.games.catan.core.TurnPhase;

import java.util.*;

public class GameState {
    private final Board board;
    private final List<Player> players;
    private final Bank bank;
    private final DevelopmentCardDeck deck;
    private final Dice dice;

    private int currentPlayerIndex;
    private TurnPhase currentPhase;
    private Player winner;

    private int settlementsPlacedThisTurn;
    private final List<Vertex> lastSettlementPlaced = new ArrayList<>();
    private int roadsPlacedThisTurn;
    private boolean hasRolledDice;
    private boolean hasPlayedDevCard;
    private int freeRoadsPending;
    private boolean victoryAnnounced;

    private final Queue<Player> pendingTradeRespondents = new LinkedList<>();
    private Player currentTradeRespondent;
    private final Set<Player> pendingDiscards = new HashSet<>();
    private TradeOffer activeTradeOffer;
    private final Map<TradeOffer, Set<Player>> tradeRefusals = new HashMap<>();

    public GameState(Board board, List<Player> players, Bank bank, DevelopmentCardDeck deck, Dice dice) {
        this.board = board;
        this.players = players;
        this.bank = bank;
        this.deck = deck;
        this.dice = dice;
        this.currentPlayerIndex = 0;
        this.currentPhase = TurnPhase.SETUP_ROUND_1;
    }

    public Board getBoard() {
        return board;
    }

    public List<Player> getPlayers() {
        return players;
    }

    public Bank getBank() {
        return bank;
    }

    public DevelopmentCardDeck getDeck() {
        return deck;
    }

    public Dice getDice() {
        return dice;
    }

    public int getCurrentPlayerIndex() {
        return currentPlayerIndex;
    }

    public void setCurrentPlayerIndex(int currentPlayerIndex) {
        this.currentPlayerIndex = currentPlayerIndex;
    }

    public TurnPhase getCurrentPhase() {
        return currentPhase;
    }

    public void setCurrentPhase(TurnPhase currentPhase) {
        this.currentPhase = currentPhase;
    }

    public Player getWinner() {
        return winner;
    }

    public void setWinner(Player winner) {
        this.winner = winner;
    }

    public int getSettlementsPlacedThisTurn() {
        return settlementsPlacedThisTurn;
    }

    public void setSettlementsPlacedThisTurn(int settlementsPlacedThisTurn) {
        this.settlementsPlacedThisTurn = settlementsPlacedThisTurn;
    }

    public List<Vertex> getLastSettlementPlaced() {
        return lastSettlementPlaced;
    }

    public int getRoadsPlacedThisTurn() {
        return roadsPlacedThisTurn;
    }

    public void setRoadsPlacedThisTurn(int roadsPlacedThisTurn) {
        this.roadsPlacedThisTurn = roadsPlacedThisTurn;
    }

    public boolean hasRolledDice() {
        return hasRolledDice;
    }

    public void setHasRolledDice(boolean hasRolledDice) {
        this.hasRolledDice = hasRolledDice;
    }

    public boolean hasPlayedDevCard() {
        return hasPlayedDevCard;
    }

    public void setHasPlayedDevCard(boolean hasPlayedDevCard) {
        this.hasPlayedDevCard = hasPlayedDevCard;
    }

    public int getFreeRoadsPending() {
        return freeRoadsPending;
    }

    public void setFreeRoadsPending(int freeRoadsPending) {
        this.freeRoadsPending = freeRoadsPending;
    }

    public boolean isVictoryAnnounced() {
        return victoryAnnounced;
    }

    public void setVictoryAnnounced(boolean victoryAnnounced) {
        this.victoryAnnounced = victoryAnnounced;
    }

    public Queue<Player> getPendingTradeRespondents() {
        return pendingTradeRespondents;
    }

    public Player getCurrentTradeRespondent() {
        return currentTradeRespondent;
    }

    public void setCurrentTradeRespondent(Player currentTradeRespondent) {
        this.currentTradeRespondent = currentTradeRespondent;
    }

    public Set<Player> getPendingDiscards() {
        return pendingDiscards;
    }

    public TradeOffer getActiveTradeOffer() {
        return activeTradeOffer;
    }

    public void setActiveTradeOffer(TradeOffer activeTradeOffer) {
        this.activeTradeOffer = activeTradeOffer;
    }

    public Map<TradeOffer, Set<Player>> getTradeRefusals() {
        return tradeRefusals;
    }

    public Player getCurrentPlayer() {
        return players.get(currentPlayerIndex);
    }

    public void resetTurnTrackers() {
        settlementsPlacedThisTurn = 0;
        roadsPlacedThisTurn = 0;
        hasRolledDice = false;
        freeRoadsPending = 0;
        hasPlayedDevCard = false;
        activeTradeOffer = null;
        tradeRefusals.clear();
        lastSettlementPlaced.clear();
    }
}
