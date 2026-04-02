package org.example.platform.server.websocket;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.io.IOException;
import java.util.concurrent.CopyOnWriteArraySet;
import org.example.platform.protocol.game.GameSnapshotResponse;
import org.example.platform.server.gamehost.HostedGameInstance;
import org.example.platform.server.gamehost.HostedGameRegistry;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;

@Component
public class GameUpdatesBroadcaster {

    private final ObjectMapper objectMapper;
    private final HostedGameRegistry hostedGameRegistry;
    private final CopyOnWriteArraySet<GameSessionSubscription> sessions = new CopyOnWriteArraySet<>();

    public GameUpdatesBroadcaster(ObjectMapper objectMapper, HostedGameRegistry hostedGameRegistry) {
        this.objectMapper = objectMapper;
        this.hostedGameRegistry = hostedGameRegistry;
    }

    public void register(WebSocketSession session, long roomId, long userId) {
        sessions.add(new GameSessionSubscription(session, roomId, userId));
    }

    public void unregister(WebSocketSession session) {
        sessions.removeIf(subscription -> subscription.session().getId().equals(session.getId()));
    }

    public void publishRoom(long roomId) {
        HostedGameInstance game = hostedGameRegistry.findByRoomId(roomId);
        if (game == null) {
            return;
        }
        for (GameSessionSubscription subscription : sessions) {
            if (subscription.roomId() != roomId) {
                continue;
            }
            WebSocketSession session = subscription.session();
            if (!session.isOpen()) {
                sessions.remove(subscription);
                continue;
            }
            sendSnapshot(session, game, subscription.userId());
        }
    }

    public void sendInitial(WebSocketSession session, long roomId, long userId) {
        HostedGameInstance game = hostedGameRegistry.findByRoomId(roomId);
        if (game != null) {
            sendSnapshot(session, game, userId);
        }
    }

    private void sendSnapshot(WebSocketSession session, HostedGameInstance game, long userId) {
        try {
            String payload = objectMapper.writeValueAsString(new GameSnapshotResponse(
                    game.roomId(),
                    game.gameType(),
                    objectMapper.valueToTree(game.snapshotFor(userId))
            ));
            session.sendMessage(new TextMessage(payload));
        } catch (IOException exception) {
            unregister(session);
        }
    }

    private record GameSessionSubscription(WebSocketSession session, long roomId, long userId) {
    }
}
