package org.example.client.desktop.auth;

import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import org.example.client.desktop.common.ScreenView;
import org.example.client.desktop.navigation.AppNavigator;
import org.example.client.desktop.session.ClientSessionStore;
import org.example.client.desktop.transport.RestPlatformClient;
import org.example.platform.protocol.auth.LoginRequest;
import org.example.platform.protocol.auth.LoginResponse;
import org.example.platform.protocol.auth.RegisterRequest;

public final class LoginScreen implements ScreenView {

    private final RestPlatformClient platformClient;
    private final ClientSessionStore sessionStore;
    private final AppNavigator navigator;
    private final BorderPane root;
    private final TextField usernameField;
    private final PasswordField passwordField;
    private final TextField displayNameField;
    private final Label statusLabel;
    private final Button loginButton;
    private final Button registerButton;

    public LoginScreen(RestPlatformClient platformClient, ClientSessionStore sessionStore, AppNavigator navigator) {
        this.platformClient = platformClient;
        this.sessionStore = sessionStore;
        this.navigator = navigator;
        this.root = new BorderPane();
        this.usernameField = new TextField();
        this.passwordField = new PasswordField();
        this.displayNameField = new TextField();
        this.statusLabel = new Label("Connect to the backend, then register or log in.");
        this.loginButton = new Button("Log In");
        this.registerButton = new Button("Register");
        build();
    }

    public Parent root() {
        return root;
    }

    private void build() {
        Label title = new Label("Board Platform");
        title.getStyleClass().add("shell-title");

        Label kicker = new Label("DESKTOP MULTIPLAYER HUB");
        kicker.getStyleClass().add("shell-kicker");

        Label subtitle = new Label("Sign in to browse games, open lobbies, and launch hosted matches.");
        subtitle.getStyleClass().add("shell-subtitle");

        usernameField.setPromptText("Username");
        passwordField.setPromptText("Password");
        displayNameField.setPromptText("Display name for registration");
        usernameField.getStyleClass().add("shell-input");
        passwordField.getStyleClass().add("shell-input");
        displayNameField.getStyleClass().add("shell-input");

        loginButton.setMaxWidth(Double.MAX_VALUE);
        registerButton.setMaxWidth(Double.MAX_VALUE);
        loginButton.getStyleClass().add("shell-button-primary");
        registerButton.getStyleClass().add("shell-button-secondary");
        statusLabel.getStyleClass().add("shell-status");

        loginButton.setOnAction(event -> logIn());
        registerButton.setOnAction(event -> registerAndLogIn());

        HBox actionRow = new HBox(12, loginButton, registerButton);
        HBox.setHgrow(loginButton, Priority.ALWAYS);
        HBox.setHgrow(registerButton, Priority.ALWAYS);

        VBox card = new VBox(12, kicker, title, subtitle, usernameField, passwordField, displayNameField, actionRow, statusLabel);
        card.setPadding(new Insets(28));
        card.setMaxWidth(420);
        card.getStyleClass().addAll("shell-surface");

        BorderPane.setMargin(card, new Insets(48));
        root.getStyleClass().add("shell-root");
        root.setCenter(card);
    }

    private void logIn() {
        runBusyAction(() -> {
            LoginResponse response = platformClient.login(new LoginRequest(usernameField.getText().trim(), passwordField.getText()));
            sessionStore.openSession(response.userId(), response.username(), response.token());
            Platform.runLater(() -> {
                statusLabel.setText("Logged in as " + response.username());
                navigator.showHome();
            });
        });
    }

    private void registerAndLogIn() {
        runBusyAction(() -> {
            platformClient.register(new RegisterRequest(
                    usernameField.getText().trim(),
                    passwordField.getText(),
                    displayNameField.getText().trim()
            ));
            LoginResponse response = platformClient.login(new LoginRequest(usernameField.getText().trim(), passwordField.getText()));
            sessionStore.openSession(response.userId(), response.username(), response.token());
            Platform.runLater(() -> {
                statusLabel.setText("Registered and logged in as " + response.username());
                navigator.showHome();
            });
        });
    }

    private void runBusyAction(Runnable action) {
        setBusy(true);
        statusLabel.setText("Working...");
        Thread thread = new Thread(() -> {
            try {
                action.run();
            } catch (RuntimeException exception) {
                Platform.runLater(() -> statusLabel.setText(exception.getMessage()));
            } finally {
                Platform.runLater(() -> setBusy(false));
            }
        });
        thread.setDaemon(true);
        thread.start();
    }

    private void setBusy(boolean busy) {
        loginButton.setDisable(busy);
        registerButton.setDisable(busy);
    }
}
