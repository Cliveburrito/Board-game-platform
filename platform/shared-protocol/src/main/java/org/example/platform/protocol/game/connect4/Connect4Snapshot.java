package org.example.platform.protocol.game.connect4;

import java.util.List;

public record Connect4Snapshot(
        List<List<String>> board,
        String currentPlayer,
        String winner,
        boolean draw,
        String yourDisc
) {
}
