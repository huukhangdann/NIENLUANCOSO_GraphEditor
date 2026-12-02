package com.example.nienluancoso_grapheditor.controller;

import com.example.nienluancoso_grapheditor.algorithm.*;
import com.example.nienluancoso_grapheditor.model.Graph;
import com.example.nienluancoso_grapheditor.model.Vertex;

import java.util.ArrayList;
import java.util.List;


public class AlgorithmController {
    private final Graph graph;
    private final ConnectedComponents connectedComponents;
    private final DepthFirstSearch depthFirstSearch;
    private final BreadthFirstSearch breadthFirstSearch;
    private final AlgorithmStepManager stepManager = new AlgorithmStepManager();
    private final Mooredijkstra mooredijkstra;

    public AlgorithmController(Graph graph){
        this.graph = graph;
        this.mooredijkstra = new Mooredijkstra();
        this.breadthFirstSearch = new BreadthFirstSearch();
        this.connectedComponents = new ConnectedComponents();
        this.depthFirstSearch = new DepthFirstSearch();
    }

    public List<List<Vertex>> findConnectedComponents() {
        return connectedComponents.execute(graph);
    }

    public List<Vertex> normalDFS(Vertex start){
        return depthFirstSearch.execute(graph, start);
    }

    public List<Vertex> normalBFS(Vertex start) {
        return breadthFirstSearch.execute(graph, start);
    }

    public List<Vertex> stepByStepDFS(Vertex start){
        List<Vertex> resultList = new ArrayList<>();
        List<AlgorithmStep> steps = depthFirstSearch.executeWithSteps(graph, start, resultList);
        stepManager.setSteps(steps);
        return resultList;
    }

    public List<Vertex> stepByStepBFS(Vertex start) {
        List<Vertex> resultList = new ArrayList<>();
        List<AlgorithmStep> steps =
                breadthFirstSearch.executeWithSteps(graph, start, resultList);
        stepManager.setSteps(steps);
        return resultList;
    }

    public DijkstraResult normalDijkstra(
            Vertex source,
            Vertex target
    ) {
        return mooredijkstra.execute(graph, source, target);
    }

    public AlgorithmStep getCurrentStep() {return stepManager.getCurrentStep();}
    public boolean hasNextStep(){ return stepManager.hasNext();}
    public boolean hasPreviousStep(){ return stepManager.hasPrevious();}
    public boolean nextStep() {return stepManager.next();}
    public boolean previousStep() {return stepManager.previous();}
    public void resetStep() {stepManager.reset();}
    public int getCurrentStepIndex(){return stepManager.getCurrentStepIndex();}
    public int getTotalSteps() {return stepManager.getTotalSteps();}

}
