package org.example.games.catan.client.graphics;

import javafx.animation.*;
import javafx.geometry.Bounds;
import javafx.geometry.Insets;
import javafx.geometry.Point2D;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.image.ImageView;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.shape.CubicCurveTo;
import javafx.scene.shape.MoveTo;
import javafx.scene.shape.Path;
import javafx.util.Duration;
import org.example.games.catan.client.graphics.side_panel.PlayerCard;
import org.example.games.catan.client.graphics.side_panel.SidePanel;
import org.example.games.catan.client.graphics.side_panel.StatIconView;
import org.example.games.catan.core.models.DevelopmentCardType;
import org.example.games.catan.core.models.Player;
import org.example.games.catan.core.models.Resource;

import java.util.Map;

public class AnimationManager {

    private final StackPane gameArea;
    private final BoardView boardView;
    private final DashboardView dashboard;
    private final SidePanel sidePanel;
    private final CardDeckView cardDeckView;

    public AnimationManager(StackPane gameArea, BoardView boardView, DashboardView dashboard, SidePanel sidePanel, CardDeckView cardDeckView) {
        this.gameArea = gameArea;
        this.boardView = boardView;
        this.dashboard = dashboard;
        this.sidePanel = sidePanel;
        this.cardDeckView = cardDeckView;
    }

    /**
     * The 3-Stage Flying Steal Animation
     */
    public void playFlyingStealAnimation(Resource resource, Player thief, Player victim, int lastVictimVertexId, int currentPlayerId) {
        ResourceForAnimation icon = new ResourceForAnimation(resource);
        icon.setFitWidth(25);
        icon.setPreserveRatio(true);
        icon.setManaged(false); // Let us move it freely

        // 1. Find Start Node
        Node startNode;
        if (thief.getId() == currentPlayerId && lastVictimVertexId != -1) {
            startNode = boardView.getVertexView(lastVictimVertexId);
            if (startNode == null) startNode = boardView; // Fallback
        } else {
            startNode = boardView;
        }

        Bounds startBounds = startNode.localToScene(startNode.getBoundsInLocal());
        Point2D startPos = gameArea.sceneToLocal(startBounds.getCenterX(), startBounds.getCenterY());

        icon.setLayoutX(startPos.getX() - 20);
        icon.setLayoutY(startPos.getY() - 20);
        icon.setScaleX(0.1);
        icon.setScaleY(0.1);
        gameArea.getChildren().add(icon);

        // 2. Find Target Node
        Node targetNode;
        if (thief.getId() == currentPlayerId) {
            targetNode = dashboard;
        } else {
            targetNode = sidePanel.getCardForId(thief.getId());
        }

        Bounds targetBounds = targetNode.localToScene(targetNode.getBoundsInLocal());
        Point2D targetPos = gameArea.sceneToLocal(targetBounds.getCenterX(), targetBounds.getCenterY());

        // 3. Phases
        TranslateTransition ttPop = new TranslateTransition(Duration.millis(350), icon);
        ttPop.setByY(-60);
        ScaleTransition stPop = new ScaleTransition(Duration.millis(350), icon);
        stPop.setToX(1.5); stPop.setToY(1.5);
        ParallelTransition popUp = new ParallelTransition(ttPop, stPop);
        popUp.setInterpolator(Interpolator.EASE_OUT);

        PauseTransition hangTime = new PauseTransition(Duration.millis(700));

        double travelX = targetPos.getX() - startPos.getX();
        double travelY = targetPos.getY() - (startPos.getY() - 60);

        TranslateTransition ttSwipe = new TranslateTransition(Duration.millis(450), icon);
        ttSwipe.setByX(travelX); ttSwipe.setByY(travelY);
        ScaleTransition stSwipe = new ScaleTransition(Duration.millis(450), icon);
        stSwipe.setToX(0.2); stSwipe.setToY(0.2);
        FadeTransition ftSwipe = new FadeTransition(Duration.millis(450), icon);
        ftSwipe.setToValue(0.0);

        ParallelTransition swipe = new ParallelTransition(ttSwipe, stSwipe, ftSwipe);
        swipe.setInterpolator(Interpolator.EASE_IN);

        SequentialTransition fullAnimation = new SequentialTransition(popUp, hangTime, swipe);
        fullAnimation.setOnFinished(e -> gameArea.getChildren().remove(icon));
        fullAnimation.play();
    }

