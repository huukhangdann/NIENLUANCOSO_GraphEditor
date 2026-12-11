package com.example.nienluancoso_grapheditor.controller;

import com.example.nienluancoso_grapheditor.algorithm.AlgorithmStep;
import com.example.nienluancoso_grapheditor.model.Edge;
import com.example.nienluancoso_grapheditor.model.Graph;
import com.example.nienluancoso_grapheditor.model.Vertex;
import com.example.nienluancoso_grapheditor.persistence.GraphData;
import com.example.nienluancoso_grapheditor.view.*;
import javafx.geometry.Point2D;
import javafx.scene.Group;
import javafx.scene.control.Label;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.Pane;
import javafx.scene.paint.Color;
import javafx.scene.paint.Paint;
import javafx.scene.shape.Line;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;import com.example.nienluancoso_grapheditor.algorithm.DijkstraStep;

public class GraphEditorController {
    private final Pane graphPane;
    private final Group graphContent;
    private final InteractionBlocker interactionBlocker;

    // Callback for AppController when having changed
    private final Runnable onGraphChanged;
    private final Consumer<String> onNotification;

    private final Graph graph = new Graph();
    private final Map<Vertex, VertexView> vertexVertexViewMap = new HashMap<>();
    private final Map<Edge, EdgeView> edgeEdgeViewMap = new HashMap<>();
    private final Map<Edge, WeightView> edgeWeightViewMap = new HashMap<>();
    private VertexView firstVertexClicked = null;
    private EdgeView selectedEdgeView = null;
    private Line previewLine = null;
    private final Label emptyCanvasLabel = new Label();

    public GraphEditorController(Pane graphPane, Group graphContent,
                                 InteractionBlocker interactionBlocker,
                                 Runnable onGraphChanged, Consumer<String> onNotification) {
        this.graphPane = graphPane;
        this.graphContent = graphContent;
        this.interactionBlocker = interactionBlocker;
        this.onGraphChanged = onGraphChanged;
        this.onNotification = onNotification;
    }

    public Graph getGraph() {
        return graph;
    }

    public VertexView getVertexView(Vertex vertex) {
        return vertexVertexViewMap.get(vertex);
    }

    public Iterable<VertexView> getVertexViews() {
        return vertexVertexViewMap.values();
    }

    public void setUpGraphCanvas(NotificationView notificationView, Label zoomSliderLabel) {
        notificationView.setMouseTransparent(true);
        zoomSliderLabel.getStyleClass().add("zoom-slider-label");
        // Text Test Canvas
        onTestTextCanvas(true);
        // Pane Click
        graphPane.setOnMouseClicked(this::handleGraphPaneClicked);
        graphPane.setOnMouseMoved(this::handleMouseMoved);
    }

    private void handleMouseMoved(MouseEvent mouseEvent) {
        if (previewLine != null) {
            Point2D mouse = graphContent.sceneToLocal(new Point2D(mouseEvent.getSceneX(), mouseEvent.getSceneY()));
            previewLine.setEndX(mouse.getX());
            previewLine.setEndY(mouse.getY());
        }
    }

    private void handleGraphPaneClicked(MouseEvent mouseEvent) {
        if (graph.getSize() == 0)
            onTestTextCanvas(false);
        if (previewLine != null) {
            removePreviewLine();
        }
        if (interactionBlocker.isBlocking()) {
            mouseEvent.consume();
            return;
        }
        if (selectedEdgeView != null) {
            selectedEdgeView.onSelect(false);
            selectedEdgeView = null;
        }
        if (!VertexView.hasSelectedVertex()) {
            if ((mouseEvent.getClickCount() == 2) && (mouseEvent.isStillSincePress())) {
                // Change coordinate to graphContent
                Point2D eventPoint = graphContent.sceneToLocal(
                        new Point2D(mouseEvent.getSceneX(), mouseEvent.getSceneY()));
                double x = eventPoint.getX();
                double y = eventPoint.getY();
                Vertex vertex = new Vertex(x, y);
                // Xóa giao diện thuật toán cũ
                clearAlgorithmColors();

                graph.addVertex(vertex);
                VertexView vertexView = new VertexView(vertex);
                vertexVertexViewMap.put(vertex, vertexView);
                setVertexViewCallback(vertexView);

                vertexView.handleVertexClicked();
                vertexView.handleVertexDragged(graphContent);
                graphContent.getChildren().add(vertexView);
                onGraphChanged.run();
            }
        } else {
            VertexView.getSelectedVertex().onSelect(false);
        }
    }

