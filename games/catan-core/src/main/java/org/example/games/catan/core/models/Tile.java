package org.example.games.catan.core.models;

import java.util.Collections;
import java.util.List;

/**
 * PURE JAVA Tile model.
 * Removed all JavaFX properties (IntegerProperty, ObjectProperty, BooleanProperty).
 * Now a lightweight data structure representing a hexagonal land or desert tile.
 */
public class Tile {
    private final int id;

    // Immutable board position
    private final Coordinates coordinates;

    // Adjacent geometry (set during board initialization)
    private List<Vertex> vertices;
    private List<Edge> edges;

    // --- CORE STATE ---
    private int number;          // The dice roll number (2-12)
    private Resource resource;   // WOOD, BRICK, etc.
    private boolean hasRobber;   // Is the robber currently here?

    // ---------------------------------------------------
    // CONSTRUCTOR
    // ---------------------------------------------------

    public Tile(int id, int number, Resource resource, int row, int col, boolean hasRobber) {
        this.id = id;
        this.coordinates = new Coordinates(row, col);
        this.number = number;
        this.resource = resource;
        this.hasRobber = hasRobber;
    }

    // ---------------------------------------------------
    // COORDINATES
    // ---------------------------------------------------

    public Coordinates getCoordinates() {
        return coordinates;
    }

    public int getId() { return id; }

    public int getRow() {
        return coordinates.getRow();
    }

    public int getCol() {
        return coordinates.getCol();
    }

    // ---------------------------------------------------
    // ADJACENT GEOMETRY
    // ---------------------------------------------------

    public List<Edge> getEdges() {
        return edges != null ? Collections.unmodifiableList(edges) : null;
    }

    public void setEdges(List<Edge> edges) {
        this.edges = edges;
    }

    public List<Vertex> getVertices() {
        return vertices != null ? Collections.unmodifiableList(vertices) : null;
    }

    public void setVertices(List<Vertex> vertices) {
        this.vertices = vertices;
    }

    // ---------------------------------------------------
    // STATE GETTERS & SETTERS
    // ---------------------------------------------------

    public boolean hasRobber() {
        return hasRobber;
    }

    public void setRobber(boolean hasRobber) {
        this.hasRobber = hasRobber;
    }

    public Resource getResource() {
        return resource;
    }

    public void setResource(Resource resource) {
        this.resource = resource;
    }

    public int getNumber() {
        return number;
    }

    public void setNumber(int number) {
        this.number = number;
    }
}
