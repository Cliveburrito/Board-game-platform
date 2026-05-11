package org.example.games.catan.core.models;

import java.util.List;
import java.util.Objects;

public class PathKey {
    private final Vertex a;
    private final Vertex b;

    public PathKey(Vertex v1, Vertex v2) {
        if (compare(v1.getvKey(), v2.getvKey()) <= 0) {
            this.a = v1;
            this.b = v2;
        } else {
            this.a = v2;
            this.b = v1;
        }
    }

    public Vertex getV1() { return a; }
    public Vertex getV2() { return b; }

    public String toId() {
        return a.getId() + "<->" + b.getId();
    }

    private static int compare(VertexKey k1, VertexKey k2) {
        List<Coordinates> l1 = k1.getSortedCoords();
        List<Coordinates> l2 = k2.getSortedCoords();

        for (int i = 0; i < 3; i++) {
            int r = Integer.compare(l1.get(i).getRow(), l2.get(i).getRow());
            if (r != 0) return r;
            int c = Integer.compare(l1.get(i).getCol(), l2.get(i).getCol());
            if (c != 0) return c;
        }
        return 0;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof PathKey other)) return false;
        return a.getvKey().equals(other.a.getvKey()) && b.getvKey().equals(other.b.getvKey());
    }

    @Override
    public int hashCode() {
        return Objects.hash(a.getvKey(), b.getvKey());
    }
}
