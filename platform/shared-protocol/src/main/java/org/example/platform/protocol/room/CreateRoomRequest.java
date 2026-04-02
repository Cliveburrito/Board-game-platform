package org.example.platform.protocol.room;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import org.example.platform.protocol.game.GameType;

public record CreateRoomRequest(
        @NotNull Long hostUserId,
        @NotBlank String name,
        @NotNull GameType gameType
) {
}
