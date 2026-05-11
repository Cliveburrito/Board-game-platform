package org.example.games.catan.core.models;

public enum Resource {
    BRICK(1), WOOD(2), SHEEP(3), WHEAT(4), ORE(5), DESERT(6), WILDCARD(7);

    private final int id;

    Resource(int id) {
        this.id = id;
    }

    public int getId() {return id;}

    public static Resource fromId(int id) {
        for(Resource rt : values()) {
            if(rt.id == id) {
                return rt;
            }
        }
        return null;
    }
}
