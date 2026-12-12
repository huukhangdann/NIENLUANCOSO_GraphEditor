package com.example.nienluancoso_grapheditor.controller;

import com.example.nienluancoso_grapheditor.algorithm.AlgorithmStep;
import com.example.nienluancoso_grapheditor.algorithm.DijkstraResult;
import com.example.nienluancoso_grapheditor.algorithm.DijkstraStep;
import com.example.nienluancoso_grapheditor.exercise.DijkstraExerciseService;
import com.example.nienluancoso_grapheditor.exercise.RandomGraphGenerator;
import com.example.nienluancoso_grapheditor.export.AlgorithmImageExporter;
import com.example.nienluancoso_grapheditor.export.AlgorithmTraceExporter;
import com.example.nienluancoso_grapheditor.export.ExerciseExporter;
import com.example.nienluancoso_grapheditor.model.Vertex;
import com.example.nienluancoso_grapheditor.persistence.GraphData;
import com.example.nienluancoso_grapheditor.persistence.GraphJsonService;
import com.example.nienluancoso_grapheditor.persistence.GraphTextService;
import com.example.nienluancoso_grapheditor.view.InteractionBlocker;
import com.example.nienluancoso_grapheditor.view.NotificationView;
import com.google.gson.JsonParseException;
import javafx.animation.PauseTransition;
import javafx.embed.swing.SwingFXUtils;
import javafx.fxml.FXML;
import javafx.scene.Group;
import javafx.scene.SnapshotParameters;
import javafx.scene.control.*;
import javafx.scene.control.Button;
import javafx.scene.control.Dialog;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.image.WritableImage;
import javafx.scene.input.KeyEvent;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;
import javafx.scene.transform.Transform;
import javafx.stage.FileChooser;
import javafx.util.Duration;
import org.kordamp.ikonli.feather.Feather;
import org.kordamp.ikonli.javafx.FontIcon;

import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.*;
import java.util.List;

public class AppController {
    // MAIN LAYOUT
    @FXML
    private BorderPane root;
    @FXML
    private ToggleGroup navigationGroup;
    @FXML
    private ToggleButton algorithmButtonNav;
    @FXML
    private ToggleButton graphButtonNav;
    @FXML
    private ToggleButton exerciseButtonNav;
    @FXML
    private VBox algorithmPanel;
    @FXML
    private VBox graphPanel;
    @FXML
    private VBox exercisePanel;
    @FXML
    private Label featurePaneLabel;
    @FXML
    public NotificationView notificationView;

    // GRAPH EDITOR
    @FXML
    private Pane graphPane;
    @FXML
    private Slider zoomSlider;
    @FXML
    private Label zoomSliderLabel;
    @FXML
    private Button zoomInButton;
    @FXML
    private Button zoomOutButton;
    @FXML
    private TextArea graphTextArea;
    private final Group graphContent = new Group();
    private final InteractionBlocker interactionBlocker = new InteractionBlocker();
    private final GraphViewportController graphViewportController = new GraphViewportController();
    private GraphEditorController graphEditorController;

    // ALGORITHM CONTROLS
    @FXML
    private ComboBox<String> algorithmComboBox;
    @FXML
    private ComboBox<Vertex> sourceComboBox;
    @FXML
    private ComboBox<Vertex> targetComboBox;
    @FXML
    private Button runButton;
    @FXML
    private Button runStepByStepButton;
    @FXML
    private Button resetButton;
    @FXML
    private Label algorithmStatusLabel;
    private AlgorithmController algorithmController;
    private AlgorithmPanelController algorithmPanelController;

    // ALGORITHM RESULT PANEL
    @FXML
    private VBox resultPanel;
    @FXML
    private SplitPane workspaceSplitPane;
    @FXML
    private TabPane resultTabPane;
    @FXML
    private Tab overviewTab;
    @FXML
    private Tab executionTraceTab;
    @FXML
    private Label resultMetricTitleLabel;
    @FXML
    private Label componentCountValueLabel;
    @FXML
    private VBox componentDetailsPanel;
    @FXML
    private VBox componentCountPanel;
    @FXML
    private FlowPane componentDetailsPane;
    @FXML
    private ScrollPane componentDetailsScrollPane;
    private AlgorithmResultController algorithmResultController;

    // VISUALIZATION CONTROLS
    @FXML
    private Button prevStepButton;
    @FXML
    private Button pauseButton;
    @FXML
    private Button nextStepButton;
    @FXML
    private Slider speedSlider;
    private PauseTransition autoPlayTimer;
    private boolean isVisualizationRunning = false;
    private boolean isVisualizationPaused = false;

    // EXECUTION TRACE
    @FXML
    private SplitPane detailSplitPane;
    @FXML
    private Label stepDescriptionLabel;
    @FXML
    private Label stackValueLabel;
    @FXML
    private Label visitedValueLabel;
    @FXML
    private Label traversalValueLabel;
    @FXML
    private Label frontierTitleLabel;
    @FXML
    private VBox traversalTraceBox;
    @FXML
    private VBox dijkstraTraceBox;
    @FXML
    private ScrollPane pseudocodeScrollPane;
    @FXML
    private Label pseudoLine1;
    @FXML
    private Label pseudoLine2;
    @FXML
    private Label pseudoLine3;
    @FXML
    private Label pseudoLine4;
    @FXML
    private Label pseudoLine5;
    @FXML
    private Label pseudoLine6;
    @FXML
    private Label pseudoLine7;
    @FXML
    private Label pseudoLine8;
    @FXML
    private Label pseudoLine9;
    @FXML
    private Label pseudoLine10;
    @FXML
    private Label pseudoLine11;
    @FXML
    private Label pseudoLine12;
    @FXML
    private GridPane dijkstraDistanceGrid;
    @FXML
    private GridPane dijkstraHeaderGrid;
    @FXML
    private ScrollPane dijkstraTableScrollPane;
    private AlgorithmTraceController algorithmTraceController;

    // GRAPH FILE SERVICES
    private final GraphJsonService graphJsonService = new GraphJsonService();
    private final GraphTextService graphTextService = new GraphTextService();

