package org.example.games.catan.client.transport;

import java.util.function.Consumer;
import org.example.games.catan.core.commands.GameCommand;
import org.example.games.catan.core.protocol.HostedCatanSnapshot;

public interface CatanRemoteClient extends AutoCloseable {

    HostedCatanSnapshot fetchSnapshot();

    HostedCatanSnapshot send(GameCommand command);

    void connect(Consumer<HostedCatanSnapshot> onSnapshot, Consumer<String> onError);

    int localPlayerId();

    @Override
    default void close() {
    }
}
