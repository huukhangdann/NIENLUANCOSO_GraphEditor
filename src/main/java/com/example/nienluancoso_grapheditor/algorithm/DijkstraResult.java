
package com.example.nienluancoso_grapheditor.algorithm;

import com.example.nienluancoso_grapheditor.model.Vertex;

import java.util.*;

public class DijkstraResult {

    private final Map<Vertex, Integer> distances;
    private final Map<Vertex, Vertex> previous;
    private final List<Vertex> shortestPath;
    private final int totalDistance;

    public DijkstraResult(Map<Vertex, Integer> distances, Map<Vertex, Vertex> previous, List<Vertex> shortestPath,int totalDistance) {
        this.distances = Collections.unmodifiableMap(new HashMap<>(distances));
        this.previous = Collections.unmodifiableMap(new HashMap<>(previous));
        this.shortestPath = List.copyOf(shortestPath);
        this.totalDistance = totalDistance;
    }

    public Map<Vertex, Integer> getDistances() {
        return distances;
    }

    public Map<Vertex, Vertex> getPrevious() {
        return previous;
    }

    public List<Vertex> getShortestPath() {
        return shortestPath;
    }

    public int getTotalDistance() {
        return totalDistance;
    }

    public boolean isReachable() {
        return !shortestPath.isEmpty();
    }
}