    // EXERCISE
    @FXML
    private ComboBox<Vertex> exerciseSourceComboBox;
    @FXML
    private Label exerciseStatusLabel;
    private final RandomGraphGenerator randomGraphGenerator = new RandomGraphGenerator();
    private final DijkstraExerciseService exerciseService = new DijkstraExerciseService();
    private final VBox exerciseWorkspace = new VBox(10);
    private final GridPane exerciseTable = new GridPane();
    private final List<List<TextField>> exerciseAnswers = new ArrayList<>();
    private List<Map<Vertex, String>> exerciseExpectedAnswers = new ArrayList<>();
    private Spinner<Integer> exerciseVertexSpinner;
    private Vertex exerciseSource;

    // INITIALIZATION
    @FXML
    private void initialize() {
        // Create Controllers
        algorithmResultController = new AlgorithmResultController(
                resultPanel, resultTabPane, overviewTab, executionTraceTab, resultMetricTitleLabel,
                componentCountValueLabel, componentDetailsPane, workspaceSplitPane, componentCountPanel,
                componentDetailsScrollPane, algorithmComboBox::getValue);
        algorithmResultController.initializeView();

        algorithmPanelController = new AlgorithmPanelController(sourceComboBox, targetComboBox, algorithmComboBox,
                status -> algorithmResultController.setResultPanelVisible(status),
                () -> algorithmResultController.showOverviewTab(), componentDetailsPanel, resultPanel);

        graphEditorController = new GraphEditorController(graphPane, graphContent, interactionBlocker, () -> handleGraphChanged(), this::showNotification);

        algorithmController = new AlgorithmController(graphEditorController.getGraph());

        Map<Integer, Label> integerLabelHashMap = initPseudocodeMap();
        algorithmTraceController = new AlgorithmTraceController(stepDescriptionLabel, stackValueLabel,
                visitedValueLabel, traversalValueLabel, integerLabelHashMap, pseudocodeScrollPane,
                dijkstraDistanceGrid, dijkstraHeaderGrid, dijkstraTableScrollPane);

        setupButtonIcons();

        algorithmComboBox.valueProperty().addListener(
                (observable, oldValue, newValue) -> {
                    autoPlayTimer.stop();
                    setUpAlgorithmButton();
                    pauseButton.setGraphic(createIcon(Feather.PAUSE, 16));
                    algorithmResultController.setResultPanelVisible(false);
                    algorithmTraceController.loadPseudocode(newValue);
                    updateTraceLayout(newValue);
                    frontierTitleLabel.setText(
                            "BFS".equals(newValue) ? "Queue:" : "Stack:"
                    );
                }
        );
        updateTraceLayout(algorithmComboBox.getValue());
        algorithmTraceController.loadPseudocode(
                algorithmComboBox.getValue()
        );
        root.addEventFilter(KeyEvent.KEY_PRESSED, this::handleKeyPressed);
        graphPane.getChildren().addFirst(graphContent);
        graphContent.getTransforms().add(graphViewportController.getZoomTransform());

        // SetUp for UI/UX
        setupLeftNavigation();
        algorithmPanelController.setupAlgorithmSelection(algorithmResultController, graphEditorController.getGraph(),
                runButton, runStepByStepButton, resetButton, algorithmStatusLabel);
        algorithmPanelController.updateAlgorithmControls(graphEditorController.getGraph(),
                runButton, runStepByStepButton, resetButton, algorithmStatusLabel);

        graphEditorController.setUpGraphCanvas(notificationView, zoomSliderLabel);
        setUpInteractionBlocker();
        setUpNotificationView();
        setUpGraphPanelClip();
        setUpAlgorithmButton();

        graphViewportController.setUpZoomSlider(graphPane, interactionBlocker, zoomSlider, zoomSliderLabel);
        graphViewportController.setUpScrollZoom(graphPane, interactionBlocker, zoomSlider);
        graphViewportController.setUpPan(graphPane, interactionBlocker);
        initPauseTimer();
        initializeExercise();
    }

    private Map<Integer, Label> initPseudocodeMap() {
        Map<Integer, Label> pseudoMap = new HashMap<>();
        pseudoMap.put(1, pseudoLine1);
        pseudoMap.put(2, pseudoLine2);
        pseudoMap.put(3, pseudoLine3);
        pseudoMap.put(4, pseudoLine4);
        pseudoMap.put(5, pseudoLine5);
        pseudoMap.put(6, pseudoLine6);
        pseudoMap.put(7, pseudoLine7);
        pseudoMap.put(8, pseudoLine8);
        pseudoMap.put(9, pseudoLine9);
        pseudoMap.put(10, pseudoLine10);
        pseudoMap.put(11, pseudoLine11);
        pseudoMap.put(12, pseudoLine12);
        return pseudoMap;
    }

    private void setupButtonIcons() {
        featurePaneLabel.setGraphic(createIcon(Feather.LAYERS, 16));
        runStepByStepButton.setGraphic(createIcon(Feather.ACTIVITY, 16));
        runButton.setGraphic(createIcon(Feather.PLAY, 16));
        resetButton.setGraphic(createIcon(Feather.ROTATE_CCW, 16));
        prevStepButton.setGraphic(createIcon(Feather.SKIP_BACK, 16));
        pauseButton.setGraphic(createIcon(Feather.PAUSE, 16));
        nextStepButton.setGraphic(createIcon(Feather.SKIP_FORWARD, 16));

        algorithmStatusLabel.setGraphic(createIcon(Feather.ACTIVITY, 14));

        zoomOutButton.setGraphic(createIcon(Feather.ZOOM_OUT, 16));
        zoomInButton.setGraphic(createIcon(Feather.ZOOM_IN, 16));
    }

    private FontIcon createIcon(Feather iconType, int size) {
        FontIcon icon = new FontIcon(iconType);
        icon.setIconSize(size);
        icon.setIconColor(Color.web("#52525B"));
        return icon;
    }

