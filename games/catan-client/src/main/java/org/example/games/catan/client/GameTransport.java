package org.example.games.catan.client;

import org.example.games.catan.core.GameEventListener;
import org.example.games.catan.core.commands.GameCommand;
import org.example.games.catan.core.geometry.BoardGeometry;
import org.example.games.catan.core.protocol.CommandResult;
import org.example.games.catan.core.protocol.GameSnapshot;

public interface GameTransport {
    void addListener(GameEventListener listener);

    CommandResult send(GameCommand command);

    GameSnapshot getSnapshot();

    BoardGeometry getBoardGeometry();

    int getLocalPlayerId();
}
