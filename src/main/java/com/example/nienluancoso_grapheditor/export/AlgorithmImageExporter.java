
package com.example.nienluancoso_grapheditor.export;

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
import java.nio.file.Path;
import java.util.List;

public class AlgorithmImageExporter {

    private static final int SCALE = 3;
    private static final int MARGIN = 70;
    private static final int ROW_HEIGHT = 55;
    private static final String FONT = "Segoe UI";

    public void export(Group graphContent, String algorithm, List<String> information, String[] headers, List<String[]> rows, Path output) throws IOException {
        SnapshotParameters params = new SnapshotParameters();
        params.setFill(Color.WHITE);
        params.setTransform(Transform.scale(SCALE, SCALE));

        WritableImage snapshot = graphContent.snapshot(params, null);
        BufferedImage graphImage = SwingFXUtils.fromFXImage(snapshot, null);

        int width = Math.max(graphImage.getWidth() + MARGIN * 2, 1400);
        int graphY = 150;
        int sectionY = graphY + graphImage.getHeight() + 90;
        int columnGap = 70;
        int columnWidth = (width - MARGIN * 2 - columnGap) / 2;
        int leftX = MARGIN;
        int rightX = MARGIN + columnWidth + columnGap;
        int tableY = sectionY + 55;

        int summaryHeight = 80 + information.size() * 48;
        int tableHeight = (rows.size() + 1) * ROW_HEIGHT + 55;
        int height = sectionY + Math.max(summaryHeight, tableHeight) + MARGIN;

        BufferedImage result = new BufferedImage(width, height, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = result.createGraphics();

        try {
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

            g.setColor(java.awt.Color.WHITE);
            g.fillRect(0, 0, width, height);

            g.setColor(new java.awt.Color(39, 39, 42));
            g.setFont(new Font(FONT, Font.BOLD, 42));
            drawCentered(g, "ALGORITHM RESULT", width / 2, 65);

            g.setFont(new Font(FONT, Font.PLAIN, 28));
            drawCentered(g, algorithm, width / 2, 110);

            g.drawImage(graphImage, (width - graphImage.getWidth()) / 2, graphY, null);

            g.setColor(new java.awt.Color(228, 228, 231));
            g.fillRect(MARGIN, sectionY - 40, width - MARGIN * 2, 2);

            // Summary on the left
            g.setColor(new java.awt.Color(39, 39, 42));
            g.setFont(new Font(FONT, Font.BOLD, 32));
            g.drawString("RESULT SUMMARY", leftX, sectionY);

            g.setFont(new Font(FONT, Font.PLAIN, 28));
            int y = sectionY + 60;

            for (String line : information) {
                g.drawString(line, leftX, y);
                y += 48;
            }

            // Table on the right
            g.setFont(new Font(FONT, Font.BOLD, 32));
            String tableTitle = switch (algorithm) {
                case "Moore Dijkstra" -> "DISTANCE TABLE";
                case "Count Component" -> "CONNECTED COMPONENTS";
                default -> "TRAVERSAL RESULT";
            };

            g.drawString(tableTitle, rightX, sectionY);
            drawTable(g, headers, rows, rightX, tableY, columnWidth);

        } finally {
            g.dispose();
        }

        if (!ImageIO.write(result, "png", output.toFile())) {
            throw new IOException("PNG writer is unavailable.");
        }
    }

    private void drawCentered(Graphics2D g, String text, int centerX, int y) {
        int textWidth = g.getFontMetrics().stringWidth(text);
        g.drawString(text, centerX - textWidth / 2, y);
    }

    private void drawTable(Graphics2D g, String[] headers, List<String[]> rows, int x, int y, int width) {
        int columns = headers.length;
        int cellWidth = width / columns;

        g.setColor(new java.awt.Color(239, 246, 255));
        g.fillRect(x, y, width, ROW_HEIGHT);

        g.setColor(new java.awt.Color(39, 39, 42));
        g.setFont(new Font(FONT, Font.BOLD, 25));

        for (int i = 0; i < columns; i++) {
            g.drawString(headers[i], x + i * cellWidth + 16, y + 37);
        }

        g.setFont(new Font(FONT, Font.PLAIN, 25));

        for (int i = 0; i < rows.size(); i++) {
            int rowY = y + (i + 1) * ROW_HEIGHT;

            if (i % 2 == 1) {
                g.setColor(new java.awt.Color(248, 250, 252));
                g.fillRect(x, rowY, width, ROW_HEIGHT);
            }

            g.setColor(new java.awt.Color(39, 39, 42));

            for (int j = 0; j < columns; j++) {
                String value = j < rows.get(i).length ? rows.get(i)[j] : "";
                g.drawString(value, x + j * cellWidth + 16, rowY + 37);
            }
        }

        g.setColor(new java.awt.Color(228, 228, 231));
        g.drawRect(x, y, width, (rows.size() + 1) * ROW_HEIGHT);
    }
}