    /**
     * Bouncing and spinning trophy for achieving special cards
     */
    public void playTrophyAnimation(StatIconView iconView) {
        ScaleTransition scale = new ScaleTransition(Duration.millis(300), iconView);
        scale.setFromX(1.0); scale.setFromY(1.0);
        scale.setToX(1.3); scale.setToY(1.3);
        scale.setAutoReverse(true);
        scale.setCycleCount(2);

        RotateTransition rotate = new RotateTransition(Duration.millis(600), iconView);
        rotate.setByAngle(360);
        rotate.setInterpolator(Interpolator.EASE_BOTH);

        new ParallelTransition(scale, rotate).play();
    }

    public void playDevelopmentCardDrawAnimation(int recipientPlayerId, int currentPlayerId) {
        Node startNode = cardDeckView.getDeckImageView();
        Node targetNode = dashboard.getDevCardContainer();

        if (recipientPlayerId != currentPlayerId) {
            PlayerCard recipientCard = sidePanel.getCardForId(recipientPlayerId);
            if (recipientCard != null) {
                targetNode = recipientCard.getDevCardStats();
            }
        }

        if (startNode.getScene() == null || targetNode == null || targetNode.getScene() == null) {
            return;
        }

        Bounds startBounds = startNode.localToScene(startNode.getBoundsInLocal());
        Bounds targetBounds = targetNode.localToScene(targetNode.getBoundsInLocal());
        Point2D start = gameArea.sceneToLocal(startBounds.getCenterX(), startBounds.getCenterY());
        Point2D target = gameArea.sceneToLocal(targetBounds.getCenterX(), targetBounds.getCenterY());

        ImageView flyingCard = new ImageView(TextureLoader.getDeck());
        flyingCard.setFitHeight(96);
        flyingCard.setPreserveRatio(true);
        flyingCard.setSmooth(true);
        flyingCard.setManaged(false);
        flyingCard.setMouseTransparent(true);
        flyingCard.setOpacity(0.98);
        gameArea.getChildren().add(flyingCard);

        double width = flyingCard.getBoundsInLocal().getWidth();
        double height = flyingCard.getBoundsInLocal().getHeight();
        flyingCard.setLayoutX(-width / 2);
        flyingCard.setLayoutY(-height / 2);
        flyingCard.setScaleX(0.62);
        flyingCard.setScaleY(0.62);
        flyingCard.setRotate(-10);

        double lift = Math.max(90, Math.abs(target.getY() - start.getY()) * 0.32);
        Path path = new Path(
                new MoveTo(start.getX(), start.getY()),
                new CubicCurveTo(
                        start.getX() + 70,
                        start.getY() - lift,
                        target.getX() - 120,
                        target.getY() - lift,
                        target.getX(),
                        target.getY()
                )
        );

        PathTransition fly = new PathTransition(Duration.millis(820), path, flyingCard);
        fly.setInterpolator(Interpolator.SPLINE(0.18, 0.82, 0.24, 1.0));

        RotateTransition spin = new RotateTransition(Duration.millis(820), flyingCard);
        spin.setFromAngle(-12);
        spin.setToAngle(recipientPlayerId == currentPlayerId ? 354 : 540);
        spin.setInterpolator(Interpolator.EASE_BOTH);

        ScaleTransition settleScale = new ScaleTransition(Duration.millis(820), flyingCard);
        settleScale.setFromX(0.62);
        settleScale.setFromY(0.62);
        settleScale.setToX(recipientPlayerId == currentPlayerId ? 0.88 : 0.38);
        settleScale.setToY(recipientPlayerId == currentPlayerId ? 0.88 : 0.38);
        settleScale.setInterpolator(Interpolator.EASE_BOTH);

        FadeTransition fade = new FadeTransition(Duration.millis(180), flyingCard);
        fade.setDelay(Duration.millis(690));
        fade.setToValue(0.0);

        Node animationTarget = targetNode;
        ParallelTransition travel = new ParallelTransition(fly, spin, settleScale, fade);
        travel.setOnFinished(e -> {
            gameArea.getChildren().remove(flyingCard);
            pulseTarget(animationTarget);
        });

        pulseDeck();
        travel.play();
    }

    private void pulseDeck() {
        ScaleTransition pulse = new ScaleTransition(Duration.millis(160), cardDeckView);
        pulse.setFromX(1.0);
        pulse.setFromY(1.0);
        pulse.setToX(1.08);
        pulse.setToY(1.08);
        pulse.setAutoReverse(true);
        pulse.setCycleCount(2);
        pulse.play();
    }

