package com.example.nienluancoso_grapheditor.export;

import com.example.nienluancoso_grapheditor.algorithm.*;
import com.example.nienluancoso_grapheditor.model.Graph;
import com.example.nienluancoso_grapheditor.model.Vertex;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;
import java.util.stream.Collectors;

public class AlgorithmTraceExporter {
    public void export(Graph graph, String algorithm, Vertex source, Vertex target, Path output ) throws IOException {
        StringBuilder text = new StringBuilder();
        text.append("ALGORITHM EXECUTION TRACE\n");
        text.append("=========================\n");
        text.append("Algorithm: ").append(algorithm).append("\n");
        text.append("Source: ").append(source.getLabel()).append("\n");
        if ("Moore Dijkstra".equals(algorithm)) {
            if (target == null) {
                throw new IllegalArgumentException("Target is required.");
            }
            text.append("Target: ").append(target.getLabel()).append("\n");
        }
        text.append("\n");
        switch (algorithm) {
            case "DFS", "BFS" -> {
                List<Vertex> result = new ArrayList<>();
                List<AlgorithmStep> steps = "DFS".equals(algorithm)
                                ? new DepthFirstSearch().executeWithSteps(graph, source, result)
                                : new BreadthFirstSearch().executeWithSteps(graph, source, result);
                text.append("Total Steps: ").append(steps.size()).append("\n\n");
                for (int i = 0; i < steps.size(); i++) {
                    AlgorithmStep step = steps.get(i);
                    text.append("STEP ").append(i + 1).append(" | LINE ").append(step.getLineNumber()).append("\n");
                    text.append(step.getDescription()).append("\n");
                    text.append("Visited: ").append(labels(step.getVisitedVertices())).append("\n");
                    text.append("Frontier: ").append(labels(step.getStack())).append("\n");
                    text.append("Traversal: ").append(labels(step.getResult())).append("\n\n");
                }
                text.append("FINAL RESULT\n");
                text.append("Traversal Order: ").append(labels(result)).append("\n");
                text.append("Visited Count: ").append(result.size()).append("\n");
            }
            case "Moore Dijkstra" -> {
                List<DijkstraStep> steps =new Mooredijkstra().executeWithSteps(graph, source, target);
                text.append("Total Steps: ").append(steps.size()).append("\n\n");
                for (int i = 0; i < steps.size(); i++) {
                    DijkstraStep step = steps.get(i);
                    text.append("STEP ").append(i + 1).append(" | LINE ").append(step.getLineNumber()).append("\n");
                    text.append(step.getDescription()).append("\n");
                    text.append("Settled: ").append(labels(step.getSettledVertices().stream().sorted(Comparator.comparing(Vertex::getLabel)).toList())).append("\n\n");
                }
                DijkstraStep last = steps.getLast();
                text.append("FINAL RESULT\n");
                text.append("Shortest Path: ").append(labels(last.getShortestPath())).append("\n");
                int distance = last.getDistances().getOrDefault(target, Integer.MAX_VALUE);
                text.append("Total Distance: ").append(distance == Integer.MAX_VALUE ? "INF" : distance).append("\n\n");
                text.append("DISTANCE TABLE\n");
                text.append("Vertex\tDistance\tPrevious\n");
                last.getDistances().keySet().stream().sorted(Comparator.comparing(Vertex::getLabel)).forEach(v -> {
                    int d = last.getDistances().get(v);
                    Vertex prev = last.getPrevious().get(v);
                    text.append(v.getLabel()).append("\t").append(d == Integer.MAX_VALUE ? "INF" : d).append("\t").append(prev == null? "-" : prev.getLabel()).append("\n");
                });
            }
            default -> throw new IllegalArgumentException(
                    "Unsupported algorithm: " + algorithm);
        }
        Files.writeString(output, text.toString(),StandardCharsets.UTF_8);
    }

    private String labels(List<Vertex> vertices) {
        if (vertices.isEmpty()) return "-";

        return vertices.stream().map(Vertex::getLabel).collect(Collectors.joining(" -> "));
    }
}
