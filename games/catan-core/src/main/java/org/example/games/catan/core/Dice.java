package org.example.games.catan.core;

import java.util.Random;

public class Dice {
    private final Random random = new Random();
    private int dice1;
    private int dice2;

    public int roll() {
        dice1 = random.nextInt(6) + 1;
        dice2 = random.nextInt(6) + 1;
        return getTotal();
    }

    public int getTotal() {
        return dice1 + dice2;
    }

    public int getDice1() { return dice1; }
    public int getDice2() { return dice2; }
}
