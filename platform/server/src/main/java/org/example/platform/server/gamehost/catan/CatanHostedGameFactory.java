package org.example.platform.server.gamehost.catan;

import org.example.platform.protocol.game.GameType;
import org.example.platform.server.gamehost.HostedGameFactory;
import org.example.platform.server.gamehost.HostedGameInstance;
import org.example.platform.server.room.PlatformRoom;
import org.springframework.stereotype.Component;

@Component
public class CatanHostedGameFactory implements HostedGameFactory {

    @Override
    public GameType gameType() {
        return GameType.CATAN;
    }

    @Override
    public HostedGameInstance create(PlatformRoom room) {
        return new CatanHostedGameInstance(room);
    }
}
