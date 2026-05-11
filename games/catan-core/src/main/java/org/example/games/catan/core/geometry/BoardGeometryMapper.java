package org.example.games.catan.core.geometry;

import org.example.games.catan.core.models.Board;
import org.example.games.catan.core.models.Coordinates;
import org.example.games.catan.core.models.Edge;
import org.example.games.catan.core.models.PathKey;
import org.example.games.catan.core.models.Port;
import org.example.games.catan.core.models.Tile;
import org.example.games.catan.core.models.Vertex;
import org.example.games.catan.core.models.VertexKey;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public final class BoardGeometryMapper {
    private BoardGeometryMapper() {}

    public static BoardGeometry fromBoard(Board board) {
        List<BoardGeometry.TileGeometry> tiles = board.getTileMap().values().stream()
                .sorted(Comparator.comparingInt(Tile::getId))
                .map(tile -> new BoardGeometry.TileGeometry(
                        tile.getId(),
                        tile.getRow(),
                        tile.getCol(),
                        tile.getResource(),
                        tile.getNumber()))
                .toList();

        List<BoardGeometry.VertexGeometry> vertices = board.getVertexMap().values().stream()
                .sorted(Comparator.comparingInt(Vertex::getId))
                .map(vertex -> toVertexGeometry(board, vertex))
                .toList();

        List<BoardGeometry.EdgeGeometry> edges = board.getEdgeMap().values().stream()
                .sorted(Comparator.comparingInt(Edge::getId))
                .map(edge -> new BoardGeometry.EdgeGeometry(
                        edge.getId(),
                        edge.getPathKey().getV1().getId(),
                        edge.getPathKey().getV2().getId()))
                .toList();

        List<BoardGeometry.PortGeometry> ports = new ArrayList<>();
        for (Edge edge : board.getEdgeMap().values()) {
            Vertex v1 = edge.getPathKey().getV1();
            Vertex v2 = edge.getPathKey().getV2();
            Port port = v1.getPort();
            if (port != null && v2.getPort() == port) {
                ports.add(new BoardGeometry.PortGeometry(
                        v1.getId(),
                        v2.getId(),
                        port.getResource(),
                        port.getRate()));
            }
        }

        int robberStartTileId = board.getRobberTile() != null ? board.getRobberTile().getId() : -1;
        return new BoardGeometry(tiles, vertices, edges, ports, robberStartTileId);
    }

    private static BoardGeometry.VertexGeometry toVertexGeometry(Board board, Vertex vertex) {
        Tile referenceTile = vertex.getAdjacentTiles().getFirst();
        Coordinates center = referenceTile.getCoordinates();
        int cornerIndex = resolveCornerIndex(board, center, vertex.getvKey());
        return new BoardGeometry.VertexGeometry(vertex.getId(), center.getRow(), center.getCol(), cornerIndex);
    }

    private static int resolveCornerIndex(Board board, Coordinates center, VertexKey vertexKey) {
        for (int i = 0; i < 6; i++) {
            Coordinates n1 = center;
            Coordinates n2 = board.getNeighbor(center, i);
            Coordinates n3 = board.getNeighbor(center, (i + 1) % 6);
            if (new VertexKey(n1, n2, n3).equals(vertexKey)) {
                return i;
            }
        }
        throw new IllegalStateException("Unable to resolve vertex corner index");
    }
}
