package org.example.client.desktop.lobby;

import java.util.List;
import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.control.ListView;
import javafx.scene.control.TextField;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import org.example.client.desktop.common.ScreenView;
import org.example.client.desktop.navigation.AppNavigator;
import org.example.client.desktop.session.ClientSessionStore;
import org.example.client.desktop.transport.RestPlatformClient;
import org.example.client.desktop.transport.websocket.RoomUpdatesClient;
import org.example.games.catan.client.facade.CatanClientLauncher;
import org.example.platform.protocol.game.GameType;
import org.example.platform.protocol.room.CreateRoomRequest;
import org.example.platform.protocol.room.JoinRoomRequest;
import org.example.platform.protocol.room.RoomSummary;

public final class LobbyScreen implements ScreenView {

    private final RestPlatformClient platformClient;
    private final ClientSessionStore sessionStore;
    private final AppNavigator navigator;
    private final BorderPane root;
    private final ListView<RoomSummary> roomList;
    private final TextField roomNameField;
    private final ComboBox<GameType> gameTypeBox;
    private final Label statusLabel;
    private final RoomUpdatesClient roomUpdatesClient;

    public LobbyScreen(RestPlatformClient platformClient, ClientSessionStore sessionStore, AppNavigator navigator) {
        this.platformClient = platformClient;
        this.sessionStore = sessionStore;
        this.navigator = navigator;
        this.root = new BorderPane();
        this.roomList = new ListView<>();
        this.roomNameField = new TextField();
        this.gameTypeBox = new ComboBox<>();
        this.statusLabel = new Label("Load rooms from the backend.");
        this.roomUpdatesClient = new RoomUpdatesClient();
        build();
        refreshRooms();
        roomUpdatesClient.connect(platformClient.baseUrl(), this::applyRooms, this::showStatus);
    }

    public Parent root() {
        return root;
    }

    @Override
    public void close() {
        roomUpdatesClient.close();
    }

    private void build() {
        Label title = new Label("Lobby");
        title.setStyle("-fx-font-size: 24px; -fx-font-weight: bold;");

        Label subtitle = new Label("Logged in as " + sessionStore.username());
        subtitle.setStyle("-fx-text-fill: #5f6b7a;");

        Button refreshButton = new Button("Refresh");
        Button createRoomButton = new Button("Create Room");
        Button joinRoomButton = new Button("Join Selected");
        Button localCatanButton = new Button("Local Catan");
        Button logoutButton = new Button("Log Out");

        refreshButton.setOnAction(event -> refreshRooms());
        createRoomButton.setOnAction(event -> createRoom());
        joinRoomButton.setOnAction(event -> joinSelectedRoom());
        localCatanButton.setOnAction(event -> statusLabel.setText(new CatanClientLauncher().launchLocalGame()));
        logoutButton.setOnAction(event -> navigator.showLogin());

        roomNameField.setPromptText("Room name");
        gameTypeBox.getItems().setAll(GameType.values());
        gameTypeBox.setValue(GameType.CONNECT4);

        roomList.setCellFactory(ignored -> new ListCell<>() {
            @Override
            protected void updateItem(RoomSummary item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                    return;
                }
                setText("#" + item.roomId() + "  " + item.name() + "  [" + item.gameType() + "]  status=" + item.status()
                        + "  members=" + item.memberUserIds().size());
            }
        });

        HBox roomActions = new HBox(12, roomNameField, gameTypeBox, createRoomButton, joinRoomButton);
        HBox.setHgrow(roomNameField, Priority.ALWAYS);

        HBox topActions = new HBox(12, refreshButton, localCatanButton, logoutButton);

        VBox content = new VBox(16, title, subtitle, topActions, roomActions, roomList, statusLabel);
        content.setPadding(new Insets(24));
        roomList.setPrefHeight(420);

        root.setCenter(content);
        root.setStyle("-fx-background-color: #f7f9fc;");
    }

    private void refreshRooms() {
        runAsync(() -> {
            List<RoomSummary> rooms = platformClient.listRooms();
            Platform.runLater(() -> applyRooms(rooms));
        });
    }

    private void createRoom() {
        runAsync(() -> {
            RoomSummary room = platformClient.createRoom(new CreateRoomRequest(
                    sessionStore.userId(),
                    roomNameField.getText().trim(),
                    gameTypeBox.getValue()
            ));
            Platform.runLater(() -> {
                statusLabel.setText("Created room #" + room.roomId());
                navigator.showRoom(room.roomId());
            });
        });
    }

    private void joinSelectedRoom() {
        RoomSummary selectedRoom = roomList.getSelectionModel().getSelectedItem();
        if (selectedRoom == null) {
            statusLabel.setText("Select a room first.");
            return;
        }
        runAsync(() -> {
            RoomSummary room = platformClient.joinRoom(selectedRoom.roomId(), new JoinRoomRequest(sessionStore.userId()));
            Platform.runLater(() -> navigator.showRoom(room.roomId()));
        });
    }

    private void runAsync(Runnable action) {
        statusLabel.setText("Working...");
        Thread thread = new Thread(() -> {
            try {
                action.run();
            } catch (RuntimeException exception) {
                Platform.runLater(() -> showStatus(exception.getMessage()));
            }
        });
        thread.setDaemon(true);
        thread.start();
    }

    private void applyRooms(List<RoomSummary> rooms) {
        roomList.setItems(FXCollections.observableArrayList(rooms));
        statusLabel.setText("Loaded " + rooms.size() + " room(s).");
    }

    private void showStatus(String message) {
        statusLabel.setText(message);
    }
}
