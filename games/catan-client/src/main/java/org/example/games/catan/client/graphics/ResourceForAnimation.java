package org.example.games.catan.client.graphics;

import javafx.geometry.Rectangle2D;
import javafx.scene.image.ImageView;
import org.example.games.catan.core.models.Resource;

/**
 * Extends ImageView directly. This creates a "flat" node that is
 * lightweight and perfect for spawning hundreds of animations.
 */
public class ResourceForAnimation extends ImageView {

    private static final double CELL_SIZE = 200;

    public ResourceForAnimation(Resource resource) {
        // Pass the sprite sheet directly to the parent ImageView constructor
        super(TextureLoader.getItems());

        int row = 1;
        int col = getResourceColumn(resource);

        double x = col * CELL_SIZE;
        double y = row * CELL_SIZE;

        // Apply the crop
        this.setViewport(new Rectangle2D(x, y, CELL_SIZE, CELL_SIZE));

        double displaySize = 30;
        this.setFitWidth(displaySize);
        this.setPreserveRatio(true);
    }

    private int getResourceColumn(Resource resource) {
        // Switch directly on the Enum!
        return switch (resource) {
            case WOOD -> 0;
            case BRICK -> 1;
            case SHEEP -> 2;
            case WHEAT -> 3;
            case ORE -> 4;
            default -> throw new IllegalArgumentException("Cannot animate resource: " + resource);
        };
    }
}