    private void onTestTextCanvas(boolean value) {
        if (value) {
            emptyCanvasLabel.setText("CREATE YOUR FIRST VERTEX HERE!");
            emptyCanvasLabel.setId("testLayoutText");
            emptyCanvasLabel.layoutXProperty().bind(graphPane.widthProperty().subtract(emptyCanvasLabel.widthProperty()).divide(2));
            emptyCanvasLabel.layoutYProperty().bind(graphPane.heightProperty().subtract(emptyCanvasLabel.heightProperty()).divide(2));
            if (!graphPane.getChildren().contains(emptyCanvasLabel)) {
                graphPane.getChildren().add(emptyCanvasLabel);
            }
            emptyCanvasLabel.setVisible(true);
            emptyCanvasLabel.setManaged(true);
        } else {
            emptyCanvasLabel.setVisible(false);
            emptyCanvasLabel.setManaged(false);
        }
    }

    private void createPreviewLine() {
        previewLine = new Line();
        previewLine.getStyleClass().add("preview-line");
        previewLine.setStartX(firstVertexClicked.getCenterX());
        previewLine.setStartY(firstVertexClicked.getCenterY());
        previewLine.setEndX(firstVertexClicked.getCenterX());
        previewLine.setEndY(firstVertexClicked.getCenterY());
        graphContent.getChildren().add(previewLine);
        previewLine.toBack();
        VertexView.setOnBlockDragging(true);
    }

    public void createEdge(Vertex u, Vertex v) {
        Edge edge = new Edge(u, v);

        // Xóa giao diện thuật toán cũ
        clearAlgorithmColors();

        if (graph.addEdge(edge)) {

            onGraphChanged.run();

            // Init and connect model-view
            EdgeView edgeView = new EdgeView(vertexVertexViewMap.get(u), vertexVertexViewMap.get(v), edge);
            setEdgeCallBack(edgeView);
            edgeEdgeViewMap.put(edge, edgeView);
            WeightView weightView = new WeightView(edge, edgeView, graphContent);
            edgeWeightViewMap.put(edge, weightView);

            setWeightViewCallback(weightView);
            graphContent.getChildren().addAll(edgeView, weightView);
            edgeView.toBack();
            interactionBlocker.toFront();
            interactionBlocker.block(true);
            weightView.toFront();
        }
    }

    public void removePreviewLine() {
        if (previewLine != null) {
            graphContent.getChildren().remove(previewLine);
            previewLine = null;
        }
        firstVertexClicked = null;
        VertexView.setOnBlockDragging(false);

    }

    private void setVertexViewCallback(VertexView vertexView) {
        // set callback when vertexView clicked
        vertexView.setOnClicked(vertexClicked -> {
            // first Vertex clicked
            if (firstVertexClicked == null) {
                firstVertexClicked = vertexClicked;
                if (selectedEdgeView != null) {
                    selectedEdgeView.onSelect(false);
                    selectedEdgeView = null;
                }
                // Create preview line
                createPreviewLine();
            }
            // second Vertex clicked
            else {
                createEdge(firstVertexClicked.getVertex(), vertexClicked.getVertex());
                removePreviewLine();
                vertexClicked.onSelect(false);
                firstVertexClicked = null;
            }
        });
        vertexView.setOnEditingLabel(() -> {
            interactionBlocker.setVisible(true);
            interactionBlocker.toFront();
            interactionBlocker.block(true);
            vertexView.toFront();

        });
        vertexView.setOnLabelEntered(() -> {
            interactionBlocker.toBack();
            interactionBlocker.block(false);
            interactionBlocker.setVisible(false);

            onGraphChanged.run();
        });
        vertexView.setOnNotification(onNotification);
        interactionBlocker.setOnClickedBlocker(onNotification);
    }

    private void setEdgeCallBack(EdgeView edgeView) {
        edgeView.setSelectEdgeViewCallback((selectedEV) -> {
            // select edge when selecting vertex
            this.selectedEdgeView = selectedEV;
            if (firstVertexClicked != null) {
                firstVertexClicked.onSelect(false);
                removePreviewLine();
            }
        });
    }

    private void setWeightViewCallback(WeightView weightView) {
        weightView.setOnWeightEntered(() -> { //callback entered weight
            interactionBlocker.toBack();
            interactionBlocker.block(false);
            interactionBlocker.setVisible(false);
            onGraphChanged.run();
        });
        weightView.setOnEditingWeight(() -> {
            interactionBlocker.setVisible(true);
            interactionBlocker.toFront();
            interactionBlocker.block(true);
            weightView.toFront();
        });
        weightView.setOnNotification(onNotification);
        interactionBlocker.setOnClickedBlocker(onNotification);
    }

    public void handleKeyPressed(KeyEvent event) {
        if (event.getCode() == KeyCode.DELETE) {
            deleteSelected();
        }
    }

