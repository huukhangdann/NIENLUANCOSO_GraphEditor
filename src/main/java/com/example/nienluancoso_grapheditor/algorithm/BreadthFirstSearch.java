
package com.example.nienluancoso_grapheditor.algorithm;

import com.example.nienluancoso_grapheditor.model.Graph;
import com.example.nienluancoso_grapheditor.model.Vertex;

import java.util.*;

public class BreadthFirstSearch {

    public List<Vertex> execute(Graph graph, Vertex start) {
        if (graph == null || start == null
                || !graph.getVertexList().contains(start)) {
            throw new IllegalArgumentException(
                    "Invalid graph or starting vertex."
            );
        }

        List<Vertex> result = new ArrayList<>();
        Set<Vertex> visited = new HashSet<>();
        Queue<Vertex> queue = new ArrayDeque<>();

        visited.add(start);
        queue.offer(start);

        while (!queue.isEmpty()) {
            Vertex u = queue.poll();
            result.add(u);

            List<Vertex> neighbors = new ArrayList<>();

            for (Vertex v : graph.getVertexList()) {
                if (graph.isAdjacent(u, v)) {
                    neighbors.add(v);
                }
            }

            neighbors.sort(
                    Comparator.comparing(Vertex::getLabel)
            );

            for (Vertex v : neighbors) {
                if (visited.add(v)) {
                    queue.offer(v);
                }
            }
        }

        return result;
    }

    public List<AlgorithmStep> executeWithSteps(Graph graph, Vertex start, List<Vertex> resultList) {
        return null;
    }
}
