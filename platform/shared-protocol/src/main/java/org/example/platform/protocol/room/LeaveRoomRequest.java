package org.example.platform.protocol.room;

import jakarta.validation.constraints.NotNull;

public record LeaveRoomRequest(
        @NotNull Long userId
) {
}
