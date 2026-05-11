package org.example.games.catan.client.graphics;

import javafx.geometry.Point2D;
import javafx.scene.Group;
import javafx.scene.image.Image;
import javafx.scene.paint.ImagePattern;
import javafx.scene.shape.Rectangle;
import javafx.scene.transform.Rotate;
import org.example.games.catan.core.geometry.BoardGeometry;
import org.example.games.catan.client.GameClientFacade;
import org.example.games.catan.core.models.Coordinates;
import org.example.games.catan.core.models.Resource;
import org.example.games.catan.core.protocol.GameSnapshot;

import java.util.*;
import java.util.function.Consumer;

public class BoardView extends Group {

    private final BoardGeometry boardGeometry;
    private final double radius;

    // Rendering layers
    private final Group tileLayer = new Group();
    private final Group pierLayer = new Group();
    private final Group portLayer = new Group();
    private final Group roadLayer = new Group();
    private final Group vertexLayer = new Group();
    private final Group robberLayer = new Group();

    // Registries
    private final List<TileView> tileViews = new ArrayList<>();
    private final List<VertexView> vertexViews = new ArrayList<>();
    private final List<EdgeView> edgeViews = new ArrayList<>();
    private final List<PortView> portViews = new ArrayList<>();
    private RobberView robberView;

    // Fast lookup maps
    private final Map<Integer, TileView> tileViewMap = new HashMap<>();
    private final Map<Integer, VertexView> vertexViewMap = new HashMap<>();
    private final Map<Integer, EdgeView> edgeViewMap = new HashMap<>();

    // Geometry cache
    private final Map<Integer, Point2D> vertexPositionCache = new HashMap<>();

    // Consumers
    public Consumer<Integer> onVertexClicked;
    public Consumer<Integer> onEdgeClicked;
    public Consumer<Integer> onTileClicked;

    public BoardView(BoardGeometry boardGeometry, double radius) {
        this.boardGeometry = boardGeometry;
        this.radius = radius;

        getChildren().addAll(
                tileLayer,
                pierLayer,
                portLayer,
                roadLayer,
                vertexLayer,
                robberLayer
        );

        buildTiles();
        buildVertices();
        buildEdges();
        buildPiers();
        buildPorts();
        buildRobber();
    }

    // ------------------------------------------------
    // TILE CREATION
    // ------------------------------------------------

    private void buildTiles() {

        for (BoardGeometry.TileGeometry tile : boardGeometry.tiles()) {
            TileView tv = new TileView(tile.id(), radius, tile.resource(), tile.number());
            Point2D center = HexMath.axialToPixelCenter(new Coordinates(tile.row(), tile.col()), radius);

            tv.setLayoutX(center.getX());
            tv.setLayoutY(center.getY());

            // Listen for clicks on the tile
            tv.setOnMouseClicked(e -> {
                if (onTileClicked != null) {
                    onTileClicked.accept(tile.id());
                }
            });

            tileViews.add(tv);
            tileViewMap.put(tile.id(), tv);

            tileLayer.getChildren().add(tv);
        }
    }

    // ------------------------------------------------
    // VERTEX CREATION
    // ------------------------------------------------

    private void buildVertices() {

        for (BoardGeometry.VertexGeometry vertex : boardGeometry.vertices()) {
            Point2D pos = vertexPixel(vertex);
            vertexPositionCache.put(vertex.id(), pos);
            VertexView vv = new VertexView(vertex.id(), radius);

            vv.setLayoutX(pos.getX());
            vv.setLayoutY(pos.getY());

            vv.setOnMouseClicked(e -> {
                if (onVertexClicked != null) {
                    onVertexClicked.accept(vertex.id());
                }
            });

            vertexViews.add(vv);
            vertexViewMap.put(vertex.id(), vv);

            vertexLayer.getChildren().add(vv);
        }
    }

    // ------------------------------------------------
    // EDGE CREATION
    // ------------------------------------------------

    private void buildEdges() {

        for (BoardGeometry.EdgeGeometry edge : boardGeometry.edges()) {
            Point2D p1 = vertexPositionCache.get(edge.vertexAId());
            Point2D p2 = vertexPositionCache.get(edge.vertexBId());

            Point2D mid = HexMath.midpoint(p1, p2);

            EdgeView ev = new EdgeView(edge.id(), radius);

            ev.setLayoutX(mid.getX());
            ev.setLayoutY(mid.getY());

            ev.applyRotation(p1, p2);

            ev.setOnMouseClicked(e -> {
                if (onEdgeClicked != null) {
                    onEdgeClicked.accept(edge.id());
                }
            });

            edgeViews.add(ev);
            edgeViewMap.put(edge.id(), ev);

            roadLayer.getChildren().add(ev);
        }
    }

