package org.example.platform.server.user;

import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class UserService {

    private final AtomicLong nextUserId = new AtomicLong(1);
    private final ConcurrentHashMap<Long, PlatformUser> usersById = new ConcurrentHashMap<>();
    private final ConcurrentHashMap<String, PlatformUser> usersByUsername = new ConcurrentHashMap<>();

    public PlatformUser register(String username, String password, String displayName) {
        PlatformUser newUser = new PlatformUser(nextUserId.getAndIncrement(), username, password, displayName);
        PlatformUser existing = usersByUsername.putIfAbsent(username, newUser);
        if (existing != null) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Username already exists");
        }
        usersById.put(newUser.id(), newUser);
        return newUser;
    }

    public PlatformUser authenticate(String username, String password) {
        PlatformUser user = usersByUsername.get(username);
        if (user == null || !user.password().equals(password)) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid credentials");
        }
        return user;
    }

    public void requireExistingUser(long userId) {
        if (!usersById.containsKey(userId)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found");
        }
    }
}