    private void pulseTarget(Node targetNode) {
        ScaleTransition pulse = new ScaleTransition(Duration.millis(180), targetNode);
        pulse.setFromX(1.0);
        pulse.setFromY(1.0);
        pulse.setToX(1.08);
        pulse.setToY(1.08);
        pulse.setAutoReverse(true);
        pulse.setCycleCount(2);
        pulse.play();
    }

    public void playBuildCostAnimation(Map<Resource, Integer> cost, Node buildTarget) {
        if (buildTarget == null || buildTarget.getScene() == null) {
            return;
        }
        if (cost == null || cost.isEmpty()) {
            pulseTarget(buildTarget);
            return;
        }

        int flightIndex = 0;
        for (Map.Entry<Resource, Integer> entry : cost.entrySet()) {
            for (int i = 0; i < entry.getValue(); i++) {
                Node source = findDashboardResourceView(entry.getKey());
                if (source != null && source.getScene() != null) {
                    playSingleBuildResourceFlight(entry.getKey(), source, buildTarget, flightIndex * 115);
                    flightIndex++;
                }
            }
        }

        PauseTransition targetPulseDelay = new PauseTransition(Duration.millis(520 + flightIndex * 115L));
        targetPulseDelay.setOnFinished(e -> pulseTarget(buildTarget));
        targetPulseDelay.play();
    }

    public void playBuildCostAnimationToVertex(Map<Resource, Integer> cost, int vertexId) {
        playBuildCostAnimation(cost, boardView.getVertexView(vertexId));
    }

    public void playBuildCostAnimationToEdge(Map<Resource, Integer> cost, int edgeId) {
        playBuildCostAnimation(cost, boardView.getEdgeView(edgeId));
    }

    private Node findDashboardResourceView(Resource resource) {
        for (Node node : dashboard.getResourceContainer().getChildren()) {
            if (node instanceof ResourceView resourceView && resourceView.getResource() == resource) {
                return resourceView;
            }
        }
        return null;
    }

    private void playSingleBuildResourceFlight(Resource resource, Node sourceNode, Node targetNode, int delayMillis) {
        Bounds sourceBounds = sourceNode.localToScene(sourceNode.getBoundsInLocal());
        Bounds targetBounds = targetNode.localToScene(targetNode.getBoundsInLocal());
        Point2D source = gameArea.sceneToLocal(sourceBounds.getCenterX(), sourceBounds.getCenterY());
        Point2D target = gameArea.sceneToLocal(targetBounds.getCenterX(), targetBounds.getCenterY());

        ResourceForAnimation icon = new ResourceForAnimation(resource);
        icon.setFitWidth(30);
        icon.setPreserveRatio(true);
        icon.setManaged(false);
        icon.setMouseTransparent(true);
        icon.setLayoutX(source.getX() - 15);
        icon.setLayoutY(source.getY() - 15);
        icon.setScaleX(0.6);
        icon.setScaleY(0.6);
        icon.setOpacity(0.98);
        gameArea.getChildren().add(icon);

        double lift = Math.max(80, Math.abs(target.getY() - source.getY()) * 0.35);
        Path path = new Path(
                new MoveTo(source.getX(), source.getY()),
                new CubicCurveTo(
                        source.getX() + 20,
                        source.getY() - lift,
                        target.getX() - 20,
                        target.getY() - lift,
                        target.getX(),
                        target.getY()
                )
        );

        PathTransition fly = new PathTransition(Duration.millis(560), path, icon);
        fly.setDelay(Duration.millis(delayMillis));
        fly.setInterpolator(Interpolator.SPLINE(0.18, 0.82, 0.24, 1.0));

        RotateTransition rotate = new RotateTransition(Duration.millis(560), icon);
        rotate.setDelay(Duration.millis(delayMillis));
        rotate.setByAngle(220);
        rotate.setInterpolator(Interpolator.EASE_BOTH);

        ScaleTransition shrink = new ScaleTransition(Duration.millis(560), icon);
        shrink.setDelay(Duration.millis(delayMillis));
        shrink.setToX(0.18);
        shrink.setToY(0.18);
        shrink.setInterpolator(Interpolator.EASE_IN);

        FadeTransition fade = new FadeTransition(Duration.millis(150), icon);
        fade.setDelay(Duration.millis(delayMillis + 430));
        fade.setToValue(0.0);

        ParallelTransition animation = new ParallelTransition(fly, rotate, shrink, fade);
        animation.setOnFinished(e -> gameArea.getChildren().remove(icon));
        animation.play();
    }