    // UI, Nav
    private void setupLeftNavigation() {
        navigationGroup.selectedToggleProperty().addListener(
                (observable, oldToggle, newToggle) -> {
                    if (newToggle == null) {
                        navigationGroup.selectToggle(
                                oldToggle != null ? oldToggle : algorithmButtonNav
                        );
                        return;
                    }
                    switchLeftPanel(newToggle);
                }
        );
        navigationGroup.selectToggle(algorithmButtonNav);
    }

    private void switchLeftPanel(Toggle selectedToggle) {
        setPanelVisible(
                algorithmPanel,
                selectedToggle == algorithmButtonNav
        );
        setPanelVisible(
                graphPanel,
                selectedToggle == graphButtonNav
        );
        setPanelVisible(
                exercisePanel,
                selectedToggle == exerciseButtonNav
        );

        if (selectedToggle == exerciseButtonNav) {
            autoPlayTimer.stop();
            setUpAlgorithmButton();
            algorithmResultController.setResultPanelVisible(false);
            if (!workspaceSplitPane.getItems().contains(exerciseWorkspace)) {
                workspaceSplitPane.getItems().add(exerciseWorkspace);
            }
            workspaceSplitPane.setDividerPositions(0.55);
            refreshExerciseVertices();
        } else {
            workspaceSplitPane.getItems().remove(exerciseWorkspace);
        }
        if (selectedToggle == graphButtonNav) {
            graphTextArea.setText(
                    graphTextService.toText(
                            graphEditorController.getGraph()
                    )
            );
        }
    }

    private void setPanelVisible(VBox panel, boolean visible) {
        panel.setVisible(visible);
        panel.setManaged(visible);
    }

    private void setUpGraphPanelClip() {
        Rectangle clip = new Rectangle();

        clip.widthProperty().bind(graphPane.widthProperty());
        clip.heightProperty().bind(graphPane.heightProperty());

        graphPane.setClip(clip);
    }

    private void setUpNotificationView() {
        notificationView.layoutXProperty().bind(
                graphPane.widthProperty()
                        .subtract(notificationView.widthProperty())
                        .subtract(20)
        );
        notificationView.setLayoutY(20);
    }

    private void setUpInteractionBlocker() {
        interactionBlocker.prefHeightProperty().bind(graphPane.heightProperty());
        interactionBlocker.prefWidthProperty().bind(graphPane.widthProperty());
        graphPane.getChildren().add(interactionBlocker);
        interactionBlocker.block(false);
        zoomSlider.disableProperty()
                .bind(interactionBlocker.blockingProperty());
    }

    public void showNotification(String message) {
        notificationView.show(message);
    }

    // GRAPH EDITOR
    private void handleGraphChanged() {
        algorithmPanelController.refreshVertexChoices(graphEditorController.getGraph());
        algorithmPanelController.updateAlgorithmControls(graphEditorController.getGraph(),
                runButton, runStepByStepButton, resetButton, algorithmStatusLabel);
        algorithmPanelController.setResultPanel(false);
        autoPlayTimer.stop();
        algorithmController.resetStep();
        algorithmController.resetDijkstraStep();
        setUpAlgorithmButton();
        pauseButton.setGraphic(createIcon(Feather.PAUSE, 16));
        exerciseSource = null;
        exerciseAnswers.clear();
        exerciseExpectedAnswers.clear();
        exerciseTable.getChildren().clear();
        refreshExerciseVertices();
        exerciseStatusLabel.setText("Graph changed. Generate a new exercise.");
    }

    private void handleKeyPressed(KeyEvent keyEvent) {
        graphEditorController.handleKeyPressed(keyEvent);
    }

    public void handleZoomIn() {
        graphViewportController.zoomIn(zoomSlider);
    }

    public void handleZoomOut() {
        graphViewportController.zoomOut(zoomSlider);
    }

    public void handleResetZoom() {
        graphViewportController.resetZoom(zoomSlider);
    }

    public void deleteAll() {
        graphEditorController.deleteAll();
    }

    public void deleteSelected() {
        graphEditorController.deleteSelected();
    }

    // ALGORITHM EXECUTION
    private void setUpAlgorithmButton() {
        nextStepButton.setDisable(true);
        prevStepButton.setDisable(true);
        pauseButton.setDisable(true);
        isVisualizationPaused = false;
        isVisualizationRunning = false;
    }

    public void handleRunButton() {
        if (autoPlayTimer != null) {
            autoPlayTimer.stop();
        }
        setUpAlgorithmButton();
        pauseButton.setGraphic(createIcon(Feather.PAUSE, 16));
        String algorithm = algorithmComboBox.getValue();
        componentDetailsPanel.setVisible(true);
        if ("Count Component".equals(algorithm)) {
            // Turn on resultPanel
            algorithmPanelController.setResultPanel(true);
            algorithmResultController.updateWorkspaceDivider();
            List<List<Vertex>> components = algorithmController.findConnectedComponents();
            algorithmResultController.setTextComponentCountValueLabel(String.valueOf(components.size()));
            algorithmResultController.displayComponentDetails(components);
            graphEditorController.highlightComponents(components);
            algorithmStatusLabel.setText(
                    "Algorithm Status: Completed"
            );
            algorithmResultController.showOverviewTab();
        } else if ("DFS".equals(algorithm)) {
            algorithmPanelController.setResultPanel(true);
            Vertex sourceVertex = sourceComboBox.getValue();
            if (sourceVertex != null) {
                // Turn on resultPanel
                algorithmPanelController.setResultPanel(true);
                algorithmResultController.updateWorkspaceDivider();

                List<Vertex> traversalList = algorithmController.normalDFS(sourceVertex);
                algorithmResultController.displayTraversalResult(traversalList);
                graphEditorController.highlightTraversal(traversalList);
                algorithmResultController.setTextComponentCountValueLabel(String.valueOf(traversalList.size()));
                algorithmResultController.showOverviewTab();
            }
        } else if ("BFS".equals(algorithm)) {
            Vertex source = sourceComboBox.getValue();

            if (source != null) {
                List<Vertex> traversal =
                        algorithmController.normalBFS(source);

                algorithmResultController.showOverviewTab();
                algorithmPanelController.setResultPanel(true);

                algorithmResultController.setResultMetricTitle(
                        "Visited Nodes Count"
                );
                algorithmResultController.setTextComponentCountValueLabel(
                        String.valueOf(traversal.size())
                );

                algorithmResultController.displayTraversalResult(traversal);
                graphEditorController.highlightTraversal(traversal);
            }
        } else if ("Moore Dijkstra".equals(algorithm)) {
            Vertex source = sourceComboBox.getValue();
            Vertex target = targetComboBox.getValue();
            if (source == null || target == null) return;
            try {
                DijkstraResult result =
                        algorithmController.normalDijkstra(source, target);
                algorithmResultController.showOverviewTab();
                algorithmResultController.displayDijkstraResult(result);
                algorithmPanelController.setResultPanel(true);
                algorithmResultController.updateWorkspaceDivider();
                graphEditorController.highlightShortestPath(
                        result.getShortestPath()
                );
                algorithmStatusLabel.setText("Algorithm Status: Completed");
            } catch (IllegalArgumentException | ArithmeticException e) {
                showNotification(e.getMessage());
            }
        }
    }

