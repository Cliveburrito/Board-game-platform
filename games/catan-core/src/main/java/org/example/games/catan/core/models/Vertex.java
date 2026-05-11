package org.example.games.catan.core.models;

import java.util.ArrayList;
import java.util.List;

/**
 * PURE JAVA Vertex model.
 * * Removed ObjectProperty and SimpleObjectProperty.
 * This class is now a lightweight data container suitable for
 * fast graph traversals and server-side logic.
 */
public class Vertex {

    // ---------------------------------------------------
    // CORE STATE
    // ---------------------------------------------------

    private final int id;
    private BuildingLevel buildingLevel;
    private Player owner;
    private Port port; // Nullable if no port exists at this vertex

    // ---------------------------------------------------
    // STATIC / GRAPH DATA
    // ---------------------------------------------------

    private final List<Tile> adjacentTiles = new ArrayList<>();
    private VertexKey vKey;

    // ---------------------------------------------------
    // CONSTRUCTORS
    // ---------------------------------------------------

    public Vertex(int id, BuildingLevel buildingLevel, Player owner, VertexKey vKey, Port port) {
        this.id = id;
        this.buildingLevel = (buildingLevel != null) ? buildingLevel : BuildingLevel.EMPTY;
        this.owner = owner;
        this.vKey = vKey;
        this.port = port;
    }

    public Vertex(int id, VertexKey vKey) {
        this.id = id;
        this.vKey = vKey;
        this.buildingLevel = BuildingLevel.EMPTY;
        this.owner = null;
        this.port = null;
    }

    // ---------------------------------------------------
    // BUILDING LEVEL
    // ---------------------------------------------------

    public BuildingLevel getBuildingLevel() {
        return buildingLevel;
    }

    public void setBuildingLevel(BuildingLevel buildingLevel) {
        this.buildingLevel = buildingLevel;
    }

    // ---------------------------------------------------
    // OWNER
    // ---------------------------------------------------

    public Player getOwner() {
        return owner;
    }

    public void setOwner(Player owner) {
        this.owner = owner;
    }

    // ---------------------------------------------------
    // KEY
    // ---------------------------------------------------

    public VertexKey getvKey() {
        return vKey;
    }

    public int getId() { return id; }

    public void setvKey(VertexKey vKey) {
        this.vKey = vKey;
    }

    // ---------------------------------------------------
    // ADJACENT TILES
    // ---------------------------------------------------

    public List<Tile> getAdjacentTiles() {
        // Return a copy or unmodifiable list to maintain encapsulation
        return List.copyOf(adjacentTiles);
    }

    public void addAdjacentTile(Tile tile) {
        if (!adjacentTiles.contains(tile)) {
            adjacentTiles.add(tile);
        }
    }

    // ---------------------------------------------------
    // PORT
    // ---------------------------------------------------

    public boolean isPort() {
        return port != null;
    }

    public Port getPort() {
        return port;
    }

    public void setPort(Port port) {
        this.port = port;
    }
}
