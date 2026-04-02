package org.example.games.connect4.core.session;

import org.example.games.connect4.core.model.Connect4State;

public final class Connect4GameSession {

    private final Connect4State state = new Connect4State();

    public Connect4State state() {
        return state;
    }

    public int playColumn(int column) {
        return state.playColumn(column);
    }
}
