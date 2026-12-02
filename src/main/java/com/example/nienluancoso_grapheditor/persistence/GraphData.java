package com.example.nienluancoso_grapheditor.persistence;

import java.util.ArrayList;
import java.util.List;

public class GraphData {
    private int version = 1;
    private List<VertexData> vertices = new ArrayList<>();
    private List<EdgeData> edges = new ArrayList<>();
    public int getVersion() {
        return version;
    }
    public List<VertexData> getVertices() {
        return vertices;
    }
    public List<EdgeData> getEdges() {
        return edges;
    }
    public static class VertexData {
        private int id;
        private String label;
        private double x;
        private double y;
        public VertexData(int id, String label, double x, double y) {
            this.id = id;
            this.label = label;
            this.x = x;
            this.y = y;
        }
        public int getId() {
            return id;
        }
        public String getLabel() {
            return label;
        }
        public double getX() {
            return x;
        }
        public double getY() {
            return y;
        }
    }
    public static class EdgeData {
        private int sourceId;
        private int targetId;
        private int weight;

        public EdgeData(int sourceId, int targetId, int weight) {
            this.sourceId = sourceId;
            this.targetId = targetId;
            this.weight = weight;
        }

        public int getSourceId() {
            return sourceId;
        }

        public int getTargetId() {
            return targetId;
        }

        public int getWeight() {
            return weight;
        }
    }
}