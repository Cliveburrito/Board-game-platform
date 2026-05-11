package org.example.games.catan.client.graphics;

import javafx.animation.Interpolator;
import javafx.animation.SequentialTransition;
import javafx.animation.TranslateTransition;
import javafx.geometry.Point2D;
import javafx.scene.Group;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.StackPane;
import javafx.scene.media.AudioClip;
import javafx.util.Duration;

public class RobberView extends Group {
    private final ImageView view;
    private AudioClip stealSound;

    public RobberView(Image robberImage, double radius) {
        this.view = new ImageView(robberImage);

        // 1. Set your size as usual
        double size = radius * 0.65;
        view.setFitWidth(size);
        view.setPreserveRatio(true);

        // 2. THE CENTERING FIX: Wrap it in a StackPane
        // A StackPane automatically centers its children.
        StackPane container = new StackPane(view);

        // 3. Force the container to be a square based on our size
        container.setMinWidth(size);
        container.setMinHeight(size);
        container.setMaxWidth(size);
        container.setMaxHeight(size);

        // 4. Shift the container so its CENTER is at (0,0)
        container.setLayoutX(-size / 2);
        container.setLayoutY(-size / 2);

        this.getChildren().add(container);
        this.setMouseTransparent(true);

        // Sound init...
        try {
            String soundPath = getClass().getResource("/sounds/steal.wav").toExternalForm();
            this.stealSound = new AudioClip(soundPath);
        } catch (Exception e) { /* ignored */ }
    }

    /**
     * 1. The Standard Move (Glides smoothly to the new hex)
     */
    public void animateTo(Point2D newPos) {
        TranslateTransition tt = new TranslateTransition(Duration.millis(400), this);
        tt.setToX(newPos.getX());
        tt.setToY(newPos.getY());
        tt.setInterpolator(Interpolator.EASE_BOTH); // Makes it start and end smoothly
        tt.play();
    }

    /**
     * 2. The Steal Action (Lunges at the victim's vertex, plays sound, returns to center)
     */
    public void animateSteal(Point2D victimPos) {
        // Find our current center
        double currentX = this.getTranslateX();
        double currentY = this.getTranslateY();

        // Calculate a point halfway towards the victim's settlement
        double bumpX = currentX + (victimPos.getX() - currentX) * 0.4;
        double bumpY = currentY + (victimPos.getY() - currentY) * 0.4;

        // Lunge forward
        TranslateTransition lunge = new TranslateTransition(Duration.millis(150), this);
        lunge.setToX(bumpX);
        lunge.setToY(bumpY);
        lunge.setInterpolator(Interpolator.EASE_OUT);

        // Play the sound right when the lunge finishes (hitting the target)
        lunge.setOnFinished(e -> {
            if (stealSound != null) stealSound.play();
        });

        // Snap back to the center of the hex
        TranslateTransition snapBack = new TranslateTransition(Duration.millis(200), this);
        snapBack.setToX(currentX);
        snapBack.setToY(currentY);
        snapBack.setInterpolator(Interpolator.EASE_IN);

        // Play them one after the other
        SequentialTransition stealAnimation = new SequentialTransition(lunge, snapBack);
        stealAnimation.play();
    }

    // Inside RobberView.java
    public void playRageShake() {
        // A rapid, tight jitter
        TranslateTransition jitter = new TranslateTransition(Duration.millis(120), this);

        // We use relative movement so we don't break the centering
        double currentX = this.getTranslateX();

        jitter.setFromX(currentX - 3);
        jitter.setToX(currentX + 3);
        jitter.setCycleCount(12); // Shakes 12 times very fast
        jitter.setAutoReverse(true);

        // Safety: ensure he snaps back to the exact center
        jitter.setOnFinished(e -> this.setTranslateX(currentX));

        jitter.play();
    }
}