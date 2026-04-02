package org.example.platform.server.gamehost;

import com.fasterxml.jackson.databind.JsonNode;
import java.util.Map;
import org.example.platform.protocol.game.GameType;

public interface HostedGameInstance {

    GameType gameType();

    long roomId();

    Object snapshotFor(long userId);

    default Object handleCommand(long userId, String commandType, JsonNode payload) {
        throw new UnsupportedOperationException("Command handling is not implemented yet");
    }

    default Map<String, Object> metadata() {
        return Map.of();
    }
}
