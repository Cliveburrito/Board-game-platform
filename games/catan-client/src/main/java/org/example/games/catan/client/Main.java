package org.example.games.catan.client;

import javafx.application.Application;
import javafx.scene.Scene;
import javafx.stage.Stage;
import org.example.games.catan.client.graphics.*;
import org.example.games.catan.core.Settings;
import org.example.games.catan.core.engine.GameEngine;
import org.example.games.catan.core.models.Bank;
import org.example.games.catan.core.models.Board;
import org.example.games.catan.core.models.Player;
import org.example.games.catan.core.models.Resource;
import org.example.games.catan.core.server.GameSession;

import java.util.Arrays;
import java.util.List;

public class Main extends Application {

    @Override
    public void start(Stage primaryStage) {
        TextureLoader.loadAll();
        // --- 1. INITIALIZE MODELS (The Data) ---
        Board board = new Board();
        board.initBoard();
        // NOTE: If your Board requires a method call to build the hexes, do it here!
        // e.g., board.generateStandardMap();

        List<Player> players = Arrays.asList(
                new Player("Player 1", Settings.RED), // Red-ish
                new Player("Player 2", Settings.BLUE), // Blue-ish
                new Player("Player 3", Settings.WHITE)  // White
        );

        Bank bank = new Bank(); // Assuming you have a standard Bank class

        // --- 2. INITIALIZE ENGINE (The Brain) ---
        GameEngine engine = new GameEngine(board, players, bank);
        GameSession session = new GameSession(engine);
        LocalGameTransport transport = new LocalGameTransport(session);
        GameClientFacade clientFacade = new GameClientFacade(transport);

        // --- 3. INITIALIZE UI (The Body) ---
        GameScreen gameScreen = new GameScreen(clientFacade);

        // Populate your dashboard so it's not empty!
        setupDashboard(gameScreen, clientFacade);

        // --- 4. SHOW THE WINDOW ---
        Scene scene = new Scene(gameScreen, 1280, 800, true);
        scene.getStylesheets().addAll(
                Main.class.getResource("/org/example/games/catan/client/base.css").toExternalForm(),
                Main.class.getResource("/org/example/games/catan/client/dashboard.css").toExternalForm(),
                Main.class.getResource("/org/example/games/catan/client/side-panel.css").toExternalForm(),
                Main.class.getResource("/org/example/games/catan/client/overlays.css").toExternalForm()
        );
        primaryStage.setTitle("Catan - Setup Phase Prototype");
        primaryStage.setScene(scene);
        primaryStage.setMinWidth(1000);
        primaryStage.setMinHeight(700);
        primaryStage.show();
    }

    /**
     * Helper method to populate your HBox dashboard with the ResourceViews
     * since we didn't hardcode them inside the DashBoardView constructor.
     */
    private void setupDashboard(GameScreen screen, GameClientFacade clientFacade) {
        // Assuming your GameScreen has a getter for the dashboard:
        // public DashBoardView getDashboard() { return dashboard; }

        for (Resource res : Resource.values()) {
            if (res == Resource.DESERT || res == Resource.WILDCARD) continue;

            // Assuming TextureLoader.getResourceIcon(res) exists
            ResourceView rv = new ResourceView(res, TextureLoader.getResourceCard(res), clientFacade);
            screen.getDashboard().addResourceView(rv);
        }

//        SettlementView sv = new SettlementView(controller.getCurrentPlayer().getColor());
//        screen.getDashboard().addPieceView(sv);
//        CityView cv = new CityView(controller.getCurrentPlayer().getColor());
//        screen.getDashboard().addPieceView(cv);
//        RoadView rv = new RoadView(controller.getCurrentPlayer().getColor());
//        screen.getDashboard().addPieceView(rv);

    }

    public static void main(String[] args) {
        launch(args);
    }
}
