package org.example.games.catan.core.models;

import com.google.common.graph.GraphBuilder;
import com.google.common.graph.MutableGraph;
import org.example.games.catan.core.Settings;
import java.util.*;

public class Board {
    Map<Coordinates, Tile> tileMap;
    Map<VertexKey, Vertex> vertexMap;
    Map<PathKey, Edge> edgeMap;
    Map<Integer, Tile> tileIdMap;
    Map<Integer, Vertex> vertexIdMap;
    Map<Integer, Edge> edgeIdMap;
    private Player longestRoadOwner;
    private int maxRoadLength = 0;
    private Player largestArmyOwner;
    private MutableGraph<Vertex> network = GraphBuilder.undirected().build();
    private int nextTileId = 1;
    private int nextVertexId = 1;
    private int nextEdgeId = 1;


    public Board() {
        tileMap = new HashMap<>();
        vertexMap = new HashMap<>();
        edgeMap = new HashMap<>();
        tileIdMap = new HashMap<>();
        vertexIdMap = new HashMap<>();
        edgeIdMap = new HashMap<>();
    }

    public Map<Coordinates, Tile> getTileMap() {
        return tileMap;
    }

    public Map<VertexKey, Vertex> getVertexMap() {
        return vertexMap;
    }

    public Map<PathKey, Edge> getEdgeMap() {
        return edgeMap;
    }

    public Tile getTileById(int tileId) {
        return tileIdMap.get(tileId);
    }

    public Vertex getVertexById(int vertexId) {
        return vertexIdMap.get(vertexId);
    }

    public Edge getEdgeById(int edgeId) {
        return edgeIdMap.get(edgeId);
    }

    public void initBoard() {
        for(Tile t : initTiles()) {
            tileMap.put(t.getCoordinates(), t);
            tileIdMap.put(t.getId(), t);
        }
        initVertices();
        initEdges();
        assignPorts();
        for (Tile t : tileMap.values()) {
            if (t.getResource() == Resource.DESERT) {
                t.setRobber(true);
                break;
            }
        }
    }

    private void initEdges() {
        for (Tile tile : tileMap.values()) {
            List<Vertex> hexVertices = tile.getVertices(); // The 6 vertices we just linked

            for (int i = 0; i < 6; i++) {
                Vertex vStart = hexVertices.get(i);
                Vertex vEnd = hexVertices.get((i + 1) % 6); // Wraps 5 back to 0
                network.putEdge(vStart, vEnd);
                PathKey key = new PathKey(vStart, vEnd);

                // Registry check: create if missing, then link
                Edge edge = edgeMap.computeIfAbsent(key, k -> {
                    Edge created = new Edge(nextEdgeId++, k);
                    edgeIdMap.put(created.getId(), created);
                    return created;
                });

                // Optional: Link the edge back to the tile if you need to know
                // which roads border which resource.
                edge.addAdjacentTile(tile);
            }
        }
    }

    private void initVertices() {
        for (Tile tile : tileMap.values()) {
            List<Vertex> tileVertices = new ArrayList<>();
            for (int i = 0; i < 6; i++) {
                int cornerIndex = i; // This is effectively final!
                VertexKey key = getVertexKey(tile.getCoordinates(), cornerIndex);

                // Now use cornerIndex inside the lambda
                Vertex v = vertexMap.computeIfAbsent(key, k -> {
                    Vertex created = new Vertex(nextVertexId++, k);
                    vertexIdMap.put(created.getId(), created);
                    return created;
                });


                // Link them both ways
                tileVertices.add(v);
                v.addAdjacentTile(tile); // The Vertex now knows this land tile exists
            }
            tile.setVertices(tileVertices);
        }
    }

    private VertexKey getVertexKey(Coordinates center, int corner) {
        Coordinates n1 = center;
        // For a specific corner, the two other hexes are the neighbor
        // at that index and the neighbor at the previous index.
        Coordinates n2 = getNeighbor(center, corner);
        Coordinates n3 = getNeighbor(center, (corner + 1) % 6); // Previous neighbor

        return new VertexKey(n1, n2, n3);
    }

