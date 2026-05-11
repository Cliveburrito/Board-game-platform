package org.example.games.catan.client.graphics;

import javafx.application.Platform;
import javafx.beans.binding.Bindings;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.geometry.Bounds;
import javafx.scene.Node;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import org.example.games.catan.core.GameEventListener;
import org.example.games.catan.core.Settings;
import org.example.games.catan.core.TurnPhase;
import org.example.games.catan.client.GameClientFacade;
import org.example.games.catan.core.commands.GameCommand;
import org.example.games.catan.client.graphics.side_panel.PlayerCard;
import org.example.games.catan.client.graphics.side_panel.SidePanel;
import org.example.games.catan.client.graphics.trading.TradeCreationOverlay;
import org.example.games.catan.client.graphics.trading.TradeResponseOverlay;
import org.example.games.catan.client.graphics.trading.TradeSelectionOverlay;
import org.example.games.catan.core.models.DevelopmentCardType;
import org.example.games.catan.core.models.Player;
import org.example.games.catan.core.models.Resource;
import org.example.games.catan.core.protocol.GameSnapshot;

import java.util.Map;

public class GameScreen extends BorderPane implements GameEventListener {

    private final GameClientFacade clientFacade;
    private final BoardView boardView;
    private final DashboardView dashboard;
    private final DiceView diceView;
    private final CardDeckView cardDeckView;
    private final SidePanel sidePanel;
    private final StackPane gameArea;
    private final AnimationManager animator; // NEW

    private int lastVictimVertexId = -1;

    // Overlays
    private DiscardOverlay discardOverlay;
    private BankTradeOverlay bankTradeOverlay;
    private TradeCreationOverlay tradeCreationOverlay;
    private TradeResponseOverlay tradeResponseOverlay;
    private TradeSelectionOverlay tradeSelectionOverlay;

    public GameScreen(GameClientFacade clientFacade) {
        this.clientFacade = clientFacade;
        this.clientFacade.addListener(this);

        this.boardView = new BoardView(clientFacade.getBoardGeometry(), 60);
        this.dashboard = new DashboardView();
        this.diceView = new DiceView();
        this.cardDeckView = new CardDeckView();
        this.sidePanel = new SidePanel();
        this.gameArea = new StackPane();

        // Initialize the Animator
        this.animator = new AnimationManager(gameArea, boardView, dashboard, sidePanel, cardDeckView);

        initSidePanel();
        initLayout();
        setupInteractions();
        onStateUpdated();
    }

    private void initSidePanel() {
        for (GameSnapshot.PlayerSnapshot player : clientFacade.getPlayers()) {
            boolean isCurrent = player.id() == clientFacade.getCurrentPlayerId();
            PlayerCard card = new PlayerCard(player.name(), player.color(), isCurrent);
            sidePanel.addPlayer(player.id(), card);
        }
    }

    private void initLayout() {
        gameArea.getChildren().addAll(boardView, diceView, cardDeckView);
        StackPane.setAlignment(diceView, Pos.TOP_RIGHT);
        StackPane.setMargin(diceView, new Insets(20));
        diceView.setPickOnBounds(false);
        StackPane.setAlignment(cardDeckView, Pos.TOP_LEFT);
        StackPane.setMargin(cardDeckView, new Insets(18, 0, 0, 18));
        cardDeckView.setPickOnBounds(false);

        setCenter(gameArea);
        setBottom(dashboard);
        setRight(sidePanel);
        configureResponsiveSizing();
        setStyle("-fx-background-color: rgb(6,156,212,255);");
    }

    private void configureResponsiveSizing() {
        sidePanel.prefWidthProperty().bind(Bindings.createDoubleBinding(
                () -> clamp(getWidth() * 0.20, SidePanel.MIN_WIDTH, SidePanel.MAX_WIDTH),
                widthProperty()
        ));

        boardView.scaleXProperty().bind(Bindings.createDoubleBinding(
                this::calculateBoardScale,
                gameArea.widthProperty(),
                gameArea.heightProperty(),
                boardView.layoutBoundsProperty()
        ));
        boardView.scaleYProperty().bind(boardView.scaleXProperty());
    }

    private double calculateBoardScale() {
        Bounds boardBounds = boardView.getLayoutBounds();
        double boardWidth = boardBounds.getWidth();
        double boardHeight = boardBounds.getHeight();
        double availableWidth = gameArea.getWidth() - 48;
        double availableHeight = gameArea.getHeight() - 48;

        if (boardWidth <= 0 || boardHeight <= 0 || availableWidth <= 0 || availableHeight <= 0) {
            return 1.0;
        }

        double scale = Math.min(availableWidth / boardWidth, availableHeight / boardHeight);
        return clamp(scale, 0.55, 1.25);
    }