    // ------------------------------------------------
    // PIERS
    // ------------------------------------------------

    private void buildPiers() {

        for (BoardGeometry.PortGeometry port : boardGeometry.ports()) {
            Image pier = TextureLoader.getPier();

            Rectangle rect = new Rectangle();
            rect.setFill(new ImagePattern(pier, 0, 0, 1, 1, true));

            Point2D pointA = vertexPositionCache.get(port.vertexAId());
            Point2D pointB = vertexPositionCache.get(port.vertexBId());

            double dx = pointB.getX() - pointA.getX();
            double dy = pointB.getY() - pointA.getY();

            double length = Math.sqrt(dx * dx + dy * dy);
            double height = 0.5 * radius;

            rect.setWidth(length);
            rect.setHeight(height);

            double angle = Math.toDegrees(Math.atan2(dy, dx));

            double centerX = (pointA.getX() + pointB.getX()) / 2;
            double centerY = (pointB.getY() + pointA.getY()) / 2;

            Point2D boardCenter = getBoardCenter();

            double midX = centerX;
            double midY = centerY;

            double toCenterX = midX - boardCenter.getX();
            double toCenterY = midY - boardCenter.getY();

            double len = Math.sqrt(dx * dx + dy * dy);
            double ux = dx / len;
            double uy = dy / len;

            double perpX = -uy;
            double perpY = ux;

            double dot = perpX * toCenterX + perpY * toCenterY;

            if (dot < 0) {
                perpX = uy;
                perpY = -ux;
            }

            double offsetDistance = height / 3;

            double newCenterX = midX + perpX * offsetDistance;
            double newCenterY = midY + perpY * offsetDistance;

            rect.setX(newCenterX - length / 2);
            rect.setY(newCenterY - height / 2);

            Rotate rotate;

            if (newCenterX < boardCenter.getX())
                rotate = new Rotate(angle, newCenterX, newCenterY);
            else
                rotate = new Rotate(angle + 180, newCenterX, newCenterY);

            rect.getTransforms().add(rotate);

            pierLayer.getChildren().add(rect);
        }
    }

    // ------------------------------------------------
    // PORT SHIPS
    // ------------------------------------------------

    private void buildPorts() {

        for (BoardGeometry.PortGeometry port : boardGeometry.ports()) {
            PortView pv = new PortView(new org.example.games.catan.core.models.Port(port.resource(), port.rate()), radius);

            Point2D p1 = vertexPositionCache.get(port.vertexAId());
            Point2D p2 = vertexPositionCache.get(port.vertexBId());

            Point2D mid = HexMath.midpoint(p1, p2);

            double dx = p2.getX() - p1.getX();
            double dy = p2.getY() - p1.getY();

            double length = Math.sqrt(dx * dx + dy * dy);

            Point2D boardCenter = getBoardCenter();

            double nx;
            double ny;

            if (boardCenter.getX() >= mid.getX()) {
                nx = -dy / length;
                ny = dx / length;
            } else {
                nx = dy / length;
                ny = -dx / length;
            }

            double dist = radius * 0.85;

            pv.setLayoutX(mid.getX() + nx * dist);
            pv.setLayoutY(mid.getY() + ny * dist);

            portViews.add(pv);
            portLayer.getChildren().add(pv);
        }
    }

    // ------------------------------------------------
    // ROBBER SETUP & ANIMATION
    // ------------------------------------------------

    private void buildRobber() {
        Image robberImg = TextureLoader.getRobber();
        this.robberView = new RobberView(robberImg, radius);

        // Keep the Group's layout at 0,0 so TranslateX/Y is absolute board space
        robberView.setLayoutX(0);
        robberView.setLayoutY(0);

        robberLayer.getChildren().add(robberView);

        // Snap to the starting tile (Desert)
        TileView tv = tileViewMap.get(boardGeometry.robberStartTileId());

        if (tv != null) {
            // USE THE TILEVIEW COORDINATES DIRECTLY
            // No division by 2!
            robberView.setTranslateX(tv.getLayoutX());
            robberView.setTranslateY(tv.getLayoutY());
        } else {
            System.out.println("[DEBUG] Could not find starting tile for Robber!");
        }
    }

    // Just a cool animation, kinda like a shake of the robber when a 7 is rolled
    public void triggerRobberRage() {
        if (robberView != null) {
            robberView.playRageShake();
        }
    }

