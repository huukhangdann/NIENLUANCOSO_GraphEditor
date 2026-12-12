package com.example.nienluancoso_grapheditor.export;

import com.example.nienluancoso_grapheditor.model.Vertex;
import javafx.embed.swing.SwingFXUtils;
import javafx.scene.Group;
import javafx.scene.SnapshotParameters;
import javafx.scene.image.WritableImage;
import javafx.scene.paint.Color;
import javafx.scene.transform.Transform;

import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;

public class ExerciseExporter {

    private static final int SCALE = 3;
    private static final int MARGIN = 60;
    private static final int CELL_WIDTH = 120;
    private static final int ROW_HEIGHT = 46;

    public void exportPNG(Group graph, Vertex source, List<Vertex> vertices, List<List<String>> userAnswers, List<Map<Vertex, String>> expected, Path path) throws IOException {
        SnapshotParameters params = new SnapshotParameters();
        params.setFill(Color.WHITE);
        params.setTransform(Transform.scale(SCALE, SCALE));
        WritableImage snapshot = graph.snapshot(params, null);
        BufferedImage graphImage = SwingFXUtils.fromFXImage(snapshot, null);
        int tableWidth = (vertices.size() + 1) * CELL_WIDTH;
        int width = Math.max(graphImage.getWidth() + MARGIN * 2, tableWidth + MARGIN * 2);
        int tableHeight = (expected.size() + 1) * ROW_HEIGHT;
        int firstTableY = 160 + graphImage.getHeight() + 100;
        int secondTableY = firstTableY + tableHeight + 95;
        int height = secondTableY + tableHeight + MARGIN;

        BufferedImage image = new BufferedImage(width, height, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = image.createGraphics();

        try {
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            g.setColor(java.awt.Color.WHITE);
            g.fillRect(0, 0, width, height);

            g.setColor(new java.awt.Color(39, 39, 42));
            g.setFont(new Font("Segoe UI", Font.BOLD, 38));
            drawCentered(g, "MOORE-DIJKSTRA EXERCISE", width / 2, 65);

            g.setFont(new Font("Segoe UI", Font.PLAIN, 26));
            drawCentered(g, "Source Vertex: " + source.getLabel(), width / 2, 110);

            g.drawImage(graphImage, (width - graphImage.getWidth()) / 2, 160, null);

            int x = (width - tableWidth) / 2;
            drawTable(g, "STUDENT ANSWER", vertices, userAnswers, x, firstTableY);
            drawTable(g, "CORRECT ANSWER", vertices, toRows(vertices, expected), x, secondTableY);
        } finally {
            g.dispose();
        }

        if (!ImageIO.write(image, "png", path.toFile())) {
            throw new IOException("PNG writer is unavailable.");
        }
    }

    public void exportTXT(Vertex source, List<Vertex> vertices, List<List<String>> userAnswers, List<Map<Vertex, String>> expected, Path path) throws IOException {
        StringBuilder text = new StringBuilder();
        text.append("MOORE-DIJKSTRA EXERCISE\n");
        text.append("Source Vertex: ").append(source.getLabel()).append("\n\n");

        appendTable(text, "STUDENT ANSWER", vertices, userAnswers);
        appendTable(text, "CORRECT ANSWER", vertices, toRows(vertices, expected));

        Files.writeString(path, text.toString(), StandardCharsets.UTF_8);
    }

    private List<List<String>> toRows(List<Vertex> vertices, List<Map<Vertex, String>> expected) {
        return expected.stream().map(row -> vertices.stream().map(v -> row.getOrDefault(v, "")).toList()).toList();
    }

    private void appendTable(StringBuilder text, String title, List<Vertex> vertices, List<List<String>> rows) {
        text.append(title).append("\n");
        text.append("Iteration");
        for (Vertex v : vertices) text.append("\t").append(v.getLabel());
        text.append("\n");

        for (int i = 0; i < rows.size(); i++) {
            text.append(i == 0 ? "Initialize" : String.valueOf(i));
            for (String value : rows.get(i)) text.append("\t").append(value);
            text.append("\n");
        }
        text.append("\n");
    }

    private void drawTable(Graphics2D g, String title, List<Vertex> vertices, List<List<String>> rows, int x, int y) {
        int width = (vertices.size() + 1) * CELL_WIDTH;
        g.setColor(new java.awt.Color(39, 39, 42));
        g.setFont(new Font("Segoe UI", Font.BOLD, 28));
        g.drawString(title, x, y - 25);

        g.setFont(new Font("Segoe UI", Font.BOLD, 21));

        for (int row = 0; row <= rows.size(); row++) {
            int rowY = y + row * ROW_HEIGHT;
            g.setColor(row == 0 ? new java.awt.Color(226, 232, 240) : row % 2 == 0 ? new java.awt.Color(248, 250, 252) : java.awt.Color.WHITE);
            g.fillRect(x, rowY, width, ROW_HEIGHT);
            g.setColor(new java.awt.Color(39, 39, 42));

            for (int col = 0; col <= vertices.size(); col++) {
                String value;
                if (row == 0) value = col == 0 ? "Iteration" : vertices.get(col - 1).getLabel();
                else if (col == 0) value = row == 1 ? "Init" : String.valueOf(row - 1);
                else value = rows.get(row - 1).get(col - 1);

                g.drawString(value == null ? "" : value, x + col * CELL_WIDTH + 12, rowY + 31);
            }
        }

        g.setColor(new java.awt.Color(212, 212, 216));
        g.drawRect(x, y, width, (rows.size() + 1) * ROW_HEIGHT);
    }

    private void drawCentered(Graphics2D g, String text, int centerX, int y) {
        g.drawString(text, centerX - g.getFontMetrics().stringWidth(text) / 2, y);
    }
}
