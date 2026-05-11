package org.example.games.catan.core;

import com.google.common.graph.GraphBuilder;
import com.google.common.graph.MutableGraph;
import org.example.games.catan.core.models.*;

import java.util.HashSet;
import java.util.Set;

public class LongestRoadCalculator {

    public static int calculateLongestRoad(Player player, Board board) {
        // 1. Build a subgraph of this player's connected roads
        MutableGraph<VertexKey> playerRoads = GraphBuilder.undirected().build();

        for (Edge edge : board.getEdgeMap().values()) {
            if (player.equals(edge.getOwner())) {
                // PathKey ensures V1 and V2 are always in the same order
                VertexKey v1 = edge.getPathKey().getV1().getvKey();
                VertexKey v2 = edge.getPathKey().getV2().getvKey();
                playerRoads.putEdge(v1, v2);
            }
        }

        int maxPath = 0;
        // 2. Walk every possible path
        for (VertexKey startNode : playerRoads.nodes()) {
            maxPath = Math.max(maxPath, findLongestPath(startNode, playerRoads, new HashSet<>(), player, board));
        }
        return maxPath;
    }

    private static int findLongestPath(VertexKey currentVKey, MutableGraph<VertexKey> graph,
                                Set<PathKey> visitedEdges, Player player, Board board) {
        int max = 0;

        // Catan Rule: You can't pass through an opponent's building
        Vertex currentVertex = board.getVertexMap().get(currentVKey);
        if (currentVertex.getOwner() != null && !currentVertex.getOwner().equals(player)) {
            return 0;
        }

        for (VertexKey neighborVKey : graph.adjacentNodes(currentVKey)) {
            // Use your actual PathKey class to track "Visited" roads
            Vertex v1 = board.getVertexMap().get(currentVKey);
            Vertex v2 = board.getVertexMap().get(neighborVKey);
            PathKey edgeKey = new PathKey(v1, v2);

            if (!visitedEdges.contains(edgeKey)) {
                visitedEdges.add(edgeKey);

                // Recursively explore and add 1 to the length
                int length = 1 + findLongestPath(neighborVKey, graph, visitedEdges, player, board);
                max = Math.max(max, length);

                // Backtrack: Remove the road so it can be used in other path branches
                visitedEdges.remove(edgeKey);
            }
        }
        return max;
    }
}