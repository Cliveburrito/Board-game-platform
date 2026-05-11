package org.example.games.catan.client.graphics;

import javafx.scene.control.Label;
import javafx.scene.image.ImageView;
import javafx.scene.layout.Pane;
import javafx.scene.shape.Rectangle;

public class CardDeckView extends Pane {
    private static final double DECK_WIDTH = 82;
    private static final double DECK_HEIGHT = 120;

    private final Rectangle shadowCardFar;
    private final Rectangle shadowCardNear;
    private final ImageView deckImageView;
    private final Label countBadge;

    public CardDeckView() {
        getStyleClass().add("card-deck-view");
        setPickOnBounds(false);
        setPrefSize(116, 150);
        setMinSize(USE_PREF_SIZE, USE_PREF_SIZE);
        setMaxSize(USE_PREF_SIZE, USE_PREF_SIZE);

        shadowCardFar = new Rectangle(DECK_WIDTH, DECK_HEIGHT);
        shadowCardFar.getStyleClass().add("card-deck-shadow-far");
        shadowCardFar.setArcWidth(12);
        shadowCardFar.setArcHeight(12);
        shadowCardFar.setMouseTransparent(true);

        shadowCardNear = new Rectangle(DECK_WIDTH, DECK_HEIGHT);
        shadowCardNear.getStyleClass().add("card-deck-shadow-near");
        shadowCardNear.setArcWidth(12);
        shadowCardNear.setArcHeight(12);
        shadowCardNear.setMouseTransparent(true);

        deckImageView = new ImageView(TextureLoader.getDeck());
        deckImageView.setFitWidth(DECK_WIDTH);
        deckImageView.setFitHeight(DECK_HEIGHT);
        deckImageView.setPreserveRatio(true);
        deckImageView.setSmooth(true);
        deckImageView.setMouseTransparent(true);

        Rectangle clip = new Rectangle(DECK_WIDTH, DECK_HEIGHT);
        clip.setArcWidth(12);
        clip.setArcHeight(12);
        deckImageView.setClip(clip);
        deckImageView.layoutBoundsProperty().addListener((obs, oldBounds, newBounds) -> {
            clip.setWidth(newBounds.getWidth());
            clip.setHeight(newBounds.getHeight());
        });

        countBadge = new Label("25");
        countBadge.getStyleClass().add("card-deck-count");
        countBadge.setMouseTransparent(true);

        getChildren().addAll(shadowCardFar, shadowCardNear, deckImageView, countBadge);
    }

    public void setRemainingCount(int remainingCount) {
        countBadge.setText(String.valueOf(remainingCount));
    }

    public ImageView getDeckImageView() {
        return deckImageView;
    }

    @Override
    protected void layoutChildren() {
        double cardX = 14;
        double cardY = 14;

        shadowCardFar.setX(cardX + 12);
        shadowCardFar.setY(cardY + 8);

        shadowCardNear.setX(cardX + 6);
        shadowCardNear.setY(cardY + 4);

        deckImageView.resizeRelocate(cardX, cardY, DECK_WIDTH, DECK_HEIGHT);

        double badgeWidth = countBadge.prefWidth(-1);
        double badgeHeight = countBadge.prefHeight(-1);
        double badgeX = cardX + DECK_WIDTH - badgeWidth * 0.72;
        double badgeY = cardY + DECK_HEIGHT - badgeHeight * 0.72;
        countBadge.resizeRelocate(badgeX, badgeY, badgeWidth, badgeHeight);
    }
}