    private static double clamp(double value, double min, double max) {
        return Math.max(min, Math.min(max, value));
    }

    private void setupInteractions() {
        // Vertex Clicks (Building & Stealing)
        boardView.onVertexClicked = (vertexId) -> {
            if (!clientFacade.isLocalPlayersTurn()) {
                return;
            }
            if (clientFacade.getRobberVictimVertexIds().contains(vertexId)) {
                lastVictimVertexId = vertexId;
                boardView.playStealAnimation(vertexId);
                GameSnapshot.VertexSnapshot vertex = clientFacade.getVertexSnapshot(vertexId);
                if (vertex == null || vertex.ownerPlayerId() == null) return;

                clientFacade.send(new GameCommand.StealResource(
                        clientFacade.getLocalPlayerId(),
                        vertex.ownerPlayerId(),
                        vertexId));
            }
            else if (clientFacade.getUpgradableSettlementIds().contains(vertexId)) {
                var result = clientFacade.send(new GameCommand.BuildCity(clientFacade.getLocalPlayerId(), vertexId));
                if (result.accepted()) {
                    animator.playBuildCostAnimationToVertex(Settings.CITY_COST, vertexId);
                }
            }
            else if (clientFacade.getBuildableSettlementIds().contains(vertexId)) {
                Map<Resource, Integer> cost = settlementCostForCurrentPhase();
                var result = clientFacade.send(new GameCommand.BuildSettlement(clientFacade.getLocalPlayerId(), vertexId));
                if (result.accepted()) {
                    animator.playBuildCostAnimationToVertex(cost, vertexId);
                }
            }
        };

        // Edge Clicks (Roads)
        boardView.onEdgeClicked = (edgeId) -> {
            if (!clientFacade.isLocalPlayersTurn()) {
                return;
            }
            Map<Resource, Integer> cost = roadCostForCurrentPhase();
            var result = clientFacade.send(new GameCommand.BuildRoad(clientFacade.getLocalPlayerId(), edgeId));
            if (result.accepted()) {
                animator.playBuildCostAnimationToEdge(cost, edgeId);
            }
        };

        // Tile Clicks (Robber Movement)
        boardView.onTileClicked = (tileId) -> {
            if (!clientFacade.isLocalPlayersTurn()) {
                return;
            }
            if (clientFacade.getLegalRobberTileIds().contains(tileId)) {
                clientFacade.send(new GameCommand.MoveRobber(clientFacade.getLocalPlayerId(), tileId));
                boardView.moveRobberTo(tileId);
            }
        };

        setupDashboardActions();
        setupDevelopmentCardActions();
    }

    private Map<Resource, Integer> settlementCostForCurrentPhase() {
        return isSetupPhase() ? Map.of() : Settings.SETTLEMENT_COST;
    }

    private Map<Resource, Integer> roadCostForCurrentPhase() {
        TurnPhase phase = clientFacade.getCurrentPhase();
        return phase == TurnPhase.SETUP_ROUND_1
                || phase == TurnPhase.SETUP_ROUND_2
                || phase == TurnPhase.ROAD_BUILDING_PROGRESS
                ? Map.of()
                : Settings.ROAD_COST;
    }

    private boolean isSetupPhase() {
        TurnPhase phase = clientFacade.getCurrentPhase();
        return phase == TurnPhase.SETUP_ROUND_1 || phase == TurnPhase.SETUP_ROUND_2;
    }

    private void setupDashboardActions() {
        dashboard.getEndTurnButton().setOnAction(e ->
                clientFacade.send(new GameCommand.EndTurn(clientFacade.getLocalPlayerId()))
        );

        dashboard.getRollDiceButton().setOnAction(e -> {
            // 1. Send the command to the server
            clientFacade.send(new GameCommand.RollDice(clientFacade.getLocalPlayerId()));

            // 2. Get the results
            int d1 = clientFacade.getDice1();
            int d2 = clientFacade.getDice2();

            // 3. Start the dice 3D tumble animation
            diceView.roll(d1, d2);

            // 4. THE MAGIC TIMING: Wait for the dice to land (~1.2 seconds), then pop the tiles!
            javafx.animation.PauseTransition waitForDice = new javafx.animation.PauseTransition(javafx.util.Duration.seconds(1.2));
            waitForDice.setOnFinished(event -> {
                boardView.animateRolledTiles(d1 + d2);
            });
            waitForDice.play();

        });

        dashboard.getBankTradeButton().setOnAction(e -> {
            if (bankTradeOverlay == null) {
                bankTradeOverlay = new BankTradeOverlay(clientFacade, () -> {
                    removeOverlay(bankTradeOverlay);
                    bankTradeOverlay = null;
                });
                anchorOverlayLeft(bankTradeOverlay);
            }
        });

        dashboard.getProposeTradeButton().setOnAction(e -> {
            if (tradeCreationOverlay == null) {
                tradeCreationOverlay = new TradeCreationOverlay(clientFacade, () -> {
                    removeOverlay(tradeCreationOverlay);
                    tradeCreationOverlay = null;
                });
                anchorOverlayLeft(tradeCreationOverlay);
            }
        });
    }

