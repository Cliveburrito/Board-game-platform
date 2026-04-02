package org.example.platform.protocol.auth;

public record RegisterResponse(
        long userId,
        String username,
        String displayName
) {
}
