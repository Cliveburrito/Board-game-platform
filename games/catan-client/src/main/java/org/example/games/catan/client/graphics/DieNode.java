package org.example.games.catan.client.graphics;

import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Rectangle;
import javafx.scene.effect.DropShadow;

import java.util.ArrayList;
import java.util.List;

public class DieNode extends StackPane {
    private static final int SIZE = 60;
    private static final int DOT_RADIUS = 6;

    private final Color baseColor;
    private final Color dotColor;
    private final List<Circle> dots = new ArrayList<>();

    private int value = 1;

    public DieNode(Color baseColor, Color dotColor) {
        this.baseColor = baseColor;
        this.dotColor = dotColor;

        // Background: rounded rectangle
        Rectangle bg = new Rectangle(SIZE, SIZE);
        bg.setArcWidth(12);
        bg.setArcHeight(12);
        bg.setFill(baseColor);
        bg.setStroke(Color.BLACK);
        bg.setStrokeWidth(1.5);
        bg.setEffect(new DropShadow(5, Color.BLACK));

        // Create all 9 possible dot positions (3x3 grid)
        double step = SIZE / 4.0;
        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 3; col++) {
                Circle dot = new Circle(DOT_RADIUS, dotColor);
                dot.setVisible(false);
                // Center of each cell: (1.5 + col*3) * step? Let's do simple:
                double x = step + col * step * 2; // step = SIZE/4 => positions: 15, 30, 45
                double y = step + row * step * 2;
                dot.setTranslateX(x - SIZE/2.0);
                dot.setTranslateY(y - SIZE/2.0);
                dots.add(dot);
                getChildren().add(dot);
            }
        }
        getChildren().add(0, bg); // background behind dots
        setValue(1);
    }

    public void setValue(int v) {
        value = v;
        // Hide all dots first
        for (Circle dot : dots) dot.setVisible(false);
        // Show dots based on standard dice patterns (indices 0-8: row-major)
        switch (v) {
            case 1:
                dots.get(4).setVisible(true);
                break;
            case 2:
                dots.get(0).setVisible(true);
                dots.get(8).setVisible(true);
                break;
            case 3:
                dots.get(0).setVisible(true);
                dots.get(4).setVisible(true);
                dots.get(8).setVisible(true);
                break;
            case 4:
                dots.get(0).setVisible(true);
                dots.get(2).setVisible(true);
                dots.get(6).setVisible(true);
                dots.get(8).setVisible(true);
                break;
            case 5:
                dots.get(0).setVisible(true);
                dots.get(2).setVisible(true);
                dots.get(4).setVisible(true);
                dots.get(6).setVisible(true);
                dots.get(8).setVisible(true);
                break;
            case 6:
                dots.get(0).setVisible(true);
                dots.get(2).setVisible(true);
                dots.get(3).setVisible(true);
                dots.get(5).setVisible(true);
                dots.get(6).setVisible(true);
                dots.get(8).setVisible(true);
                break;
        }
    }

    public int getValue() { return value; }
}