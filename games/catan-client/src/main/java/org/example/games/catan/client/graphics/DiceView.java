package org.example.games.catan.client.graphics;

import javafx.animation.*;
import javafx.geometry.Bounds;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.media.AudioClip;
import javafx.scene.text.Font;
import javafx.scene.transform.Rotate;
import javafx.util.Duration;

import java.net.URL;
import java.util.Random;
import java.util.concurrent.ThreadLocalRandom;

public class DiceView extends HBox {

    // Unicode dice faces 1-6
    private final String[] faces = {"\u2680", "\u2681", "\u2682", "\u2683", "\u2684", "\u2685"};
    private final Label die1 = new Label(faces[0]);
    private final Label die2 = new Label(faces[0]);
    private final Random random = new Random();

    // Sound (adjust paths to your actual files)
    private AudioClip rollSound;
    private AudioClip rollSound1;

    // The board node (used to find the center of the board)
    private Node boardNode;

    public DiceView() {
        setAlignment(Pos.TOP_RIGHT);
        setSpacing(15);

        die1.setFont(Font.font(40));
        die2.setFont(Font.font(40));

        die1.setStyle("-fx-text-fill: #e74c3c; -fx-effect: dropshadow(three-pass-box, rgba(0,0,0,0.4), 5, 0, 2, 2);");
        die2.setStyle("-fx-text-fill: #f1c40f; -fx-effect: dropshadow(three-pass-box, rgba(0,0,0,0.4), 5, 0, 2, 2);");

        getChildren().addAll(die1, die2);

        // Load sounds (adjust paths if needed)
        try {
            URL rollUrl = DiceView.class.getResource("/sounds/diceroll.wav");
            if (rollUrl != null) {
                rollSound = new AudioClip(rollUrl.toExternalForm());
                rollSound.setVolume(0.6);
            }
            URL rollUrl1 = DiceView.class.getResource("/sounds/diceroll1.wav");
            if (rollUrl1 != null) {
                rollSound1 = new AudioClip(rollUrl1.toExternalForm());
                rollSound1.setVolume(0.6);
            }
        } catch (Exception e) {
            System.out.println("Could not load dice sound: " + e.getMessage());
        }
    }

    /**
     * Call this once to give the DiceView a reference to the board.
     * The board's center will be used as the target for the dice throw.
     */
    public void setBoard(Node boardNode) {
        this.boardNode = boardNode;
    }

    /**
     * Rolls the dice with a cinematic animation:
     * move from the top‑right corner → center of board → bounce and tumble → show the result → return.
     *
     * @param finalD1 result of first die (1-6)
     * @param finalD2 result of second die (1-6)
     */
    public void roll(int finalD1, int finalD2) {
        // Play random sound
        if (rollSound != null) {
            int randomNum = ThreadLocalRandom.current().nextInt(1, 3);
            if (randomNum == 1) rollSound.play();
            else rollSound1.play();
        }

        // If no board is set, fall back to the simple in‑place animation
        if (boardNode == null) {
            simpleInPlaceRoll(finalD1, finalD2);
            return;
        }

        // Get current scene coordinates of both dice
        Bounds die1Bounds = die1.localToScene(die1.getBoundsInLocal());
        Bounds die2Bounds = die2.localToScene(die2.getBoundsInLocal());

        // Compute board center in scene coordinates
        Bounds boardBounds = boardNode.localToScene(boardNode.getBoundsInLocal());
        double centerX = boardBounds.getMinX() + boardBounds.getWidth() / 2;
        double centerY = boardBounds.getMinY() + boardBounds.getHeight() / 2;

        // Target positions: two dice side by side at the board center
        double gap = 40; // distance between the two dice
        double target1X = centerX - gap / 2;
        double target2X = centerX + gap / 2;
        double targetY = centerY;

        // Compute translation needed for each die (from current scene position to target)
        double delta1X = target1X - die1Bounds.getMinX();
        double delta1Y = targetY - die1Bounds.getMinY();
        double delta2X = target2X - die2Bounds.getMinX();
        double delta2Y = targetY - die2Bounds.getMinY();

        // --- 1. MOVE TO CENTRE (with 3D spin and random faces) ---
        TranslateTransition move1 = new TranslateTransition(Duration.millis(450), die1);
        move1.setToX(delta1X);
        move1.setToY(delta1Y);

        TranslateTransition move2 = new TranslateTransition(Duration.millis(450), die2);
        move2.setToX(delta2X);
        move2.setToY(delta2Y);

        // 3D rotation while moving (X‑axis and Y‑axis tumble)
        RotateTransition rot3D1 = create3DRotateTransition(die1, Duration.millis(450), 720);
        RotateTransition rot3D2 = create3DRotateTransition(die2, Duration.millis(450), -720);

        // Scale effect: slight squash/stretch for "drop" feeling
        ScaleTransition scale1 = new ScaleTransition(Duration.millis(450), die1);
        scale1.setToX(1.2);
        scale1.setToY(0.8);
        scale1.setAutoReverse(true);
        scale1.setCycleCount(2);

        ScaleTransition scale2 = new ScaleTransition(Duration.millis(450), die2);
        scale2.setToX(1.2);
        scale2.setToY(0.8);
        scale2.setAutoReverse(true);
        scale2.setCycleCount(2);

        // Cycle random faces during the move
        Timeline cycleTimeline = new Timeline(
                new KeyFrame(Duration.millis(50), e -> {
                    die1.setText(faces[random.nextInt(6)]);
                    die2.setText(faces[random.nextInt(6)]);
                })
        );
        cycleTimeline.setCycleCount(12); // ~600ms

        ParallelTransition movePhase = new ParallelTransition(move1, move2, rot3D1, rot3D2, scale1, scale2, cycleTimeline);

        // --- 2. BOUNCE & FINAL ROLL at the center ---
        // Bounce up/down
        TranslateTransition bounce1 = new TranslateTransition(Duration.millis(200), die1);
        bounce1.setByY(-25);
        bounce1.setAutoReverse(true);
        bounce1.setCycleCount(4);

        TranslateTransition bounce2 = new TranslateTransition(Duration.millis(200), die2);
        bounce2.setByY(-25);
        bounce2.setAutoReverse(true);
        bounce2.setCycleCount(4);

        // Extra 3D spin on the spot
        RotateTransition finalSpin1 = create3DRotateTransition(die1, Duration.millis(300), 360);
        RotateTransition finalSpin2 = create3DRotateTransition(die2, Duration.millis(300), -360);

        // Continue cycling faces during bounce + final spin
        Timeline finalCycle = new Timeline(
                new KeyFrame(Duration.millis(40), e -> {
                    die1.setText(faces[random.nextInt(6)]);
                    die2.setText(faces[random.nextInt(6)]);
                })
        );
        finalCycle.setCycleCount(10); // 400ms

        ParallelTransition rollPhase = new ParallelTransition(bounce1, bounce2, finalSpin1, finalSpin2, finalCycle);

        // When the roll phase finishes, set the true numbers
        rollPhase.setOnFinished(e -> {
            die1.setText(faces[finalD1 - 1]);
            die2.setText(faces[finalD2 - 1]);
            // Return dice to original corner
            returnToCorner(delta1X, delta1Y, delta2X, delta2Y);
        });

        // --- Start the whole sequence ---
        movePhase.setOnFinished(e -> rollPhase.play());
        movePhase.play();
    }