    /**
     * Called by your UI when a MoveRobber action is successful
     */
    public void moveRobberTo(int targetTileId) {
        TileView tv = tileViewMap.get(targetTileId);
        if (tv != null && robberView != null) {
            robberView.animateTo(new Point2D(tv.getLayoutX(), tv.getLayoutY()));
        }
    }

    /**
     * Called by your UI when a StealAction is successful
     */
    public void playStealAnimation(int victimVertexId) {
        VertexView vv = vertexViewMap.get(victimVertexId);
        if (vv != null && robberView != null) {
            robberView.animateSteal(new Point2D(vv.getLayoutX(), vv.getLayoutY()));
        }
    }

    // Inside BoardView.java
    public void animateRolledTiles(int diceSum) {
        for (TileView tile : tileViews) {
            if (tile.getNumber() == diceSum) {
                tile.playRollAnimation();
            }
        }
    }

    // ------------------------------------------------
    // HIGHLIGHT CONTROL
    // ------------------------------------------------

    // Inside BoardView.java
    public void refreshHighlights(GameClientFacade clientFacade) {
        Set<Integer> legalBuilds = clientFacade.isLocalPlayersTurn() ? clientFacade.getBuildableSettlementIds() : Set.of();
        Set<Integer> legalRoads = clientFacade.isLocalPlayersTurn() ? clientFacade.getBuildableRoadIds() : Set.of();
        Set<Integer> legalRobberTiles = clientFacade.isLocalPlayersTurn() ? clientFacade.getLegalRobberTileIds() : Set.of();
        Set<Integer> legalVictims = clientFacade.isLocalPlayersTurn() ? clientFacade.getRobberVictimVertexIds() : Set.of();

        // 2. Apply Tile Highlights (Robber Move)
        for (TileView tv : tileViews) {
            tv.setRobberHighlight(legalRobberTiles.contains(tv.getTileId()));
        }

        // 3. Apply Vertex Highlights (Building OR Stealing)
        for (VertexView vv : vertexViews) {
            boolean canBuildHere = legalBuilds.contains(vv.getVertexId());
            boolean canStealHere = legalVictims.contains(vv.getVertexId());

            vv.setHighlight(canBuildHere);
            vv.setStealHighlight(canStealHere);
        }

        // 4. Apply Edge Highlights
        for (EdgeView ev : edgeViews) {
            ev.setGlow(legalRoads.contains(ev.getEdgeId()));
        }
    }

    public void refreshAllViews(GameClientFacade clientFacade) {
        for (VertexView vertexView : vertexViews) {
            GameSnapshot.VertexSnapshot snapshot = clientFacade.getVertexSnapshot(vertexView.getVertexId());
            vertexView.refresh(snapshot, clientFacade::getPlayer);
        }
        for (EdgeView edgeView : edgeViews) {
            GameSnapshot.EdgeSnapshot snapshot = clientFacade.getEdgeSnapshot(edgeView.getEdgeId());
            edgeView.refresh(snapshot, clientFacade::getPlayer);
        }
        for (TileView tileView : tileViews) {
            tileView.refresh(clientFacade.getTileSnapshot(tileView.getTileId()));
        }
    }

    // ------------------------------------------------
    // LOOKUP METHODS (for animations / multiplayer)
    // ------------------------------------------------

    public VertexView getVertexView(int vertexId) {
        return vertexViewMap.get(vertexId);
    }

    public EdgeView getEdgeView(int edgeId) {
        return edgeViewMap.get(edgeId);
    }

    public TileView getTileView(int tileId) {
        return tileViewMap.get(tileId);
    }

    // ------------------------------------------------
    // GEOMETRY
    // ------------------------------------------------

    private Point2D getBoardCenter() {

        double minX = Double.POSITIVE_INFINITY;
        double minY = Double.POSITIVE_INFINITY;
        double maxX = Double.NEGATIVE_INFINITY;
        double maxY = Double.NEGATIVE_INFINITY;

        for (TileView tv : tileViews) {

            double x = tv.getLayoutX();
            double y = tv.getLayoutY();

            minX = Math.min(minX, x);
            minY = Math.min(minY, y);
            maxX = Math.max(maxX, x);
            maxY = Math.max(maxY, y);
        }

        return new Point2D(
                (minX + maxX) / 2,
                (minY + maxY) / 2
        );
    }

    private Point2D vertexPixel(BoardGeometry.VertexGeometry vertex) {
        Coordinates center = new Coordinates(vertex.anchorRow(), vertex.anchorCol());
        return HexMath.cornerPixel(center, vertex.cornerIndex(), radius);
    }
}
