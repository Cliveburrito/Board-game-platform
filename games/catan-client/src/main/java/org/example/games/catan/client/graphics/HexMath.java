package org.example.games.catan.client.graphics;

import javafx.geometry.Point2D;
import org.example.games.catan.core.models.Coordinates;

public final class HexMath {
    private HexMath() {}

    // Pointy-top axial -> pixel center
    public static Point2D axialToPixelCenter(Coordinates c, double radius) {
        double x = radius * (Math.sqrt(3) * c.getCol() + (Math.sqrt(3) / 2.0) * c.getRow());
        double y = radius * (1.5 * c.getRow());
        return new Point2D(x, y);
    }

    // Corner index 0..5, matching your polygon angles (60*i - 30)
    public static Point2D cornerOffset(int cornerIndex, double radius) {
        double angle = Math.toRadians(60 * cornerIndex - 30);
        return new Point2D(radius * Math.cos(angle), radius * Math.sin(angle));
    }

    public static Point2D cornerPixel(Coordinates center, int cornerIndex, double radius) {
        Point2D cp = axialToPixelCenter(center, radius);
        Point2D off = cornerOffset(cornerIndex, radius);
        return cp.add(off);
    }

    public static Point2D midpoint(Point2D a, Point2D b) {
        return new Point2D((a.getX() + b.getX()) / 2.0, (a.getY() + b.getY()) / 2.0);
    }

    public static double angleDeg(Point2D a, Point2D b) {
        return Math.toDegrees(Math.atan2(b.getY() - a.getY(), b.getX() - a.getX()));
    }

    public static void placeCentered(javafx.scene.Node node, double x, double y) {
        // CRITICAL FIX: Since your Groups are drawn perfectly around (0,0),
        // using relocate() shifts them incorrectly. setLayout locks them dead-center.
        node.setLayoutX(x);
        node.setLayoutY(y);
    }
}