    public void deleteSelected() {
        if (interactionBlocker.isBlocking()) return;
        if (firstVertexClicked != null) {
            deleteSelectedVertex();
        } else if (selectedEdgeView != null) {
            deleteSelectedEdge();
        }
    }

    private void deleteSelectedEdge() {
        graph.removeEdge(selectedEdgeView.getEdge());
        graphContent.getChildren().remove(selectedEdgeView);
        graphContent.getChildren().remove(selectedEdgeView.getWeightView());
        edgeWeightViewMap.remove(selectedEdgeView.getEdge());
        edgeEdgeViewMap.remove(selectedEdgeView.getEdge());
        selectedEdgeView = null;
        // Xóa giao diện thuật toán cũ
        clearAlgorithmColors();
        onGraphChanged.run();
    }

    private void deleteSelectedVertex() {

        for (Edge e : graph.getEdgeList()) {
            if (e.containsVertex(firstVertexClicked.getVertex())) {
                graphContent.getChildren().remove(edgeEdgeViewMap.get(e));
                edgeEdgeViewMap.remove(e);
                graphContent.getChildren().remove(edgeWeightViewMap.get(e));
                edgeWeightViewMap.remove(e);
            }
        }
        graph.removeVertex(firstVertexClicked.getVertex());

        // Xóa giao diện thuật toán cũ
        clearAlgorithmColors();
        onGraphChanged.run();

        vertexVertexViewMap.remove(firstVertexClicked.getVertex());
        graphContent.getChildren().remove(firstVertexClicked);
        firstVertexClicked.onSelect(false);
        firstVertexClicked = null;
        if (previewLine != null)
            removePreviewLine();

    }

    public void deleteAll() {
        // Xóa giao diện thuật toán cũ
        if (VertexView.hasSelectedVertex()) {
            VertexView.getSelectedVertex().onSelect(false);
        }
        clearAlgorithmColors();
        graphContent.getChildren().clear();
        vertexVertexViewMap.clear();
        edgeWeightViewMap.clear();
        edgeEdgeViewMap.clear();
        Graph.getUsedLabels().clear();
        graph.makeNull();
        firstVertexClicked = null;
        selectedEdgeView = null;
        previewLine = null;
        VertexView.setOnBlockDragging(false);
        onTestTextCanvas(true);
        onGraphChanged.run();
    }

    private void clearAlgorithmColors() {
        for (VertexView view : getVertexViews()) {
            view.changeColorCircle(Color.WHITE);
        }
        for (EdgeView edgeView : edgeEdgeViewMap.values()) {
            edgeView.setStyle("");
        }
        for (WeightView weightView : edgeWeightViewMap.values()) {
            weightView.highlightWeight(false);
        }
    }

    public void highlightComponents(List<List<Vertex>> components) {
        clearAlgorithmColors();
        for (int i = 0; i < components.size(); i++) {
            List<Vertex> component = components.get(i);
            double hue = (i * 137.508) % 360;
            double saturation = 0.23 + (i % 3) * 0.06;
            double brightness = 0.98;
            for (Vertex vertex : component) {
                VertexView view = vertexVertexViewMap.get(vertex);
                if (view != null) {
                    view.changeColorCircle(
                            Color.hsb(hue, saturation, brightness)
                    );
                }
            }
        }
    }

    public void highlightTraversal(List<Vertex> traversal) {
        clearAlgorithmColors();
        for (Vertex vertex : traversal) {
            VertexView view = vertexVertexViewMap.get(vertex);
            if (view != null) {
                view.changeColorCircle(Color.web("#BBF7D0"));
            }
        }
        for (Vertex vertex : graph.getVertexList()) {
            if (traversal.contains(vertex)) continue;
            VertexView view = vertexVertexViewMap.get(vertex);
            if (view != null) {
                view.changeColorCircle(Color.web("#D1D5DB")); // disabled color for vertex
            }
        }
    }

    public void highlightDFSStep(AlgorithmStep step) {
        clearAlgorithmColors();
        List<Vertex> visitedList = step.getVisitedVertices();
        colorizeList(Color.web("#D1D5DB"), graph.getVertexList());
        colorizeList(Color.web("#BBF7D0"), visitedList);
        Vertex currentVertex = step.getCurrentVertex();
        if (currentVertex != null)
            vertexVertexViewMap.get(currentVertex).changeColorCircle(Color.web("#BFDBFE"));
        for (Vertex v : step.getSortedNeighbors()) {
            if(visitedList.contains(v)) continue;
            else vertexVertexViewMap.get(v).changeColorCircle(Color.web("#F3E7C6"));
        }
        if(step.getLineNumber()==12)
            if(currentVertex!=null && visitedList.contains(currentVertex)){
                vertexVertexViewMap.get(currentVertex).changeColorCircle(Color.web("#BBF7D0"));
            }
    }


