package org.example.games.catan.client.graphics;

import javafx.animation.*;
import javafx.geometry.Point2D;
import javafx.scene.Group;
import javafx.scene.effect.BlurType;
import javafx.scene.effect.DropShadow;
import javafx.scene.effect.Glow;
import javafx.scene.paint.Color;
import javafx.scene.paint.CycleMethod;
import javafx.scene.paint.LinearGradient;
import javafx.scene.paint.Stop;
import javafx.scene.shape.Rectangle;
import javafx.util.Duration;
import org.example.games.catan.core.protocol.GameSnapshot;

public class EdgeView extends Group {
    private final int edgeId;
    private final Rectangle highlightRoad;
    private Rectangle builtRoad;

    private static final double ROAD_WIDTH = 7.0;
    private final Timeline pulse;
    private boolean hasRoad;

    public EdgeView(int edgeId, double radius) {
        this.edgeId = edgeId;
        setVisible(false);

        // 1. Setup Highlight (The "Ghost" Road)
        double len = radius * 0.8;
        highlightRoad = new Rectangle(len, ROAD_WIDTH);
        highlightRoad.setFill(Color.web("#00FBFF55"));
        highlightRoad.setStroke(Color.WHITE);
        highlightRoad.setStrokeWidth(1.5);
        highlightRoad.setArcWidth(10);
        highlightRoad.setArcHeight(10);

        Glow glowEffect = new Glow(0.0);
        highlightRoad.setEffect(glowEffect);

        highlightRoad.setOnMouseEntered(e -> highlightRoad.setFill(Color.web("#00FBFF88")));
        highlightRoad.setOnMouseExited(e -> highlightRoad.setFill(Color.web("#00FBFF55")));

        pulse = new Timeline(
                new KeyFrame(Duration.ZERO, new KeyValue(glowEffect.levelProperty(), 0.1)),
                new KeyFrame(Duration.seconds(0.8), new KeyValue(glowEffect.levelProperty(), 0.9))
        );
        pulse.setCycleCount(Animation.INDEFINITE);
        pulse.setAutoReverse(true);

        getChildren().add(highlightRoad);
        refresh(null, playerId -> null);
    }

    public void refresh(GameSnapshot.EdgeSnapshot edgeSnapshot,
                        java.util.function.IntFunction<GameSnapshot.PlayerSnapshot> playerLookup) {
        hasRoad = edgeSnapshot != null && edgeSnapshot.hasRoad();
        if (!hasRoad) {
            if (builtRoad != null) {
                getChildren().remove(builtRoad);
                builtRoad = null;
            }
            return;
        }

        stopGlow();
        setVisible(true);
        highlightRoad.setVisible(false);

        if (builtRoad == null) {
            createRoadVisual(edgeSnapshot, playerLookup);
            playBuildAnimation();
        }
        // No need to update color manually here, RoadView handles it in constructor
    }

    private void createRoadVisual(GameSnapshot.EdgeSnapshot edgeSnapshot,
                                  java.util.function.IntFunction<GameSnapshot.PlayerSnapshot> playerLookup) {
        double len = highlightRoad.getWidth() - 12;
        double height = 7; // Slightly thicker than the highlight for "pop"

        builtRoad = new Rectangle(len, height);

        // 1. Get the player color
        GameSnapshot.PlayerSnapshot owner = edgeSnapshot != null && edgeSnapshot.ownerPlayerId() != null
                ? playerLookup.apply(edgeSnapshot.ownerPlayerId())
                : null;
        String hex = owner != null ? owner.color().replace("0x", "#") : "#808080";
        Color baseColor = Color.web(hex);

        // 2. Create the Shading (Light top, Dark bottom)
        Stop[] stops = new Stop[] {
                new Stop(0, baseColor.deriveColor(0, 1, 1.2, 1)), // Lighter top edge
                new Stop(1, baseColor.deriveColor(0, 1, 0.7, 1))  // Darker bottom edge
        };
        LinearGradient gradient = new LinearGradient(0, 0, 0, 1, true, CycleMethod.NO_CYCLE, stops);

        builtRoad.setFill(gradient);

        // 3. THE PERFECT ALIGNMENT (Copying the highlight exactly)
        builtRoad.setX(-len / 2.0);
        builtRoad.setY(-height / 2.0);

        // 4. Polish: Rounded corners and a tiny shadow
        builtRoad.setArcWidth(4);
        builtRoad.setArcHeight(4);
        builtRoad.setStroke(baseColor.darker());
        builtRoad.setStrokeWidth(0.5);

        builtRoad.setEffect(new DropShadow(BlurType.THREE_PASS_BOX, Color.rgb(0,0,0,0.3), 3, 0, 0, 1));

        getChildren().add(builtRoad);
    }

    private void playBuildAnimation() {
        // Start at zero scale
        builtRoad.setScaleX(0);
        builtRoad.setScaleY(0);
        builtRoad.setOpacity(0);

        // Animate to 1.0 (Full Size)
        ScaleTransition scale = new ScaleTransition(Duration.millis(300), builtRoad);
        scale.setToX(1.0);
        scale.setToY(1.0);
        scale.setInterpolator(Interpolator.EASE_OUT); // Makes it feel "snappy"

        FadeTransition fade = new FadeTransition(Duration.millis(200), builtRoad);
        fade.setToValue(1.0);

        // Play them together - DO NOT set cycle count to 2!
        new ParallelTransition(scale, fade).play();
    }

    public void setGlow(boolean active) {
        if (hasRoad) return;
        setVisible(active);
        highlightRoad.setVisible(active);
        if (active) pulse.play();
        else pulse.stop();
    }

    public void stopGlow() { setGlow(false); }

    public void applyRotation(Point2D p1, Point2D p2) {
        double distance = p1.distance(p2);
        double visualLength = distance * 0.75;

        highlightRoad.setWidth(visualLength);
        highlightRoad.setX(-visualLength / 2.0);
        highlightRoad.setY(-ROAD_WIDTH / 2.0);

        // The rotation applies to the whole Group, spinning the sprite too!
        setRotate(HexMath.angleDeg(p1, p2));
    }

    public int getEdgeId() {
        return edgeId;
    }
}
