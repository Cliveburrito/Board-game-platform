package org.example.platform.protocol.auth;

public record LoginResponse(
        long userId,
        String username,
        String token
) {
}
