package org.example.platform.server.gamehost.catan;

import java.util.List;
import java.util.Map;
import org.example.games.catan.core.session.CatanGameSession;
import org.example.platform.protocol.game.GameType;
import org.example.platform.server.gamehost.HostedGameInstance;
import org.example.platform.server.room.PlatformRoom;

public final class CatanHostedGameInstance implements HostedGameInstance {

    private final PlatformRoom room;
    private final CatanGameSession gameSession;

    public CatanHostedGameInstance(PlatformRoom room) {
        this.room = room;
        this.gameSession = new CatanGameSession();
    }

    @Override
    public GameType gameType() {
        return GameType.CATAN;
    }

    @Override
    public long roomId() {
        return room.id();
    }

    @Override
    public Object snapshotFor(long userId) {
        return Map.of(
                "roomId", room.id(),
                "gameType", gameType().name(),
                "mode", gameSession.mode(),
                "members", List.copyOf(room.memberUserIds())
        );
    }

    @Override
    public Map<String, Object> metadata() {
        return Map.of(
                "hostUserId", room.hostUserId(),
                "playerCount", room.memberUserIds().size()
        );
    }
}
