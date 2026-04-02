package org.example.client.desktop.navigation;

import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;
import org.example.client.desktop.auth.LoginScreen;
import org.example.client.desktop.common.ScreenView;
import org.example.client.desktop.gamebrowser.GameBrowserScreen;
import org.example.client.desktop.games.GameClientRegistry;
import org.example.client.desktop.home.HomeScreen;
import org.example.client.desktop.room.RoomScreen;
import org.example.client.desktop.session.ClientSessionStore;
import org.example.client.desktop.transport.RestPlatformClient;
import org.example.platform.protocol.auth.LogoutRequest;
import org.example.platform.protocol.game.GameType;
import org.example.platform.protocol.room.RoomSummary;

public final class AppNavigator {

    private final Stage stage;
    private final RestPlatformClient platformClient;
    private final ClientSessionStore sessionStore;
    private final GameClientRegistry gameClientRegistry;
    private ScreenView currentScreen;

    public AppNavigator(Stage stage, RestPlatformClient platformClient, ClientSessionStore sessionStore) {
        this.stage = stage;
        this.platformClient = platformClient;
        this.sessionStore = sessionStore;
        this.gameClientRegistry = new GameClientRegistry();
    }

    public Parent createLoginScreen() {
        return new LoginScreen(platformClient, sessionStore, this).root();
    }

    public void showHome() {
        setScreen(new HomeScreen(sessionStore, this));
    }

    public void showGameBrowser(GameType gameType) {
        setScreen(new GameBrowserScreen(platformClient, sessionStore, this, gameType));
    }

    public void showRoom(long roomId) {
        setScreen(new RoomScreen(platformClient, sessionStore, this, gameClientRegistry, roomId));
    }

    public void showGame(RoomSummary room) {
        setScreen(new RoomScreen(platformClient, sessionStore, this, gameClientRegistry, room.roomId(), true));
    }

    public void showLogin() {
        logoutCurrentSession();
        sessionStore.clear();
        setScreen(new LoginScreen(platformClient, sessionStore, this));
    }

    public void shutdown() {
        if (currentScreen != null) {
            currentScreen.close();
        }
        logoutCurrentSession();
    }

    private void setScreen(ScreenView screen) {
        if (currentScreen != null) {
            currentScreen.close();
        }
        currentScreen = screen;
        setRoot(screen.root());
    }

    private void setRoot(Parent root) {
        Scene scene = stage.getScene();
        if (scene == null) {
            stage.setScene(new Scene(root, 920, 640));
            return;
        }
        scene.setRoot(root);
    }

    private void logoutCurrentSession() {
        if (!sessionStore.isLoggedIn()) {
            return;
        }
        try {
            platformClient.logout(new LogoutRequest(sessionStore.userId(), sessionStore.token()));
        } catch (RuntimeException ignored) {
        }
    }
}
