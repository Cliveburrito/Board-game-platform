package org.example.client.desktop.transport.websocket;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.WebSocket;
import java.util.List;
import java.util.concurrent.CompletionStage;
import java.util.function.Consumer;
import javafx.application.Platform;
import org.example.client.desktop.transport.PlatformClientException;
import org.example.platform.protocol.room.RoomSummary;

public final class RoomUpdatesClient implements AutoCloseable {

    private final ObjectMapper objectMapper = new ObjectMapper();
    private WebSocket webSocket;

    public void connect(String baseHttpUrl, Consumer<List<RoomSummary>> onRooms, Consumer<String> onError) {
        close();
        String websocketUrl = baseHttpUrl.replaceFirst("^http", "ws") + "/ws/rooms";
        HttpClient.newHttpClient()
                .newWebSocketBuilder()
                .buildAsync(URI.create(websocketUrl), new Listener(onRooms, onError))
                .whenComplete((socket, throwable) -> {
                    if (throwable != null) {
                        Platform.runLater(() -> onError.accept("Room updates unavailable: " + throwable.getMessage()));
                        return;
                    }
                    webSocket = socket;
                });
    }

    @Override
    public void close() {
        if (webSocket != null) {
            webSocket.sendClose(WebSocket.NORMAL_CLOSURE, "bye");
            webSocket = null;
        }
    }

    private final class Listener implements WebSocket.Listener {

        private final Consumer<List<RoomSummary>> onRooms;
        private final Consumer<String> onError;
        private final StringBuilder buffer = new StringBuilder();

        private Listener(Consumer<List<RoomSummary>> onRooms, Consumer<String> onError) {
            this.onRooms = onRooms;
            this.onError = onError;
        }

        @Override
        public CompletionStage<?> onText(WebSocket webSocket, CharSequence data, boolean last) {
            buffer.append(data);
            if (last) {
                try {
                    List<RoomSummary> rooms = objectMapper.readValue(buffer.toString(), new TypeReference<>() {
                    });
                    Platform.runLater(() -> onRooms.accept(rooms));
                } catch (Exception exception) {
                    Platform.runLater(() -> onError.accept("Failed to read room updates"));
                } finally {
                    buffer.setLength(0);
                }
            }
            webSocket.request(1);
            return null;
        }

        @Override
        public void onError(WebSocket webSocket, Throwable error) {
            Platform.runLater(() -> onError.accept("Room updates unavailable: " + error.getMessage()));
        }

        @Override
        public void onOpen(WebSocket webSocket) {
            webSocket.request(1);
            WebSocket.Listener.super.onOpen(webSocket);
        }
    }
}
