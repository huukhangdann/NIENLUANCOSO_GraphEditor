package com.example.nienluancoso_grapheditor.persistence;

import com.example.nienluancoso_grapheditor.model.Edge;
import com.example.nienluancoso_grapheditor.model.Graph;
import com.example.nienluancoso_grapheditor.model.Vertex;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonParseException;
import java.util.HashSet;
import java.util.Set;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

public class GraphJsonService {
    private final Gson gson = new GsonBuilder().setPrettyPrinting().create();
    public GraphData toGraphData(Graph graph) {
        if (graph == null) {
            throw new IllegalArgumentException(
                    "Graph must not be null."
            );
        }
        GraphData data = new GraphData();
        for (Vertex vertex : graph.getVertexList()) {
            GraphData.VertexData vertexData =
                    new GraphData.VertexData(vertex.getId(), vertex.getLabel(), vertex.getX(), vertex.getY());
            data.getVertices().add(vertexData);
        }

        for (Edge edge : graph.getEdgeList()) {
            GraphData.EdgeData edgeData = new GraphData.EdgeData(edge.getVertex1().getId(), edge.getVertex2().getId(), edge.getWeight());
            data.getEdges().add(edgeData);
        }
        return data;
    }

    public void exportToJson(Graph graph, Path path) throws IOException {
        GraphData data = toGraphData(graph);
        String json = gson.toJson(data);
        Files.writeString(path, json, StandardCharsets.UTF_8);
    }

    public GraphData importFromJson(Path path) throws IOException {
        String json = Files.readString(path, StandardCharsets.UTF_8);
        GraphData data = gson.fromJson(json, GraphData.class);
        validateGraphData(data);
        return data;
    }

    private void validateGraphData(GraphData data) {
        if (data == null) {
            throw new IllegalArgumentException(
                    "JSON does not contain graph data."
            );
        }
        if (data.getVersion() != 1) {
            throw new IllegalArgumentException(
                    "Unsupported graph file version."
            );
        }
        if (data.getVertices() == null || data.getEdges() == null) {
            throw new IllegalArgumentException(
                    "Missing vertices or edges."
            );
        }
        Set<Integer> vertexIds = new HashSet<>();
        Set<String> labels = new HashSet<>();

        for (GraphData.VertexData vertex : data.getVertices()) {
            if (vertex == null
                    || vertex.getId() <= 0
                    || vertex.getId() == Integer.MAX_VALUE) {
                throw new IllegalArgumentException(
                        "Invalid vertex ID."
                );
            }
            if (!vertexIds.add(vertex.getId())) {
                throw new IllegalArgumentException(
                        "Duplicate vertex ID."
                );
            }
            String label = vertex.getLabel();
            if (label == null || !label.matches("[A-Z]{1,3}")) {
                throw new IllegalArgumentException(
                        "Invalid vertex label."
                );
            }
            if (!labels.add(label)) {
                throw new IllegalArgumentException(
                        "Duplicate vertex label."
                );
            }
            if (!Double.isFinite(vertex.getX())
                    || !Double.isFinite(vertex.getY())) {
                throw new IllegalArgumentException(
                        "Invalid vertex coordinates."
                );
            }
        }
        Set<String> edgeKeys = new HashSet<>();
        for (GraphData.EdgeData edge : data.getEdges()) {
            if (edge == null) {
                throw new IllegalArgumentException(
                        "Invalid edge data."
                );
            }
            int sourceId = edge.getSourceId();
            int targetId = edge.getTargetId();
            if (!vertexIds.contains(sourceId)
                    || !vertexIds.contains(targetId)) {
                throw new IllegalArgumentException(
                        "Edge references a missing vertex."
                );
            }
            if (sourceId == targetId) {
                throw new IllegalArgumentException(
                        "Self-loop edges are not supported."
                );
            }
            if (edge.getWeight() < 0 || edge.getWeight() > 1000) {
                throw new IllegalArgumentException(
                        "Edge weight must be between 0 and 1000."
                );
            }

            int a = Math.min(sourceId, targetId);
            int b = Math.max(sourceId, targetId);

            String key = a + ":" + b;

            if (!edgeKeys.add(key)) {
                throw new IllegalArgumentException(
                        "Duplicate edge detected."
                );
            }
        }
    }
}
