package org.example.games.catan.core.models;

import org.example.games.catan.core.Settings;
import java.util.*;

/**
 * PURE JAVA Player model.
 * Dependencies on JavaFX have been removed to ensure this class can run
 * on a headless server and be easily serialized.
 */
public class Player {
    private static int nextId = 1;

    private final int id;

    private final String name;
    private final String color; // Hex string (e.g., "#FF0000")

    // --- RESOURCES ---
    private final Map<Resource, Integer> resources = new EnumMap<>(Resource.class);
    private final Map<Resource, Integer> tradeRatios = new EnumMap<>(Resource.class);

    // --- DEVELOPMENT CARDS ---
    private final List<DevelopmentCard> developmentCards = new ArrayList<>();

    // --- PIECES LEFT ---
    private int settlementsLeft;
    private int citiesLeft;
    private int roadsLeft;

    // --- PLAYER STATS ---
    private int victoryPoints;
    private int knightsPlayedCount;
    private int longestRoadLength;
    private boolean hasPlayedDevelopmentCardThisTurn;
    private boolean hasLongestRoad;
    private boolean hasLargestArmy;


    public Player(String name, String colorHex) {
        this(nextId++, name, colorHex);
    }

    public Player(int id, String name, String colorHex) {
        this.id = id;
        this.name = name;
        this.color = colorHex;

        // Initialize resource counters
        for (Resource r : Resource.values()) {
            resources.put(r, 0);
        }

        for (Resource r : Resource.values()) {
            tradeRatios.put(r, 4); // Everyone starts at 4:1
        }

        // Initialize pieces from Settings
        this.settlementsLeft = Settings.INITIAL_SETTLEMENTS;
        this.citiesLeft = Settings.INITIAL_CITIES;
        this.roadsLeft = Settings.INITIAL_ROADS;

        this.victoryPoints = 0;
        this.knightsPlayedCount = 0;
        this.longestRoadLength = 0;
    }

    // ---------------------------------------------------
    // RESOURCES
    // ---------------------------------------------------
    public void addResources(Map<Resource, Integer> batch) {
        if (batch != null) batch.forEach(this::addResource);

    }

    public void addResource(Resource resource, int amount) {
        int current = resources.getOrDefault(resource, 0);
        resources.put(resource, current + amount);
    }

    public void spendResources(Map<Resource, Integer> cost) {
        if (!hasResources(cost)) {
            throw new IllegalStateException("Not enough resources!");
        }
        cost.forEach((res, amt) -> addResource(res, -amt));
    }

    public boolean hasResources(Map<Resource, Integer> cost) {
        for (Map.Entry<Resource, Integer> entry : cost.entrySet()) {
            if (getResourceCount(entry.getKey()) < entry.getValue()) {
                return false;
            }
        }
        return true;
    }

    public int getResourceCount(Resource r) {
        return resources.getOrDefault(r, 0);
    }

    public int getTotalResourceCount() {
        return resources.values().stream().mapToInt(Integer::intValue).sum();
    }

    public Map<Resource, Integer> getResources() {
        return Collections.unmodifiableMap(resources);
    }

    // --- The method the BankTradeOverlay will use ---
    public int getTradeRatio(Resource r) {
        return tradeRatios.getOrDefault(r, 4);
    }

    // --- The logic hook for the Board/Controller to use ---
    public void updateTradeRatio(Resource resource, int newRatio) {
        // Only update if the new ratio is better (lower)
        if (newRatio < tradeRatios.getOrDefault(resource, 4)) {
            tradeRatios.put(resource, newRatio);
        }
    }

    public Map<Resource, Integer> getTradeRatios() {
        return Collections.unmodifiableMap(tradeRatios);
    }

    // ---------------------------------------------------
    // DEVELOPMENT CARDS
    // ---------------------------------------------------

    public void addDevelopmentCard(DevelopmentCard card) {
        developmentCards.add(card);
    }

    public List<DevelopmentCard> getDevelopmentCards() {
        return Collections.unmodifiableList(developmentCards);
    }

