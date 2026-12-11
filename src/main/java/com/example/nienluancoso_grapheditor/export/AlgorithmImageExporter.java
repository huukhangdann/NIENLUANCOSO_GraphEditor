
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
    private static final int MARGIN = 60;
    private static final int ROW_HEIGHT = 44;

    public void export(Group graphContent, String algorithm, List<String> information, String[] headers, List<String[]> rows, Path output) throws IOException {
        SnapshotParameters parameters = new SnapshotParameters();
        parameters.setFill(Color.WHITE);
        parameters.setTransform(Transform.scale(SCALE, SCALE));
        WritableImage snapshot = graphContent.snapshot(parameters, null);
        BufferedImage graphImage = SwingFXUtils.fromFXImage(snapshot, null);
        int width = Math.max(graphImage.getWidth() + MARGIN * 2, 1100);
        int graphX = (width - graphImage.getWidth()) / 2;
        int graphY = 150;
        int infoY = graphY + graphImage.getHeight() + 65;
        int tableY = infoY + information.size() * 38 + 40;
        int height = tableY + ROW_HEIGHT * (rows.size() + 1) + MARGIN;
        BufferedImage result = new BufferedImage(width, height, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = result.createGraphics();
        try {
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            g.setColor(java.awt.Color.WHITE);
            g.fillRect(0, 0, width, height);
            g.setColor(new java.awt.Color(24, 24, 27));
            g.setFont(new Font("Arial", Font.BOLD, 32));
            drawCentered(g, "ALGORITHM RESULT", width / 2, 62);
            g.setFont(new Font("Arial", Font.PLAIN, 23));
            drawCentered(g, algorithm, width / 2, 102);
            g.drawImage(graphImage, graphX, graphY, null);
            g.setColor(new java.awt.Color(39, 39, 42));
            g.setFont(new Font("Arial", Font.BOLD, 22));
            int y = infoY;
            for (String line : information) {
                g.drawString(line, MARGIN, y);
                y += 38;
            }

            drawTable(g, headers, rows, MARGIN, tableY, width - MARGIN * 2);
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
        int columnWidth = width / columns;

        g.setColor(new java.awt.Color(239, 246, 255));
        g.fillRect(x, y, width, ROW_HEIGHT);

        g.setColor(new java.awt.Color(24, 24, 27));
        g.setFont(new Font("Arial", Font.BOLD, 19));

        for (int i = 0; i < columns; i++) {
            g.drawString(headers[i], x + i * columnWidth + 12, y + 29);
        }

        g.setFont(new Font("Arial", Font.PLAIN, 18));

        for (int row = 0; row < rows.size(); row++) {
            int rowY = y + (row + 1) * ROW_HEIGHT;

            if (row % 2 == 1) {
                g.setColor(new java.awt.Color(250, 250, 250));
                g.fillRect(x, rowY, width, ROW_HEIGHT);
            }

            g.setColor(new java.awt.Color(39, 39, 42));

            for (int col = 0; col < columns; col++) {
                String value = col < rows.get(row).length ? rows.get(row)[col] : "";
                int cellX = x + col * columnWidth + 12;
                int maxWidth = columnWidth - 24;
                g.drawString(fitText(g, value, maxWidth), cellX, rowY + 29);
            }
        }

        g.setColor(new java.awt.Color(212, 212, 216));
        g.drawRect(x, y, width, (rows.size() + 1) * ROW_HEIGHT);
    }

    private String fitText(Graphics2D g, String text, int maxWidth) {
        if (g.getFontMetrics().stringWidth(text) <= maxWidth) return text;
        String value = text;
        while (!value.isEmpty() && g.getFontMetrics().stringWidth(value + "...") > maxWidth) {
            value = value.substring(0, value.length() - 1);
        }
        return value + "...";
    }
}
