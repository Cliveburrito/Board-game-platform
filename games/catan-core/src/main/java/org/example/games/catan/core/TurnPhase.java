package org.example.games.catan.core;

public enum TurnPhase {
    // --- SETUP ---
    SETUP_ROUND_1,      // 1st Settlement + Road
    SETUP_ROUND_2,      // 2nd Settlement + Road + Starting Resources

    // --- MAIN LOOP ---
    DICE_ROLL,          // Waiting for player to roll
    ACTION_PHASE,
    TRADE_POLLING,    // Other players are secretly voting Yes/No
    TRADE_SELECTION,   // Active player sees the 'Yes' votes and picks one

    // --- THE ROBBER ---
    DISCARDING,         // Waiting for players with >7 cards to drop half
    ROBBER_MOVE,        // Current player must click a tile to move Robber
    STEALING,           // Current player must click a victim to steal from

    // --- SPECIAL EVENTS ---
    ROAD_BUILDING_PROGRESS, // Player played "Road Building" and has free roads

    // --- END ---
    GAME_OVER
}