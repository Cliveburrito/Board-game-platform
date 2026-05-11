package org.example.games.catan.core.models;

import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.stream.Stream;

public class VertexKey {

    private final List<Coordinates> sortedCoords;


    public VertexKey(Coordinates c1, Coordinates c2, Coordinates c3) {
        // Sort them immediately so the ID is always consistent
        this.sortedCoords = Stream.of(c1, c2, c3)
                .sorted(Comparator.comparingInt(Coordinates::getRow)
                        .thenComparingInt(Coordinates::getCol))
                .toList();
    }

    public List<Coordinates> getSortedCoords() {
        return sortedCoords;
    }

    public String toId() {
        return sortedCoords.stream()
                .map(Coordinates::toIdSegment)
                .reduce((left, right) -> left + "|" + right)
                .orElse("");
    }

    @Override
    public boolean equals(Object o) {
        // 1. Basic checks: same memory address or null/wrong class
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;

        VertexKey vertexKey = (VertexKey) o;

        // 2. Compare the sorted lists.
        // Java's List.equals() checks if both lists have the same size
        // and the same elements in the exact same order.
        return Objects.equals(this.sortedCoords, vertexKey.sortedCoords);
    }

    @Override
    public int hashCode() {
        // Objects.hash calculates a combined hash based on every
        // element in the list in order.
        return Objects.hash(sortedCoords);
    }
}
