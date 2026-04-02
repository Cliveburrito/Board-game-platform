package org.example.platform.server.gamehost;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.example.platform.protocol.game.GameCommandRequest;
import org.example.platform.protocol.game.GameSnapshotResponse;
import org.example.platform.server.websocket.GameUpdatesBroadcaster;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class GameService {

    private final HostedGameRegistry hostedGameRegistry;
    private final ObjectMapper objectMapper;
    private final GameUpdatesBroadcaster gameUpdatesBroadcaster;

    public GameService(HostedGameRegistry hostedGameRegistry, ObjectMapper objectMapper, GameUpdatesBroadcaster gameUpdatesBroadcaster) {
        this.hostedGameRegistry = hostedGameRegistry;
        this.objectMapper = objectMapper;
        this.gameUpdatesBroadcaster = gameUpdatesBroadcaster;
    }

    public GameSnapshotResponse snapshot(long roomId, long userId) {
        HostedGameInstance game = requireGame(roomId);
        return toResponse(game, game.snapshotFor(userId));
    }

    public GameSnapshotResponse handleCommand(long roomId, GameCommandRequest request) {
        HostedGameInstance game = requireGame(roomId);
        if (game.gameType() != request.gameType()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Game type does not match room");
        }
        Object snapshot = game.handleCommand(request.requestedByUserId(), request.commandType(), request.payload());
        gameUpdatesBroadcaster.publishRoom(roomId);
        return toResponse(game, snapshot);
    }

    private HostedGameInstance requireGame(long roomId) {
        HostedGameInstance game = hostedGameRegistry.findByRoomId(roomId);
        if (game == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "No hosted game is running for this room");
        }
        return game;
    }

    private GameSnapshotResponse toResponse(HostedGameInstance game, Object payload) {
        JsonNode node = objectMapper.valueToTree(payload);
        return new GameSnapshotResponse(game.roomId(), game.gameType(), node);
    }
}
