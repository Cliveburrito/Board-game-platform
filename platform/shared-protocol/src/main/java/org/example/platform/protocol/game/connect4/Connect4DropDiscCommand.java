package org.example.platform.protocol.game.connect4;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;

public record Connect4DropDiscCommand(
        @Min(0) @Max(6) int column
) {
}