    public Coordinates getNeighbor(Coordinates c, int direction) {
        int q = c.getCol();
        int r = c.getRow();

        return switch (direction) {
            case 0 -> new Coordinates(r - 1, q + 1); // Top-Right
            case 1 -> new Coordinates(r, q + 1);     // Right
            case 2 -> new Coordinates(r + 1, q);     // Bottom-Right
            case 3 -> new Coordinates(r + 1, q - 1); // Bottom-Left
            case 4 -> new Coordinates(r, q - 1);     // Left
            case 5 -> new Coordinates(r - 1, q);     // Top-Left
            default -> throw new IllegalArgumentException("Direction must be 0-5");
        };
    }

    private List<Tile> initTiles() {
        List<Coordinates> coords = getDefaultBoardCoordinates();
        List<Resource> resources = buildResourceList();
        Collections.shuffle(resources);

        List<Tile> tiles = new ArrayList<>();
        for (int i = 0; i < coords.size(); i++) {
            Coordinates c = coords.get(i);
            Resource res = resources.get(i);
            int number = (res == Resource.DESERT) ? 0 : -1;
            tiles.add(new Tile(nextTileId++, number, res, c.getRow(), c.getCol(), false));
        }

        Map<Coordinates, Tile> tempMap = tiles.stream()
                .collect(java.util.stream.Collectors.toMap(Tile::getCoordinates, t -> t));

        assignNumbersWithConstraint(tempMap);
        return tiles;
    }



    public void addTile(Tile tile) {
        tileMap.put(tile.getCoordinates(), tile);
        tileIdMap.put(tile.getId(), tile);
    }

    public void addVertex(Vertex v) {
        vertexMap.put(v.getvKey(), v);
        vertexIdMap.put(v.getId(), v);
    }

    public void addEdge(Edge e) {
        edgeMap.put(e.getPathKey(), e);
        edgeIdMap.put(e.getId(), e);
    }

    public Player getLongestRoadOwner() { return longestRoadOwner;}

    public void setLongestRoadOwner(Player longestRoadOwner) {
        this.longestRoadOwner = longestRoadOwner;
    }

    public int getMaxRoadLength() {return maxRoadLength;  }

    public void setMaxRoadLength(int maxRoadLength) {this.maxRoadLength = maxRoadLength; }

    public Player getLargestArmyOwner() {return largestArmyOwner; }

    public void setLargestArmyOwner(Player largestArmyOwner) {
        this.largestArmyOwner = largestArmyOwner;
    }

    public List<Vertex> getVerticesOwnedBy(Player player) {
        return vertexMap.values().stream()
                .filter(vertex -> vertex.getOwner() != null && vertex.getOwner().equals(player))
                .toList();
    }

    public Tile getRobberTile() {
        for(Tile t : tileMap.values()) {
            if(t.hasRobber()) {
                return t;
            }
        }
        return null;
    }

    private List<Coordinates> getDefaultBoardCoordinates() {
        int[] rowSizes = {3, 4, 5, 4, 3};
        int[] startCols = {0, -1, -2, -2, -2};
        List<Coordinates> coords = new ArrayList<>();

        for (int row = 0; row < rowSizes.length; row++) {
            for (int j = 0; j < rowSizes[row]; j++) {
                int col = j + startCols[row];
                coords.add(new Coordinates(row, col));
            }
        }
        return coords;
    }

    private List<Resource> buildResourceList() {
        List<Resource> resources = new ArrayList<>();
        for (int i = 0; i < Settings.NUM_WOOD_TILE; i++) resources.add(Resource.WOOD);
        for (int i = 0; i < Settings.NUM_BRICK_TILE; i++) resources.add(Resource.BRICK);
        for (int i = 0; i < Settings.NUM_WHEAT_TILE; i++) resources.add(Resource.WHEAT);
        for (int i = 0; i < Settings.NUM_SHEEP_TILE; i++) resources.add(Resource.SHEEP);
        for (int i = 0; i < Settings.NUM_ORE_TILE; i++) resources.add(Resource.ORE);
        for (int i = 0; i < Settings.NUM_DESERT_TILE; i++) resources.add(Resource.DESERT);
        return resources;
    }

