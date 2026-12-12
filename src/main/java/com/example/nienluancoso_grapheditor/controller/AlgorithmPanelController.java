package com.example.nienluancoso_grapheditor.controller;

import com.example.nienluancoso_grapheditor.model.Graph;
import com.example.nienluancoso_grapheditor.model.Vertex;
import javafx.collections.FXCollections;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;
import javafx.util.StringConverter;

import java.util.function.Consumer;

public class AlgorithmPanelController {
    private final ComboBox<Vertex> sourceComboBox;
    private final ComboBox<Vertex> targetComboBox;
    private final ComboBox<String> algorithmComboBox;
    private final Consumer<Boolean> setResultPanelVisibleCallBack;
    private final Runnable showOverviewTabCallBack;
    private final VBox componentDetailsPanel;

    public AlgorithmPanelController(
            ComboBox<Vertex> sourceComboBox,
            ComboBox<Vertex> targetComboBox,
            ComboBox<String> algorithmComboBox,
            Consumer<Boolean> setResultPanelVisibleCallBack,
            Runnable showOverviewTabCallBack,
            VBox componentDetailsPanel, VBox resultPanel
    ) {
        this.sourceComboBox = sourceComboBox;
        this.targetComboBox = targetComboBox;
        this.algorithmComboBox = algorithmComboBox;
        this.setResultPanelVisibleCallBack = setResultPanelVisibleCallBack;
        this.showOverviewTabCallBack = showOverviewTabCallBack;
        this.componentDetailsPanel = componentDetailsPanel;}

    public void setupAlgorithmSelection(AlgorithmResultController algorithmResultController, Graph graph, Button runButton, Button runStepByStepButton, Button resetButton, Label algorithmStatusLabel) {
        sourceComboBox.setPromptText("Choose source Vertex");
        targetComboBox.setPromptText("Choose target Vertex");
        sourceComboBox.setItems(FXCollections.observableArrayList());
        targetComboBox.setItems(FXCollections.observableArrayList());
        StringConverter<Vertex> vertexConverter = new StringConverter<>() {
            @Override
            public String toString(Vertex vertex) {
                return vertex == null ? null : vertex.getLabel();
            }

            @Override
            public Vertex fromString(String label) {
                return null;
            }
        };
        sourceComboBox.setConverter(vertexConverter);
        targetComboBox.setConverter(vertexConverter);
        algorithmComboBox.valueProperty().addListener(
                (observable, oldValue, newValue) -> {
                    sourceComboBox.setValue(null);
                    targetComboBox.setValue(null);
                    showOverviewTabCallBack.run();
                    updateAlgorithmInputs(graph);
                    updateAlgorithmControls(graph, runButton, runStepByStepButton, resetButton, algorithmStatusLabel);

                    // Setting for each algorithm
                    if("Count Component".equals(newValue)){
                        algorithmResultController.setResultMetricTitle("Connected Components");
                        componentDetailsPanel.setVisible(false);
                    }
                    else if("DFS".equals(newValue)){
                        algorithmResultController.setResultMetricTitle("Visited Nodes Count");
                        componentDetailsPanel.setVisible(false);
                    }
                }
        );
        sourceComboBox.valueProperty().addListener(
                (observable, oldValue, newValue) ->
                        updateAlgorithmControls(graph, runButton, runStepByStepButton, resetButton, algorithmStatusLabel)
        );
        targetComboBox.valueProperty().addListener(
                (observable, oldValue, newValue) ->
                        updateAlgorithmControls(graph, runButton, runStepByStepButton, resetButton, algorithmStatusLabel)
        );
        updateAlgorithmInputs(graph);
        refreshVertexChoices(graph);
    }

    public void updateAlgorithmControls(Graph graph, Button runButton, Button runStepByStepButton, Button resetButton , Label algorithmStatusLabel) {
        String algorithm = algorithmComboBox.getValue();
        boolean hasVertices = !graph.getVertexList().isEmpty();
        boolean hasAlgorithm = algorithm != null;
        boolean needsSource = hasAlgorithm
                && !algorithm.equals("Count Component");
        boolean needsTarget = "Moore Dijkstra".equals(algorithm);
        boolean validSource = !needsSource
                || sourceComboBox.getValue() != null;
        boolean validTarget = !needsTarget
                || targetComboBox.getValue() != null;
        boolean canRun = hasVertices
                && hasAlgorithm
                && validSource
                && validTarget;
        runButton.setDisable(!canRun);
        boolean supportsVisualization =
                "DFS".equals(algorithm)
                        || "BFS".equals(algorithm)
                        || "Moore Dijkstra".equals(algorithm);
        runStepByStepButton.setDisable(
                !canRun || !supportsVisualization
        );

        // Chưa có kết quả thuật toán để reset ở giai đoạn này.
        resetButton.setDisable(true);
        if (!hasAlgorithm) {
            algorithmStatusLabel.setText("Algorithm Status: Choose an algorithm");
        } else if (!hasVertices) {
            algorithmStatusLabel.setText("Algorithm Status: No vertices available");
        } else if (!validSource || !validTarget) {
            algorithmStatusLabel.setText("Algorithm Status: Select required vertices");
        } else {
            algorithmStatusLabel.setText("Algorithm Status: Ready");
        }
    }

    public void updateAlgorithmInputs(Graph graph) {
        refreshVertexChoices(graph);
        String algorithm = algorithmComboBox.getValue();
        boolean hasAlgorithm = algorithm != null;
        boolean needsSource = hasAlgorithm
                && !algorithm.equals("Count Component");
        boolean needsTarget = "Moore Dijkstra".equals(algorithm);
        sourceComboBox.setDisable(!needsSource);
        targetComboBox.setDisable(!needsTarget);
    }

    public void refreshVertexChoices(Graph graph) {
        Vertex selectedSource = sourceComboBox.getValue();
        Vertex selectedTarget = targetComboBox.getValue();
        sourceComboBox.getItems().setAll(graph.getVertexList());
        targetComboBox.getItems().setAll(graph.getVertexList());
        if (graph.getVertexList().contains(selectedSource)) {
            sourceComboBox.setValue(selectedSource);
        } else {
            sourceComboBox.setValue(null);
        }
        if (graph.getVertexList().contains(selectedTarget)) {
            targetComboBox.setValue(selectedTarget);
        } else {
            targetComboBox.setValue(null);
        }
    }

    public void setResultPanel(boolean value) {
        setResultPanelVisibleCallBack.accept(value);
    }
}
