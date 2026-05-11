package org.example.games.catan.client;

import org.example.games.catan.core.GameEventListener;
import org.example.games.catan.core.commands.GameCommand;
import org.example.games.catan.core.geometry.BoardGeometry;
import org.example.games.catan.core.protocol.CommandResult;
import org.example.games.catan.core.protocol.GameSnapshot;
import org.example.games.catan.core.server.GameSession;

public class LocalGameTransport implements GameTransport {
    private final GameSession session;
    private final BoardGeometry boardGeometry;

    public LocalGameTransport(GameSession session) {
        this.session = session;
        this.boardGeometry = session.getBoardGeometry();
    }

    @Override
    public void addListener(GameEventListener listener) {
        session.addListener(listener);
    }

    @Override
    public CommandResult send(GameCommand command) {
        return session.handleCommand(command);
    }

    @Override
    public GameSnapshot getSnapshot() {
        return session.getSnapshot();
    }

    @Override
    public BoardGeometry getBoardGeometry() {
        return boardGeometry;
    }

    @Override
    public int getLocalPlayerId() {
        return session.getSnapshot().currentPlayerId();
    }
}
