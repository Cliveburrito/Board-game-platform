package org.example.games.catan.core;

import java.util.Map;

import com.google.common.collect.ImmutableMap;
import org.example.games.catan.core.models.Resource;

/**
 * Constants for Settings that are used across all instances of a game.
 *
 */
public abstract class Settings {

    // Number of pieces each player begins the game with:
    public final static int INITIAL_ROADS = 15;
    public final static int INITIAL_SETTLEMENTS = 5;
    public final static int INITIAL_CITIES = 4;

    // Numbers on the board:
    public final static int[] ROLL_NUMS = { 5, 2, 6, 3, 8, 10, 9, 12, 11, 4, 8,
            10, 9, 4, 5, 6, 3, 11 };
    public final static int[] STANDARD_ROLL_NUMS = { 9, 12, 11, 4, 8, 5, 2, 6, 3,
            8, 10, 5, 6, 3, 10, 9, 4, 11 };

    // Number of each tile type on the board:
    public final static int NUM_WOOD_TILE = 4;
    public final static int NUM_BRICK_TILE = 3;
    public final static int NUM_WHEAT_TILE = 4;
    public final static int NUM_SHEEP_TILE = 4;
    public final static int NUM_ORE_TILE = 3;
    public final static int NUM_DESERT_TILE = 1;

    // How many resources should players start with (Beware of changing this.
    // Wildcards!):
    public final static int INITIAL_RESOURCES = 0;

    // Building costs:
    public final static Map<Resource, Integer> CITY_COST = ImmutableMap.of(
            Resource.WHEAT, 2, Resource.ORE, 3);
    public final static Map<Resource, Integer> ROAD_COST = ImmutableMap.of(
            Resource.BRICK, 1, Resource.WOOD, 1);
    public final static Map<Resource, Integer> DEV_COST = ImmutableMap.of(
            Resource.WHEAT, 1, Resource.SHEEP, 1, Resource.ORE, 1);
    public final static Map<Resource, Integer> SETTLEMENT_COST = ImmutableMap.of(
            Resource.BRICK, 1, Resource.SHEEP, 1, Resource.WHEAT, 1,
            Resource.WOOD, 1);

    // Bank rates for trading in basic game:
    public final static int BANK_RATE = 4;
    public final static int WILDCARD_RATE = 3;
    public final static Map<Resource, Integer> PORT_RATES = new ImmutableMap.Builder<Resource, Integer>()
            .put(Resource.BRICK, 2).put(Resource.ORE, 2).put(Resource.SHEEP, 2)
            .put(Resource.WHEAT, 2).put(Resource.WOOD, 2)
            .put(Resource.WILDCARD, 3).build();

    // Port Resource Order
    public final static Resource[] PORT_ORDER = { Resource.WILDCARD,
            Resource.SHEEP, Resource.WILDCARD, Resource.WHEAT, Resource.BRICK,
            Resource.WILDCARD, Resource.ORE, Resource.WILDCARD, Resource.WOOD };

    // Development Card Deck:
    public final static int NUM_KNIGHTS = 14;
    public final static int NUM_POINTS = 5;
    public final static int NUM_YOP = 2;
    public final static int NUM_MONOPOLY = 2;
    public final static int NUM_ROADBUILDING = 2;

    // Default number of players
    public static final int DEFAULT_NUM_PLAYERS = 4;

    // Largest Army & Longest Road Threshold
    public static final int LARGEST_ARMY_THRESH = 3;
    public static final int LONGEST_ROAD_THRESH = 5;

    // Point values
    public static final int SETTLEMENT_POINT_VAL = 1;
    public static final int CITY_POINT_VAL = 2;
    public static final int LONGEST_ROAD_POINT_VAL = 2;
    public static final int LARGEST_ARMY_POINT_VAL = 2;
    public static final double DROP_CARDS_THRESH = 7;
    public static final int WINNING_POINT_COUNT = 10;

    // Colors
    public static final String RED = "0xff0000ff";
    public static final String BLUE = "0x0000ffff";
    public static final String WHITE = "0xffffffff";
    public static final String BROWN = "0xd2691eff";

}