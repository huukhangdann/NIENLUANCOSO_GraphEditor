
package com.example.nienluancoso_grapheditor.algorithm;

import com.example.nienluancoso_grapheditor.model.Edge;
import com.example.nienluancoso_grapheditor.model.Graph;
import com.example.nienluancoso_grapheditor.model.Vertex;

import java.util.*;

public class Mooredijkstra {
    private static final int INF = Integer.MAX_VALUE;
    public DijkstraResult execute(Graph graph, Vertex source, Vertex target) {
        if (graph == null || source == null || target == null) {
            throw new IllegalArgumentException(
                    "Graph, source and target must not be null."
            );
        }

        Map<Vertex, Integer> distances = new HashMap<>();
        Map<Vertex, Vertex> previous = new HashMap<>();
        Set<Vertex> marked = new HashSet<>();
        for (Vertex v : graph.getVertexList()) {
            distances.put(v, INF);
            previous.put(v, null);
        }

        distances.put(source, 0);

        while (true) {
            Vertex u = findMinUnmarkedVertex(graph, distances, marked);
            if (u == null) {
                break;
            }
            marked.add(u);

            for (Vertex v : graph.getVertexList()) {
                if (marked.contains(v)) {
                    continue;
                }
                if (!graph.isAdjacent(u, v)) {
                    continue;
                }
                int weight = getWeight(graph, u, v);
                long newDistance = (long) distances.get(u) + weight;
                if (newDistance >= INF) {
                    throw new ArithmeticException(
                            "Shortest-path distance exceeds supported range."
                    );
                }
                if (newDistance < distances.get(v)) {
                    distances.put(v, (int) newDistance);
                    previous.put(v, u);
                }
            }
        }

        // 5. Check whether target is reachable
        if (distances.get(target) == INF) {
            return new DijkstraResult(
                    distances,
                    previous,
                    List.of(),
                    INF
            );
        }

        // 6. Reconstruct the shortest path
        List<Vertex> shortestPath = reconstructPath(
                source, target, previous
        );

        return new DijkstraResult(
                distances,
                previous,
                shortestPath,
                distances.get(target)
        );
    }

    private Vertex findMinUnmarkedVertex(Graph graph, Map<Vertex, Integer> distances, Set<Vertex> marked) {
        Vertex minVertex = null;
        int minDistance = INF;
        for (Vertex v : graph.getVertexList()) {
            if (marked.contains(v)) {
                continue;
            }
            int distance = distances.get(v);
            if (distance < minDistance) {
                minDistance = distance;
                minVertex = v;
            }
            else if (distance == minDistance
                    && minVertex != null
                    && v.getLabel().compareTo(
                    minVertex.getLabel()) < 0) {
                minVertex = v;
            }
        }

        return minVertex;
    }

    // Get edge weight in an undirected graph
    private int getWeight(Graph graph, Vertex u, Vertex v) {
        for (Edge edge : graph.getEdgeList()) {
            boolean forward = edge.getVertex1() == u && edge.getVertex2() == v;
            boolean backward = edge.getVertex1() == v && edge.getVertex2() == u;
            if (forward || backward) {
                return edge.getWeight();
            }
        }
        throw new IllegalArgumentException(
                "Edge not found between "
                        + u.getLabel() + " and " + v.getLabel()
        );
    }

    private List<Vertex> reconstructPath(Vertex source, Vertex target, Map<Vertex, Vertex> previous) {
        List<Vertex> path = new ArrayList<>();
        Vertex current = target;
        while (current != null) {
            path.add(current);
            if (current == source) {
                break;
            }
            current = previous.get(current);
        }
        Collections.reverse(path);
        if (path.isEmpty() || path.getFirst() != source) {
            return List.of();
        }
        return path;
    }
}