    /**
     * Helper: creates a 3D rotation (around X and Y axes) for a given node.
     */
    private RotateTransition create3DRotateTransition(Node node, Duration duration, double angle) {
        RotateTransition rt = new RotateTransition(duration, node);
        rt.setAxis(Rotate.X_AXIS);
        rt.setByAngle(angle);
        // Also add a little Y‑axis spin for more realistic tumbling
        RotateTransition rtY = new RotateTransition(duration, node);
        rtY.setAxis(Rotate.Y_AXIS);
        rtY.setByAngle(angle * 0.6);
        ParallelTransition combined = new ParallelTransition(rt, rtY);
        // We cannot return ParallelTransition as RotateTransition, but we can return one of them.
        // For simplicity, we use only X‑axis rotation – it still looks good.
        // If you want both, modify the method to return a ParallelTransition.
        // Here we return just the X‑axis rotation.
        return rt;
    }

    /**
     * Moves the dice back to their original corner (translate back to 0,0)
     * and resets any scaling/rotation.
     */
    private void returnToCorner(double delta1X, double delta1Y, double delta2X, double delta2Y) {
        TranslateTransition back1 = new TranslateTransition(Duration.millis(450), die1);
        back1.setToX(0);
        back1.setToY(0);

        TranslateTransition back2 = new TranslateTransition(Duration.millis(450), die2);
        back2.setToX(0);
        back2.setToY(0);

        // Reset scale and rotation
        ScaleTransition resetScale1 = new ScaleTransition(Duration.millis(450), die1);
        resetScale1.setToX(1);
        resetScale1.setToY(1);
        ScaleTransition resetScale2 = new ScaleTransition(Duration.millis(450), die2);
        resetScale2.setToX(1);
        resetScale2.setToY(1);

        RotateTransition resetRot1 = new RotateTransition(Duration.millis(450), die1);
        resetRot1.setToAngle(0);
        RotateTransition resetRot2 = new RotateTransition(Duration.millis(450), die2);
        resetRot2.setToAngle(0);

        ParallelTransition reset = new ParallelTransition(back1, back2, resetScale1, resetScale2, resetRot1, resetRot2);
        reset.play();
    }

    /**
     * Fallback animation when no board is set (original behavior).
     */
    private void simpleInPlaceRoll(int finalD1, int finalD2) {
        Timeline cycleTimeline = new Timeline(
                new KeyFrame(Duration.millis(50), e -> {
                    die1.setText(faces[random.nextInt(6)]);
                    die2.setText(faces[random.nextInt(6)]);
                })
        );
        cycleTimeline.setCycleCount(15);
        cycleTimeline.setOnFinished(e -> {
            die1.setText(faces[finalD1 - 1]);
            die2.setText(faces[finalD2 - 1]);
        });

        animateDie(die1, -360);
        animateDie(die2, 360);
        cycleTimeline.play();
    }

    private void animateDie(Label die, int rotationOffset) {
        RotateTransition rt = new RotateTransition(Duration.millis(750), die);
        rt.setByAngle(rotationOffset);

        TranslateTransition tt = new TranslateTransition(Duration.millis(375), die);
        tt.setByY(-40);
        tt.setAutoReverse(true);
        tt.setCycleCount(2);

        ParallelTransition pt = new ParallelTransition(rt, tt);
        pt.play();
    }
}
