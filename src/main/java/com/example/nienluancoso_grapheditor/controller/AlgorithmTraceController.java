package com.example.nienluancoso_grapheditor.controller;

import com.example.nienluancoso_grapheditor.algorithm.AlgorithmStep;
import com.example.nienluancoso_grapheditor.model.Vertex;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;

import java.util.List;
import java.util.Map;

public class AlgorithmTraceController {
    private final Label stepDescriptionLabel;
    private final Label stackValueLabel;
    private final Label visitedValueLabel;
    private final Label traversalValueLabel;
    private final Map<Integer, Label> indexPseudoMap;
    private final ScrollPane pseudocodeScrollPane;

    // Init Pseudocode for DFS
    private static final List<String> DFS_PSEUDOCODE = List.of(
            "Initialize visited = {}, Stack S = empty",
            "Push start into S",
            "WHILE S is not empty:",
            "    Pop vertex u from S",
            "    IF u has been visited:",
            "        Skip u",
            "    Add u to result and mark visited",
            "    Sort adjacent vertices ascending",
            "    Iterate adjacent vertices in reverse",
            "        IF v is not visited:",
            "            Push v into S",
            "RETURN result"
    );

    // Init Pseudocode for BFS
    private static final List<String> BFS_PSEUDOCODE = List.of(
            "Initialize visited = {}, Queue Q = empty",
            "Mark start as visited",
            "Enqueue start into Q",
            "WHILE Q is not empty:",
            "    Dequeue vertex u from Q",
            "    Add u to traversal result",
            "    Sort adjacent vertices ascending",
            "    FOR each neighbor v of u:",
            "        IF v is not visited:",
            "            Mark v as visited",
            "            Enqueue v into Q",
            "RETURN result"
    );

    public AlgorithmTraceController(
            Label stepDescriptionLabel,
            Label stackValueLabel,
            Label visitedValueLabel,
            Label traversalValueLabel,
            Map<Integer, Label> indexPseudoMap,
            ScrollPane pseudocodeScrollPane
    ) {
        this.stepDescriptionLabel = stepDescriptionLabel;
        this.stackValueLabel = stackValueLabel;
        this.visitedValueLabel = visitedValueLabel;
        this.traversalValueLabel = traversalValueLabel;
        this.indexPseudoMap = indexPseudoMap;
        this.pseudocodeScrollPane = pseudocodeScrollPane;
    }

    public void displayStep(AlgorithmStep step) {
        updateDescription(step);
        updateStack(step);
        updateVisited(step);
        updateTraversalOrder(step);
        highlightPseudocode(step.getLineNumber());
    }

    private void updateDescription(AlgorithmStep step) {
        stepDescriptionLabel.setText(step.getDescription());
    }

    private void updateStack(AlgorithmStep step) {
        List<Vertex> stack = step.getStack();
        stackValueLabel.setText(convertToString(stack));
    }

    private void updateVisited(AlgorithmStep step) {
        List<Vertex> visitedVertex = step.getVisitedVertices();
        visitedValueLabel.setText(convertToString(visitedVertex));
    }

    private void updateTraversalOrder(AlgorithmStep step) {
        StringBuilder traversalOrderString = new StringBuilder();
        List<Vertex> traversalOrder = step.getResult();
        Label arrow = new Label("→ ");
        arrow.setStyle("-fx-font-size: 14px;" + "-fx-text-fill: #71717A;");
        for (int i = 0; i < traversalOrder.size(); i++) {
            if (i != 0) traversalOrderString.append(" ").append(arrow.getText());
            traversalOrderString.append(traversalOrder.get(i).toString());
        }
        traversalValueLabel.setText(String.valueOf(traversalOrderString));
    }

    private void highlightPseudocode(int lineNumber) {
        for (int i = 1; i < 13; i++) {
            if (indexPseudoMap.containsKey(i)) {
                if (i == lineNumber) {
                    indexPseudoMap.get(i).setStyle("-fx-background-color: #DCFCE7; " + "-fx-text-fill: #15803D; " + "-fx-font-weight: bold; " + "-fx-background-radius: 4px; " + "-fx-padding: 3px");
                } else {
                    indexPseudoMap.get(i).setStyle("-fx-background-color: transparent; " + "-fx-text-fill: #000; " + "-fx-font-weight: normal; ");
                }
            }
        }
        scrollToLine(lineNumber);
    }

    private void scrollToLine(int lineNumber) {
        Label targetLine = indexPseudoMap.get(lineNumber);
        if (targetLine == null) return;
        pseudocodeScrollPane.applyCss();
        pseudocodeScrollPane.layout();
        double contentHeight = pseudocodeScrollPane.getContent().getBoundsInLocal().getHeight();
        double viewportHeight = pseudocodeScrollPane.getViewportBounds().getHeight();
        double maxScroll = contentHeight - viewportHeight;
        if (maxScroll <= 0) {
            pseudocodeScrollPane.setVvalue(0);
            return;
        }
        double lineCenterY = targetLine.getBoundsInParent().getMinY()
                + targetLine.getBoundsInParent().getHeight() / 2;
        double targetY = lineCenterY - viewportHeight / 2;
        double scrollValue = Math.clamp(targetY / maxScroll, 0, 1);
        pseudocodeScrollPane.setVvalue(scrollValue);
    }

    private String convertToString(List<Vertex> list) {
        StringBuilder listItem = new StringBuilder();
        for (int i = 0; i < list.size(); i++) {
            listItem.append(list.get(i));
            if (i != list.size() - 1) listItem.append(", ");
        }
        return String.valueOf(listItem);
    }

    public void loadPseudocode(String algorithmName) {
        if(algorithmName==null) return;
        List<String> pseudocode = switch (algorithmName) {
            case "DFS" -> DFS_PSEUDOCODE;
            case "BFS" -> BFS_PSEUDOCODE;
            default -> List.of();
        };
        for (int i = 1; i <= indexPseudoMap.size(); i++) {
            Label label = indexPseudoMap.get(i);
            if (label == null) continue;
            boolean hasLine = i <= pseudocode.size();
            label.setText(
                    hasLine ? i + ". " + pseudocode.get(i - 1) : ""
            );
            label.setVisible(hasLine);
            label.setManaged(hasLine);
            label.setStyle("");
        }
        pseudocodeScrollPane.setVvalue(0);
    }
}
