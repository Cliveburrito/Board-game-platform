package org.example.platform.server.gamehost.connect4;

import com.fasterxml.jackson.databind.JsonNode;
import java.util.List;
import org.example.games.connect4.core.model.Connect4Cell;
import org.example.platform.protocol.game.connect4.Connect4DropDiscCommand;
import org.example.platform.protocol.game.connect4.Connect4Snapshot;
import org.example.games.connect4.core.session.Connect4GameSession;
import org.example.platform.protocol.game.GameType;
import org.example.platform.server.gamehost.HostedGameInstance;
import org.example.platform.server.room.PlatformRoom;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

public final class Connect4HostedGameInstance implements HostedGameInstance {

    private final PlatformRoom room;
    private final Connect4GameSession gameSession;

    public Connect4HostedGameInstance(PlatformRoom room) {
        this.room = room;
        this.gameSession = new Connect4GameSession();
    }

    @Override
    public GameType gameType() {
        return GameType.CONNECT4;
    }

    @Override
    public long roomId() {
        return room.id();
    }

    @Override
    public Object snapshotFor(long userId) {
        return snapshot(userId);
    }

    @Override
    public Object handleCommand(long userId, String commandType, JsonNode payload) {
        if (!"connect4.dropDisc".equals(commandType)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Unsupported Connect 4 command");
        }
        List<Long> players = List.copyOf(room.memberUserIds());
        int playerIndex = players.indexOf(userId);
        if (playerIndex < 0 || playerIndex > 1) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Only the first two room members can play");
        }

        Connect4Cell expectedPlayer = playerIndex == 0 ? Connect4Cell.RED : Connect4Cell.YELLOW;
        if (gameSession.state().currentPlayer() != expectedPlayer) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "It is not your turn");
        }

        Connect4DropDiscCommand command;
        try {
            command = new com.fasterxml.jackson.databind.ObjectMapper().treeToValue(payload, Connect4DropDiscCommand.class);
        } catch (com.fasterxml.jackson.core.JsonProcessingException exception) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid Connect 4 command payload");
        }
        try {
            gameSession.playColumn(command.column());
            return snapshot(userId);
        } catch (IllegalArgumentException | IllegalStateException exception) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, exception.getMessage());
        }
    }

    private Connect4Snapshot snapshot(long userId) {
        String yourDisc = switch (room.memberUserIds().indexOf(userId)) {
            case 0 -> "RED";
            case 1 -> "YELLOW";
            default -> "EMPTY";
        };
        return new Connect4Snapshot(
                java.util.stream.IntStream.range(0, org.example.games.connect4.core.model.Connect4State.ROWS)
                        .mapToObj(row -> java.util.stream.IntStream.range(0, org.example.games.connect4.core.model.Connect4State.COLUMNS)
                                .mapToObj(column -> gameSession.state().cellAt(row, column).name())
                                .toList())
                        .toList(),
                gameSession.state().currentPlayer().name(),
                gameSession.state().winner().name(),
                gameSession.state().draw(),
                yourDisc
        );
    }
}
