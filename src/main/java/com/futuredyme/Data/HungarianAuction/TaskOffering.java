package com.futuredyme.Data.HungarianAuction;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class TaskOffering<T> {
    private final T task;

    private final ConcurrentMap<Worker<T>, TaskCost> costMap = new ConcurrentHashMap<>();

    public TaskOffering(T task) {
        this.task = task;
    }

    public T getTask() {
        return task;
    }

    public double getCost(Worker<T> worker) {
        return costMap.getOrDefault(worker, new TaskCost(Double.POSITIVE_INFINITY)).getFinalValue();
    }

    public int countAvailableWorkers() {
        return costMap.size();
    }



    public void modifyValueSum(Worker<T> worker, double increase) {
        costMap.computeIfAbsent(worker, k -> new TaskCost()).modifySum(increase);
    }

    public void modifyValueProduct(Worker<T> worker, double coefficient) {
        costMap.computeIfAbsent(worker, k -> new TaskCost()).modifyProduct(coefficient);
    }

    @Override
    public String toString() {
        return "TaskOffering{" +
                "element=" + task +
                ", bids=" + costMap +
                '}';
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        TaskOffering<?> that = (TaskOffering<?>) o;
        return getTask().equals(that.getTask());
    }

    @Override
    public int hashCode() {
        return Objects.hash(getTask());
    }

    public void resetValueSum(Worker<T> eWorker) {
        costMap.computeIfAbsent(eWorker, k -> new TaskCost()).resetSum();
    }
    public void resetValueProduct(Worker<T> eWorker) {
        costMap.computeIfAbsent(eWorker, k -> new TaskCost()).resetProduct();
    }


    public void tenderCosts(Set<Worker<T>> unassignedWorkers) {

        for (Worker<T> worker:unassignedWorkers
             ) {
            tenderWorkerOffer(worker);
        }
    }

    private void tenderWorkerOffer(Worker<T> worker) {
        TaskCost cost = worker.calculateBaseCost(this);
        if (cost.getFinalValue()==Double.POSITIVE_INFINITY) return;
        modifyValueSum(worker, cost.getFinalValue());
    }


    public Map<Worker<T>, TaskCost> getWorkerMap() {
        return Collections.unmodifiableMap(new HashMap<>(costMap));
    }

    public boolean removeWorkerOffer(Worker<T> tWorker) {
        return (costMap.remove(tWorker)!=null);
    }
}
