
package com.example.nienluancoso_grapheditor.persistence;

import com.example.nienluancoso_grapheditor.model.Edge;
import com.example.nienluancoso_grapheditor.model.Graph;
import com.example.nienluancoso_grapheditor.model.Vertex;

import java.util.*;

public class GraphTextService {
    private static final int MAX_VERTICES = 200;

    public GraphData parse(String text, double canvasWidth, double canvasHeight) {
        if (text == null || text.isBlank()) {
            throw new IllegalArgumentException(
                    "Graph text is empty."
            );
        }
        List<String> lines = text.lines().map(String::trim).filter(line -> !line.isEmpty()).toList();
        String[] header = lines.getFirst().split("\\s+");
        if (header.length != 2) {
            throw new IllegalArgumentException("First line must contain n and m.");
        }
        int n = parseInteger(header[0], 1);
        int m = parseInteger(header[1], 1);
        if (n < 0 || n > MAX_VERTICES || m < 0) {
            throw new IllegalArgumentException(
                    "Invalid number of vertices or edges."
            );
        }
        long maxEdges = (long) n * (n - 1) / 2;
        if (m > maxEdges) {
            throw new IllegalArgumentException(
                    "Too many edges."
            );
        }
        if (lines.size() != m + 1) {
            throw new IllegalArgumentException(
                    "Expected " + m + " edge lines, found "
                            + (lines.size() - 1) + "."
            );
        }
        GraphData data = new GraphData();
        double width = Math.max(canvasWidth, 400);
        double height = Math.max(canvasHeight, 300);
        double centerX = width / 2;
        double centerY = height / 2;
        double radius = Math.max(0,Math.min(width, height) / 2 - 60);
        for (int i = 1; i <= n; i++) {
            double angle = -Math.PI / 2 + 2 * Math.PI * (i - 1) / n;
            double x = centerX + radius * Math.cos(angle);
            double y = centerY + radius * Math.sin(angle);
            data.getVertices().add(new GraphData.VertexData(i, generateLabel(i), x, y));
        }
        Set<String> edgeKeys = new HashSet<>();
        for (int i = 1; i < lines.size(); i++) {
            String[] parts = lines.get(i).split("\\s+");
            if (parts.length != 2 && parts.length != 3) {
                throw new IllegalArgumentException(
                        "Invalid edge at line " + (i + 1)
                );
            }
            int u = parseInteger(parts[0], i + 1);
            int v = parseInteger(parts[1], i + 1);
            int weight = parts.length == 3 ? parseInteger(parts[2], i + 1) : 1;
            if (u < 1 || u > n || v < 1 || v > n) {
                throw new IllegalArgumentException(
                        "Vertex out of range at line " + (i + 1)
                );
            }
            if (u == v) {
                throw new IllegalArgumentException(
                        "Self-loop at line " + (i + 1)
                );
            }
            if (weight < 0 || weight > 1000) {
                throw new IllegalArgumentException(
                        "Invalid weight at line " + (i + 1)
                );
            }
            int a = Math.min(u, v);
            int b = Math.max(u, v);
            String key = a + ":" + b;
            if (!edgeKeys.add(key)) {
                throw new IllegalArgumentException(
                        "Duplicate edge at line " + (i + 1)
                );
            }
            data.getEdges().add(
                    new GraphData.EdgeData(u, v, weight)
            );
        }
        return data;
    }

    public String toText(Graph graph) {
        List<Vertex> vertices = graph.getVertexList();
        List<Edge> edges = graph.getEdgeList();
        Map<Vertex, Integer> indices = new HashMap<>();
        for (int i = 0; i < vertices.size(); i++) {
            indices.put(vertices.get(i), i + 1);
        }
        StringBuilder builder = new StringBuilder();
        builder.append(vertices.size()).append(" ").append(edges.size()).append("\n");
        for (Edge edge : edges) {
            builder.append(indices.get(edge.getVertex1())).append(" ").append(indices.get(edge.getVertex2())).append(" ").append(edge.getWeight()).append("\n");
        }
        return builder.toString();
    }

    private int parseInteger(String text, int line) {
        try {
            return Integer.parseInt(text);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(
                    "Invalid integer at line " + line
            );
        }
    }

    private String generateLabel(int index) {
        StringBuilder label = new StringBuilder();
        while (index > 0) {
            index--;
            label.insert(0, (char) ('A' + index % 26));
            index /= 26;
        }
        return label.toString();
    }
}
