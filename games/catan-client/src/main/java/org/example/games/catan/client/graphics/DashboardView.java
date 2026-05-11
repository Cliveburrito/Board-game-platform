package org.example.games.catan.client.graphics;

import javafx.animation.FadeTransition;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.layout.*;
import javafx.util.Duration;
import org.example.games.catan.client.ClientGameState;
import org.example.games.catan.client.GameClientFacade;
import org.example.games.catan.core.Settings;
import org.example.games.catan.core.models.DevelopmentCard;
import org.example.games.catan.core.models.Resource;
import org.example.games.catan.core.protocol.GameSnapshot;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

public class DashboardView extends BorderPane {

    private final HBox resourceContainer = new HBox(8);
    private final HBox devCardContainer = new HBox(6);
    private final PieceContainerView pieceContainer = new PieceContainerView();
    private final BuildInfoView buildInfoView = new BuildInfoView(Settings.RED);

    private final FlowPane actionContainer = new FlowPane(8, 8);
    private final Button endTurnButton = new Button("End Turn");
    private final Button rollDiceButton = new Button("Roll Dice");
    private final Button buyDevelopmentCardButton = new Button("Buy Development Card");
    private final Button bankTradeButton = new Button("Trade with the Bank");
    private final Button playKnightButton = new Button("Play Knight");
    private final Button playMonopolyButton = new Button("Play Monopoly");
    private final Button playYearOfPlentyButton = new Button("Play Year Of Plenty");
    private final Button playRoadBuildingButton = new Button("Play Road Building");
    private final Button proposeTradeButton = new Button("Propose trade");

    // Selection mode callbacks
    private Consumer<Resource> monopolyCallback;
    private Consumer<List<Resource>> yearOfPlentyCallback;
    private List<Resource> selectedResources = new ArrayList<>();

    // Left side = resources + pieces
    private final HBox leftContainer = new HBox(20);

    public DashboardView() {
        setPadding(new Insets(12));
        getStyleClass().add("dashboard");

        // Left section
        resourceContainer.setAlignment(Pos.CENTER_LEFT);
        pieceContainer.setAlignment(Pos.CENTER_LEFT);
        buildInfoView.setAlignment(Pos.CENTER_LEFT);
        leftContainer.setAlignment(Pos.CENTER_LEFT);
        leftContainer.getChildren().addAll(resourceContainer, pieceContainer,  buildInfoView);

        // Center section
        devCardContainer.setAlignment(Pos.CENTER);
        setCenter(devCardContainer);
        BorderPane.setAlignment(devCardContainer, Pos.CENTER);

        // Right section
        actionContainer.setAlignment(Pos.CENTER_RIGHT);
        actionContainer.setHgap(8);
        actionContainer.setVgap(8);
        actionContainer.getStyleClass().add("dashboard-actions");
        actionContainer.getChildren().addAll(
                rollDiceButton,
                buyDevelopmentCardButton,
                bankTradeButton,
                playRoadBuildingButton,
                playKnightButton,
                playMonopolyButton,
                playYearOfPlentyButton,
                proposeTradeButton,
                endTurnButton
        );

        List<Button> actionButtons = List.of(
                rollDiceButton,
                buyDevelopmentCardButton,
                bankTradeButton,
                playRoadBuildingButton,
                playKnightButton,
                playMonopolyButton,
                playYearOfPlentyButton,
                proposeTradeButton,
                endTurnButton
        );
        actionButtons.forEach(button -> button.getStyleClass().add("action-button"));
        rollDiceButton.getStyleClass().add("action-button-confirm");
        endTurnButton.getStyleClass().add("action-button-danger");

        setLeft(leftContainer);
        setRight(actionContainer);

        BorderPane.setAlignment(leftContainer, Pos.CENTER_LEFT);
        BorderPane.setAlignment(actionContainer, Pos.CENTER_RIGHT);

        // Optional: give center area room to breathe
        devCardContainer.setMaxWidth(Double.MAX_VALUE);
    }

    public void refresh(ClientGameState clientGameState, GameClientFacade clientFacade) {
        GameSnapshot snapshot = clientGameState.getSnapshot();
        if (snapshot == null) {
            return;
        }

        GameSnapshot.PlayerSnapshot player = clientFacade.getLocalPlayer();
        if (player == null) {
            return;
        }

        for (Node node : resourceContainer.getChildren()) {
            if (node instanceof ResourceView rv) {
                rv.updateCount(player.resources().getOrDefault(rv.getResource(), 0));
            }
        }

        pieceContainer.refresh(player);
        buildInfoView.refresh(player.color());

        clearDevCards();
        player.developmentCards().forEach(cardType -> addDevCard(new DevelopmentCardView(cardType)));

        java.util.Set<String> availableActions = clientFacade.getAvailableActions();
        boolean localTurn = clientFacade.isLocalPlayersTurn();

        boolean canRoll = localTurn && availableActions.contains("ROLL_DICE");
        rollDiceButton.setVisible(canRoll);
        rollDiceButton.setManaged(canRoll);

        boolean canBuyDev = localTurn && availableActions.contains("BUY_DEV_CARD");
        buyDevelopmentCardButton.setVisible(canBuyDev);
        buyDevelopmentCardButton.setManaged(canBuyDev);

        boolean canEnd = localTurn && !clientFacade.isWaitingForMandatoryAction();
        endTurnButton.setDisable(!canEnd);
        endTurnButton.setVisible(localTurn);
        endTurnButton.setManaged(localTurn);

        boolean canTradeWithBank = localTurn && availableActions.contains("BANK_TRADE");
        bankTradeButton.setVisible(canTradeWithBank);
        bankTradeButton.setManaged(canTradeWithBank);

        boolean canPlayKnight = localTurn && availableActions.contains("PLAY_KNIGHT");
        playKnightButton.setVisible(canPlayKnight);
        playKnightButton.setManaged(canPlayKnight);

        boolean canPlayMonopoly = localTurn && availableActions.contains("PLAY_MONOPOLY");
        playMonopolyButton.setVisible(canPlayMonopoly);
        playMonopolyButton.setManaged(canPlayMonopoly);

        boolean canPlayRoadBuilding = localTurn && availableActions.contains("PLAY_ROAD_BUILDING");
        playRoadBuildingButton.setVisible(canPlayRoadBuilding);
        playRoadBuildingButton.setManaged(canPlayRoadBuilding);

        boolean canPlayYearOfPlenty = localTurn && availableActions.contains("PLAY_YEAR_OF_PLENTY");
        playYearOfPlentyButton.setVisible(canPlayYearOfPlenty);
        playYearOfPlentyButton.setManaged(canPlayYearOfPlenty);

        boolean canProposeTrade = localTurn && availableActions.contains("PLAYER_TRADE");
        proposeTradeButton.setVisible(canProposeTrade);
        proposeTradeButton.setManaged(canProposeTrade);
    }

