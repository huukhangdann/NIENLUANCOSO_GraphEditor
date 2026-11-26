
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

            neighbors.sort(Comparator.comparing(Vertex::getLabel));

            for (Vertex v : neighbors) {
                if (visited.add(v)) {
                    queue.offer(v);
                }
            }
        }

        return result;
    }

    private AlgorithmStep createStep(
            int lineNumber,
            String description,
            Vertex currentVertex,
            Vertex currentNeighbor,
            List<Vertex> resultList,
            Queue<Vertex> queue,
            Set<Vertex> visited,
            List<Vertex> sortedNeighbors
    ) {
        return new AlgorithmStep(
                lineNumber,
                description,
                currentVertex,
                currentNeighbor,
                null,
                new ArrayList<>(visited),
                new ArrayList<>(queue),
                resultList,
                sortedNeighbors
        );
    }


    public List<AlgorithmStep> executeWithSteps(
            Graph graph, Vertex start, List<Vertex> resultList) {

        if (graph == null || start == null
                || !graph.getVertexList().contains(start)) {
            throw new IllegalArgumentException(
                    "Invalid graph or starting vertex."
            );
        }

        List<AlgorithmStep> steps = new ArrayList<>();

        Set<Vertex> visited = new LinkedHashSet<>();
        Queue<Vertex> queue = new ArrayDeque<>();
        List<Vertex> sortedNeighbors = new ArrayList<>();

        Vertex currentVertex = null;
        Vertex currentNeighbor = null;

        // 1. Initialize visited and queue
        steps.add(createStep(
                1, "Initialize an empty visited set and queue.",
                currentVertex, currentNeighbor,
                resultList, queue, visited, sortedNeighbors
        ));

        // 2. Mark start as visited
        visited.add(start);
        steps.add(createStep(
                2, "Mark vertex " + start.getLabel() + " as visited.",
                currentVertex, currentNeighbor,
                resultList, queue, visited, sortedNeighbors
        ));

        // 3. Enqueue start
        queue.offer(start);
        steps.add(createStep(
                3, "Enqueue starting vertex " + start.getLabel() + ".",
                currentVertex, currentNeighbor,
                resultList, queue, visited, sortedNeighbors
        ));

        // 4. Check queue
        while (true) {
            boolean hasElement = !queue.isEmpty();

            steps.add(createStep(
                    4,
                    hasElement
                            ? "Queue is not empty. Continue traversal."
                            : "Queue is empty. End the loop.",
                    currentVertex, currentNeighbor,
                    resultList, queue, visited, sortedNeighbors
            ));

            if (!hasElement) {
                break;
            }

            // 5. Dequeue vertex u
            Vertex u = queue.poll();
            currentVertex = u;
            currentNeighbor = null;
            sortedNeighbors.clear();

            steps.add(createStep(
                    5, "Dequeue vertex " + u.getLabel() + ".",
                    currentVertex, currentNeighbor,
                    resultList, queue, visited, sortedNeighbors
            ));

            // 6. Add u to traversal result
            resultList.add(u);

            steps.add(createStep(
                    6, "Add vertex " + u.getLabel() + " to the traversal result.",
                    currentVertex, currentNeighbor,
                    resultList, queue, visited, sortedNeighbors
            ));

            // 7. Sort adjacent vertices
            sortedNeighbors.clear();

            for (Vertex v : graph.getVertexList()) {
                if (graph.isAdjacent(u, v)) {
                    sortedNeighbors.add(v);
                }
            }

            sortedNeighbors.sort(
                    Comparator.comparing(Vertex::getLabel)
            );

            steps.add(createStep(
                    7, "Sort the neighbors of " + u.getLabel()
                            + " in ascending label order.",
                    currentVertex, currentNeighbor,
                    resultList, queue, visited, sortedNeighbors
            ));

            // 8. Iterate through adjacent vertices
            for (Vertex v : sortedNeighbors) {
                currentNeighbor = v;

                steps.add(createStep(
                        8, "Examine neighbor " + v.getLabel() + ".",
                        currentVertex, currentNeighbor,
                        resultList, queue, visited, sortedNeighbors
                ));

                // 9. Check if neighbor is visited
                boolean isVisited = visited.contains(v);

                steps.add(createStep(
                        9,
                        isVisited
                                ? "Vertex " + v.getLabel()
                                  + " has already been visited."
                                : "Vertex " + v.getLabel()
                                  + " has not been visited yet.",
                        currentVertex, currentNeighbor,
                        resultList, queue, visited, sortedNeighbors
                ));

                if (!isVisited) {
                    // 10. Mark neighbor as visited
                    visited.add(v);

                    steps.add(createStep(
                            10, "Mark vertex " + v.getLabel() + " as visited.",
                            currentVertex, currentNeighbor,
                            resultList, queue, visited, sortedNeighbors
                    ));

                    // 11. Enqueue neighbor
                    queue.offer(v);

                    steps.add(createStep(
                            11, "Enqueue vertex " + v.getLabel() + ".",
                            currentVertex, currentNeighbor,
                            resultList, queue, visited, sortedNeighbors
                    ));
                }
            }

            currentNeighbor = null;
            sortedNeighbors.clear();
        }

        // 12. Return traversal result
        currentVertex = null;
        currentNeighbor = null;

        steps.add(createStep(
                12, "BFS traversal completed.",
                currentVertex, currentNeighbor,
                resultList, queue, visited, sortedNeighbors
        ));

        return List.copyOf(steps);
    }


}