    private void setupDevelopmentCardActions() {
        dashboard.getBuyDevelopmentCardButton().setOnAction(e -> {
            int buyerId = clientFacade.getLocalPlayerId();
            var result = clientFacade.send(new GameCommand.BuyDevelopmentCard(buyerId));
            if (result.accepted()) {
                animator.playDevelopmentCardDrawAnimation(buyerId, clientFacade.getLocalPlayerId());
            }
        });
        dashboard.getPlayKnightButton().setOnAction(e -> playDevelopmentCard(
                new GameCommand.PlayKnight(clientFacade.getLocalPlayerId()),
                DevelopmentCardType.KNIGHT
        ));
        dashboard.getPlayRoadBuildingButton().setOnAction(e -> playDevelopmentCard(
                new GameCommand.PlayRoadBuilding(clientFacade.getLocalPlayerId()),
                DevelopmentCardType.ROAD_BUILDING
        ));
        dashboard.getPlayMonopolyButton().setOnAction(e -> {
            dashboard.enableMonopolySelection(resource -> {
                playDevelopmentCard(
                        new GameCommand.PlayMonopoly(clientFacade.getLocalPlayerId(), resource),
                        DevelopmentCardType.MONOPOLY
                );
                dashboard.disableSelectionMode();
            });
        });
        dashboard.getPlayYearOfPlentyButton().setOnAction(e -> {
            dashboard.enableYearOfPlentySelection(resources -> {
                playDevelopmentCard(
                        new GameCommand.PlayYearOfPlenty(
                                clientFacade.getLocalPlayerId(), resources.getFirst(), resources.getLast()),
                        DevelopmentCardType.YEAR_OF_PLENTY
                );
                dashboard.disableSelectionMode();
            });
        });
    }

    private void playDevelopmentCard(GameCommand command, DevelopmentCardType cardType) {
        int playerId = clientFacade.getLocalPlayerId();
        var result = clientFacade.send(command);
        if (result.accepted()) {
            animator.playDevelopmentCardPlayedAnimation(cardType, playerId, clientFacade.getLocalPlayerId());
        }
    }

    @Override
    public void onStateUpdated() {
        Platform.runLater(() -> {
            clientFacade.refreshFromEngine();
            refreshCoreUI();
            refreshSidePanel();
            handleDiscardPhase();
            handleTradePhase();
        });
    }

    private void refreshCoreUI() {
        if (bankTradeOverlay != null) {
            removeOverlay(bankTradeOverlay);
            bankTradeOverlay = null;
        }
        boardView.refreshAllViews(clientFacade);
        boardView.refreshHighlights(clientFacade);
        dashboard.refresh(clientFacade.getClientGameState(), clientFacade);
        GameSnapshot snapshot = clientFacade.getSnapshot();
        if (snapshot != null) {
            cardDeckView.setRemainingCount(snapshot.bank().remainingDevelopmentCards());
        }
    }

    private void refreshSidePanel() {
        for (GameSnapshot.PlayerSnapshot player : clientFacade.getPlayers()) {
            PlayerCard card = sidePanel.getCardForId(player.id());
            if (card != null) {
                int totalResources = player.resources().values().stream().mapToInt(Integer::intValue).sum();
                card.updateStats(totalResources, player.developmentCards().size(),
                        player.knightsPlayedCount(), player.longestRoadLength(), player.totalVictoryPoints());
                card.getRoadStats().setAchievementActive(player.hasLongestRoad());
                card.getArmyStats().setAchievementActive(player.hasLargestArmy());
                card.setActiveTurn(player.id() == clientFacade.getCurrentPlayerId());
            }
        }
    }

