package org.example.games.catan.core.models;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * PURE JAVA Edge model.
 * Removed BooleanProperty and ObjectProperty.
 * Optimized for graph traversal and server-side state management.
 */
public class Edge {
    private final int id;

    // Adjacent tiles (static board geometry)
    private final List<Tile> adjacentTiles = new ArrayList<>();

    // --- CORE STATE ---
    private Player owner;      // Nullable if no road exists
    private boolean hasRoad;   // Whether a road exists on this edge

    // --- STATIC DATA ---
    private PathKey pathKey;

    // ---------------------------------------------------
    // CONSTRUCTORS
    // ---------------------------------------------------

    public Edge(int id, PathKey pathKey) {
        this.id = id;
        this.pathKey = pathKey;
        this.hasRoad = false;
        this.owner = null;
    }

    public Edge(int id, PathKey pathKey, boolean hasRoad, Player owner) {
        this.id = id;
        this.pathKey = pathKey;
        this.hasRoad = hasRoad;
        this.owner = owner;
    }

    // ---------------------------------------------------
    // OWNER
    // ---------------------------------------------------

    public Player getOwner() {
        return owner;
    }

    public void setOwner(Player owner) {
        this.owner = owner;
        // Logic sync: if an owner is set, a road must exist.
        if (owner != null) {
            this.hasRoad = true;
        }
    }

    // ---------------------------------------------------
    // ROAD STATE
    // ---------------------------------------------------

    public boolean hasRoad() {
        return hasRoad;
    }

    /**
     * Called when a road is built on this edge.
     */
    public void paveRoad(Player roadOwner) {
        this.hasRoad = true;
        this.owner = roadOwner;
    }

    // ---------------------------------------------------
    // PATH KEY
    // ---------------------------------------------------

    public PathKey getPathKey() {
        return pathKey;
    }

    public int getId() { return id; }

    public void setPathKey(PathKey pathKey) {
        this.pathKey = pathKey;
    }

    // ---------------------------------------------------
    // ADJACENT TILES
    // ---------------------------------------------------

    public void addAdjacentTile(Tile tile) {
        if (!adjacentTiles.contains(tile)) {
            adjacentTiles.add(tile);
        }
    }

    public List<Tile> getAdjacentTiles() {
        return Collections.unmodifiableList(adjacentTiles);
    }

    // ---------------------------------------------------
    // GRAPH HELPERS
    // ---------------------------------------------------

    public boolean isConnectedTo(Vertex target) {
        return pathKey.getV1().equals(target) ||
                pathKey.getV2().equals(target);
    }

    public Vertex getOppositeVertex(Vertex target) {
        if (pathKey.getV1().equals(target)) {
            return pathKey.getV2();
        }
        if (pathKey.getV2().equals(target)) {
            return pathKey.getV1();
        }
        throw new IllegalArgumentException("Vertex is not part of this edge!");
    }
}
