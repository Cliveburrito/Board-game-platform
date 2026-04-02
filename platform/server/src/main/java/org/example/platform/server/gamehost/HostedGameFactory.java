package org.example.platform.server.gamehost;

import org.example.platform.server.room.PlatformRoom;
import org.example.platform.protocol.game.GameType;

public interface HostedGameFactory {

    GameType gameType();

    HostedGameInstance create(PlatformRoom room);
}
