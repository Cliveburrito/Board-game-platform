package org.example.games.catan.core.geometry;

import org.example.games.catan.core.models.Resource;

import java.util.List;

public record BoardGeometry(
        List<TileGeometry> tiles,
        List<VertexGeometry> vertices,
        List<EdgeGeometry> edges,
        List<PortGeometry> ports,
        int robberStartTileId
) {
    public record TileGeometry(
            int id,
            int row,
            int col,
            Resource resource,
            int number
    ) {}

    public record VertexGeometry(
            int id,
            int anchorRow,
            int anchorCol,
            int cornerIndex
    ) {}

    public record EdgeGeometry(
            int id,
            int vertexAId,
            int vertexBId
    ) {}

    public record PortGeometry(
            int vertexAId,
            int vertexBId,
            Resource resource,
            int rate
    ) {}
}
