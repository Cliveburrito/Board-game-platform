package org.example.games.connect4.client.ui;

import javafx.scene.Node;
import javafx.scene.layout.Pane;
import javafx.scene.transform.Scale;

public final class AutoScalePane extends Pane {

    private final Node content;
    private final Scale scaleTransform = new Scale(1, 1, 0, 0);
    private final double maxScale;

    public AutoScalePane(Node content) {
        this(content, 1.0);
    }

    public AutoScalePane(Node content, double maxScale) {
        this.content = content;
        this.maxScale = maxScale;

        getChildren().add(content);
        content.getTransforms().add(scaleTransform);
        setMinSize(0, 0);

        widthProperty().addListener((observable, oldValue, newValue) -> relayout());
        heightProperty().addListener((observable, oldValue, newValue) -> relayout());
    }

    private void relayout() {
        double contentW = content.prefWidth(-1);
        double contentH = content.prefHeight(-1);
        double paneW = getWidth();
        double paneH = getHeight();

        if (paneW <= 0 || paneH <= 0 || contentW <= 0 || contentH <= 0) {
            return;
        }

        double scale = Math.min(paneW / contentW, paneH / contentH);
        scale = Math.min(maxScale, scale);

        scaleTransform.setX(scale);
        scaleTransform.setY(scale);

        double scaledW = contentW * scale;
        double scaledH = contentH * scale;

        content.relocate((paneW - scaledW) / 2, (paneH - scaledH) / 2);
    }
}