    @FXML
    private void handleRunStepByStepButton() {
        String algorithm = algorithmComboBox.getValue();
        Vertex source = sourceComboBox.getValue();
        if (source == null) return;
        autoPlayTimer.stop();
        try {
            if ("DFS".equals(algorithm)) {
                algorithmController.stepByStepDFS(source);
            } else if ("BFS".equals(algorithm)) {
                algorithmController.stepByStepBFS(source);
            } else if ("Moore Dijkstra".equals(algorithm)) {
                Vertex target = targetComboBox.getValue();
                if (target == null) return;
                algorithmController.stepByStepDijkstra(source, target);
            } else {
                return;
            }
        } catch (IllegalArgumentException | ArithmeticException e) {
            setUpAlgorithmButton();
            showNotification(e.getMessage());
            return;
        }

        isVisualizationRunning = true;
        isVisualizationPaused = false;

        pauseButton.setGraphic(createIcon(Feather.PAUSE, 16));
        pauseButton.setDisable(false);

        nextStepButton.setDisable(true);
        prevStepButton.setDisable(true);

        resetVisualizationStep();

        algorithmResultController.showExecutionTraceTab();
        algorithmPanelController.setResultPanel(true);
        algorithmResultController.updateWorkspaceDivider();

        algorithmStatusLabel.setText(
                "Algorithm Status: Visualizing"
        );

        displayCurrentStep();
        playNextStepAutomatically();
    }

    // VISUALIZATION
    private void initPauseTimer() {
        autoPlayTimer = new PauseTransition(getDurationFromSpeedSlider());
        autoPlayTimer.setOnFinished(event -> playNextStepAutomatically());
        speedSlider.valueProperty().addListener((observable, oldValue, newValue) -> {
                    autoPlayTimer.setDuration(getDurationFromSpeedSlider());
                }
        );
    }

    private Duration getDurationFromSpeedSlider() {
        double progress = (speedSlider.getValue() - speedSlider.getMin())
                / (speedSlider.getMax() - speedSlider.getMin());
        double maxDuration = 1000;
        double minDuration = 100;
        double duration = maxDuration
                - progress * (maxDuration - minDuration);
        return Duration.millis(duration);
    }


    private void displayCurrentStep() {
        if (isDijkstraVisualization()) {
            DijkstraStep step = algorithmController.getCurrentDijkstraStep();
            if (step == null) return;
            algorithmTraceController.displayDijkstraStep(step);
            graphEditorController.highlightDijkstraStep(step);

        } else {
            AlgorithmStep step = algorithmController.getCurrentStep();
            if (step == null) return;
            algorithmTraceController.displayStep(step);
            graphEditorController.highlightDFSStep(step);
        }
    }

    private void playNextStepAutomatically() {
        if (!hasNextVisualizationStep()) {
            autoPlayTimer.stop();
            isVisualizationRunning = false;
            isVisualizationPaused = true;
            pauseButton.setDisable(true);
            updateStatusStepButton();
            algorithmStatusLabel.setText("Algorithm Status: Completed");
            return;
        }
        nextVisualizationStep();
        displayCurrentStep();
        autoPlayTimer.playFromStart();
    }

    @FXML
    private void handlePauseButton() {
        if (!isVisualizationPaused) {
            autoPlayTimer.stop();
            isVisualizationRunning = false;
            isVisualizationPaused = true;
            pauseButton.setGraphic(createIcon(Feather.PLAY, 16));
            updateStatusStepButton();
        } else {
            isVisualizationRunning = true;
            isVisualizationPaused = false;
            pauseButton.setGraphic(createIcon(Feather.PAUSE, 16));
            updateStatusStepButton();
            playNextStepAutomatically();
        }
    }

    @FXML
    private void handleNextStepButton() {
        if (!nextVisualizationStep()) return;
        displayCurrentStep();
        updateStatusStepButton();
    }

    @FXML
    private void handlePreviousStepButton() {
        if (!previousVisualizationStep()) return;
        displayCurrentStep();
        updateStatusStepButton();
    }

    public void updateStatusStepButton() {
        nextStepButton.setDisable(!isVisualizationPaused || !hasNextVisualizationStep());
        prevStepButton.setDisable(!isVisualizationPaused || !hasPreviousVisualizationStep());
    }

    private void updateTraceLayout(String algorithm) {
        boolean isDijkstra = "Moore Dijkstra".equals(algorithm);
        traversalTraceBox.setVisible(!isDijkstra);
        traversalTraceBox.setManaged(!isDijkstra);
        dijkstraTraceBox.setVisible(isDijkstra);
        dijkstraTraceBox.setManaged(isDijkstra);
    }

    private boolean isDijkstraVisualization() {
        return "Moore Dijkstra".equals(
                algorithmComboBox.getValue()
        );
    }

