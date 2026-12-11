
package com.example.nienluancoso_grapheditor.algorithm;

import com.example.nienluancoso_grapheditor.model.Edge;
import com.example.nienluancoso_grapheditor.model.Vertex;

import java.util.*;

public class DijkstraStep {
    private final int lineNumber;
    private final String description;
    private final Vertex currentVertex;
    private final Vertex currentNeighbor;
    private final Edge currentEdge;
    private final Map<Vertex, Integer> distances;
    private final Map<Vertex, Vertex> previous;
    private final Set<Vertex> settledVertices;
    private final List<Vertex> shortestPath;

    public DijkstraStep(
            int lineNumber,
            String description,
            Vertex currentVertex,
            Vertex currentNeighbor,
            Edge currentEdge,
            Map<Vertex, Integer> distances,
            Map<Vertex, Vertex> previous,
            Set<Vertex> settledVertices,
            List<Vertex> shortestPath
    ) {
        this.lineNumber = lineNumber;
        this.description =
                Objects.requireNonNullElse(description, "");
        this.currentVertex = currentVertex;
        this.currentNeighbor = currentNeighbor;
        this.currentEdge = currentEdge;
        // Create independent snapshots
        this.distances = Collections.unmodifiableMap(
                new HashMap<>(distances)
        );
        this.previous = Collections.unmodifiableMap(
                new HashMap<>(previous)
        );
        this.settledVertices = Collections.unmodifiableSet(
                new HashSet<>(settledVertices)
        );
        this.shortestPath = List.copyOf(shortestPath);
    }

    public int getLineNumber() {
        return lineNumber;
    }

    public String getDescription() {
        return description;
    }

    public Vertex getCurrentVertex() {
        return currentVertex;
    }

    public Vertex getCurrentNeighbor() {
        return currentNeighbor;
    }

    public Edge getCurrentEdge() {
        return currentEdge;
    }

    public Map<Vertex, Integer> getDistances() {
        return distances;
    }

    public Map<Vertex, Vertex> getPrevious() {
        return previous;
    }

    public Set<Vertex> getSettledVertices() {
        return settledVertices;
    }

    public List<Vertex> getShortestPath() {
        return shortestPath;
    }
}