    private void assignNumbersWithConstraint(Map<Coordinates, Tile> map) {
        List<Integer> numbers = new ArrayList<>();
        for (int n : Settings.STANDARD_ROLL_NUMS) {
            numbers.add(n);
        }

        List<Tile> candidates = map.values().stream()
                .filter(t -> t.getResource() != Resource.DESERT)
                .toList();

        int attempts = 0;
        while (attempts < 1000) {
            Collections.shuffle(numbers);
            for (Tile t : candidates) {
                t.setNumber(-1);
            }

            boolean ok = true;
            for (int i = 0; i < candidates.size(); i++) {
                Tile t = candidates.get(i);
                int num = numbers.get(i);
                if ((num == 6 || num == 8) && hasAdjacentSixOrEight(t.getCoordinates(), map)) {
                    ok = false;
                    break;
                }
                t.setNumber(num);
            }

            if (ok) return;
            attempts++;
        }

        for (int i = 0; i < candidates.size(); i++) {
            candidates.get(i).setNumber(numbers.get(i));
        }
    }

    private boolean hasAdjacentSixOrEight(Coordinates c, Map<Coordinates, Tile> map) {
        for (int dir = 0; dir < 6; dir++) {
            Coordinates neighbor = getNeighbor(c, dir);
            Tile adjacent = map.get(neighbor);
            if (adjacent != null) {
                int n = adjacent.getNumber();
                if (n == 6 || n == 8) return true;
            }
        }
        return false;
    }

    private void assignPorts() {

        for(Tile t : tileMap.values()) {
            if(t.getCoordinates().equals(new Coordinates(0,1))) {
                Resource resource = Resource.WILDCARD;
                Port port = new Port(Resource.WILDCARD, Settings.PORT_RATES.get(resource));
                t.getVertices().get(4).setPort(port);
                t.getVertices().get(5).setPort(port);
            }
            if(t.getCoordinates().equals(new Coordinates(0,2))) {
                Resource resource = Resource.WILDCARD;
                Port port = new Port(Resource.WILDCARD, Settings.PORT_RATES.get(resource));
                t.getVertices().get(0).setPort(port);
                t.getVertices().get(5).setPort(port);
            }

            if(t.getCoordinates().equals(new Coordinates(1,2))) {
                Resource resource = Resource.BRICK;
                Port port = new Port(Resource.BRICK, Settings.PORT_RATES.get(resource));
                t.getVertices().get(0).setPort(port);
                t.getVertices().get(1).setPort(port);
            }

            if(t.getCoordinates().equals(new Coordinates(3,1))) {
                Resource resource = Resource.WOOD;
                Port port = new Port(Resource.WOOD, Settings.PORT_RATES.get(resource));
                t.getVertices().get(0).setPort(port);
                t.getVertices().get(1).setPort(port);
            }
            if(t.getCoordinates().equals(new Coordinates(4,0))) {
                Resource resource = Resource.WILDCARD;
                Port port = new Port(resource , Settings.PORT_RATES.get(resource));
                t.getVertices().get(2).setPort(port);
                t.getVertices().get(1).setPort(port);
            }
            if(t.getCoordinates().equals(new Coordinates(4,-1))) {
                Resource resource = Resource.WHEAT;
                Port port = new Port(resource , Settings.PORT_RATES.get(resource));
                t.getVertices().get(3).setPort(port);
                t.getVertices().get(2).setPort(port);
            }

            if(t.getCoordinates().equals(new Coordinates(3,-2))) {
                Resource resource = Resource.ORE;
                Port port = new Port(resource , Settings.PORT_RATES.get(resource));
                t.getVertices().get(3).setPort(port);
                t.getVertices().get(2).setPort(port);
            }

            if(t.getCoordinates().equals(new Coordinates(2,-2))) {
                Resource resource = Resource.WILDCARD;
                Port port = new Port(Resource.WILDCARD, Settings.PORT_RATES.get(resource));
                t.getVertices().get(4).setPort(port);
                t.getVertices().get(3).setPort(port);
            }

            if(t.getCoordinates().equals(new Coordinates(1,-1))) {
                Resource resource = Resource.SHEEP;
                Port port = new Port(resource, Settings.PORT_RATES.get(resource));
                t.getVertices().get(5).setPort(port);
                t.getVertices().get(4).setPort(port);
            }
        }
    }


