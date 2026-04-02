package org.example.platform.server.config;

import org.example.platform.server.websocket.RoomUpdatesWebSocketHandler;
import org.example.platform.server.websocket.GameUpdatesWebSocketHandler;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.socket.config.annotation.EnableWebSocket;
import org.springframework.web.socket.config.annotation.WebSocketConfigurer;
import org.springframework.web.socket.config.annotation.WebSocketHandlerRegistry;

@Configuration
@EnableWebSocket
public class WebSocketConfig implements WebSocketConfigurer {

    private final RoomUpdatesWebSocketHandler roomUpdatesWebSocketHandler;
    private final GameUpdatesWebSocketHandler gameUpdatesWebSocketHandler;

    public WebSocketConfig(RoomUpdatesWebSocketHandler roomUpdatesWebSocketHandler,
                           GameUpdatesWebSocketHandler gameUpdatesWebSocketHandler) {
        this.roomUpdatesWebSocketHandler = roomUpdatesWebSocketHandler;
        this.gameUpdatesWebSocketHandler = gameUpdatesWebSocketHandler;
    }

    @Override
    public void registerWebSocketHandlers(WebSocketHandlerRegistry registry) {
        registry.addHandler(roomUpdatesWebSocketHandler, "/ws/rooms").setAllowedOrigins("*");
        registry.addHandler(gameUpdatesWebSocketHandler, "/ws/games").setAllowedOrigins("*");
    }
}