    public void playDevelopmentCardPlayedAnimation(DevelopmentCardType cardType, int playerId, int currentPlayerId) {
        Node sourceNode = dashboard.getDevCardContainer();
        if (playerId != currentPlayerId) {
            PlayerCard sourceCard = sidePanel.getCardForId(playerId);
            if (sourceCard != null) {
                sourceNode = sourceCard.getDevCardStats();
            }
        }

        if (sourceNode == null || sourceNode.getScene() == null) {
            return;
        }

        Bounds sourceBounds = sourceNode.localToScene(sourceNode.getBoundsInLocal());
        Point2D source = gameArea.sceneToLocal(sourceBounds.getCenterX(), sourceBounds.getCenterY());
        Point2D center = new Point2D(gameArea.getWidth() / 2, gameArea.getHeight() / 2);

        ImageView playedCard = new ImageView(TextureLoader.getDevelopmentCard(cardType));
        playedCard.setFitHeight(210);
        playedCard.setPreserveRatio(true);
        playedCard.setSmooth(true);
        playedCard.setManaged(false);
        playedCard.setMouseTransparent(true);
        playedCard.setOpacity(0.0);

        gameArea.getChildren().add(playedCard);

        double width = playedCard.getBoundsInLocal().getWidth();
        double height = playedCard.getBoundsInLocal().getHeight();
        playedCard.setLayoutX(source.getX() - width / 2);
        playedCard.setLayoutY(source.getY() - height / 2);
        playedCard.setScaleX(0.34);
        playedCard.setScaleY(0.34);
        playedCard.setRotate(-4);

        FadeTransition drawFade = new FadeTransition(Duration.millis(360), playedCard);
        drawFade.setFromValue(0.0);
        drawFade.setToValue(1.0);

        TranslateTransition drawMove = new TranslateTransition(Duration.millis(720), playedCard);
        drawMove.setFromX(0);
        drawMove.setFromY(0);
        drawMove.setToX(center.getX() - source.getX());
        drawMove.setToY(center.getY() - source.getY());
        drawMove.setInterpolator(Interpolator.SPLINE(0.16, 0.84, 0.24, 1.0));

        ScaleTransition drawScale = new ScaleTransition(Duration.millis(720), playedCard);
        drawScale.setFromX(0.34);
        drawScale.setFromY(0.34);
        drawScale.setToX(1.12);
        drawScale.setToY(1.12);
        drawScale.setInterpolator(Interpolator.EASE_OUT);

        RotateTransition straighten = new RotateTransition(Duration.millis(720), playedCard);
        straighten.setFromAngle(-4);
        straighten.setToAngle(2);
        straighten.setInterpolator(Interpolator.EASE_OUT);

        ParallelTransition drawToCenter = new ParallelTransition(drawFade, drawMove, drawScale, straighten);

        PauseTransition hold = new PauseTransition(Duration.millis(420));

        TranslateTransition pullAway = new TranslateTransition(Duration.millis(520), playedCard);
        pullAway.setFromX(center.getX() - source.getX());
        pullAway.setFromY(center.getY() - source.getY());
        pullAway.setToX(center.getX() - source.getX() + 70);
        pullAway.setToY(center.getY() - source.getY() - gameArea.getHeight() * 0.62);
        pullAway.setInterpolator(Interpolator.EASE_IN);

        ScaleTransition pullScale = new ScaleTransition(Duration.millis(520), playedCard);
        pullScale.setToX(0.62);
        pullScale.setToY(0.62);
        pullScale.setInterpolator(Interpolator.EASE_IN);

        RotateTransition pullRotate = new RotateTransition(Duration.millis(520), playedCard);
        pullRotate.setByAngle(18);
        pullRotate.setInterpolator(Interpolator.EASE_IN);

        FadeTransition pullFade = new FadeTransition(Duration.millis(520), playedCard);
        pullFade.setFromValue(1.0);
        pullFade.setToValue(0.0);

        ParallelTransition leaveCenter = new ParallelTransition(pullAway, pullScale, pullRotate, pullFade);
        SequentialTransition sequence = new SequentialTransition(drawToCenter, hold, leaveCenter);
        sequence.setOnFinished(e -> gameArea.getChildren().remove(playedCard));
        sequence.play();
    }