    private Coordinates getBoardCenter() {
        double row = 0;
        double col = 0;
        int count = 0;
        for (Tile t : tileMap.values()) {
            row += t.getRow();
            col += t.getCol();
            count++;
        }
        if (count == 0) return new Coordinates(0, 0);
        return new Coordinates((int) Math.round(row / count), (int) Math.round(col / count));
    }

    private double angleFromTop(Coordinates center, Edge edge) {
        double[] mid = edgeMidpoint(edge);
        double dy = mid[0] - center.getRow();
        double dx = mid[1] - center.getCol();
        return Math.atan2(dx, -dy);
    }

    private double[] edgeMidpoint(Edge edge) {
        double[] v1 = vertexCentroid(edge.getPathKey().getV1());
        double[] v2 = vertexCentroid(edge.getPathKey().getV2());
        return new double[] {(v1[0] + v2[0]) / 2.0, (v1[1] + v2[1]) / 2.0};
    }

    private double[] vertexCentroid(Vertex vertex) {
        double row = 0;
        double col = 0;
        int count = 0;
        for (Coordinates c : vertex.getvKey().getSortedCoords()) {
            row += c.getRow();
            col += c.getCol();
            count++;
        }
        if (count == 0) return new double[] {0, 0};
        return new double[] {row / count, col / count};
    }

    /**
     * Gets the 2 or 3 edges connected to a specific vertex.
     */
    public List<Edge> getEdgesOfVertex(Vertex v) {
        List<Edge> connectedEdges = new ArrayList<>();
        for (Vertex neighbor : network.adjacentNodes(v)) {
            // Look up the edge using your PathKey system
            Edge e = edgeMap.get(new PathKey(v, neighbor));
            if (e != null) connectedEdges.add(e);
        }
        return connectedEdges;
    }

    public boolean isLegalSettlementSpot(Vertex v, Player player,  boolean checkRoads) {
        // 1. Must be empty
        if (v.getOwner() != null) return false;

        // 2. The Distance Rule: Check all neighbors in the graph
        for (Vertex neighbor : network.adjacentNodes(v)) {
            if (neighbor.getOwner() != null) return false;
        }

        // 3. THE CONNECTION RULE: Toggle based on the Phase
        if (!checkRoads) {
            return true; // During Setup, if the spot is empty and far enough away, it's legal!
        }

        // 4. Connection Rule: Must touch one of the player's roads
        // (We check our edges in the edgeMap to see if the player owns them)
        for (Vertex neighbor : network.adjacentNodes(v)) {
            PathKey edgeKey = new PathKey(v, neighbor);
            Edge edge = edgeMap.get(edgeKey);
            if (edge != null && player.equals(edge.getOwner())) return true;
        }

        return false;
    }

    // Inside Board.java
    public boolean isLegalRoadSpot(Edge edge, Player player) {
        // 1. Must be empty
        if (edge.getOwner() != null) return false;

        // 2. Get the two vertices this edge connects
        Vertex v1 = edge.getPathKey().getV1();
        Vertex v2 = edge.getPathKey().getV2();

        // 3. Rule: Must touch a building you own OR another road you own
        return touchesPlayerBuilding(v1, player) || touchesPlayerBuilding(v2, player) ||
                touchesPlayerRoad(v1, player, edge) || touchesPlayerRoad(v2, player, edge);
    }

    private boolean touchesPlayerBuilding(Vertex v, Player p) {
        return p.equals(v.getOwner());
    }

    private boolean touchesPlayerRoad(Vertex v, Player p, Edge currentEdge) {
        if (v.getOwner() != null && !p.equals(v.getOwner())) {
            return false;
        }

        // Check all other edges connected to this vertex via the Guava graph
        for (Vertex neighbor : network.adjacentNodes(v)) {
            PathKey key = new PathKey(v, neighbor);
            Edge otherEdge = edgeMap.get(key);
            // If it's a different edge and we own it, the new road is valid
            if (otherEdge != null && !otherEdge.equals(currentEdge) && p.equals(otherEdge.getOwner())) {
                return true;
            }
        }
        return false;
    }
}
