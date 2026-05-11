package org.example.games.catan.client.graphics;

import javafx.scene.image.Image;
import javafx.scene.paint.Color;
import org.example.games.catan.core.Settings;
import org.example.games.catan.core.models.DevelopmentCard;
import org.example.games.catan.core.models.DevelopmentCardType;
import org.example.games.catan.core.models.Resource;


import java.net.URL;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.Map;

public class TextureLoader {
    private static final Map<Resource, Image> tileTextures = new EnumMap<>(Resource.class);
    private static final Map<Resource, Image> resourceCards = new EnumMap<>(Resource.class);

    private static final Map<DevelopmentCardType, Image> developmentCards = new EnumMap<>(DevelopmentCardType.class);
    private static final Map<String , Image> infoBuild = new HashMap<>();
    private static Image largestArmy;
    private static Image longestRoad;
    private static Image coastline;
    private static Image harbors;
    private static Image pier;
    private static Image robber;
    private static Image items;
    private static Image deck;


    public static void loadAll() {
        try {
            deck = loadImage("deck.png");
            items = loadImage("items.png");
            robber = loadImage("robber_pawn.png");
            harbors = loadImage("harbors.png");
            coastline = loadImage("coastline.png");
            largestArmy = loadImage("largestarmy.jpg");
            longestRoad = loadImage("longestroad.jpg");
            pier = loadImage("littleharbor.png");
            tileTextures.put(Resource.WOOD,   loadImage("wood.png"));
            tileTextures.put(Resource.BRICK,  loadImage("brick.png"));
            tileTextures.put(Resource.SHEEP,  loadImage("sheep.png"));
            tileTextures.put(Resource.WHEAT,  loadImage("wheat.png"));
            tileTextures.put(Resource.ORE,    loadImage("ore.png"));
            tileTextures.put(Resource.DESERT, loadImage("desert.png"));
            resourceCards.put(Resource.WOOD , loadImage("woodcard.png"));
            resourceCards.put(Resource.BRICK , loadImage("brickcard.png"));
            resourceCards.put(Resource.SHEEP , loadImage("woolcard.png"));
            resourceCards.put(Resource.WHEAT , loadImage("wheatcard.png"));
            resourceCards.put(Resource.ORE , loadImage("orecard.png"));
            developmentCards.put(DevelopmentCardType.VP_GREAT_HALL, loadImage("greathall.jpg"));
            developmentCards.put(DevelopmentCardType.VP_CHAPEL, loadImage("chapel.jpg"));
            developmentCards.put(DevelopmentCardType.VP_LIBRARY, loadImage("library.jpg"));
            developmentCards.put(DevelopmentCardType.VP_MARKET, loadImage("market.jpg"));
            developmentCards.put(DevelopmentCardType.VP_UNIVERSITY, loadImage("university.jpg"));
            developmentCards.put(DevelopmentCardType.MONOPOLY, loadImage("monopoly.jpg"));
            developmentCards.put(DevelopmentCardType.KNIGHT, loadImage("knight.jpg"));
            developmentCards.put(DevelopmentCardType.ROAD_BUILDING, loadImage("roadbuilding.jpg"));
            developmentCards.put(DevelopmentCardType.YEAR_OF_PLENTY, loadImage("yearofplenty.jpg"));
            infoBuild.put(Settings.RED, loadImage("costsred.jpg"));
            infoBuild.put(Settings.BLUE, loadImage("costsblue.jpg"));
            infoBuild.put(Settings.WHITE, loadImage("costswhite.jpg"));
            infoBuild.put(Settings.BROWN, loadImage("costsyellow.jpg"));


            System.out.println("Catan textures loaded successfully");
        } catch (Exception e) {
            System.err.println("Error loading textures: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private static Image loadImage(String fileName) {
        String path = "/org/example/games/catan/client/assets/" + fileName;
        URL url = TextureLoader.class.getResource(path);
        if (url == null) {
            System.err.println("FATAL: Could not find image resource " + path);
            return null;
        }
        Image img = new Image(url.toExternalForm());
        if (img.isError()) {
            System.err.println("FATAL: Could not load image at " + path);
            System.err.println("Reason: " + img.getException());
        }
        return img;
    }

    public static Image getDevelopmentCard(DevelopmentCardType developmentCardType) {
        return developmentCards.get(developmentCardType);
    }
    public static Image getItems() { return items; }
    public static Image getDeck() { return deck; }
    public static Image getRobber() { return robber; }
    public static Image getInfoBuild(String color) { return infoBuild.get(color); }
    public static Image getResourceCard(Resource resource) { return resourceCards.get(resource); }
    public static Image getTile(Resource resource) { return tileTextures.get(resource); }
    public static Image getHarbors() { return harbors; }
    public static Image getCoastline() { return coastline; }
    public static Image getPier() { return pier; }
    public static Image getLargestArmy() { return largestArmy; }
    public static Image getLongestRoad() { return longestRoad; }

    private void loadResourcesForAnimation() {

    }
}
