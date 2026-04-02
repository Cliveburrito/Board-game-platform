package org.example.client.desktop.room;

import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import org.example.client.desktop.common.ScreenView;
import org.example.client.desktop.games.GameClientLauncher;
import org.example.client.desktop.games.GameClientRegistry;
import org.example.client.desktop.games.GameLaunchContext;
import org.example.client.desktop.navigation.AppNavigator;
import org.example.client.desktop.session.ClientSessionStore;
import org.example.client.desktop.transport.RestPlatformClient;
import org.example.client.desktop.transport.websocket.RoomUpdatesClient;
import org.example.platform.protocol.room.RoomStatus;
import org.example.platform.protocol.room.RoomSummary;
import org.example.platform.protocol.room.LeaveRoomRequest;
import org.example.platform.protocol.room.StartRoomRequest;

public final class RoomScreen implements ScreenView {

    private final RestPlatformClient platformClient;
    private final ClientSessionStore sessionStore;
    private final AppNavigator navigator;
    private final GameClientRegistry gameClientRegistry;
    private final long roomId;
    private final boolean startedView;
    private final BorderPane root;
    private final Label roomTitleLabel;
    private final Label roomMetaLabel;
    private final Label statusLabel;
    private final ListView<String> memberList;
    private final Button leaveButton;
    private final Button startButton;
    private final Button refreshButton;
    private final VBox gameArea;
    private final RoomUpdatesClient roomUpdatesClient;

    public RoomScreen(RestPlatformClient platformClient, ClientSessionStore sessionStore, AppNavigator navigator,
                      GameClientRegistry gameClientRegistry, long roomId) {
        this(platformClient, sessionStore, navigator, gameClientRegistry, roomId, false);
    }

    public RoomScreen(RestPlatformClient platformClient, ClientSessionStore sessionStore, AppNavigator navigator,
                      GameClientRegistry gameClientRegistry, long roomId, boolean startedView) {
        this.platformClient = platformClient;
        this.sessionStore = sessionStore;
        this.navigator = navigator;
        this.gameClientRegistry = gameClientRegistry;
        this.roomId = roomId;
        this.startedView = startedView;
        this.root = new BorderPane();
        this.roomTitleLabel = new Label("Room");
        this.roomMetaLabel = new Label("Loading room state...");
        this.statusLabel = new Label("Loading room state...");
        this.memberList = new ListView<>();
        this.leaveButton = new Button("Leave Room");
        this.startButton = new Button("Start Game");
        this.refreshButton = new Button("Refresh");
        this.gameArea = new VBox(12);
        this.roomUpdatesClient = new RoomUpdatesClient();
        build();
        refreshRoom();
        roomUpdatesClient.connect(platformClient.baseUrl(), this::applyRoomUpdates, this::showStatus);
    }

    public Parent root() {
        return root;
    }

    @Override
    public void close() {
        roomUpdatesClient.close();
    }

    private void build() {
        root.getStyleClass().add("shell-root");
        roomTitleLabel.getStyleClass().add("shell-section-title");
        roomMetaLabel.getStyleClass().add("shell-subtitle");
        statusLabel.getStyleClass().add("shell-status");

        Button backButton = new Button("Back to Game Page");
        backButton.getStyleClass().add("shell-button-secondary");
        backButton.setOnAction(event -> navigateBackToBrowser());
        leaveButton.getStyleClass().add("shell-button-secondary");
        leaveButton.setOnAction(event -> leaveRoom());
        refreshButton.getStyleClass().add("shell-button-secondary");
        refreshButton.setOnAction(event -> refreshRoom());
        startButton.getStyleClass().add("shell-button-primary");
        startButton.setOnAction(event -> startRoom());

        HBox actions = new HBox(12, backButton, leaveButton, refreshButton, startButton);

        Label membersTitle = new Label("Members");
        membersTitle.getStyleClass().add("shell-muted");

        VBox leftColumn = new VBox(12, roomTitleLabel, roomMetaLabel, actions, membersTitle, memberList, statusLabel);
        leftColumn.setPadding(new Insets(24));
        leftColumn.setPrefWidth(320);
        leftColumn.getStyleClass().add("room-layout-left");
        memberList.setPrefHeight(360);
        memberList.getStyleClass().add("shell-list");

        Label gameTitle = new Label("Game Area");
        gameTitle.getStyleClass().add("shell-muted");
        gameArea.setPadding(new Insets(24));
        gameArea.getStyleClass().add("room-game-area");
        gameArea.getChildren().addAll(gameTitle, new Label("Start the room to launch the selected game."));
        HBox.setHgrow(gameArea, Priority.ALWAYS);

        HBox content = new HBox(leftColumn, gameArea);
        HBox.setHgrow(gameArea, Priority.ALWAYS);

        leftColumn.setMinSize(0, 0);
        gameArea.setMinSize(0, 0);
        content.setMinSize(0, 0);

        BorderPane.setMargin(content, new Insets(28));
        root.setCenter(content);
    }

