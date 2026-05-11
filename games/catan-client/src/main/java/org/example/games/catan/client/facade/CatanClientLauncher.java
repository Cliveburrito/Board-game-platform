package org.example.games.catan.client.facade;

import java.util.List;
import javafx.scene.Parent;
import org.example.games.catan.client.GameClientFacade;
import org.example.games.catan.client.LocalGameTransport;
import org.example.games.catan.client.RemoteGameTransport;
import org.example.games.catan.client.transport.CatanRemoteClient;
import org.example.games.catan.client.graphics.GameScreen;
import org.example.games.catan.client.graphics.ResourceView;
import org.example.games.catan.client.graphics.TextureLoader;
import org.example.games.catan.core.Settings;
import org.example.games.catan.core.engine.GameEngine;
import org.example.games.catan.core.models.Bank;
import org.example.games.catan.core.models.Board;
import org.example.games.catan.core.models.Player;
import org.example.games.catan.core.models.Resource;
import org.example.games.catan.core.server.GameSession;

public final class CatanClientLauncher {

    public String launchLocalGame() {
        return "Launching Catan in local mode";
    }

    public Parent createLocalGameView() {
        TextureLoader.loadAll();

        Board board = new Board();
        board.initBoard();
        List<Player> players = List.of(
                new Player("Player 1", Settings.RED),
                new Player("Player 2", Settings.BLUE),
                new Player("Player 3", Settings.WHITE)
        );

        GameEngine engine = new GameEngine(board, players, new Bank());
        GameClientFacade clientFacade = new GameClientFacade(new LocalGameTransport(new GameSession(engine)));
        GameScreen gameScreen = new GameScreen(clientFacade);
        setupDashboard(gameScreen, clientFacade);
        gameScreen.getStylesheets().addAll(
                stylesheet("base.css"),
                stylesheet("dashboard.css"),
                stylesheet("side-panel.css"),
                stylesheet("overlays.css")
        );
        return gameScreen;
    }

    public Parent createRemoteGameView(CatanRemoteClient remoteClient) {
        TextureLoader.loadAll();
        RemoteGameTransport transport = new RemoteGameTransport(remoteClient);
        GameClientFacade clientFacade = new GameClientFacade(transport);
        GameScreen gameScreen = new GameScreen(clientFacade);
        setupDashboard(gameScreen, clientFacade);
        gameScreen.getStylesheets().addAll(
                stylesheet("base.css"),
                stylesheet("dashboard.css"),
                stylesheet("side-panel.css"),
                stylesheet("overlays.css")
        );
        transport.connect();
        gameScreen.sceneProperty().addListener((observable, oldScene, newScene) -> {
            if (newScene == null) {
                transport.close();
            }
        });
        return gameScreen;
    }

    private void setupDashboard(GameScreen screen, GameClientFacade clientFacade) {
        for (Resource resource : Resource.values()) {
            if (resource == Resource.DESERT || resource == Resource.WILDCARD) {
                continue;
            }
            ResourceView resourceView = new ResourceView(resource, TextureLoader.getResourceCard(resource), clientFacade);
            screen.getDashboard().addResourceView(resourceView);
        }
    }

    private static String stylesheet(String fileName) {
        return CatanClientLauncher.class
                .getResource("/org/example/games/catan/client/" + fileName)
                .toExternalForm();
    }
}
