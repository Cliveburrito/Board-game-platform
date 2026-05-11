package org.example.games.catan.client;

import javafx.animation.*;
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.Pane;
import javafx.stage.Stage;
import javafx.util.Duration;


import java.net.URL;

public class AnimatedImageView extends Application {

    @Override
    public void start(Stage primaryStage) {
        // Create a pane to hold the image (simple container)
        Pane root = new Pane();
        root.setPrefSize(600, 400);

        // Load an image (replace with your own image file)
        Image image = new Image("wood.png");
        ImageView imageView = new ImageView(image);
        imageView.setFitWidth(80);
        imageView.setPreserveRatio(true);

        // Set initial position (start point)
        imageView.setX(50);
        imageView.setY(150);

        root.getChildren().add(imageView);

        // --- Load sound effect ---
        // Use AudioClip for short sounds (supports WAV, MP3, etc.)
        URL soundUrl = getClass().getResource("/sounds/woosh.wav");


        // --- Create movement animation (from current position to target) ---
        TranslateTransition move = new TranslateTransition(Duration.seconds(2), imageView);
        move.setToX(400);   // move 400 pixels right from current X
        move.setToY(50);    // move 50 pixels up from current Y

        // --- Create fade-out animation (at the end) ---
        FadeTransition fade = new FadeTransition(Duration.seconds(1), imageView);
        fade.setFromValue(1.0);
        fade.setToValue(0.0);

        // --- Combine animations sequentially: move then fade ---
        SequentialTransition sequence = new SequentialTransition(move, fade);

        // --- Play sound when animation starts ---


        // Optional: reset visibility after fade (if needed)
        sequence.setOnFinished(event -> imageView.setVisible(false));

        // Start the animation when the scene is shown (or on button click, etc.)
        primaryStage.setOnShown(event -> sequence.play());

        Scene scene = new Scene(root, 600, 400);
        primaryStage.setTitle("Animated ImageView");
        primaryStage.setScene(scene);
        primaryStage.show();
    }
    private static Image loadImage(String path) {
        Image img = new Image(path);
        if (img.isError()) {
            System.err.println("❌ FATAL: Could not load image at " + path);
            System.err.println("Reason: " + img.getException());
        }
        return img;
    }

    public static void main(String[] args) {
        launch(args);
    }
}
