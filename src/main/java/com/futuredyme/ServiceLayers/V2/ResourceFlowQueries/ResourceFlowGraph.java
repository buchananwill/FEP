package com.futuredyme.ServiceLayers.V2.ResourceFlowQueries;

import org.jetbrains.annotations.NotNull;
import org.jgrapht.Graph;
import org.jgrapht.alg.flow.EdmondsKarpMFImpl;
import org.jgrapht.graph.DefaultDirectedWeightedGraph;
import org.jgrapht.graph.DefaultWeightedEdge;

import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;

public class ResourceFlowGraph implements ResourceFlowGraphInterface {

    private final Graph<Integer, DefaultWeightedEdge> graph = new DefaultDirectedWeightedGraph<>(DefaultWeightedEdge.class);
    private final AtomicInteger internalIndexCounter = new AtomicInteger();
    private final Map<Long, Integer> resourceIndexMap = new HashMap<>();
    private final Map<Long, Integer> taskIndexMap = new HashMap<>();
    private final int sourceIndex;
    private final int sinkIndex;
    private Set<DefaultWeightedEdge> edgeAccessCache = new HashSet<>(0);

    @Override
    public void resetEdgeAccessCache() {
        edgeAccessCache.clear();
    }

    @Override
    public void setCachedEdgesToWeightZero() {
        edgeAccessCache.forEach(edge -> graph.setEdgeWeight(edge, 0));
    }

    public ResourceFlowGraph() {
        sourceIndex = nextInternalIndex();
        sinkIndex = nextInternalIndex();
        // Create Source and Sink nodes
        graph.addVertex(sourceIndex);
        graph.addVertex(sinkIndex);
    }

    private int nextInternalIndex() {
        return internalIndexCounter.incrementAndGet();
    }

    @Override
    public void setTaskLoad(Long taskId, double load) {
        Integer taskIndex = taskIndexMap.get(taskId);
        DefaultWeightedEdge edge = graph.getEdge(sourceIndex, taskIndex);
        graph.setEdgeWeight(edge, load);
        edgeAccessCache.add(edge);
    }

    @Override
    public void addResourceIfNotPresent(Long baseResourceId, int capacity) {
        if (resourceIndexMap.containsKey(baseResourceId)) {
            setMaxResourceCapacity(baseResourceId, capacity);
        } else {
            addResource(baseResourceId, capacity);
        }
    }

    @Override
    public void addResource(Long resourceId, double capacity) {
        if (resourceIndexMap.containsKey(resourceId)) throw new IllegalArgumentException(String.format("Duplicate resource identifer %d", resourceId));
        int resourceIndex = nextInternalIndex();
        resourceIndexMap.put(resourceId, resourceIndex);
        graph.addVertex(resourceIndex);
        DefaultWeightedEdge defaultWeightedEdge = graph.addEdge(resourceIndex, sinkIndex);
        graph.setEdgeWeight(defaultWeightedEdge, capacity);
    }

    @Override
    public void addResource(Long resourceId) {
        addResource(resourceId, 1);
    }

    @Override
    public void addTask(Long taskId, double load) {
        if (taskIndexMap.containsKey(taskId)) throw new IllegalArgumentException(String.format("Duplicate task identifer %d", taskId));
        int taskIndex = nextInternalIndex();
        taskIndexMap.put(taskId, taskIndex);
        graph.addVertex(taskIndex);
        DefaultWeightedEdge defaultWeightedEdge = graph.addEdge(sourceIndex, taskIndex);
        graph.setEdgeWeight(defaultWeightedEdge, load);
    }

    @Override
    public void addTask(Long taskId) {
        addTask(taskId, 1);
    }

    public void addTasks(Set<Long> taskIds) {
        taskIds.forEach(this::addResource);
    }

    @Override
    public void addTaskResourcePath(Long taskId, Long resourceId, double capacity) {
        Integer taskIndex = taskIndexMap.get(taskId);
        Integer resourceIndex = resourceIndexMap.get(resourceId);
        DefaultWeightedEdge defaultWeightedEdge = null;
        try {
            defaultWeightedEdge = graph.addEdge(taskIndex, resourceIndex);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
        graph.setEdgeWeight(defaultWeightedEdge, capacity);
    }

    @Override
    public void addTaskResourcePath(@NotNull Long taskId, @NotNull Long resourceId) {
        if (taskId == null || resourceId == null) throw new IllegalArgumentException("task and resource IDs mus be non-null.");
        addTaskResourcePath(taskId, resourceId, 1);
    }

    @Override
    public double computeMaxFlow() {
        EdmondsKarpMFImpl<Integer, DefaultWeightedEdge> maxFlow = new EdmondsKarpMFImpl<>(graph);
        return maxFlow.calculateMaximumFlow(sourceIndex, sinkIndex);
    }

    @Override
    public void addResources(Set<Long> resourceIdSet) {
        resourceIdSet.forEach(this::addResource);
    }

    @Override
    public void setMaxResourceCapacity(Long resourceId, int capacity) {
        graph.setEdgeWeight(resourceIndexMap.get(resourceId), sinkIndex, capacity);
    }
}
