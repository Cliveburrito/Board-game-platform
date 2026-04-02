package org.example.platform.server.session;

import java.util.concurrent.ConcurrentHashMap;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class SessionService {

    private final ConcurrentHashMap<String, Long> sessionsByToken = new ConcurrentHashMap<>();

    public String createSession(long userId, String token) {
        sessionsByToken.put(token, userId);
        return token;
    }

    public void invalidateSession(long userId, String token) {
        Long sessionUserId = sessionsByToken.get(token);
        if (sessionUserId == null || sessionUserId != userId) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid session");
        }
        sessionsByToken.remove(token);
    }
}
