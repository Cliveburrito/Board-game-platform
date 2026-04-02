package org.example.games.connect4.core.model;

public enum Connect4Cell {
    EMPTY,
    RED,
    YELLOW;

    public Connect4Cell nextPlayer() {
        return this == RED ? YELLOW : RED;
    }
}
