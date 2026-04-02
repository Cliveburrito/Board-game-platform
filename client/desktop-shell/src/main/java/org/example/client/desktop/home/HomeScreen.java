package org.example.client.desktop.home;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.TilePane;
import javafx.scene.layout.VBox;
import org.example.client.desktop.common.ScreenView;
import org.example.client.desktop.navigation.AppNavigator;
import org.example.client.desktop.session.ClientSessionStore;
import org.example.platform.protocol.game.GameType;

public final class HomeScreen implements ScreenView {

    private final ClientSessionStore sessionStore;
    private final AppNavigator navigator;
    private final BorderPane root;

    public HomeScreen(ClientSessionStore sessionStore, AppNavigator navigator) {
        this.sessionStore = sessionStore;
        this.navigator = navigator;
        this.root = new BorderPane();
        build();
    }

    @Override
    public Parent root() {
        return root;
    }

    private void build() {
        root.getStyleClass().add("shell-root");

        Label kicker = new Label("WELCOME BACK");
        kicker.getStyleClass().add("shell-kicker");

        Label title = new Label("Game Hub");
        title.getStyleClass().add("shell-title");

        Label subtitle = new Label("Choose a game, browse its lobbies, and jump into a room.");
        subtitle.getStyleClass().add("shell-subtitle");

        Label welcome = new Label("Logged in as " + sessionStore.username());
        welcome.getStyleClass().add("shell-muted");

        Button logoutButton = new Button("Log Out");
        logoutButton.getStyleClass().add("shell-button-secondary");
        logoutButton.setOnAction(event -> navigator.showLogin());

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        VBox titleBox = new VBox(6, kicker, title, subtitle);
        VBox accountBox = new VBox(8, welcome, logoutButton);
        accountBox.setAlignment(Pos.TOP_RIGHT);
        HBox headerBar = new HBox(16, titleBox, spacer, accountBox);
        headerBar.setAlignment(Pos.TOP_LEFT);

        TilePane gameGrid = new TilePane();
        gameGrid.setHgap(18);
        gameGrid.setVgap(18);
        gameGrid.setPrefColumns(2);

        gameGrid.getChildren().add(gameCard("◉", "Connect 4", "Fast, competitive, already hosted online.", GameType.CONNECT4));
        gameGrid.getChildren().add(gameCard("⬢", "Catan", "Planned integration path for the full strategy game.", GameType.CATAN));

        VBox content = new VBox(24, headerBar, gameGrid);
        content.setPadding(new Insets(28));
        content.getStyleClass().add("shell-surface");

        BorderPane.setMargin(content, new Insets(28));
        root.setCenter(content);
    }

    private VBox gameCard(String mark, String title, String description, GameType gameType) {
        Label icon = new Label(mark);
        icon.getStyleClass().add("hub-card-icon");

        Label titleLabel = new Label(title);
        titleLabel.getStyleClass().add("hub-card-title");

        Label descriptionLabel = new Label(description);
        descriptionLabel.setWrapText(true);
        descriptionLabel.getStyleClass().add("hub-card-description");

        Label tag = new Label(gameType == GameType.CONNECT4 ? "LIVE NOW" : "COMING NEXT");
        tag.getStyleClass().add("game-chip");

        Button openButton = new Button("Open " + title);
        openButton.getStyleClass().add("shell-button-primary");
        openButton.setOnAction(event -> navigator.showGameBrowser(gameType));

        VBox card = new VBox(14, icon, tag, titleLabel, descriptionLabel, openButton);
        card.setPrefWidth(320);
        card.setPadding(new Insets(22));
        card.getStyleClass().add("hub-card");
        return card;
    }
}
