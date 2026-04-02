package org.example.client.desktop.transport.websocket;

import com.fasterxml.jackson.databind.ObjectMapper;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.WebSocket;
import java.util.concurrent.CompletionStage;
import java.util.function.Consumer;
import javafx.application.Platform;
import org.example.platform.protocol.game.GameSnapshotResponse;

public final class GameUpdatesClient implements AutoCloseable {

    private final ObjectMapper objectMapper = new ObjectMapper();
    private WebSocket webSocket;

    public void connect(String baseHttpUrl, long roomId, long userId,
                        Consumer<GameSnapshotResponse> onSnapshot, Consumer<String> onError) {
        close();
        String websocketUrl = baseHttpUrl.replaceFirst("^http", "ws") + "/ws/games?roomId=" + roomId + "&userId=" + userId;
        HttpClient.newHttpClient()
                .newWebSocketBuilder()
                .buildAsync(URI.create(websocketUrl), new Listener(onSnapshot, onError))
                .whenComplete((socket, throwable) -> {
                    if (throwable != null) {
                        Platform.runLater(() -> onError.accept("Game updates unavailable: " + throwable.getMessage()));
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

        private final Consumer<GameSnapshotResponse> onSnapshot;
        private final Consumer<String> onError;
        private final StringBuilder buffer = new StringBuilder();

        private Listener(Consumer<GameSnapshotResponse> onSnapshot, Consumer<String> onError) {
            this.onSnapshot = onSnapshot;
            this.onError = onError;
        }

        @Override
        public CompletionStage<?> onText(WebSocket webSocket, CharSequence data, boolean last) {
            buffer.append(data);
            if (last) {
                try {
                    GameSnapshotResponse snapshot = objectMapper.readValue(buffer.toString(), GameSnapshotResponse.class);
                    Platform.runLater(() -> onSnapshot.accept(snapshot));
                } catch (Exception exception) {
                    Platform.runLater(() -> onError.accept("Failed to read game updates"));
                } finally {
                    buffer.setLength(0);
                }
            }
            webSocket.request(1);
            return null;
        }

        @Override
        public void onError(WebSocket webSocket, Throwable error) {
            Platform.runLater(() -> onError.accept("Game updates unavailable: " + error.getMessage()));
        }

        @Override
        public void onOpen(WebSocket webSocket) {
            webSocket.request(1);
            WebSocket.Listener.super.onOpen(webSocket);
        }
    }
}
