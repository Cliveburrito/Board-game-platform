package org.example.games.catan.core.protocol;

import org.example.games.catan.core.geometry.BoardGeometry;

public record HostedCatanSnapshot(
        GameSnapshot snapshot,
        BoardGeometry boardGeometry
) {
}
