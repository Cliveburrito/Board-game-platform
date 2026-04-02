package org.example.client.desktop.gamebrowser;

import java.util.List;
import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.control.ListView;
import javafx.scene.control.TextField;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import org.example.client.desktop.common.ScreenView;
import org.example.client.desktop.navigation.AppNavigator;
import org.example.client.desktop.session.ClientSessionStore;
import org.example.client.desktop.transport.RestPlatformClient;
import org.example.client.desktop.transport.websocket.RoomUpdatesClient;
import org.example.platform.protocol.game.GameType;
import org.example.platform.protocol.room.CreateRoomRequest;
import org.example.platform.protocol.room.JoinRoomRequest;
import org.example.platform.protocol.room.RoomSummary;

public final class GameBrowserScreen implements ScreenView {

    private final RestPlatformClient platformClient;
    private final ClientSessionStore sessionStore;
    private final AppNavigator navigator;
    private final GameType gameType;
    private final BorderPane root;
    private final ListView<RoomSummary> roomList;
    private final TextField roomNameField;
    private final Label statusLabel;
    private final RoomUpdatesClient roomUpdatesClient;

    public GameBrowserScreen(RestPlatformClient platformClient, ClientSessionStore sessionStore,
                             AppNavigator navigator, GameType gameType) {
        this.platformClient = platformClient;
        this.sessionStore = sessionStore;
        this.navigator = navigator;
        this.gameType = gameType;
        this.root = new BorderPane();
        this.roomList = new ListView<>();
        this.roomNameField = new TextField();
        this.statusLabel = new Label("Loading lobbies...");
        this.roomUpdatesClient = new RoomUpdatesClient();
        build();
        refreshRooms();
        roomUpdatesClient.connect(platformClient.baseUrl(), this::applyRooms, this::showStatus);
    }

    @Override
    public Parent root() {
        return root;
    }

    @Override
    public void close() {
        roomUpdatesClient.close();
    }

    private void build() {
        root.getStyleClass().add("shell-root");

        Label crumb = new Label("Home / " + displayName());
        crumb.getStyleClass().add("shell-muted");

        Label title = new Label(displayName() + " Lobbies");
        title.getStyleClass().add("shell-section-title");

        Label subtitle = new Label("Browse open rooms for " + displayName() + " or create your own.");
        subtitle.getStyleClass().add("shell-subtitle");

        Label gameBadge = new Label(gameType.name());
        gameBadge.getStyleClass().add("game-chip");

        Button backButton = new Button("Back");
        backButton.getStyleClass().add("shell-button-secondary");
        backButton.setOnAction(event -> navigator.showHome());
        Button logoutButton = new Button("Log Out");
        logoutButton.getStyleClass().add("shell-button-secondary");
        logoutButton.setOnAction(event -> navigator.showLogin());

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        HBox topBar = new HBox(12, backButton, spacer, logoutButton);

        roomNameField.setPromptText(displayName() + " room name");
        roomNameField.getStyleClass().add("shell-input");

        Button createRoomButton = new Button("Create " + displayName() + " Room");
        createRoomButton.getStyleClass().add("shell-button-primary");
        createRoomButton.setOnAction(event -> createRoom());

        Button joinRoomButton = new Button("Join Selected");
        joinRoomButton.getStyleClass().add("shell-button-secondary");
        joinRoomButton.setOnAction(event -> joinSelectedRoom());

        Button refreshButton = new Button("Refresh");
        refreshButton.getStyleClass().add("shell-button-secondary");
        refreshButton.setOnAction(event -> refreshRooms());

        roomList.setCellFactory(ignored -> new ListCell<>() {
            @Override
            protected void updateItem(RoomSummary item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                    return;
                }
                setText("#" + item.roomId() + "  " + item.name() + "  status=" + item.status()
                        + "  members=" + item.memberUserIds().size());
            }
        });
        roomList.getStyleClass().add("shell-list");
        statusLabel.getStyleClass().add("shell-status");

        HBox actions = new HBox(12, roomNameField, createRoomButton, joinRoomButton, refreshButton);
        HBox.setHgrow(roomNameField, Priority.ALWAYS);

        VBox heading = new VBox(8, crumb, gameBadge, title, subtitle);
        VBox content = new VBox(18, topBar, heading, actions, roomList, statusLabel);
        content.setPadding(new Insets(28));
        roomList.setPrefHeight(460);
        content.getStyleClass().add("shell-surface");

        BorderPane.setMargin(content, new Insets(28));
        root.setCenter(content);
    }

    private void refreshRooms() {
        runAsync(() -> {
            List<RoomSummary> rooms = platformClient.listRooms();
            Platform.runLater(() -> applyRooms(rooms));
        });
    }

    private void createRoom() {
        runAsync(() -> {
            RoomSummary room = platformClient.createRoom(new CreateRoomRequest(sessionStore.userId(), roomNameField.getText().trim(), gameType));
            Platform.runLater(() -> navigator.showRoom(room.roomId()));
        });
    }

    private void joinSelectedRoom() {
        RoomSummary selectedRoom = roomList.getSelectionModel().getSelectedItem();
        if (selectedRoom == null) {
            showStatus("Select a room first.");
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
        List<RoomSummary> filtered = rooms.stream()
                .filter(room -> room.gameType() == gameType)
                .toList();
        roomList.setItems(FXCollections.observableArrayList(filtered));
        statusLabel.setText("Loaded " + filtered.size() + " " + displayName() + " room(s).");
    }

    private void showStatus(String message) {
        statusLabel.setText(message);
    }

    private String displayName() {
        return gameType == GameType.CONNECT4 ? "Connect 4" : "Catan";
    }
}
