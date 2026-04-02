package org.example.platform.protocol.room;

import java.util.List;
import org.example.platform.protocol.game.GameType;

public record RoomSummary(
        long roomId,
        String name,
        GameType gameType,
        long hostUserId,
        List<Long> memberUserIds,
        RoomStatus status
) {
}
