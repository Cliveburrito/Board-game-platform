package org.example.platform.server.websocket;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.io.IOException;
import java.util.List;
import java.util.concurrent.CopyOnWriteArraySet;
import org.example.platform.protocol.room.RoomSummary;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;

@Component
public class RoomUpdatesBroadcaster {

    private final ObjectMapper objectMapper;
    private final CopyOnWriteArraySet<WebSocketSession> sessions = new CopyOnWriteArraySet<>();

    public RoomUpdatesBroadcaster(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    public void register(WebSocketSession session) {
        sessions.add(session);
    }

    public void unregister(WebSocketSession session) {
        sessions.remove(session);
    }

    public void publish(List<RoomSummary> rooms) {
        String payload = payloadOf(rooms);
        TextMessage message = new TextMessage(payload);
        for (WebSocketSession session : sessions) {
            if (!session.isOpen()) {
                sessions.remove(session);
                continue;
            }
            try {
                session.sendMessage(message);
            } catch (IOException | RuntimeException exception) {
                sessions.remove(session);
            }
        }
    }

    public String payloadOf(List<RoomSummary> rooms) {
        try {
            return objectMapper.writeValueAsString(rooms);
        } catch (JsonProcessingException exception) {
            throw new IllegalStateException("Failed to serialize room updates", exception);
        }
    }
}
