package org.example.platform.protocol.game;

import com.fasterxml.jackson.databind.JsonNode;

public record GameSnapshotResponse(
        long roomId,
        GameType gameType,
        JsonNode payload
) {
}
