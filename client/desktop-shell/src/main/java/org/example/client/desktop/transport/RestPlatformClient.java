package org.example.client.desktop.transport;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.util.List;
import org.example.games.catan.core.commands.GameCommand;
import org.example.games.catan.core.commands.GameCommandTypes;
import org.example.games.catan.core.protocol.HostedCatanSnapshot;
import org.example.platform.protocol.auth.LoginRequest;
import org.example.platform.protocol.auth.LoginResponse;
import org.example.platform.protocol.auth.LogoutRequest;
import org.example.platform.protocol.auth.RegisterRequest;
import org.example.platform.protocol.auth.RegisterResponse;
import org.example.platform.protocol.common.ApiError;
import org.example.platform.protocol.game.GameCommandRequest;
import org.example.platform.protocol.game.GameSnapshotResponse;
import org.example.platform.protocol.game.GameType;
import org.example.platform.protocol.game.connect4.Connect4DropDiscCommand;
import org.example.platform.protocol.game.connect4.Connect4Snapshot;
import org.example.platform.protocol.room.CreateRoomRequest;
import org.example.platform.protocol.room.JoinRoomRequest;
import org.example.platform.protocol.room.LeaveRoomRequest;
import org.example.platform.protocol.room.RoomSummary;
import org.example.platform.protocol.room.StartRoomRequest;

public final class RestPlatformClient {

    private final String baseUrl;
    private final HttpClient httpClient;
    private final ObjectMapper objectMapper;

    public RestPlatformClient(String baseUrl) {
        this.baseUrl = baseUrl;
        this.httpClient = HttpClient.newHttpClient();
        this.objectMapper = new ObjectMapper();
        this.objectMapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
    }

    public RegisterResponse register(RegisterRequest request) {
        return post("/auth/register", request, RegisterResponse.class);
    }

    public String baseUrl() {
        return baseUrl;
    }

    public LoginResponse login(LoginRequest request) {
        return post("/auth/login", request, LoginResponse.class);
    }

    public void logout(LogoutRequest request) {
        post("/auth/logout", request, Void.class);
    }

    public List<RoomSummary> listRooms() {
        HttpRequest request = HttpRequest.newBuilder(URI.create(baseUrl + "/rooms"))
                .GET()
                .build();
        try {
            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
            ensureSuccess(response);
            return objectMapper.readValue(response.body(), new TypeReference<>() {
            });
        } catch (IOException | InterruptedException exception) {
            throw new PlatformClientException("Failed to load rooms", exception);
        }
    }

    public RoomSummary createRoom(CreateRoomRequest request) {
        return post("/rooms", request, RoomSummary.class);
    }

    public RoomSummary getRoom(long roomId) {
        HttpRequest request = HttpRequest.newBuilder(URI.create(baseUrl + "/rooms/" + roomId))
                .GET()
                .build();
        try {
            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
            ensureSuccess(response);
            return objectMapper.readValue(response.body(), RoomSummary.class);
        } catch (IOException | InterruptedException exception) {
            throw new PlatformClientException("Failed to load room " + roomId, exception);
        }
    }

    public RoomSummary joinRoom(long roomId, JoinRoomRequest request) {
        return post("/rooms/" + roomId + "/join", request, RoomSummary.class);
    }

    public void leaveRoom(long roomId, LeaveRoomRequest request) {
        post("/rooms/" + roomId + "/leave", request, Void.class);
    }

    public RoomSummary startRoom(long roomId, StartRoomRequest request) {
        return post("/rooms/" + roomId + "/start", request, RoomSummary.class);
    }

    public Connect4Snapshot getConnect4Snapshot(long roomId, long userId) {
        GameSnapshotResponse response = get("/rooms/" + roomId + "/game?userId=" + userId, GameSnapshotResponse.class);
        return fromPayload(response, Connect4Snapshot.class);
    }

    public Connect4Snapshot dropConnect4Disc(long roomId, long userId, int column) {
        GameCommandRequest request = new GameCommandRequest(
                userId,
                GameType.CONNECT4,
                "connect4.dropDisc",
                objectMapper.valueToTree(new Connect4DropDiscCommand(column))
        );
        GameSnapshotResponse response = post("/rooms/" + roomId + "/game/command", request, GameSnapshotResponse.class);
        return fromPayload(response, Connect4Snapshot.class);
    }

    public HostedCatanSnapshot getCatanSnapshot(long roomId, long userId) {
        GameSnapshotResponse response = get("/rooms/" + roomId + "/game?userId=" + userId, GameSnapshotResponse.class);
        return fromPayload(response, HostedCatanSnapshot.class);
    }

    public HostedCatanSnapshot sendCatanCommand(long roomId, long userId, GameCommand command) {
        GameCommandRequest request = new GameCommandRequest(
                userId,
                GameType.CATAN,
                GameCommandTypes.typeFor(command),
                objectMapper.valueToTree(command)
        );
        GameSnapshotResponse response = post("/rooms/" + roomId + "/game/command", request, GameSnapshotResponse.class);
        return fromPayload(response, HostedCatanSnapshot.class);
    }

    private <T> T get(String path, Class<T> responseType) {
        HttpRequest request = HttpRequest.newBuilder(URI.create(baseUrl + path))
                .GET()
                .build();
        try {
            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
            ensureSuccess(response);
            return objectMapper.readValue(response.body(), responseType);
        } catch (IOException | InterruptedException exception) {
            throw new PlatformClientException("Request failed for " + path, exception);
        }
    }

    private <T> T post(String path, Object requestBody, Class<T> responseType) {
        try {
            String body = objectMapper.writeValueAsString(requestBody);
            HttpRequest request = HttpRequest.newBuilder(URI.create(baseUrl + path))
                    .header("Content-Type", "application/json")
                    .POST(HttpRequest.BodyPublishers.ofString(body, StandardCharsets.UTF_8))
                    .build();
            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
            ensureSuccess(response);
            if (responseType == Void.class) {
                return null;
            }
            return objectMapper.readValue(response.body(), responseType);
        } catch (IOException | InterruptedException exception) {
            throw new PlatformClientException("Request failed for " + path, exception);
        }
    }

    private <T> T fromPayload(GameSnapshotResponse response, Class<T> payloadType) {
        return objectMapper.convertValue(response.payload(), payloadType);
    }

    public <T> T deserializePayload(com.fasterxml.jackson.databind.JsonNode payload, Class<T> payloadType) {
        return objectMapper.convertValue(payload, payloadType);
    }

    private void ensureSuccess(HttpResponse<String> response) {
        if (response.statusCode() >= 200 && response.statusCode() < 300) {
            return;
        }
        String message = "Server returned " + response.statusCode();
        try {
            ApiError error = objectMapper.readValue(response.body(), ApiError.class);
            List<String> errorDetails = error.details() == null ? List.of() : error.details();
            String details = errorDetails.isEmpty() ? "" : " [" + String.join("; ", errorDetails) + "]";
            String errorMessage = error.message();
            if (errorMessage == null || errorMessage.isBlank()) {
                errorMessage = message;
            }
            message = errorMessage + details;
        } catch (IOException ignored) {
            if (!response.body().isBlank()) {
                message = response.body();
            }
        }
        throw new PlatformClientException(message);
    }
}
