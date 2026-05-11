package org.example.games.catan.client.graphics;

import javafx.animation.ScaleTransition;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.Pane;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.util.Duration;
import org.controlsfx.control.PopOver;
import org.example.games.catan.client.GameClientFacade;
import org.example.games.catan.core.models.Resource;
import org.kordamp.ikonli.javafx.FontIcon;

public class ResourceView extends StackPane {
    private final Resource resource;
    private final Label countLabel;
    private final GameClientFacade clientFacade;
    private final ScaleTransition pulse;
    private final PopOver popOver = new PopOver();

    public ResourceView(Resource resource, Image image, GameClientFacade clientFacade) {
        this.resource = resource;
        this.clientFacade = clientFacade;

        // 1. The Icon (Bottom Layer)
        ImageView icon = new ImageView(image);
        icon.setPreserveRatio(true);
        icon.setFitWidth(60);

        // 2. The Count Label (Top Layer)
        this.countLabel = new Label("0");
        this.countLabel.setStyle("-fx-font-weight: bold; -fx-text-fill: white; -fx-font-size: 14; " +
                "-fx-background-color: rgba(0,0,0,0.7); -fx-background-radius: 5; -fx-padding: 2 5 2 5;");

        StackPane.setAlignment(countLabel, Pos.BOTTOM_RIGHT);

        this.getChildren().addAll(icon, countLabel);

        // 3. Initialize Pulse Animation
        this.pulse = new ScaleTransition(Duration.millis(150), this);
        this.pulse.setFromX(1.0);
        this.pulse.setFromY(1.0);
        this.pulse.setToX(1.2);
        this.pulse.setToY(1.2);
        this.pulse.setCycleCount(2);
        this.pulse.setAutoReverse(true);

        // 4. Interaction logic
        this.setOnMouseEntered(e -> this.setCursor(javafx.scene.Cursor.HAND));
        this.setOnMouseClicked(e -> showTradeRates());
    }

    /**
     * Updates the label and triggers a visual pulse if the count increased.
     */
    public void updateCount(int count) {
        int oldCount = Integer.parseInt(countLabel.getText());
        countLabel.setText(String.valueOf(count));

        if (count > oldCount) {
            pulse.playFromStart();
        }
    }

    /**
     * Uses ControlsFX PopOver to show the current maritime trade rates for this resource.
     */
    private void showTradeRates() {
        if (popOver.isShowing()) {
            popOver.hide();
            return;
        }

        VBox content = new VBox(10);
        content.setPadding(new Insets(10));
        content.setAlignment(Pos.CENTER);
        content.setStyle("-fx-background-color: #2b2b2b;");

        int rate = clientFacade.getCurrentPlayerTradeRatio(resource);

        Label title = new Label(resource.name() + " Bank Trade");
        title.setTextFill(Color.GOLD);
        title.setFont(Font.font("Arial", FontWeight.BOLD, 14));

        Label rateText = new Label(rate + ":1 Rate Available");
        rateText.setTextFill(Color.WHITE);

        FontIcon infoIcon = new FontIcon("fas-ship");
        infoIcon.setIconColor(Color.LIGHTBLUE);

        content.getChildren().addAll(infoIcon, title, rateText);

        popOver.setContentNode(content);          // update existing popover content
        popOver.setTitle("Trade Info");
        popOver.setArrowLocation(PopOver.ArrowLocation.BOTTOM_CENTER);
        popOver.setCornerRadius(10);

        popOver.show(this);
    }

    public Resource getResource() { return resource; }

}
