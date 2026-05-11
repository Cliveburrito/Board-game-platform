package org.example.games.catan.client.graphics;

public class ExtractHumanColor {
    public static String getColor(String color) {
        return switch (color) {
            case "0xff0000ff" -> "RED";
            case "0x0000ffff" -> "BLUE";
            case "0xffffffff" -> "WHITE";
            case "0xd2691eff" -> "BROWN";
            default -> throw new IllegalStateException("Unexpected value: " + color);
        };
    }
}
