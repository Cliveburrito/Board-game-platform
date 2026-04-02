package org.example.games.connect4.client.ui;

import javafx.animation.*;
import javafx.geometry.Bounds;
import javafx.scene.control.Button;
import javafx.scene.effect.DropShadow;
import javafx.scene.layout.Pane;
import javafx.scene.paint.Color;
import javafx.scene.paint.Paint;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Rectangle;
import javafx.util.Duration;

import java.util.Random;

public final class Connect4Animator {

    private final Connect4View view;
    private final TranslateTransition ghostBob;

    public Connect4Animator(Connect4View view) {
        this.view = view;
        this.ghostBob = new TranslateTransition(Duration.millis(800), view.getGhostDisc());
        this.ghostBob.setByY(8);
        this.ghostBob.setAutoReverse(true);
        this.ghostBob.setCycleCount(Animation.INDEFINITE);
    }

    public void showGhostDisc(Button hoveredButton, Paint fill) {
        Bounds boundsInScene = hoveredButton.localToScene(hoveredButton.getBoundsInLocal());
        Bounds overlayBounds = view.getOverlayLayer().sceneToLocal(boundsInScene);

        Circle ghostDisc = view.getGhostDisc();
        ghostBob.stop();

        ghostDisc.setFill(fill);
        ghostDisc.setTranslateX(overlayBounds.getMinX() + (overlayBounds.getWidth() / 2));
        ghostDisc.setTranslateY(overlayBounds.getMinY() - 30);
        ghostDisc.setOpacity(0.5);

        ghostBob.playFromStart();
    }

    public void hideGhostDisc() {
        ghostBob.stop();
        view.getGhostDisc().setOpacity(0.0);
    }

    public void animateDiscDrop(Circle disc, int rowDepth) {
        disc.setEffect(new DropShadow(8, Color.BLACK));

        double dropDistance = -500 + (rowDepth * 80);

        TranslateTransition fall = new TranslateTransition(Duration.millis(350), disc);
        fall.setFromY(dropDistance);
        fall.setToY(0);
        fall.setInterpolator(Interpolator.EASE_IN);

        TranslateTransition bounceUp = new TranslateTransition(Duration.millis(100), disc);
        bounceUp.setByY(-15);
        bounceUp.setInterpolator(Interpolator.EASE_OUT);

        TranslateTransition settle = new TranslateTransition(Duration.millis(100), disc);
        settle.setByY(15);
        settle.setInterpolator(Interpolator.EASE_IN);

        hideGhostDisc();
        new SequentialTransition(fall, bounceUp, settle).play();
    }

    public void clearDiscEffects(Circle disc) {
        disc.setEffect(null);
        disc.setTranslateY(0);
    }

    public void setDiscOccupiedEffect(Circle disc) {
        disc.setEffect(new DropShadow(8, Color.BLACK));
    }

    public void fireConfetti(Color winningColor) {
        Random rand = new Random();
        Pane overlayLayer = view.getOverlayLayer();
        Color[] colors = {winningColor, Color.WHITE, Color.web("#66c0f4"), Color.GOLD};

        double originX = Math.max(view.getWidth() / 2, 0);
        double originY = 50;

        for (int i = 0; i < 150; i++) {
            Rectangle piece = new Rectangle(8 + rand.nextInt(6), 4 + rand.nextInt(4));
            piece.setFill(colors[rand.nextInt(colors.length)]);
            piece.setTranslateX(originX);
            piece.setTranslateY(originY);
            overlayLayer.getChildren().add(piece);

            double randomX = (rand.nextDouble() - 0.5) * 1200;
            double randomY = rand.nextDouble() * 800 + 200;

            TranslateTransition fall = new TranslateTransition(
                    Duration.seconds(1.5 + rand.nextDouble() * 2), piece);
            fall.setByX(randomX);
            fall.setByY(randomY);

            RotateTransition spin = new RotateTransition(
                    Duration.seconds(0.5 + rand.nextDouble()), piece);
            spin.setByAngle(360 * (1 + rand.nextInt(3)));
            spin.setCycleCount(Animation.INDEFINITE);

            FadeTransition fade = new FadeTransition(Duration.seconds(1), piece);
            fade.setDelay(Duration.seconds(1.5));
            fade.setToValue(0);

            ParallelTransition transition = new ParallelTransition(fall, spin, fade);
            transition.setOnFinished(event -> overlayLayer.getChildren().remove(piece));
            transition.play();
        }
    }
}