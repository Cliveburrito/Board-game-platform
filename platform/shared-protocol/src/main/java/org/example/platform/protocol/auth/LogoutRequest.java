package org.example.platform.protocol.auth;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record LogoutRequest(
        @NotNull Long userId,
        @NotBlank String token
) {
}
