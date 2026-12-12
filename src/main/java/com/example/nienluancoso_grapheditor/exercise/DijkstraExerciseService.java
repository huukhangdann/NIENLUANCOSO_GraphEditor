package com.example.nienluancoso_grapheditor.exercise;

import com.example.nienluancoso_grapheditor.algorithm.DijkstraStep;
import com.example.nienluancoso_grapheditor.algorithm.Mooredijkstra;
import com.example.nienluancoso_grapheditor.model.Graph;
import com.example.nienluancoso_grapheditor.model.Vertex;

import java.util.*;

public class DijkstraExerciseService {
    public List<Map<Vertex, String>> generateAnswer(Graph graph, Vertex source) {
        List<DijkstraStep> steps = new Mooredijkstra().executeWithSteps(graph, source, source);
        List<Map<Vertex, String>> answer = new ArrayList<>();
        int maxRows = graph.getVertexList().size();
        for (DijkstraStep step : steps) {
            if (step.getLineNumber() != 4 || answer.size() >= maxRows) continue;
            Map<Vertex, String> row = new LinkedHashMap<>();

            for (Vertex vertex : graph.getVertexList()) {
                int distance = step.getDistances().get(vertex);
                Vertex previous = step.getPrevious().get(vertex);
                String pi = distance == Integer.MAX_VALUE ? "oo" : String.valueOf(distance);
                String p = previous == null ? "-" : previous.getLabel();
                String mark = step.getSettledVertices().contains(vertex) ? "*" : "";
                row.put(vertex, mark + pi + "/" + p);
            }
            answer.add(row);
        }

        while (answer.size() < maxRows) {
            answer.add(new LinkedHashMap<>());
        }

        return answer;
    }
}
