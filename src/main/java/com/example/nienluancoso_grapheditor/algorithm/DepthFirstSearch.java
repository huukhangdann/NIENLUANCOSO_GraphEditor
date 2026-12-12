package com.example.nienluancoso_grapheditor.algorithm;

import com.example.nienluancoso_grapheditor.model.Edge;
import com.example.nienluancoso_grapheditor.model.Graph;
import com.example.nienluancoso_grapheditor.model.Vertex;

import java.util.*;

import static com.example.nienluancoso_grapheditor.algorithm.AlgorithmStep.getAlgorithmStep;

public class DepthFirstSearch {

    // Normal run
    public List<Vertex> execute(Graph graph, Vertex start){
        Set<Vertex> visitedVertex = new HashSet<>();
        List<Vertex> resultList = new ArrayList<>();
        Stack<Vertex> S = new Stack<>();
        S.push(start);
        List<Vertex> sortedVertices = new ArrayList<>(graph.getVertexList());
        sortedVertices.sort((v2, v1) ->
                v1.getLabel().compareTo(v2.getLabel()));
        while(!S.isEmpty()){
            Vertex u = S.pop();
            if(visitedVertex.contains(u)) continue;
            visitedVertex.add(u);
            resultList.add(u);
            for(Vertex v : sortedVertices){
                if(graph.isAdjacent(u, v) && !visitedVertex.contains(v)){
                    S.add(v);
                }
            }
        }
        return resultList;
    }


    // Step-by-step run

    public List<AlgorithmStep> executeWithSteps(Graph graph, Vertex start, List<Vertex> resultList) {
        if (graph == null || start == null || !graph.getVertexList().contains(start)) {
            throw new IllegalArgumentException("Invalid graph or starting vertex.");
        }

        List<AlgorithmStep> steps = new ArrayList<>();

        Set<Vertex> visitedVertex = new HashSet<>();
        Stack<Vertex> stack = new Stack<>();

        Vertex currentVertex = null;
        Vertex currentNeighbor = null;
        Edge currentEdge = null;
        List<Vertex> sortedNeighbors = new ArrayList<>();

        // 1: Initialize visited set and stack
        steps.add(createStep(1, "Initialize an empty visited set and stack",
                currentVertex, currentNeighbor, currentEdge, resultList, stack, sortedNeighbors));

        stack.push(start);

        // 2: Push starting vertex
        steps.add(createStep(2, "Push starting vertex " + start.getLabel() + " onto the stack",
                currentVertex, currentNeighbor, currentEdge, resultList, stack, sortedNeighbors));

        // 3: Check stack
        while (true) {
            boolean hasElement = !stack.isEmpty();
            steps.add(createStep(3, hasElement ? "Stack is not empty. Continue traversal." : "Stack is empty. Exit the loop.",
                    currentVertex, currentNeighbor, currentEdge, resultList, stack, sortedNeighbors));

            if (!hasElement) {
                break;
            }

            // 4: Pop vertex u
            Vertex u = stack.pop();
            currentVertex = u;
            sortedNeighbors.clear();
            steps.add(createStep(4, "Pop vertex " + u.getLabel() + " from the stack",
                    currentVertex, currentNeighbor, currentEdge, resultList, stack, sortedNeighbors));

            // 5: Check whether u has been visited
            boolean isVisited = visitedVertex.contains(u);
            steps.add(createStep(5, isVisited ? "Vertex " + u.getLabel() + " has already been visited" : "Vertex " + u.getLabel() + " has not been visited",
                    currentVertex, currentNeighbor, currentEdge, resultList, stack, sortedNeighbors));

            // 6: Skip visited vertex
            if (isVisited) {
                steps.add(createStep(6, "Skip vertex " + u.getLabel(),
                        currentVertex, currentNeighbor, currentEdge, resultList, stack, sortedNeighbors));
                continue;
            }

            // 7: Mark visited and add to result
            visitedVertex.add(u);
            resultList.add(u);
            steps.add(createStep(7, "Mark vertex " + u.getLabel() + " as visited and add it to the result",
                    currentVertex, currentNeighbor, currentEdge, resultList, stack, sortedNeighbors));

            // 8: Sort adjacent vertices
            sortedNeighbors.clear();
            for (Vertex v : graph.getVertexList()) {
                if (graph.isAdjacent(u, v)) {
                    sortedNeighbors.add(v);
                }
            }
            sortedNeighbors.sort(Comparator.comparing(Vertex::getLabel));
            steps.add(createStep(8, "Sort adjacent vertices of " + u.getLabel() + " in ascending order",
                    currentVertex, currentNeighbor, currentEdge, resultList, stack, sortedNeighbors));

            // 9: Iterate neighbors in reverse order
            for (int i = sortedNeighbors.size() - 1; i >= 0; i--) {
                Vertex v = sortedNeighbors.get(i);
                currentNeighbor = v;
                currentEdge = getEdge(graph, u, v);
                steps.add(createStep(9, "Examine adjacent vertex " + v.getLabel(),
                        currentVertex, currentNeighbor, currentEdge, resultList, stack, sortedNeighbors));

                // 10: Check whether v has been visited
                boolean neighborVisited = visitedVertex.contains(v);
                steps.add(createStep(10, neighborVisited ? "Vertex " + v.getLabel() + " has already been visited" : "Vertex " + v.getLabel() + " has not been visited",
                        currentVertex, currentNeighbor, currentEdge, resultList, stack, sortedNeighbors));

                // 11: Push unvisited neighbor
                if (!neighborVisited) {
                    stack.push(v);
                    steps.add(createStep(11, "Push vertex " + v.getLabel() + " onto the stack",
                            currentVertex, currentNeighbor, currentEdge, resultList, stack, sortedNeighbors));
                }
            }

            currentNeighbor = null;
            currentEdge = null;
            sortedNeighbors.clear();
        }

        // 12: Finish DFS
        steps.add(createStep(12, "DFS traversal completed",
                currentVertex, currentNeighbor, currentEdge, resultList, stack, sortedNeighbors));

        return List.copyOf(steps);
    }


