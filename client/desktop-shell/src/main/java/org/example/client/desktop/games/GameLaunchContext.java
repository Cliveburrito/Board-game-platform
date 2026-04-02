package org.example.client.desktop.games;

import org.example.client.desktop.transport.RestPlatformClient;

public record GameLaunchContext(
        long roomId,
        long userId,
        RestPlatformClient platformClient
) {
}
