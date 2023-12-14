package com.futuredyme.Data.HungarianAuction.TaskElements;

import com.futuredyme.Data.HungarianAuction.WorkerElements.Worker;
import com.futuredyme.Data.HungarianAuction.WorkerElements.WorkerGrouping;

import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;

public class TaskRequest<T> {
    private final TaskSource<T> taskSource;

    private static final AtomicInteger taskOfferingCounter = new AtomicInteger();

    private final EntryToken<T> entryToken;

    private final int id;

    private final Map<Worker<T>, TaskCost> mapWorkerTaskCost = new HashMap<>();
    private final Map<WorkerGrouping<T>, TaskCost> mapWorkerGroupingTaskCost = new HashMap<>();

    public TaskRequest(TaskSource<T> taskSource, EntryToken<T> token) {
        this.taskSource = taskSource;
        this.entryToken = token;
        id = taskOfferingCounter.incrementAndGet();
    }

    public TaskSource<T> getTaskSource() {
        return taskSource;
    }

    public double getCost(Worker<T> worker) {
        return mapWorkerTaskCost.getOrDefault(worker, new TaskCost(Double.POSITIVE_INFINITY)).getFinalValue();
    }

    public double getCost(WorkerGrouping<T> workerGrouping) {
        return mapWorkerGroupingTaskCost.getOrDefault(workerGrouping, new TaskCost(Double.POSITIVE_INFINITY)).getFinalValue();
    }

    public int getEntryTokenSize() {
        return entryToken.size();
    }



    public int countAvailableWorkers() {
        return mapWorkerTaskCost.size();
    }
    public int countAvailableWorkerGroupings() {
        return mapWorkerGroupingTaskCost.size();
    }



    public void modifyValueSum(Worker<T> worker, double increase) {
        mapWorkerTaskCost.computeIfAbsent(worker, k -> new TaskCost()).modifySum(increase);
    }
    public void modifyValueSum(WorkerGrouping<T> worker, double increase) {
        mapWorkerGroupingTaskCost.computeIfAbsent(worker, k -> new TaskCost()).modifySum(increase);
    }

    public void modifyValueProduct(Worker<T> worker, double coefficient) {
        mapWorkerTaskCost.computeIfAbsent(worker, k -> new TaskCost()).modifyProduct(coefficient);
    }

    @Override
    public String toString() {
        return "TaskOffering{" +
                "element=" + taskSource +
                ", bids=" + mapWorkerTaskCost +
                '}';
    }


    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof TaskRequest<?> that)) return false;
        return id == that.getId();
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    public void resetValueSum(Worker<T> eWorker) {
        mapWorkerTaskCost.computeIfAbsent(eWorker, k -> new TaskCost()).resetSum();
    }
    public void resetValueProduct(Worker<T> eWorker) {
        mapWorkerTaskCost.computeIfAbsent(eWorker, k -> new TaskCost()).resetProduct();
    }


    public void tenderCosts(Set<Worker<T>> unassignedWorkers) {

        for (Worker<T> worker:unassignedWorkers
             ) {
            tenderWorkerOffer(worker);
        }
    }
    public void tenderGroupingCosts(Set<WorkerGrouping<T>> unassignedWorkerGroupings) {

        for (WorkerGrouping<T> workerGrouping : unassignedWorkerGroupings
             ) {
            tenderWorkerGroupingOffer(workerGrouping);
        }
    }

    private void tenderWorkerOffer(Worker<T> worker) {
        TaskCost cost = worker.calculateBaseCost(this);
        if (cost.getFinalValue()==Double.POSITIVE_INFINITY)
            return;
        modifyValueSum(worker, cost.getFinalValue());
    }
    private void tenderWorkerGroupingOffer(WorkerGrouping<T> workerGrouping) {
        if (mapWorkerGroupingTaskCost.containsKey(workerGrouping))
            return;
        TaskCost cost = workerGrouping.calculateTotalCost(this);
        if (cost.getFinalValue()==Double.POSITIVE_INFINITY)
            return;
        modifyValueSum(workerGrouping, cost.getFinalValue());
    }


    public Map<Worker<T>, TaskCost> getWorkerMap() {
        return Collections.unmodifiableMap(new HashMap<>(mapWorkerTaskCost));
    }
    public Map<WorkerGrouping<T>, TaskCost> getWorkerGroupingMap() {
        return Collections.unmodifiableMap(new HashMap<>(mapWorkerGroupingTaskCost));
    }

    public boolean removeWorkerOffer(Worker<T> tWorker) {
        return (mapWorkerTaskCost.remove(tWorker)!=null);
    }
    public boolean removeWorkerGroupingOffer(WorkerGrouping<T> tWorker) {
        return (mapWorkerGroupingTaskCost.remove(tWorker)!=null);
    }

    public boolean noFiniteCostOffered() {
        return mapWorkerGroupingTaskCost.values().stream().allMatch(taskCost -> taskCost.getFinalValue()==Double.POSITIVE_INFINITY);
    }

    public EntryToken<T> getEntryToken() {
        return entryToken;
    }

    public void resetAllCosts() {
        mapWorkerGroupingTaskCost.clear();
        mapWorkerTaskCost.clear();
    }

    protected int getId() {
        return id;
    }

}