    public Set<DevelopmentCardType> getPlayableDevCardTypes() {
        // Rule: You can only play ONE development card per turn.
        if (hasPlayedDevelopmentCardThisTurn) {
            return Collections.emptySet();
        }

        Set<DevelopmentCardType> playableTypes = new HashSet<>();
        for (DevelopmentCard card : developmentCards) {
            // This calls your card.canBePlayed() which checks:
            // 1. Not a VP card
            // 2. playableThisTurn == true (Not bought this turn)
            // 3. isPlayed == false
            if (card.canBePlayed()) {
                playableTypes.add(card.getType());
            }
        }
        return playableTypes;
    }

    public void useDevelopmentCard(DevelopmentCardType type) {
        Iterator<DevelopmentCard> iterator = developmentCards.iterator();
        while (iterator.hasNext()) {
            DevelopmentCard dc = iterator.next();
            if (dc.getType() == type && dc.canBePlayed()) {
                iterator.remove();  // remove the card
                if (type == DevelopmentCardType.KNIGHT) {
                    knightsPlayedCount++;
                }
                hasPlayedDevelopmentCardThisTurn = true;
                break;
            }
        }
    }

    public void makeAllDevelopmentCardsPlayable() {
        for (DevelopmentCard card : getDevelopmentCards()) {
            card.setPlayable(true);
        }
    }

    public void migrateNewDevCards() {
        for (DevelopmentCard dc : developmentCards) {
            dc.setPlayable(true);
        }
    }

    public void resetTurnFlags() {
        hasPlayedDevelopmentCardThisTurn = false;
    }

    // ---------------------------------------------------
    // VICTORY POINTS
    // ---------------------------------------------------

    public int getTotalVictoryPoints() {
        int points = victoryPoints;
        if (hasLongestRoad) points += Settings.LONGEST_ROAD_POINT_VAL;
        if (hasLargestArmy) points += Settings.LARGEST_ARMY_POINT_VAL;

        points += developmentCards.stream()
                .filter(DevelopmentCard::isVictoryPoint)
                .count();

        return points;
    }

    public void addVictoryPoints(int delta) {
        victoryPoints += delta;
    }

    // ---------------------------------------------------
    // PIECE MANAGEMENT
    // ---------------------------------------------------

    public int getRoadsLeft() { return roadsLeft; }
    public int getLongestRoadLength() { return longestRoadLength; }
    public void decrementRoadsLeft() { roadsLeft--; }

    public int getSettlementsLeft() { return settlementsLeft; }
    public void decrementSettlementsLeft() { settlementsLeft--; }
    public void incrementSettlementsLeft() { settlementsLeft++; }

    public int getCitiesLeft() { return citiesLeft; }
    public void decrementCitiesLeft() { citiesLeft--; }

    // ---------------------------------------------------
    // STANDARD GETTERS / SETTERS
    // ---------------------------------------------------

    public int getId() { return id; }
    public String getName() { return name; }
    public String getColor() { return color; }
    public int getVictoryPoints() { return victoryPoints; }
    public int getKnightsPlayedCount() { return knightsPlayedCount; }
    public void setLongestRoadLength(int longestRoadLength) { this.longestRoadLength = longestRoadLength; }

    public boolean hasPlayedDevelopmentCardThisTurn() { return hasPlayedDevelopmentCardThisTurn; }
    public void setHasPlayedDevelopmentCardThisTurn(boolean b) { hasPlayedDevelopmentCardThisTurn = b; }

    public boolean hasLongestRoad() { return hasLongestRoad; }
    public void setHasLongestRoad(boolean value) { hasLongestRoad = value; }

    public boolean hasLargestArmy() { return hasLargestArmy; }
    public void setHasLargestArmy(boolean value) { hasLargestArmy = value; }

    // ---------------------------------------------------
    // LOGIC HOOKS
    // ---------------------------------------------------


    public Resource removeRandomResource() {
        List<Resource> hand = new ArrayList<>();
        for (Resource r : resources.keySet()) {
            int count = resources.get(r);
            for (int i = 0; i < count; i++) hand.add(r);
        }
        if (hand.isEmpty()) return null;
        Collections.shuffle(hand);
        Resource stolen = hand.get(0);
        addResource(stolen, -1);
        return stolen;
    }

    public boolean hasKnight() {
        if(developmentCards.isEmpty()) return false;

        for(DevelopmentCard dc : developmentCards) {
            if(dc.getType().equals(DevelopmentCardType.KNIGHT)) {
                return true;
            }
        }
        return false;
    }
}
