package org.example.games.catan.core;

import org.example.games.catan.core.engine.GameEngine;
import org.example.games.catan.core.models.Bank;
import org.example.games.catan.core.models.Board;
import org.example.games.catan.core.models.Player;

import java.util.ArrayList;
import java.util.List;

final class GameEngineTestSupport {
    private GameEngineTestSupport() {}

    static GameEngine createEngine(int playerCount) {
        Board board = new Board();
        board.initBoard();

        List<Player> players = new ArrayList<>();
        for (int i = 1; i <= playerCount; i++) {
            players.add(new Player("Player " + i, "#00000" + i));
        }

        return new GameEngine(board, players, new Bank());
    }
}
