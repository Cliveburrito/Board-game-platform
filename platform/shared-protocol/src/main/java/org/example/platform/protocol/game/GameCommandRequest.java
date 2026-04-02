package org.example.platform.protocol.game;

import com.fasterxml.jackson.databind.JsonNode;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record GameCommandRequest(
        @NotNull Long requestedByUserId,
        @NotNull GameType gameType,
        @NotBlank String commandType,
        @NotNull JsonNode payload
) {
}
