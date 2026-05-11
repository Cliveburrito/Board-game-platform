package org.example.games.catan.core.server;

import org.example.games.catan.core.commands.GameCommand;
import org.example.games.catan.core.protocol.GameEvent;
import org.example.games.catan.core.protocol.GameSnapshot;

import java.time.Instant;
import java.util.List;

public record SessionHistoryEntry(
        Instant timestamp,
        GameCommand command,
        boolean accepted,
        String errorMessage,
        List<GameEvent> events,
        GameSnapshot snapshot
) {}
