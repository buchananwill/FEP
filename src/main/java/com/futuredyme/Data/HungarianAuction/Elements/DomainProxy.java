package com.futuredyme.Data.HungarianAuction.Elements;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

public class DomainProxy<T> implements WorkerGrouping<T>{

    private final int proxySize;
    private final Set<WorkerGrouping<T>> proxySet;
    Map<TaskOffering<T>, WorkerGrouping<T>> optimalWorkerMap = new HashMap<>();
    Map<TaskOffering<T>, TaskCost> bestCostMap = new HashMap<>();


    public DomainProxy(Set<WorkerGrouping<T>> proxySet, int proxySize) {
        this.proxySet = Set.copyOf(proxySet);
        this.proxySize = proxySize;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof DomainProxy<?> that)) return false;
        return proxySize == that.proxySize && Objects.equals(proxySet, that.proxySet);
    }

    @Override
    public int hashCode() {
        return Objects.hash(proxySize, proxySet);
    }

    @Override
    public Set<Worker<T>> getWorkerUnits() {
        return proxySet.stream().map(WorkerGrouping::getWorkerUnits).flatMap(Set::stream).collect(Collectors.toSet());
    }

    @Override
    public int getSize() {
        return proxySize;
    }

    @Override
    public TaskCost calculateMaxWorkerCost(TaskOffering<T> taskOffering) {
        return null;
    }

    @Override
    public TaskCost calculateMinWorkerCost(TaskOffering<T> taskOffering) {
        return null;
    }

    @Override
    public TaskCost calculateTotalCost(TaskOffering<T> taskOffering) {
        if (bestCostMap.containsKey(taskOffering)) return bestCostMap.get(taskOffering);
        for (WorkerGrouping<T> workerG : proxySet) {
            TaskCost taskCost = workerG.calculateTotalCost(taskOffering);
            if (!optimalWorkerMap.containsKey(taskOffering)) {
                bestCostMap.put(taskOffering, taskCost);
                optimalWorkerMap.put(taskOffering, workerG);
            } else if (taskCost.getFinalValue() < bestCostMap.get(taskOffering).getFinalValue()) {
                bestCostMap.put(taskOffering, taskCost);
                optimalWorkerMap.put(taskOffering, workerG);
            }
        }
        return bestCostMap.get(taskOffering);
    }

    public WorkerGrouping<T> getOptimalWorkerGrouping(TaskOffering<T> task) {
        return optimalWorkerMap.get(task);
    }
}