    public void highlightDijkstraStep(DijkstraStep step) {
        if (step == null) return;
        clearAlgorithmColors();
        if (step.getLineNumber() == 12) {
            highlightShortestPath(step.getShortestPath());
            return;
        }

        for (Vertex vertex : step.getSettledVertices()) {
            VertexView view = vertexVertexViewMap.get(vertex);
            if (view != null) {
                view.changeColorCircle(Color.web("#BBF7D0"));
            }
        }

        Vertex current = step.getCurrentVertex();

        if (current != null) {
            VertexView view = vertexVertexViewMap.get(current);
            if (view != null) {
                view.changeColorCircle(Color.web("#BFDBFE"));
            }
        }

        Vertex neighbor = step.getCurrentNeighbor();
        if (neighbor != null) {
            VertexView view = vertexVertexViewMap.get(neighbor);
            if (view != null) {
                view.changeColorCircle(Color.web("#F3E7C6"));
            }
        }

        Edge edge = step.getCurrentEdge();

        if (edge != null) {
            EdgeView edgeView = edgeEdgeViewMap.get(edge);
            if (edgeView != null) {
                edgeView.setStyle("-fx-stroke: #3B82F6;" + "-fx-stroke-width: 3;"
                );
            }
        }
    }


    public void highlightShortestPath(List<Vertex> path) {
        clearAlgorithmColors();
        for (Vertex vertex : path) {
            VertexView view = vertexVertexViewMap.get(vertex);
            if (view != null) {
                view.changeColorCircle(Color.web("#BBF7D0"));
            }
        }
        for (int i = 0; i < path.size() - 1; i++) {
            Vertex u = path.get(i);
            Vertex v = path.get(i + 1);
            for (Map.Entry<Edge, EdgeView> entry : edgeEdgeViewMap.entrySet()) {
                Edge edge = entry.getKey();
                boolean forward = edge.getVertex1() == u && edge.getVertex2() == v;
                boolean backward = edge.getVertex1() == v && edge.getVertex2() == u;
                if (forward || backward) {
                    EdgeView edgeView = entry.getValue();
                    edgeView.setStyle("-fx-stroke: #22C55E;" + "-fx-stroke-width: 2;");
                    WeightView weightView = edgeWeightViewMap.get(edge);
                    if (weightView != null) {
                        weightView.highlightWeight(true);
                    }
                    break;
                }
            }
        }
    }

    public void colorizeList(Paint color, List<Vertex> list) {
        for (Vertex e : list) {
            vertexVertexViewMap.get(e).changeColorCircle(color);
        }
    }

    public void loadGraphData(GraphData data) {
        deleteAll();
        Map<Integer, Vertex> idVertexMap = new HashMap<>();
        for (GraphData.VertexData vertexData : data.getVertices()) {
            Vertex vertex = new Vertex(vertexData.getX(), vertexData.getY());
            vertex.setId(vertexData.getId());
            vertex.setLabel(vertexData.getLabel());
            graph.addImportedVertex(vertex);
            idVertexMap.put(vertex.getId(), vertex);
            VertexView vertexView = new VertexView(vertex);
            vertexVertexViewMap.put(vertex, vertexView);
            setVertexViewCallback(vertexView);
            vertexView.handleVertexClicked();
            vertexView.handleVertexDragged(graphContent);
            graphContent.getChildren().add(vertexView);
        }
        for (GraphData.EdgeData edgeData : data.getEdges()) {
            Vertex u = idVertexMap.get(edgeData.getSourceId());
            Vertex v = idVertexMap.get(edgeData.getTargetId());
            Edge edge = new Edge(u, v);
            edge.setWeight(edgeData.getWeight());
            if (!graph.addEdge(edge)) {
                throw new IllegalStateException(
                        "Failed to restore graph edge."
                );
            }
            EdgeView edgeView = new EdgeView(vertexVertexViewMap.get(u), vertexVertexViewMap.get(v), edge);
            setEdgeCallBack(edgeView);
            edgeEdgeViewMap.put(edge, edgeView);
            WeightView weightView = new WeightView(edge, edgeView, graphContent);
            weightView.showImportedWeight(edge.getWeight());
            edgeWeightViewMap.put(edge, weightView);
            setWeightViewCallback(weightView);
            graphContent.getChildren().addAll(edgeView, weightView);
            edgeView.toBack();
        }

        interactionBlocker.toBack();
        interactionBlocker.block(false);
        interactionBlocker.setVisible(false);
        onTestTextCanvas(graph.getSize() == 0);
        onGraphChanged.run();
    }

}
