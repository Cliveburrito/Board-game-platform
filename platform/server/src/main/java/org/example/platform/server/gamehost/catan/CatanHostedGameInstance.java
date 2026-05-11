package org.example.platform.server.gamehost.catan;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;
import org.example.games.catan.core.Settings;
import org.example.games.catan.core.commands.GameCommand;
import org.example.games.catan.core.commands.GameCommandTypes;
import org.example.games.catan.core.engine.GameEngine;
import org.example.games.catan.core.models.Bank;
import org.example.games.catan.core.models.Board;
import org.example.games.catan.core.models.Player;
import org.example.games.catan.core.protocol.CommandResult;
import org.example.games.catan.core.protocol.HostedCatanSnapshot;
import org.example.games.catan.core.server.GameSession;
import org.example.platform.protocol.game.GameType;
import org.example.platform.server.gamehost.HostedGameInstance;
import org.example.platform.server.room.PlatformRoom;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

public final class CatanHostedGameInstance implements HostedGameInstance {

    private static final List<String> PLAYER_COLORS = List.of(Settings.RED, Settings.BLUE, Settings.WHITE, Settings.BROWN);

    private final PlatformRoom room;
    private final GameSession gameSession;
    private final ObjectMapper objectMapper = new ObjectMapper();

    public CatanHostedGameInstance(PlatformRoom room) {
        this.room = room;
        this.gameSession = createSession(room);
    }

    @Override
    public GameType gameType() {
        return GameType.CATAN;
    }

    @Override
    public long roomId() {
        return room.id();
    }

    @Override
    public Object snapshotFor(long userId) {
        return new HostedCatanSnapshot(gameSession.getSnapshot(), gameSession.getBoardGeometry());
    }

    @Override
    public Object handleCommand(long userId, String commandType, JsonNode payload) {
        ensureRoomMember(userId);
        GameCommand command = readCommand(commandType, payload);
        ensureRequestedUserControlsCommand(userId, command);
        try {
            CommandResult result = gameSession.handleCommand(command);
            if (!result.accepted()) {
                throw new ResponseStatusException(HttpStatus.CONFLICT, result.errorMessage());
            }
            return snapshotFor(userId);
        } catch (IllegalArgumentException | IllegalStateException exception) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, exception.getMessage());
        }
    }

    @Override
    public Map<String, Object> metadata() {
        return Map.of(
                "hostUserId", room.hostUserId(),
                "playerCount", room.memberUserIds().size()
        );
    }

    private static GameSession createSession(PlatformRoom room) {
        Board board = new Board();
        board.initBoard();

        AtomicInteger colorIndex = new AtomicInteger();
        List<Player> players = room.memberUserIds().stream()
                .limit(PLAYER_COLORS.size())
                .map(userId -> new Player(Math.toIntExact(userId), "Player " + userId,
                        PLAYER_COLORS.get(colorIndex.getAndIncrement())))
                .toList();

        if (players.isEmpty()) {
            players = List.of(new Player(Math.toIntExact(room.hostUserId()), "Player " + room.hostUserId(), Settings.RED));
        }

        return new GameSession(new GameEngine(board, players, new Bank()));
    }

    private GameCommand readCommand(String commandType, JsonNode payload) {
        try {
            return objectMapper.treeToValue(payload, GameCommandTypes.commandClassFor(commandType));
        } catch (IllegalArgumentException exception) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, exception.getMessage());
        } catch (JsonProcessingException exception) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid Catan command payload");
        }
    }

    private void ensureRoomMember(long userId) {
        if (!room.hasMember(userId)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Only room members can play Catan");
        }
    }

    private static void ensureRequestedUserControlsCommand(long userId, GameCommand command) {
        int playerId = Math.toIntExact(userId);
        int commandPlayerId = switch (command) {
            case GameCommand.RollDice c -> c.playerId();
            case GameCommand.EndTurn c -> c.playerId();
            case GameCommand.BuildRoad c -> c.playerId();
            case GameCommand.BuildSettlement c -> c.playerId();
            case GameCommand.BuildCity c -> c.playerId();
            case GameCommand.MoveRobber c -> c.playerId();
            case GameCommand.StealResource c -> c.robberId();
            case GameCommand.DropCards c -> c.playerId();
            case GameCommand.BankTrade c -> c.playerId();
            case GameCommand.BuyDevelopmentCard c -> c.playerId();
            case GameCommand.PlayKnight c -> c.playerId();
            case GameCommand.PlayRoadBuilding c -> c.playerId();
            case GameCommand.PlayMonopoly c -> c.playerId();
            case GameCommand.PlayYearOfPlenty c -> c.playerId();
            case GameCommand.ProposeTrade c -> c.playerId();
            case GameCommand.AcceptTrade c -> c.playerId();
            case GameCommand.DeclineTrade c -> c.playerId();
            case GameCommand.ExecuteTrade c -> c.playerId();
            case GameCommand.CancelTrade c -> c.playerId();
        };
        if (commandPlayerId != playerId) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Cannot submit a command for another Catan player");
        }
    }
}
