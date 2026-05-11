package org.example.games.catan.client.graphics;

import javafx.animation.Animation;
import javafx.animation.Interpolator;
import javafx.animation.KeyFrame;
import javafx.animation.KeyValue;
import javafx.animation.Timeline;
import javafx.animation.ParallelTransition;
import javafx.animation.RotateTransition;
import javafx.animation.ScaleTransition;
import javafx.scene.Group;
import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;
import javafx.scene.paint.ImagePattern;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Polygon;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.text.Text;
import javafx.scene.image.Image;
import javafx.util.Duration;
import org.example.games.catan.core.models.Resource;
import org.example.games.catan.core.protocol.GameSnapshot;

public class TileView extends Group {
    private final int tileId;
    private final Resource resource;
    private final int number;
    private final double radius;
    private final Polygon hex;
    private final StackPane numberToken;

    // Target Circle variables
    private final Circle targetCircle;
    private final Timeline pulse;

    public TileView(int tileId, double radius, Resource resource, int number) {
        this.tileId = tileId;
        this.resource = resource;
        this.number = number;
        this.radius = radius;

        Image texture = TextureLoader.getTile(resource);
        this.hex = createHexagon(radius);

        if (texture != null) {
            hex.setFill(new ImagePattern(texture, 0, 0, 1, 1, true));
        } else {
            hex.setFill(getColorForResource(resource));
        }

        hex.setStroke(Color.web("#dcd3b6"));
        hex.setStrokeWidth(2.0);
        this.getChildren().add(hex);

        // --- The Pulsing Target Circle ---
        this.targetCircle = new Circle();
        this.targetCircle.setFill(Color.TRANSPARENT);
        this.targetCircle.setStroke(Color.WHITE);
        this.targetCircle.setStrokeWidth(3.0);
        this.targetCircle.setVisible(false);
        this.targetCircle.setMouseTransparent(true);
        this.getChildren().add(targetCircle);

        this.pulse = new Timeline(
                new KeyFrame(Duration.ZERO,
                        new KeyValue(targetCircle.radiusProperty(), radius * 0.8, Interpolator.EASE_BOTH),
                        new KeyValue(targetCircle.opacityProperty(), 1.0, Interpolator.EASE_BOTH)
                ),
                new KeyFrame(Duration.seconds(1),
                        new KeyValue(targetCircle.radiusProperty(), radius * 0.95, Interpolator.EASE_BOTH),
                        new KeyValue(targetCircle.opacityProperty(), 0.1, Interpolator.EASE_BOTH)
                )
        );
        pulse.setCycleCount(Animation.INDEFINITE);
        pulse.setAutoReverse(true);

        // --- Number Token ---
        if (resource != Resource.DESERT) {
            numberToken = createNumberToken();
            double tokenRadius = radius * 0.25;
            numberToken.setLayoutX(-tokenRadius);
            numberToken.setLayoutY(-tokenRadius);
            this.getChildren().add(numberToken);
        } else {
            numberToken = null;
        }

        refresh(null);
    }

    public int getTileId() {
        return tileId;
    }

    // NEW: We need to know the number so the board can trigger the right tiles!
    public int getNumber() {
        return number;
    }

    public void refresh(GameSnapshot.TileSnapshot tileSnapshot) {
        if (numberToken == null) return;

        boolean hasRobber = (tileSnapshot != null && tileSnapshot.hasRobber());

        numberToken.setOpacity(hasRobber ? 0.8 : 1.0);

        double tokenRadius = radius * 0.25;
        double centerX = -tokenRadius;
        double centerY = -tokenRadius;
        double robberShiftX = -radius * 0.55;
        double robberShiftY = -radius * 0.55;

        double targetX = hasRobber ? robberShiftX : centerX;
        double targetY = hasRobber ? robberShiftY : centerY;

        Timeline slideAnimation = new Timeline(
                new KeyFrame(Duration.millis(300),
                        new KeyValue(numberToken.layoutXProperty(), targetX, Interpolator.EASE_BOTH),
                        new KeyValue(numberToken.layoutYProperty(), targetY, Interpolator.EASE_BOTH)
                )
        );
        slideAnimation.play();
    }

    public void setRobberHighlight(boolean active) {
        if (active) {
            targetCircle.setVisible(true);
            pulse.play();
        } else {
            targetCircle.setVisible(false);
            pulse.stop();
            targetCircle.setRadius(radius * 0.85);
        }
    }

    /**
     * NEW: The Pop and Spin Animation!
     * Call this from BoardView when the dice roll matches this tile's number.
     */
    public void playRollAnimation() {
        if (numberToken == null) return; // The Desert doesn't party

        // 1. The Pop: Scale up 40% and back down
        ScaleTransition pop = new ScaleTransition(Duration.millis(750), numberToken);
        pop.setFromX(1.0); pop.setFromY(1.0);
        pop.setToX(1.4); pop.setToY(1.4);
        pop.setAutoReverse(true);
        pop.setCycleCount(2);

        // 2. The Spin: A full 360-degree rotation
        RotateTransition spin = new RotateTransition(Duration.millis(500), numberToken);
        spin.setByAngle(360);
        spin.setInterpolator(Interpolator.EASE_BOTH);

        // Play them together!
        ParallelTransition celebration = new ParallelTransition(pop, spin);
        celebration.play();
    }

    private Polygon createHexagon(double r) {
        Polygon poly = new Polygon();
        for (int i = 0; i < 6; i++) {
            double angle = Math.toRadians(60 * i - 30);
            double x = r * Math.cos(angle);
            double y = r * Math.sin(angle);
            poly.getPoints().addAll(x, y);
        }
        return poly;
    }

    private StackPane createNumberToken() {
        double r = radius * 0.25;

        Circle circle = new Circle(r);
        circle.setFill(Color.web("#f5f2e6"));
        circle.setStroke(Color.web("#333333"));
        circle.setStrokeWidth(0.5);

        Text text = new Text(String.valueOf(number));
        text.setFont(Font.font("Georgia", FontWeight.BOLD, r * 1.1));

        if (number == 6 || number == 8) {
            text.setFill(Color.web("#b22222"));
        } else {
            text.setFill(Color.web("#222222"));
        }

        StackPane token = new StackPane(circle, text);

        javafx.scene.effect.DropShadow shadow = new javafx.scene.effect.DropShadow();
        shadow.setBlurType(javafx.scene.effect.BlurType.GAUSSIAN);
        shadow.setRadius(8);
        shadow.setOffsetY(8);
        shadow.setColor(Color.rgb(0, 0, 0, 0.35));

        token.setEffect(shadow);

        return token;
    }

    private Color getColorForResource(Resource type) {
        return switch (type) {
            case WOOD -> Color.FORESTGREEN;
            case BRICK -> Color.FIREBRICK;
            case SHEEP -> Color.LAWNGREEN;
            case WHEAT -> Color.GOLD;
            case ORE -> Color.SLATEGRAY;
            case DESERT -> Color.SANDYBROWN;
            default -> Color.BLACK;
        };
    }
}