package org.example.platform.server.websocket;

import org.example.platform.server.room.RoomService;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.CloseStatus;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;
import org.springframework.web.socket.handler.TextWebSocketHandler;

@Component
public class RoomUpdatesWebSocketHandler extends TextWebSocketHandler {

    private final RoomUpdatesBroadcaster broadcaster;
    private final RoomService roomService;

    public RoomUpdatesWebSocketHandler(RoomUpdatesBroadcaster broadcaster, RoomService roomService) {
        this.broadcaster = broadcaster;
        this.roomService = roomService;
    }

    @Override
    public void afterConnectionEstablished(WebSocketSession session) throws Exception {
        broadcaster.register(session);
        session.sendMessage(new TextMessage(broadcaster.payloadOf(roomService.listRooms())));
    }

    @Override
    public void afterConnectionClosed(WebSocketSession session, CloseStatus status) {
        broadcaster.unregister(session);
    }
}