    private void refreshRoom() {
        statusLabel.setText("Refreshing room...");
        runAsync(() -> {
            RoomSummary room = platformClient.getRoom(roomId);
            Platform.runLater(() -> renderRoom(room));
        });
    }

    private void startRoom() {
        statusLabel.setText("Starting room...");
        setBusy(true);
        runAsync(() -> {
            RoomSummary room = platformClient.startRoom(roomId, new StartRoomRequest(sessionStore.userId()));
            Platform.runLater(() -> {
                renderRoom(room);
                navigator.showGame(room);
            });
        });
    }

    private void renderRoom(RoomSummary room) {
        roomTitleLabel.setText(room.name());
        roomMetaLabel.setText("Room #" + room.roomId() + "  [" + room.gameType() + "]  status=" + room.status());
        memberList.getItems().setAll(room.memberUserIds().stream()
                .map(memberId -> memberId.equals(sessionStore.userId()) ? memberId + " (you)" : memberId.toString())
                .toList());

        boolean isHost = room.hostUserId() == sessionStore.userId();
        boolean canStart = isHost && room.status() == RoomStatus.OPEN;
        startButton.setDisable(!canStart);
        leaveButton.setDisable(false);
        refreshButton.setDisable(false);

        statusLabel.setText(canStart
                ? "You are the host. Start the room when ready."
                : room.status() == RoomStatus.IN_GAME
                ? "Game already started."
                : "Waiting for the host to start the room.");

        updateGameArea(room);
        if (room.status() == RoomStatus.IN_GAME && !startedView) {
            navigator.showGame(room);
        }
    }

    private void updateGameArea(RoomSummary room) {
        gameArea.getChildren().clear();
        Label gameTitle = new Label("Game Area");
        gameTitle.setStyle("-fx-font-size: 18px; -fx-font-weight: bold;");
        gameArea.getChildren().add(gameTitle);

        if (room.status() == RoomStatus.OPEN) {
            gameArea.getChildren().add(new Label("Room is ready. Starting the game will hand off to the selected game client."));
            return;
        }

        GameClientLauncher launcher = gameClientRegistry.launcherFor(room.gameType());
        GameLaunchContext context = new GameLaunchContext(room.roomId(), sessionStore.userId(), platformClient);
        Label launchState = new Label(room.gameType() + " launched from the shell.");
        launchState.getStyleClass().add("shell-muted");
        Label localMessage = new Label(launcher.launchMessage(context));
        localMessage.getStyleClass().add("shell-subtitle");
        Label bridgeMessage = new Label("Games are now launched through the shell registry instead of per-screen branching.");
        bridgeMessage.getStyleClass().add("shell-muted");
        // --- EXTRACT THE VIEW AND SET PRIORITY ---
        Node gameView = launcher.createGameView(context);

        // This forces the gameView to absorb all the vertical stretching/shrinking
        VBox.setVgrow(gameView, Priority.ALWAYS);

        gameArea.getChildren().addAll(launchState, localMessage, gameView, bridgeMessage);
    }

    private void runAsync(Runnable action) {
        Thread thread = new Thread(() -> {
            try {
                action.run();
            } catch (RuntimeException exception) {
                Platform.runLater(() -> {
                    showStatus(exception.getMessage());
                    setBusy(false);
                });
            }
        });
        thread.setDaemon(true);
        thread.start();
    }

    private void setBusy(boolean busy) {
        leaveButton.setDisable(busy);
        startButton.setDisable(busy);
        refreshButton.setDisable(busy);
    }

    private void applyRoomUpdates(java.util.List<RoomSummary> rooms) {
        for (RoomSummary room : rooms) {
            if (room.roomId() == roomId) {
                renderRoom(room);
                return;
            }
        }
        showStatus("Room no longer exists.");
    }

    private void showStatus(String message) {
        statusLabel.setText(message);
    }

    private void navigateBackToBrowser() {
        RoomSummary room = platformClient.getRoom(roomId);
        navigator.showGameBrowser(room.gameType());
    }

    private void leaveRoom() {
        setBusy(true);
        runAsync(() -> {
            platformClient.leaveRoom(roomId, new LeaveRoomRequest(sessionStore.userId()));
            Platform.runLater(this::navigateBackAfterLeave);
        });
    }

    private void navigateBackAfterLeave() {
        try {
            navigator.showHome();
        } finally {
            setBusy(false);
        }
    }
}
