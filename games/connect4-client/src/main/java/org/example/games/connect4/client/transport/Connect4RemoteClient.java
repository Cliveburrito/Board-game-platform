package org.example.games.connect4.client.transport;

import java.util.function.Consumer;
import org.example.platform.protocol.game.connect4.Connect4Snapshot;

public interface Connect4RemoteClient extends AutoCloseable {

    Connect4Snapshot fetchSnapshot();

    Connect4Snapshot dropDisc(int column);

    void connect(Consumer<Connect4Snapshot> onSnapshot, Consumer<String> onError);

    @Override
    default void close() {
    }
}
