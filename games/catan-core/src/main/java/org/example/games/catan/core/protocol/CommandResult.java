package org.example.games.catan.core.protocol;

import java.util.List;

public record CommandResult(
        boolean accepted,
        String errorMessage,
        List<GameEvent> events,
        GameSnapshot snapshot
) {
    public static CommandResult accepted(List<GameEvent> events, GameSnapshot snapshot) {
        return new CommandResult(true, null, List.copyOf(events), snapshot);
    }

    public static CommandResult rejected(String errorMessage, List<GameEvent> events, GameSnapshot snapshot) {
        return new CommandResult(false, errorMessage, List.copyOf(events), snapshot);
    }
}
