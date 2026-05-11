package org.example.games.catan.core.models;

public class DevelopmentCard {
    private final DevelopmentCardType type;
    private boolean isPlayed = false;
    private boolean playableThisTurn = false; // The "Golden" flag

    public DevelopmentCard(DevelopmentCardType type) {
        this.type = type;
        // Default is false because you can't play it the turn you buy it
    }

    // --- Logic ---

    public boolean canBePlayed() {
        // 1. VPs are never "played" as actions
        if (type.isVictoryPoint()) return false;
        // 2. Must be unlocked AND not used yet
        return playableThisTurn && !isPlayed;
    }

    public void setPlayable(boolean status) {
        this.playableThisTurn = status;
    }

    public void markAsPlayed() {
        this.isPlayed = true;
    }

    // --- Getters ---
    public DevelopmentCardType getType() { return type; }
    public boolean isPlayed() { return isPlayed; }
    public boolean isVictoryPoint() { return type.isVictoryPoint(); }
}