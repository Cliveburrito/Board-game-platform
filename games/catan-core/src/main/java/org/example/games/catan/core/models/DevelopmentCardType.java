package org.example.games.catan.core.models;

public enum DevelopmentCardType {
    // Action Cards
    KNIGHT("Knight", false),
    ROAD_BUILDING("Road Building", false),
    YEAR_OF_PLENTY("Year of Plenty", false),
    MONOPOLY("Monopoly", false),

    // Victory Point Cards (The Subtypes)
    VP_CHAPEL("Chapel", true),
    VP_LIBRARY("Library", true),
    VP_MARKET("Market", true),
    VP_GREAT_HALL("Great Hall", true),
    VP_UNIVERSITY("University", true);

    private final String displayName;
    private final boolean isVictoryPoint;

    DevelopmentCardType(String displayName, boolean isVictoryPoint) {
        this.displayName = displayName;
        this.isVictoryPoint = isVictoryPoint;
    }

    public String getDisplayName() { return displayName; }
    public boolean isVictoryPoint() { return isVictoryPoint; }
}