    /**
     * Renders the final victory screen over the game area
     */
    public void playVictoryScreen(Player winner, Runnable onPlayAgain) {
        VBox overlay = new VBox(20);
        overlay.setAlignment(Pos.CENTER);
        overlay.setStyle("-fx-background-color: rgba(0,0,0,0.8); -fx-background-radius: 15;");
        overlay.setPadding(new Insets(40));
        overlay.setMaxWidth(400);

        Label winLabel = new Label(winner.getName() + " wins!");
        winLabel.setStyle("-fx-text-fill: gold; -fx-font-size: 36px; -fx-font-weight: bold;");

        Button playAgain = new Button("Play Again");
        playAgain.setStyle("-fx-font-size: 18px; -fx-padding: 10 20;");
        playAgain.setOnAction(e -> onPlayAgain.run());

        overlay.getChildren().addAll(winLabel, playAgain);
        StackPane.setAlignment(overlay, Pos.CENTER);
        gameArea.getChildren().add(overlay);

        ScaleTransition scale = new ScaleTransition(Duration.seconds(0.5), winLabel);
        scale.setFromX(0.5); scale.setFromY(0.5);
        scale.setToX(1.2); scale.setToY(1.2);
        scale.setAutoReverse(true);
        scale.setCycleCount(2);
        scale.play();

        FadeTransition fade = new FadeTransition(Duration.seconds(0.8), overlay);
        fade.setFromValue(0);
        fade.setToValue(1);
        fade.play();
    }

    /**
     * THE RESOURCE PAYOUT ANIMATION
     * Flies a specific resource icon from a Tile to a Player's UI.
     */
    public void playResourcePayoutAnimation(Resource resource, int sourceTileId, int recipientPlayerId, int currentPlayerId, int delayOffsetMillis) {
        if (resource == Resource.DESERT) return;

        // 1. Fetch the exact image you provided for this resource
        ResourceForAnimation icon = new ResourceForAnimation(resource);
        icon.setFitWidth(25);
        icon.setPreserveRatio(true);
        icon.setManaged(false);

        // 2. Find the Start Point (The Tile)
        TileView startTile = boardView.getTileView(sourceTileId);
        if (startTile == null) return;

        javafx.geometry.Bounds startBounds = startTile.localToScene(startTile.getBoundsInLocal());
        javafx.geometry.Point2D startPos = gameArea.sceneToLocal(startBounds.getCenterX(), startBounds.getCenterY());

        // Add a slight random scatter so multiple resources don't perfectly overlap
        double scatterX = (Math.random() - 0.5) * 40;
        double scatterY = (Math.random() - 0.5) * 40;

        icon.setLayoutX(startPos.getX() - 17.5 + scatterX);
        icon.setLayoutY(startPos.getY() - 17.5 + scatterY);
        icon.setScaleX(0.0);
        icon.setScaleY(0.0);

        gameArea.getChildren().add(icon);

        // 3. Find the Target Node
        Node targetNode;
        if (recipientPlayerId == currentPlayerId) {
            targetNode = dashboard; // Goes to bottom
        } else {
            targetNode = sidePanel.getCardForId(recipientPlayerId); // Goes to right
        }
        if (targetNode == null) return;

        javafx.geometry.Bounds targetBounds = targetNode.localToScene(targetNode.getBoundsInLocal());
        javafx.geometry.Point2D targetPos = gameArea.sceneToLocal(targetBounds.getCenterX(), targetBounds.getCenterY());

        // 4. The Animation: Pop out -> Hover -> Zip to player

        // Pop out of the tile
        ScaleTransition pop = new ScaleTransition(Duration.millis(300), icon);
        pop.setToX(1.2); pop.setToY(1.2);
        pop.setInterpolator(Interpolator.EASE_OUT);

        // Hang in the air briefly
        PauseTransition hang = new PauseTransition(Duration.millis(600));

        // Zip to the UI
        double travelX = targetPos.getX() - icon.getLayoutX();
        double travelY = targetPos.getY() - icon.getLayoutY();

        TranslateTransition zip = new TranslateTransition(Duration.millis(500), icon);
        zip.setByX(travelX);
        zip.setByY(travelY);
        zip.setInterpolator(Interpolator.EASE_IN);

        ScaleTransition shrink = new ScaleTransition(Duration.millis(500), icon);
        shrink.setToX(0.2); shrink.setToY(0.2);

        FadeTransition fade = new FadeTransition(Duration.millis(500), icon);
        fade.setToValue(0.0);

        ParallelTransition flyAway = new ParallelTransition(zip, shrink, fade);

        // 5. Sequence it all together WITH the delay offset
        SequentialTransition fullSequence = new SequentialTransition(pop, hang, flyAway);

        // If they get 3 resources, we want them to pop out one after another, not all at once!
        fullSequence.setDelay(Duration.millis(delayOffsetMillis));
        fullSequence.setOnFinished(e -> gameArea.getChildren().remove(icon));
        fullSequence.play();
    }
}