    private boolean hasNextVisualizationStep() {
        return isDijkstraVisualization()
                ? algorithmController.hasNextDijkstraStep()
                : algorithmController.hasNextStep();
    }

    private boolean hasPreviousVisualizationStep() {
        return isDijkstraVisualization()
                ? algorithmController.hasPreviousDijkstraStep()
                : algorithmController.hasPreviousStep();
    }

    private boolean nextVisualizationStep() {
        return isDijkstraVisualization()
                ? algorithmController.nextDijkstraStep()
                : algorithmController.nextStep();
    }

    private boolean previousVisualizationStep() {
        return isDijkstraVisualization()
                ? algorithmController.previousDijkstraStep()
                : algorithmController.previousStep();
    }

    private void resetVisualizationStep() {
        if (isDijkstraVisualization()) {
            algorithmController.resetDijkstraStep();
        } else {
            algorithmController.resetStep();
        }
    }

    // GRAPH FILE
    @FXML
    private void handleSaveGraph() {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Save Graph");
        fileChooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("JSON Files (*.json)", "*.json"));
        fileChooser.setInitialFileName("graph.json");
        File file = fileChooser.showSaveDialog(
                graphPane.getScene().getWindow()
        );
        if (file == null) {
            return;
        }
        try {
            graphJsonService.exportToJson(
                    graphEditorController.getGraph(),
                    file.toPath()
            );
            showNotification("Graph saved successfully!");
        } catch (IOException e) {
            showNotification(
                    "Failed to save graph: " + e.getMessage()
            );
        }
    }


    @FXML
    private void handleOpenGraph() {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Open Graph");
        fileChooser.getExtensionFilters().add(
                new FileChooser.ExtensionFilter("JSON Files (*.json)", "*.json"));
        File file = fileChooser.showOpenDialog(graphPane.getScene().getWindow());
        if (file == null) {
            return;
        }
        try {
            GraphData data = graphJsonService.importFromJson(file.toPath());
            graphEditorController.loadGraphData(data);
            showNotification("Graph opened successfully!");
        } catch (IOException | JsonParseException
                 | IllegalArgumentException e) {
            showNotification("Failed to open graph: " + e.getMessage());
        }
    }

    @FXML
    private void handleApplyGraphText() {
        try {
            GraphData data = graphTextService.parse(graphTextArea.getText(), graphPane.getWidth(), graphPane.getHeight());
            graphEditorController.loadGraphData(data);
            showNotification("Graph updated successfully!");
        } catch (IllegalArgumentException e) {
            showNotification(
                    "Invalid graph text: " + e.getMessage()
            );
        }
    }

    @FXML
    private void handleOpenTXT() {
        FileChooser chooser = new FileChooser();
        chooser.setTitle("Open Graph TXT");
        chooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("Text Files (*.txt)", "*.txt"));
        File file = chooser.showOpenDialog(graphPane.getScene().getWindow());
        if (file == null) return;
        try {
            String text = Files.readString(
                    file.toPath(),
                    StandardCharsets.UTF_8
            );
            GraphData data = graphTextService.parse(text, graphPane.getWidth(), graphPane.getHeight());
            graphEditorController.loadGraphData(data);
            graphTextArea.setText(text);
            showNotification("TXT imported successfully!");
        } catch (IOException | IllegalArgumentException e) {
            showNotification(
                    "Failed to import TXT: " + e.getMessage()
            );
        }
    }

    @FXML
    private void handleSaveTXT() {
        FileChooser chooser = new FileChooser();
        chooser.setTitle("Export Graph TXT");
        chooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("Text Files (*.txt)", "*.txt"));
        chooser.setInitialFileName("graph.txt");
        File file = chooser.showSaveDialog(graphPane.getScene().getWindow());
        if (file == null) return;
        try {
            String text = graphTextService.toText(graphEditorController.getGraph());
            Files.writeString(file.toPath(), text, StandardCharsets.UTF_8);
            showNotification("TXT exported successfully!");
        } catch (IOException e) {
            showNotification(
                    "Failed to export TXT: " + e.getMessage()
            );
        }
    }

    @FXML
    private void handleExportPNG() {
        if (graphEditorController.getGraph().getSize() == 0) {
            showNotification("Graph is empty!");
            return;
        }
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Export Graph as PNG");
        fileChooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("PNG Image (*.png)", "*.png"));
        fileChooser.setInitialFileName("graph.png");
        File file = fileChooser.showSaveDialog(graphPane.getScene().getWindow());
        if (file == null) {
            return;
        }

        try {
            double exportScale = 3.0;
            int padding = 60;
            SnapshotParameters parameters = new SnapshotParameters();
            parameters.setFill(Color.WHITE);
            parameters.setTransform(Transform.scale(exportScale, exportScale));

            WritableImage image = graphContent.snapshot(parameters, null);
            BufferedImage graphImage = SwingFXUtils.fromFXImage(image, null);
            int paddingPixels = (int) Math.ceil(padding * exportScale);

            int width = graphImage.getWidth() + paddingPixels * 2;
            int height = graphImage.getHeight() + paddingPixels * 2;

            BufferedImage finalImage = new BufferedImage(width, height, BufferedImage.TYPE_INT_RGB);

            Graphics2D graphics = finalImage.createGraphics();
            try {
                graphics.setColor(java.awt.Color.WHITE);
                graphics.fillRect(0, 0, width, height);

                graphics.drawImage(graphImage, paddingPixels, paddingPixels, null);
            } finally {
                graphics.dispose();
            }
            boolean success = ImageIO.write(
                    finalImage, "png", file
            );
            if (!success) {
                throw new IOException("PNG writer is unavailable.");
            }
            showNotification("Graph exported successfully!");
        } catch (IOException | IllegalArgumentException e) {
            showNotification(
                    "Failed to export PNG: " + e.getMessage()
            );
        }
    }

    // ALGORITHMS EXPORT
    @FXML
    private void handleExportTrace() {
        String algorithm = algorithmComboBox.getValue();
        Vertex source = sourceComboBox.getValue();
        Vertex target = targetComboBox.getValue();
        if (algorithm == null || "Count Component".equals(algorithm)) {
            showNotification("Select DFS, BFS or Moore Dijkstra!");
            return;
        }
        if (source == null ||
                ("Moore Dijkstra".equals(algorithm) && target == null)) {
            showNotification("Select the required vertices!");
            return;
        }

        FileChooser chooser = new FileChooser();
        chooser.setTitle("Export Execution Trace");
        chooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("Text Files (*.txt)", "*.txt"));
        chooser.setInitialFileName(algorithm.toLowerCase().replace(" ", "_") + "_trace.txt");
        File file = chooser.showSaveDialog(graphPane.getScene().getWindow());
        if (file == null) return;
        try {
            new AlgorithmTraceExporter().export(graphEditorController.getGraph(), algorithm, source, target, file.toPath());
            showNotification("Execution trace exported successfully!");
        } catch (IOException | IllegalArgumentException | ArithmeticException e) {
            showNotification("Export failed: " + e.getMessage());
        }
    }

    @FXML
    private void handleExportAlgorithmPNG() {
        if (isVisualizationRunning) {
            showNotification("Pause or complete the visualization before exporting!");
            return;
        }
        String algorithm = algorithmComboBox.getValue();
        Vertex source = sourceComboBox.getValue();
        Vertex target = targetComboBox.getValue();
        if (algorithm == null || graphEditorController.getGraph().getSize() == 0) {
            showNotification("Select an algorithm and create a graph first!");
            return;
        }
        if (!"Count Component".equals(algorithm) && source == null) {
            showNotification("Please select a source vertex!");
            return;
        }
        if ("Moore Dijkstra".equals(algorithm) && target == null) {
            showNotification("Please select a target vertex!");
            return;
        }
        List<String> information = new ArrayList<>();
        List<String[]> rows = new ArrayList<>();
        String[] headers;
        try {
            switch (algorithm) {
                case "DFS", "BFS" -> {
                    List<Vertex> traversal = "DFS".equals(algorithm)
                            ? algorithmController.normalDFS(source)
                            : algorithmController.normalBFS(source);

                    graphEditorController.highlightTraversal(traversal);

                    information.add("Source: " + source.getLabel());
                    information.add("Visited Count: " + traversal.size());
                    information.add("Traversal Order: " + formatVertexPath(traversal));

                    headers = new String[]{"Order", "Vertex"};

                    for (int i = 0; i < traversal.size(); i++) {
                        rows.add(new String[]{String.valueOf(i + 1), traversal.get(i).getLabel()});
                    }
                }

                case "Count Component" -> {
                    List<List<Vertex>> components = algorithmController.findConnectedComponents();
                    graphEditorController.highlightComponents(components);

                    information.add("Total Connected Components: " + components.size());
                    headers = new String[]{"Component", "Vertex Count", "Vertices"};

                    for (int i = 0; i < components.size(); i++) {
                        List<Vertex> vertices = components.get(i);
                        rows.add(new String[]{"Component " + (i + 1), String.valueOf(vertices.size()), formatVertexPath(vertices)});
                    }
                }

                case "Moore Dijkstra" -> {
                    DijkstraResult result = algorithmController.normalDijkstra(source, target);
                    graphEditorController.highlightShortestPath(result.getShortestPath());

                    information.add("Source: " + source.getLabel());
                    information.add("Target: " + target.getLabel());
                    information.add("Shortest Path: " + (result.isReachable() ? formatVertexPath(result.getShortestPath()) : "No path found"));
                    information.add("Total Distance: " + (result.isReachable() ? result.getTotalDistance() : "INF"));

                    headers = new String[]{"Vertex", "Distance", "Previous"};

                    List<Vertex> vertices = new ArrayList<>(result.getDistances().keySet());
                    vertices.sort(Comparator.comparing(Vertex::getLabel));

                    for (Vertex vertex : vertices) {
                        int distance = result.getDistances().get(vertex);
                        Vertex previous = result.getPrevious().get(vertex);

                        rows.add(new String[]{
                                vertex.getLabel(),
                                distance == Integer.MAX_VALUE ? "INF" : String.valueOf(distance),
                                previous == null ? "-" : previous.getLabel()
                        });
                    }
                }

                default -> {
                    showNotification("Unsupported algorithm!");
                    return;
                }
            }

            FileChooser chooser = new FileChooser();
            chooser.setTitle("Export Algorithm Result");
            chooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("PNG Image (*.png)", "*.png"));
            chooser.setInitialFileName(algorithm.toLowerCase().replace(" ", "_") + "_result.png");

            File file = chooser.showSaveDialog(graphPane.getScene().getWindow());
            if (file == null) return;

            new AlgorithmImageExporter().export(graphContent, algorithm, information, headers, rows, file.toPath());
            showNotification("Algorithm result exported successfully!");

        } catch (IOException | IllegalArgumentException | ArithmeticException e) {
            showNotification("Export failed: " + e.getMessage());
        } finally {
            if (executionTraceTab.isSelected() && resultPanel.getParent() != null) {
                displayCurrentStep();
            }
        }
    }

    private String formatVertexPath(List<Vertex> vertices) {
        if (vertices.isEmpty()) return "-";
        return vertices.stream().map(Vertex::getLabel).collect(java.util.stream.Collectors.joining(" -> "));
    }

    // Exercise
    private void initializeExercise() {
        exerciseSourceComboBox.setConverter(sourceComboBox.getConverter());

        Label title = new Label("Moore-Dijkstra Exercise - Answer Table");
        title.getStyleClass().add("subHeadingLabel");

        Label instruction = new Label("Enter distance/previous in each cell. Use oo for infinity and * for settled vertices.");
        instruction.setWrapText(true);

        exerciseTable.setHgap(6);
        exerciseTable.setVgap(6);
        exerciseTable.setStyle("-fx-padding: 10;");

        ScrollPane tableScrollPane = new ScrollPane(exerciseTable);
        tableScrollPane.setFitToHeight(false);
        tableScrollPane.setFitToWidth(false);
        tableScrollPane.setPannable(true);
        VBox.setVgrow(tableScrollPane, Priority.ALWAYS);

        Button checkButton = new Button("Check Answer");
        checkButton.setOnAction(event -> handleCheckExercise());

        Button showButton = new Button("Show Answer");
        showButton.setOnAction(event -> handleShowExerciseAnswer());

        HBox exerciseButtons = new HBox(8, checkButton, showButton);
        exerciseWorkspace.getChildren().addAll(title, instruction, tableScrollPane, exerciseButtons);

        Button exportPNG = new Button("Export PNG");
        exportPNG.setOnAction(event -> handleExportExercise(true));

        Button exportTXT = new Button("Export TXT");
        exportTXT.setOnAction(event -> handleExportExercise(false));

        HBox exportButtons = new HBox(8, exportPNG, exportTXT);
        exportPNG.setMaxWidth(Double.MAX_VALUE);
        exportTXT.setMaxWidth(Double.MAX_VALUE);

        HBox.setHgrow(exportPNG, Priority.ALWAYS);
        HBox.setHgrow(exportTXT, Priority.ALWAYS);

        exercisePanel.getChildren().add(exercisePanel.getChildren().size() - 1, exportButtons);


        exerciseWorkspace.setPadding(new javafx.geometry.Insets(12));
        exerciseWorkspace.setMinHeight(0);

        exerciseVertexSpinner = new Spinner<>(4, 8, 6);
        exerciseVertexSpinner.setId("exerciseVertexSpinner");
        exerciseVertexSpinner.setEditable(false);
        exerciseVertexSpinner.setPrefWidth(80);

        Label vertexLabel = new Label("Vertices:");

        Button generateButton = new Button("Generate Random Graph");
        generateButton.setMaxWidth(Double.MAX_VALUE);
        generateButton.setOnAction(event -> handleGenerateRandomGraph());

        HBox randomControls = new HBox(8, vertexLabel, exerciseVertexSpinner);
        randomControls.setAlignment(javafx.geometry.Pos.CENTER_LEFT);

        exercisePanel.getChildren().add(5, randomControls);
        exercisePanel.getChildren().add(6, generateButton);

        refreshExerciseVertices();
    }

    private void refreshExerciseVertices() {
        Vertex selected = exerciseSourceComboBox.getValue();
        exerciseSourceComboBox.getItems().setAll(graphEditorController.getGraph().getVertexList());

        if (selected != null && exerciseSourceComboBox.getItems().contains(selected)) {
            exerciseSourceComboBox.setValue(selected);
        } else {
            exerciseSourceComboBox.setValue(null);
        }
    }


    private void buildExerciseTable() {
        exerciseTable.getChildren().clear();
        exerciseAnswers.clear();
        exerciseExpectedAnswers.clear();


        List<Vertex> vertices = new ArrayList<>(graphEditorController.getGraph().getVertexList());
        vertices.sort(Comparator.comparing(Vertex::getLabel));

        Label iterationHeader = new Label("Iteration");
        iterationHeader.setMinWidth(90);
        iterationHeader.setStyle("-fx-font-weight: bold;");
        exerciseTable.add(iterationHeader, 0, 0);

        for (int col = 0; col < vertices.size(); col++) {
            Label header = new Label(vertices.get(col).getLabel());
            header.setMinWidth(90);
            header.setStyle("-fx-font-weight: bold; -fx-alignment: center;");
            exerciseTable.add(header, col + 1, 0);
        }

        for (int row = 0; row < vertices.size(); row++) {
            String rowTitle = row == 0 ? "Initialize" : String.valueOf(row);
            Label iterationLabel = new Label(rowTitle);
            iterationLabel.setMinWidth(90);
            exerciseTable.add(iterationLabel, 0, row + 1);

            List<TextField> answerRow = new ArrayList<>();

            for (int col = 0; col < vertices.size(); col++) {
                TextField field = new TextField();
                field.setPromptText("π/p");
                field.setPrefWidth(95);
                field.setMinWidth(95);

                exerciseTable.add(field, col + 1, row + 1);
                answerRow.add(field);
            }

            exerciseAnswers.add(answerRow);
        }
    }


    @FXML
    private void handleUseCurrentGraph() {
        if (graphEditorController.getGraph().getSize() < 2) {
            showNotification("Graph must contain at least 2 vertices!");
            return;
        }
        Vertex source = exerciseSourceComboBox.getValue();
        if (source == null) {
            showNotification("Please select a source vertex!");
            return;
        }
        exerciseSource = source;
        buildExerciseTable();
        exerciseExpectedAnswers = exerciseService.generateAnswer(graphEditorController.getGraph(), source);
        exerciseStatusLabel.setText("Exercise generated. Source: " + source.getLabel());
        showNotification("Exercise generated successfully!");
    }


    private void handleExportExercise(boolean png) {
        if (exerciseSource == null || exerciseExpectedAnswers.isEmpty()) {
            showNotification("Generate an exercise first!");
            return;
        }

        List<Vertex> vertices = new ArrayList<>(graphEditorController.getGraph().getVertexList());
        vertices.sort(Comparator.comparing(Vertex::getLabel));

        List<List<String>> userAnswers = new ArrayList<>();
        for (List<TextField> row : exerciseAnswers) {
            List<String> values = new ArrayList<>();
            for (TextField field : row) values.add(field.getText().trim());
            userAnswers.add(values);
        }

        FileChooser chooser = new FileChooser();
        chooser.setTitle("Export Moore-Dijkstra Exercise");
        chooser.getExtensionFilters().add(new FileChooser.ExtensionFilter(png ? "PNG Image (*.png)" : "Text File (*.txt)", png ? "*.png" : "*.txt"));
        chooser.setInitialFileName(png ? "dijkstra_exercise.png" : "dijkstra_exercise.txt");

        File file = chooser.showSaveDialog(graphPane.getScene().getWindow());
        if (file == null) return;

        try {
            ExerciseExporter exporter = new ExerciseExporter();

            if (png) {
                exporter.exportPNG(graphContent, exerciseSource, vertices, userAnswers, exerciseExpectedAnswers, file.toPath());
            } else {
                exporter.exportTXT(exerciseSource, vertices, userAnswers, exerciseExpectedAnswers, file.toPath());
            }

            showNotification("Exercise exported successfully!");
        } catch (IOException | IllegalArgumentException e) {
            showNotification("Export failed: " + e.getMessage());
        }
    }


    private String normalizeExerciseAnswer(String value) {
        String text = value.trim().toUpperCase(java.util.Locale.ROOT).replaceAll("\\s+", "");
        text = text.replace("∞", "OO").replace("INF", "OO");

        if (text.equals("*") || text.isEmpty()) return text;
        if (!text.contains("/")) text += "/-";

        String[] parts = text.split("/", -1);
        if (parts.length != 2) return text;

        String parent = parts[1].equals("-1") || parts[1].isEmpty() ? "-" : parts[1];
        return parts[0] + "/" + parent;
    }


    private void handleCheckExercise() {
        if (exerciseSource == null || exerciseExpectedAnswers.isEmpty()) {
            showNotification("Generate an exercise first!");
            return;
        }
        List<Vertex> vertices = new ArrayList<>(graphEditorController.getGraph().getVertexList());
        vertices.sort(Comparator.comparing(Vertex::getLabel));
        Map<Vertex, String> currentValues = new HashMap<>();
        int correct = 0;
        int total = 0;
        for (int row = 0; row < exerciseAnswers.size(); row++) {
            Map<Vertex, String> expectedRow = exerciseExpectedAnswers.get(row);

            for (int col = 0; col < vertices.size(); col++) {
                Vertex vertex = vertices.get(col);
                TextField field = exerciseAnswers.get(row).get(col);
                field.setStyle("");

                if (row > 0 && expectedRow.isEmpty()) continue;

                String expected = expectedRow.getOrDefault(vertex, "");
                String actual = normalizeExerciseAnswer(field.getText());

                if (!expected.isEmpty() && !expected.equals("*")) {
                    currentValues.put(vertex, expected);
                }

                boolean isCorrect = actual.equals(normalizeExerciseAnswer(expected));

                // Unchanged cells may be blank or repeat the current value
                if (expected.isEmpty()) {
                    String current = currentValues.getOrDefault(vertex, "");
                    isCorrect = actual.isEmpty() || actual.equals(normalizeExerciseAnswer(current));
                }

                field.setStyle(isCorrect
                        ? "-fx-background-color: #DCFCE7; -fx-border-color: #22C55E;"
                        : "-fx-background-color: #FEE2E2; -fx-border-color: #EF4444;");

                if (isCorrect) correct++;
                total++;
            }
        }

        exerciseStatusLabel.setText("Exercise Result: " + correct + "/" + total + " correct cells.");
    }


    private void handleShowExerciseAnswer() {
        if (exerciseSource == null || exerciseExpectedAnswers.isEmpty()) {
            showNotification("Generate an exercise first!");
            return;
        }

        List<Vertex> vertices = new ArrayList<>(graphEditorController.getGraph().getVertexList());
        vertices.sort(Comparator.comparing(Vertex::getLabel));

        GridPane answerGrid = new GridPane();
        answerGrid.setHgap(4);
        answerGrid.setVgap(4);
        answerGrid.setPadding(new javafx.geometry.Insets(12));

        for (int row = 0; row <= exerciseExpectedAnswers.size(); row++) {
            for (int col = 0; col <= vertices.size(); col++) {
                String value;

                if (row == 0) {
                    value = col == 0 ? "Iteration" : vertices.get(col - 1).getLabel();
                } else if (col == 0) {
                    value = row == 1 ? "Initialize" : String.valueOf(row - 1);
                } else {
                    value = exerciseExpectedAnswers.get(row - 1).getOrDefault(vertices.get(col - 1), "");
                }

                Label cell = new Label(value);
                cell.setMinSize(95, 36);
                cell.setPrefWidth(100);
                cell.setAlignment(javafx.geometry.Pos.CENTER);
                cell.setStyle(row == 0 || col == 0
                        ? "-fx-background-color: #E4E4E7; -fx-font-weight: bold; -fx-font-size: 14px;"
                        : "-fx-background-color: #F4F4F5; -fx-font-size: 14px;");

                answerGrid.add(cell, col, row);
            }
        }

        ScrollPane scrollPane = new ScrollPane(answerGrid);
        scrollPane.setFitToWidth(false);
        scrollPane.setPannable(true);
        scrollPane.setPrefViewportHeight(420);

        Dialog<Void> dialog = new Dialog<>();
        dialog.setTitle("Exercise Answer");
        dialog.setHeaderText("Moore-Dijkstra - Source: " + exerciseSource.getLabel());
        dialog.getDialogPane().setContent(scrollPane);
        dialog.getDialogPane().getButtonTypes().add(ButtonType.CLOSE);
        dialog.getDialogPane().setPrefWidth(900);
        dialog.showAndWait();
    }


    private void handleGenerateRandomGraph() {
        int n = exerciseVertexSpinner.getValue();

        if (graphEditorController.getGraph().getSize() > 0) {
            Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
            confirm.setTitle("Generate Random Graph");
            confirm.setHeaderText("Replace the current graph?");
            confirm.setContentText("The current graph and exercise answers will be cleared.");

            if (confirm.showAndWait().orElse(ButtonType.CANCEL) != ButtonType.OK) return;
        }

        try {
            String text = randomGraphGenerator.generate(n);
            GraphData data = graphTextService.parse(text, graphPane.getWidth(), graphPane.getHeight());

            graphEditorController.loadGraphData(data);

            refreshExerciseVertices();
            exerciseSourceComboBox.getSelectionModel().selectFirst();

            handleUseCurrentGraph();
            showNotification("Random graph generated successfully!");

        } catch (IllegalArgumentException | ArithmeticException e) {
            showNotification("Failed to generate graph: " + e.getMessage());
        }
    }


}


