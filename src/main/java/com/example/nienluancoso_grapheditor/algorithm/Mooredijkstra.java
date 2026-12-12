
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

        if (distances.get(target) == INF) {
            return new DijkstraResult(distances, previous, List.of(), INF);
        }

        List<Vertex> shortestPath = findPathFrom(source, target, previous);
        return new DijkstraResult(distances, previous, shortestPath, distances.get(target));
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
            else if (distance == minDistance && minVertex != null && v.getLabel().compareTo(
                    minVertex.getLabel()) < 0) {
                minVertex = v;
            }
        }

        return minVertex;
    }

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

    private Edge findEdge(Graph graph, Vertex u, Vertex v) {
        for (Edge edge : graph.getEdgeList()) {
            boolean forward = edge.getVertex1() == u && edge.getVertex2() == v;
            boolean backward = edge.getVertex1() == v && edge.getVertex2() == u;
            if (forward || backward) {
                return edge;
            }
        }
        throw new IllegalArgumentException("Edge not found between " + u.getLabel() + " and " + v.getLabel());
    }

    private List<Vertex> findPathFrom(Vertex source, Vertex target, Map<Vertex, Vertex> previous) {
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


    private DijkstraStep createStep(
            int lineNumber,
            String description,
            Vertex currentVertex,
            Vertex currentNeighbor,
            Edge currentEdge,
            Map<Vertex, Integer> distances,
            Map<Vertex, Vertex> previous,
            Set<Vertex> settled,
            List<Vertex> shortestPath
    ) {
        return new DijkstraStep(
                lineNumber,
                description,
                currentVertex,
                currentNeighbor,
                currentEdge,
                distances,
                previous,
                settled,
                shortestPath
        );
    }


     public List<DijkstraStep> executeWithSteps(Graph graph, Vertex source, Vertex target) {
        if (graph == null || source == null || target == null
                || !graph.getVertexList().contains(source)
                || !graph.getVertexList().contains(target)) {
            throw new IllegalArgumentException(
                    "Invalid graph, source or target."
            );
        }
        List<DijkstraStep> steps = new ArrayList<>();
        Map<Vertex, Integer> distances = new HashMap<>();
        Map<Vertex, Vertex> previous = new HashMap<>();
        Set<Vertex> settled = new HashSet<>();
        List<Vertex> shortestPath = new ArrayList<>();

        // Line 1: Initialize distances and previous
        for (Vertex v : graph.getVertexList()) {
            distances.put(v, INF);
            previous.put(v, null);
        }

        steps.add(createStep(1, "Initialize all distances to infinity and previous to null.",
                null, null, null,
                distances, previous, settled, shortestPath
        ));

        // Line 2: Set source distance
        distances.put(source, 0);
        steps.add(createStep(2, "Set distance of " + source.getLabel() + " to 0.",
                source, null, null,
                distances, previous, settled, shortestPath
        ));

        // Line 3: Initialize settled set
        steps.add(createStep(3,"Initialize the settled set as empty.",
                null, null, null,
                distances, previous, settled, shortestPath
        ));

        // Main loop
        while (true) {
             Vertex u = findMinUnmarkedVertex(graph, distances, settled);
            // Line 4: Check loop condition
            steps.add(createStep(4, u == null ? "No unsettled reachable vertex remains.": "An unsettled reachable vertex remains.",
                    null, null, null,
                    distances, previous, settled, shortestPath
            ));

            if (u == null) {
                break;
            }

            // Line 5: Select minimum-distance vertex
            steps.add(createStep(5,"Select vertex " + u.getLabel()
                            + " with minimum distance "
                            + distances.get(u) + ".",
                    u, null, null,
                    distances, previous, settled, shortestPath
            ));

            // Line 6: Mark vertex as settled
            settled.add(u);
            steps.add(createStep(
                    6,
                    "Mark vertex " + u.getLabel() + " as settled.",
                    u, null, null,
                    distances, previous, settled, shortestPath
            ));
            // Examine neighbors in graph vertex-list order
            for (Vertex v : graph.getVertexList()) {
                if (settled.contains(v)) {
                    continue;
                }
                if (!graph.isAdjacent(u, v)) {
                    continue;
                }
                Edge edge = findEdge(graph, u, v);

                // Line 7: Examine neighbor
                steps.add(createStep(7, "Examine neighbor " + v.getLabel() + " of vertex " + u.getLabel() + ".",
                        u, v, edge,
                        distances, previous, settled, shortestPath
                ));

                // Line 8: Calculate alternative distance
                long alternative = (long) distances.get(u) + edge.getWeight();
                if (alternative >= INF) {
                    throw new ArithmeticException( "Shortest-path distance exceeds supported range.");
                }

                steps.add(createStep(8, "Calculate alternative distance: " + distances.get(u) + " + " + edge.getWeight() + " = " + alternative + ".",
                        u, v, edge,
                        distances, previous, settled, shortestPath
                ));

                // Line 9: Compare alternative with current distance
                boolean shouldUpdate = alternative < distances.get(v);

                 steps.add(createStep(9, shouldUpdate ? "A shorter path to " + v.getLabel() + " was found." : "No shorter path to " + v.getLabel() + " was found.",
                        u, v, edge,
                        distances, previous, settled, shortestPath
                ));

                if (shouldUpdate) {
                    int oldDistance = distances.get(v);
                    distances.put(v, (int) alternative);
                    previous.put(v, u);
                    // Line 10: Relax edge
                    steps.add(createStep(
                            10, "Update distance of " + v.getLabel()+ " from " + (oldDistance == INF ? "∞" : oldDistance)
                                    + " to " + alternative + "; previous = " + u.getLabel() + ".",
                            u, v, edge,
                            distances, previous, settled, shortestPath
                    ));
                }
            }
        }

        // Line 11: Reconstruct shortest path
        if (distances.get(target) != INF) {
            shortestPath.addAll(findPathFrom(source, target, previous));
        }
        steps.add(createStep(11, shortestPath.isEmpty()
                        ? "Target " + target.getLabel() + " is unreachable." : "Reconstruct the shortest path from " + source.getLabel() + " to " + target.getLabel() + ".",
                null, null, null,
                distances, previous, settled, shortestPath
        ));

        // Line 12: Return result
        steps.add(createStep(
                12, shortestPath.isEmpty() ? "Algorithm completed. No path found." : "Algorithm completed. Total distance = " + distances.get(target) + ".",
                null, null, null,
                distances, previous, settled, shortestPath
        ));
        return List.copyOf(steps);
    }

}
