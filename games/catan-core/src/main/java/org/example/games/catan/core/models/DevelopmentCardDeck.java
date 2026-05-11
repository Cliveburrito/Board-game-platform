package org.example.games.catan.core.models;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class DevelopmentCardDeck {
    private final List<DevelopmentCardType> deck = new ArrayList<>();

    public DevelopmentCardDeck() {
        // Standard Catan Distribution
        for (int i = 0; i < 14; i++) deck.add(DevelopmentCardType.KNIGHT);
        for (int i = 0; i < 2; i++)  deck.add(DevelopmentCardType.ROAD_BUILDING);
        for (int i = 0; i < 2; i++)  deck.add(DevelopmentCardType.MONOPOLY);
        for (int i = 0; i < 2; i++)  deck.add(DevelopmentCardType.YEAR_OF_PLENTY);
        deck.add(DevelopmentCardType.VP_GREAT_HALL);
        deck.add(DevelopmentCardType.VP_CHAPEL);
        deck.add(DevelopmentCardType.VP_LIBRARY);
        deck.add(DevelopmentCardType.VP_MARKET);
        deck.add(DevelopmentCardType.VP_UNIVERSITY);

        Collections.shuffle(deck);
    }

    public DevelopmentCardType drawCard() {
        if (deck.isEmpty()) return null; // Or throw a custom Exception
        return deck.removeLast();
    }

    public int getRemainingCount() {
        return deck.size();
    }
}