    private AlgorithmStep createStep(
            int lineNumber,
            String description,
            Vertex currentVertex,
            Vertex currentNeighbor,
            Edge currentEdge,
            List<Vertex> resultList,
            Stack<Vertex> stack,
            List<Vertex> sortedNeighbors
    ) {
        return getAlgorithmStep(lineNumber, description, currentVertex, currentNeighbor, currentEdge, resultList, stack, sortedNeighbors);
    }

    private Edge getEdge(Graph graph, Vertex u, Vertex v) {
        for (Edge edge : graph.getEdgeList()) {
            if ((edge.getVertex1() == u && edge.getVertex2() == v)
                    || (edge.getVertex1() == v && edge.getVertex2() == u)) {
                return edge;
            }
        }
        return null;
    }

    public void printSteps(List<AlgorithmStep> steps) {
        for (int i = 0; i < steps.size(); i++) {
            AlgorithmStep step = steps.get(i);

            System.out.println("========== STEP " + (i + 1) + " ==========");
            System.out.println("Pseudocode line: " + step.getLineNumber());
            System.out.println("Description: " + step.getDescription());

            System.out.println("Current vertex: " + step.getCurrentVertex());
            System.out.println("Current neighbor: " + step.getCurrentNeighbor());
            System.out.println("Current edge: " + step.getCurrentEdge());

            System.out.println("Visited: " + step.getVisitedVertices());
            System.out.println("Stack (Top -> Bottom): " + step.getStack());
            System.out.println("Result: " + step.getResult());
            System.out.println("Sorted neighbors: " + step.getSortedNeighbors());

            System.out.println();
        }
    }
}
