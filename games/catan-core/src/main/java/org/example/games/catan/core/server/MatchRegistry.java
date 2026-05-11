package org.example.games.catan.core.server;

import java.util.Collection;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public class MatchRegistry {
    private final Map<UUID, GameSession> sessions = new ConcurrentHashMap<>();

    public GameSession register(GameSession session) {
        sessions.put(session.getSessionId(), session);
        return session;
    }

    public GameSession create(GameSession session) {
        return register(session);
    }

    public GameSession get(UUID sessionId) {
        return sessions.get(sessionId);
    }

    public GameSession remove(UUID sessionId) {
        return sessions.remove(sessionId);
    }

    public Collection<GameSession> list() {
        return sessions.values();
    }
}
