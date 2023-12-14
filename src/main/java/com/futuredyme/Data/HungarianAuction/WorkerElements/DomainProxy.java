package com.futuredyme.Data.HungarianAuction.WorkerElements;

import com.futuredyme.Data.HungarianAuction.TaskElements.TaskCost;
import com.futuredyme.Data.HungarianAuction.TaskElements.TaskRequest;

import java.util.*;
import java.util.stream.Collectors;

public class DomainProxy<T> implements WorkerGrouping<T> {
    @Override
    public void setScarcityFactor(double scarcityFactor) {

    }

    @Override
    public double getScarcityFactor() {
        return proxySet.stream().map(WorkerGrouping::getScarcityFactor).max(Comparator.naturalOrder()).orElse(Double.POSITIVE_INFINITY);
    }



    private final int proxySize;
    private final Set<WorkerGrouping<T>> proxySet;
    Map<TaskRequest<T>, WorkerGrouping<T>> optimalWorkerMap = new HashMap<>();
    Map<TaskRequest<T>, TaskCost> bestCostMap = new HashMap<>();


    public DomainProxy(Set<WorkerGrouping<T>> proxySet, int proxySize) {
        this.proxySet = Set.copyOf(proxySet);
        this.proxySize = proxySize;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof DomainProxy<?> that)) return false;
        return proxySize == that.getProxySize() && Objects.equals(proxySet, that.proxySet);
    }

    private int getProxySize() {
        return proxySize;
    }

    @Override
    public int hashCode() {
        return Objects.hash(proxySize, proxySet);
    }

    @Override
    public Set<Worker<T>> getWorkers() {
        return proxySet.stream().map(WorkerGrouping::getWorkers).flatMap(Set::stream).collect(Collectors.toSet());
    }

    @Override
    public int getSize() {
        return proxySize;
    }

    @Override
    public TaskCost calculateMaxWorkerCost(TaskRequest<T> taskRequest) {
        return null;
    }

    @Override
    public TaskCost calculateMinWorkerCost(TaskRequest<T> taskRequest) {
        return null;
    }

    @Override
    public TaskCost calculateTotalCost(TaskRequest<T> taskRequest) {
        if (bestCostMap.containsKey(taskRequest)) return bestCostMap.get(taskRequest);
        for (WorkerGrouping<T> workerG : proxySet) {
            TaskCost taskCost = workerG.calculateTotalCost(taskRequest);
            if (!optimalWorkerMap.containsKey(taskRequest)) {
                bestCostMap.put(taskRequest, taskCost);
                optimalWorkerMap.put(taskRequest, workerG);
            } else if (taskCost.getFinalValue() < bestCostMap.get(taskRequest).getFinalValue()) {
                bestCostMap.put(taskRequest, taskCost);
                optimalWorkerMap.put(taskRequest, workerG);
            }
        }
        return bestCostMap.get(taskRequest);
    }

    public WorkerGrouping<T> getOptimalWorkerGrouping(TaskRequest<T> task) {
        return optimalWorkerMap.get(task);
    }

    @Override
    public String toString() {
        return "DomainProxy{" +
                "proxySet=" + proxySet +
                '}';
    }
}
