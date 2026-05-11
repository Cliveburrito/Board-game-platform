package org.example.games.catan.core.models;

public class Port {
    private final Resource resource; // e.g., Resource.ORE or Resource.WILDCARD
    private final int rate;           // 2 or 3

    public Port(Resource resource, int rate) {
        this.resource = resource;
        this.rate = rate;
    }

    public Resource getResource() { return resource; }
    public int getRate() { return rate; }

    public boolean isWildcard() {
        return resource == Resource.WILDCARD;
    }
}
