package org.example.platform.server.gamehost;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import org.example.platform.protocol.game.GameType;
import org.springframework.stereotype.Component;

@Component
public class HostedGameRegistry {

    private final Map<GameType, HostedGameFactory> factories;
    private final ConcurrentHashMap<Long, HostedGameInstance> runningGames = new ConcurrentHashMap<>();

    public HostedGameRegistry(List<HostedGameFactory> factories) {
        EnumMap<GameType, HostedGameFactory> factoryMap = new EnumMap<>(GameType.class);
        for (HostedGameFactory factory : factories) {
            factoryMap.put(factory.gameType(), factory);
        }
        this.factories = factoryMap;
    }

    public HostedGameInstance createGameForRoom(org.example.platform.server.room.PlatformRoom room) {
        HostedGameFactory factory = factories.get(room.gameType());
        if (factory == null) {
            throw new IllegalStateException("No hosted game factory for " + room.gameType());
        }
        HostedGameInstance instance = factory.create(room);
        runningGames.put(room.id(), instance);
        return instance;
    }

    public HostedGameInstance findByRoomId(long roomId) {
        return runningGames.get(roomId);
    }

    public void removeByRoomId(long roomId) {
        runningGames.remove(roomId);
    }
}
