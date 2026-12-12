package com.example.nienluancoso_grapheditor.exercise;

import com.example.nienluancoso_grapheditor.algorithm.DijkstraStep;
import com.example.nienluancoso_grapheditor.algorithm.Mooredijkstra;
import com.example.nienluancoso_grapheditor.model.Graph;
import com.example.nienluancoso_grapheditor.model.Vertex;

import java.util.*;

public class DijkstraExerciseService {
    public List<Map<Vertex, String>> generateAnswer(Graph graph, Vertex source) {
        List<DijkstraStep> steps = new Mooredijkstra().executeWithSteps(graph, source, source);
        List<DijkstraStep> snapshots = steps.stream().filter(step -> step.getLineNumber() == 4).toList();
        List<Map<Vertex, String>> answers = new ArrayList<>();
        int maxRows = graph.getVertexList().size();
        DijkstraStep previous = snapshots.getFirst();
        Map<Vertex, String> initialRow = new LinkedHashMap<>();
        for (Vertex vertex : graph.getVertexList()) {
            int distance = previous.getDistances().get(vertex);
            initialRow.put(vertex, distance == Integer.MAX_VALUE ? "oo" : String.valueOf(distance));
        }
        answers.add(initialRow);
        for (int i = 1; i < snapshots.size() && answers.size() < maxRows; i++) {
            DijkstraStep current = snapshots.get(i);
            Map<Vertex, String> row = new LinkedHashMap<>();
            for (Vertex vertex : graph.getVertexList()) {
                boolean newlySettled = current.getSettledVertices().contains(vertex) && !previous.getSettledVertices().contains(vertex);
                if (newlySettled) {
                    row.put(vertex, "*");
                    continue;
                }
                int oldDistance = previous.getDistances().get(vertex);
                int newDistance = current.getDistances().get(vertex);

                if (newDistance < oldDistance) {
                    Vertex parent = current.getPrevious().get(vertex);
                    row.put(vertex, newDistance + "/" + parent.getLabel());
                }
            }
            answers.add(row);
            previous = current;
        }
        while (answers.size() < maxRows) {
            answers.add(new LinkedHashMap<>());
        }
        return answers;
    }
}
