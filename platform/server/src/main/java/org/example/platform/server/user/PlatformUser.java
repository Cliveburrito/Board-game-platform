package org.example.platform.server.user;

public record PlatformUser(
        long id,
        String username,
        String password,
        String displayName
) {
}
