package org.example.platform.server.gamehost.connect4;

import org.example.platform.protocol.game.GameType;
import org.example.platform.server.gamehost.HostedGameFactory;
import org.example.platform.server.gamehost.HostedGameInstance;
import org.example.platform.server.room.PlatformRoom;
import org.springframework.stereotype.Component;

@Component
public class Connect4HostedGameFactory implements HostedGameFactory {

    @Override
    public GameType gameType() {
        return GameType.CONNECT4;
    }

    @Override
    public HostedGameInstance create(PlatformRoom room) {
        return new Connect4HostedGameInstance(room);
    }
}
