package org.example.platform.server.websocket;

import java.net.URI;
import java.util.HashMap;
import java.util.Map;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.CloseStatus;
import org.springframework.web.socket.WebSocketSession;
import org.springframework.web.socket.handler.TextWebSocketHandler;

@Component
public class GameUpdatesWebSocketHandler extends TextWebSocketHandler {

    private static final String ROOM_ID = "roomId";
    private static final String USER_ID = "userId";

    private final GameUpdatesBroadcaster broadcaster;

    public GameUpdatesWebSocketHandler(GameUpdatesBroadcaster broadcaster) {
        this.broadcaster = broadcaster;
    }

    @Override
    public void afterConnectionEstablished(WebSocketSession session) {
        Map<String, String> params = parseQuery(session.getUri());
        long roomId = Long.parseLong(params.getOrDefault(ROOM_ID, "0"));
        long userId = Long.parseLong(params.getOrDefault(USER_ID, "0"));
        session.getAttributes().put(ROOM_ID, roomId);
        session.getAttributes().put(USER_ID, userId);
        broadcaster.register(session, roomId, userId);
        broadcaster.sendInitial(session, roomId, userId);
    }

    @Override
    public void afterConnectionClosed(WebSocketSession session, CloseStatus status) {
        broadcaster.unregister(session);
    }

    private Map<String, String> parseQuery(URI uri) {
        Map<String, String> params = new HashMap<>();
        if (uri == null || uri.getQuery() == null || uri.getQuery().isBlank()) {
            return params;
        }
        for (String pair : uri.getQuery().split("&")) {
            String[] parts = pair.split("=", 2);
            if (parts.length == 2) {
                params.put(parts[0], parts[1]);
            }
        }
        return params;
    }
}
