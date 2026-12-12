
package com.example.nienluancoso_grapheditor.exercise;
import java.util.*;

public class RandomGraphGenerator {
    private final Random random = new Random();
    public String generate(int n) {
        if (n < 4 || n > 8) throw new IllegalArgumentException("Vertex count must be between 4 and 8.");

        List<Integer> order = new ArrayList<>();
        for (int i = 1; i <= n; i++) order.add(i);
        Collections.shuffle(order, random);

        List<String> edges = new ArrayList<>();
        Set<String> used = new HashSet<>();

        // Create a spanning tree to ensure connectivity
        for (int i = 1; i < n; i++) {
            int u = order.get(i);
            int v = order.get(random.nextInt(i));
            addEdge(u, v, edges, used);
        }

        // Add a few extra edges
        int extra = random.nextInt(n - 1) + 1;
        int maxEdges = n * (n - 1) / 2;
        int targetEdges = Math.min(maxEdges, edges.size() + extra);

        while (edges.size() < targetEdges) {
            int u = random.nextInt(n) + 1;
            int v = random.nextInt(n) + 1;

            if (u != v) addEdge(u, v, edges, used);
        }

        return n + " " + edges.size() + "\n" + String.join("\n", edges);
    }

    private void addEdge(int u, int v, List<String> edges, Set<String> used) {
        String key = Math.min(u, v) + ":" + Math.max(u, v);
        if (!used.add(key)) return;
        int weight = random.nextInt(15) + 1;
        edges.add(u + " " + v + " " + weight);
    }
}
