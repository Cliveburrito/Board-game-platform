package org.example.client.desktop.app;

import javafx.application.Application;
import javafx.scene.Scene;
import javafx.stage.Stage;
import org.example.client.desktop.navigation.AppNavigator;
import org.example.client.desktop.session.ClientSessionStore;
import org.example.client.desktop.transport.RestPlatformClient;

public final class DesktopShellApplication extends Application {

    private AppNavigator navigator;

    @Override
    public void start(Stage stage) {
        RestPlatformClient platformClient = new RestPlatformClient("http://localhost:8080");
        ClientSessionStore sessionStore = new ClientSessionStore();
        navigator = new AppNavigator(stage, platformClient, sessionStore);

        stage.setTitle("Board Platform");
        stage.setMinWidth(920);
        stage.setMinHeight(640);
        Scene scene = new Scene(navigator.createLoginScreen(), 920, 640);
        scene.getStylesheets().add(DesktopShellApplication.class.getResource("/org/example/client/desktop/shell.css").toExternalForm());
        stage.setScene(scene);
        stage.show();
    }

    @Override
    public void stop() {
        if (navigator != null) {
            navigator.shutdown();
        }
    }

    public static void main(String[] args) {
        launch(args);
    }
}
