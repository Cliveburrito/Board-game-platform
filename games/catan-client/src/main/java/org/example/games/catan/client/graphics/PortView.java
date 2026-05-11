package org.example.games.catan.client.graphics;

import javafx.geometry.Rectangle2D;
import javafx.scene.Group;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import org.example.games.catan.core.models.Port;
import org.example.games.catan.core.models.Resource;

public class PortView extends Group {

    public PortView(Port port, double radius) {
        Image harborsImg = TextureLoader.getHarbors();

        // Safety checks for 0.0 sizes
        double imgWidth = Math.max(harborsImg.getWidth(), 700);
        double imgHeight = Math.max(harborsImg.getHeight(), 100);

        // There are exactly 7 ships in your harbors.png strip
        double shipWidth = imgWidth / 7.0;

        ImageView ship = new ImageView(harborsImg);

        // 1. Cut out the correct ship
        double xOffset = getXOffset(port.getResource(), shipWidth);
        ship.setViewport(new Rectangle2D(xOffset, 0, shipWidth, imgHeight));

        // 2. Scale it relative to your hex radius
        // Inside PortView constructor
// ... after cutting the viewport ...

// Scale it down: 0.8 to 1.0 of the radius is usually best for ships
        // Inside PortView constructor
        // Change from 0.9 to 0.75 for a cleaner, less cluttered look
        double scaleSize = radius * 0.85;
        ship.setFitWidth(scaleSize);
        ship.setPreserveRatio(true);

// Re-calculate centering based on new scale
        double aspect = harborsImg.getHeight() / (harborsImg.getWidth() / 7.0);
        ship.setLayoutX(-scaleSize / 2.0);
        ship.setLayoutY(-(scaleSize * aspect) / 2.0);

        this.getChildren().add(ship);
    }

    private double getXOffset(Resource r, double shipWidth) {
        return switch (r) {
            case SHEEP -> 0;
            case WHEAT -> shipWidth;
            case BRICK -> shipWidth * 2;
            case WOOD  -> shipWidth * 3;
            case ORE   -> shipWidth * 4;
            case WILDCARD -> shipWidth * 5; // The 3:1 ship
            default -> shipWidth * 6;       // The 4:1 ship
        };
    }
}