    public Button getEndTurnButton() {
        return endTurnButton;
    }

    public Button getRollDiceButton() {
        return rollDiceButton;
    }

    public Button getBuyDevelopmentCardButton() {
        return buyDevelopmentCardButton;
    }

    public Button getPlayKnightButton() { return playKnightButton; }

    public Button getPlayMonopolyButton() { return playMonopolyButton; }

    public Button getPlayRoadBuildingButton() { return playRoadBuildingButton; }

    public Button getPlayYearOfPlentyButton() { return playYearOfPlentyButton; }

    public Button getBankTradeButton() { return bankTradeButton; }

    public Button getProposeTradeButton() {return proposeTradeButton; }

    public void addResourceView(ResourceView view) {
        resourceContainer.getChildren().add(view);
    }

    // Helper to apply an action to all ResourceViews
    private void forEachResourceView(Consumer<ResourceView> action) {
        for (Node node : resourceContainer.getChildren()) {
            if (node instanceof ResourceView rv) {
                action.accept(rv);
            }
        }
    }

    // Enable selection for Monopoly
    public void enableMonopolySelection(Consumer<Resource> onSelected) {
        monopolyCallback = onSelected;
        yearOfPlentyCallback = null;
        selectedResources.clear();
        forEachResourceView(rv -> {
            rv.setOnMouseClicked(e -> handleResourceClick(rv.getResource()));
            rv.getStyleClass().removeAll("resource-selected");
            if (!rv.getStyleClass().contains("resource-selectable")) {
                rv.getStyleClass().add("resource-selectable");
            }
        });
    }

    // Enable selection for Year of Plenty
    public void enableYearOfPlentySelection(Consumer<List<Resource>> onSelected) {
        yearOfPlentyCallback = onSelected;
        monopolyCallback = null;
        selectedResources.clear();
        forEachResourceView(rv -> {
            rv.setOnMouseClicked(e -> handleResourceClick(rv.getResource()));
            rv.getStyleClass().removeAll("resource-selected");
            if (!rv.getStyleClass().contains("resource-selectable")) {
                rv.getStyleClass().add("resource-selectable");
            }
        });
    }

    // Disable any selection mode
    public void disableSelectionMode() {
        monopolyCallback = null;
        yearOfPlentyCallback = null;
        selectedResources.clear();
        forEachResourceView(rv -> {
            rv.setOnMouseClicked(null);
            rv.getStyleClass().removeAll("resource-selectable", "resource-selected");
        });
    }

    private void handleResourceClick(Resource resource) {
        if (monopolyCallback != null) {
            monopolyCallback.accept(resource);
            disableSelectionMode();
        } else if (yearOfPlentyCallback != null) {
            if (selectedResources.isEmpty()) {
                selectedResources.add(resource);
                // Highlight selected resource (green)
                forEachResourceView(rv -> {
                    if (rv.getResource() == resource) {
                        rv.getStyleClass().remove("resource-selectable");
                        if (!rv.getStyleClass().contains("resource-selected")) {
                            rv.getStyleClass().add("resource-selected");
                        }
                    }
                });
            } else if (selectedResources.size() == 1) {
                selectedResources.add(resource);
                yearOfPlentyCallback.accept(new ArrayList<>(selectedResources));
                disableSelectionMode();
            }
        }
    }

    public void addPieceView(Node view) {
        pieceContainer.getChildren().add(view);
    }

    public void addDevCard(DevelopmentCardView cardView) {
        devCardContainer.getChildren().add(cardView);
    }

    public void playDevCard(DevelopmentCard card) {
        for (var node : devCardContainer.getChildren()) {
            DevelopmentCardView view = (DevelopmentCardView) node;
            if (view.getCard() == card) {
                FadeTransition fade = new FadeTransition(Duration.millis(250), view);
                fade.setToValue(0);
                fade.setOnFinished(e -> devCardContainer.getChildren().remove(view));
                fade.play();
                break;
            }
        }
    }

    public void clearDevCards() {
        devCardContainer.getChildren().clear();
    }

    public HBox getResourceContainer() {
        return resourceContainer;
    }

    public VBox getPieceContainer() {
        return pieceContainer;
    }

    public HBox getDevCardContainer() {
        return devCardContainer;
    }
}