    private void handleDiscardPhase() {
        GameSnapshot.PlayerSnapshot activeDiscarder =
                (clientFacade.getCurrentPhase() == TurnPhase.DISCARDING && !clientFacade.getPendingDiscardPlayers().isEmpty())
                        ? clientFacade.getPendingDiscardPlayers().getFirst() : null;
        if (activeDiscarder != null && activeDiscarder.id() != clientFacade.getLocalPlayerId()) {
            activeDiscarder = null;
        }

        if (discardOverlay != null && (activeDiscarder == null || discardOverlay.getPlayerId() != activeDiscarder.id())) {
            removeOverlay(discardOverlay);
            discardOverlay = null;
        }

        if (activeDiscarder != null && discardOverlay == null) {
            discardOverlay = new DiscardOverlay(clientFacade, activeDiscarder);
            gameArea.getChildren().add(discardOverlay);
        }
    }

    private void handleTradePhase() {
        TurnPhase phase = clientFacade.getCurrentPhase();

        boolean localTradeRespondent = clientFacade.getCurrentTradeRespondent() != null
                && clientFacade.getCurrentTradeRespondent().id() == clientFacade.getLocalPlayerId();
        if (phase == TurnPhase.TRADE_POLLING && localTradeRespondent) {
            if (tradeResponseOverlay == null) {
                tradeResponseOverlay = new TradeResponseOverlay(clientFacade, () -> {
                    removeOverlay(tradeResponseOverlay);
                    tradeResponseOverlay = null;
                });
                StackPane.setAlignment(tradeResponseOverlay, Pos.CENTER);
                gameArea.getChildren().add(tradeResponseOverlay);
            }
        } else if (tradeResponseOverlay != null) {
            removeOverlay(tradeResponseOverlay);
            tradeResponseOverlay = null;
        }

        if (phase == TurnPhase.TRADE_SELECTION && clientFacade.isLocalPlayersTurn()) {
            if (tradeSelectionOverlay == null) {
                tradeSelectionOverlay = new TradeSelectionOverlay(clientFacade, () -> {
                    removeOverlay(tradeSelectionOverlay);
                    tradeSelectionOverlay = null;
                });
                anchorOverlayLeft(tradeSelectionOverlay);
            }
        } else if (tradeSelectionOverlay != null) {
            removeOverlay(tradeSelectionOverlay);
            tradeSelectionOverlay = null;
        }
    }

    private void removeOverlay(Node overlay) {
        gameArea.getChildren().remove(overlay);
    }

    private void anchorOverlayLeft(Node overlay) {
        StackPane.setAlignment(overlay, Pos.CENTER_LEFT);
        StackPane.setMargin(overlay, new Insets(0, 0, 0, 20));
        gameArea.getChildren().add(overlay);
    }

    // ==========================================
    // SPECIAL EVENTS (Now extremely clean)
    // ==========================================

    @Override
    public void onError(String message) {
        System.err.println("ERROR: " + message);
    }

    @Override
    public void onSevenRolled() {
        Platform.runLater(() -> boardView.triggerRobberRage());
    }

    @Override
    public void onRollResourceDistributed(int tileId, Player recipient, Resource resource, int amount) {
        Platform.runLater(() -> {
            for (int i = 0; i < amount; i++) {
                animator.playResourcePayoutAnimation(
                        resource,
                        tileId,
                        recipient.getId(),
                        clientFacade.getLocalPlayerId(),
                        i * 120
                );
            }
        });
    }

    @Override
    public void onResourceStolen(Resource resource, Player thief, Player victim) {
        Platform.runLater(() ->
                animator.playFlyingStealAnimation(resource, thief, victim, lastVictimVertexId, clientFacade.getLocalPlayerId())
        );
    }

    @Override
    public void onLongestRoadAcquire(Player winner) {
        Platform.runLater(() -> {
            refreshSidePanel();
            sidePanel.logRaw(winner.getName() + " now has the Longest Road!");
            PlayerCard card = sidePanel.getCardForId(winner.getId());
            if (card != null) animator.playTrophyAnimation(card.getRoadStats());
        });
    }

    @Override
    public void onLargestArmyAcquire(Player winner) {
        Platform.runLater(() -> {
            refreshSidePanel();
            sidePanel.logRaw(winner.getName() + " has mobilized the Largest Army!");
            PlayerCard card = sidePanel.getCardForId(winner.getId());
            if (card != null) animator.playTrophyAnimation(card.getArmyStats());
        });
    }

    @Override
    public void onActionLogged(String message) {
        Platform.runLater(() -> sidePanel.logRaw(message));
    }

    @Override
    public void onGameWon(Player winner) {
        Platform.runLater(() -> animator.playVictoryScreen(winner, this::restartGame));
    }

    private void restartGame() {
        Stage stage = (Stage) getScene().getWindow();
        gameArea.getChildren().removeIf(node -> node instanceof VBox);
    }

    public DashboardView getDashboard() {
        return dashboard;
    }
}
