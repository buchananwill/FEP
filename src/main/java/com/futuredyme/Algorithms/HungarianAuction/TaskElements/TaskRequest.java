package com.futuredyme.Algorithms.HungarianAuction.TaskElements;

import com.futuredyme.Algorithms.HungarianAuction.WorkerElements.Worker;
import com.futuredyme.Algorithms.HungarianAuction.WorkerElements.WorkerGrouping;

import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;

public class TaskRequest<T extends TaskSource<T,W>, W extends WorkerGrouping<T,W>> {
    private final TaskSource<T, W> taskSource;

    private static final AtomicInteger taskOfferingCounter = new AtomicInteger();

    private final EntryToken<T,W> entryToken;

    private final int id;

    private final Map<Worker<T,W>, TaskCost> mapWorkerTaskCost = new HashMap<>();
    private final Map<WorkerGrouping<T,W>, TaskCost> mapWorkerGroupingTaskCost = new HashMap<>();

    public TaskRequest(TaskSource<T,W> taskSource, EntryToken<T,W> token) {
        this.taskSource = taskSource;
        this.entryToken = token;
        id = taskOfferingCounter.incrementAndGet();
    }

    public TaskSource<T,W> getTaskSource() {
        return taskSource;
    }

    public double getCost(Worker<T,W> worker) {
        return mapWorkerTaskCost.getOrDefault(worker, new TaskCost(Double.POSITIVE_INFINITY)).getFinalValue();
    }

    public double getCost(WorkerGrouping<T,W> workerGrouping) {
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



    public void modifyValueSum(Worker<T,W> worker, double increase) {
        mapWorkerTaskCost.computeIfAbsent(worker, k -> new TaskCost()).modifySum(increase);
    }
    public void modifyValueSum(WorkerGrouping<T,W> worker, double increase) {
        mapWorkerGroupingTaskCost.computeIfAbsent(worker, k -> new TaskCost()).modifySum(increase);
    }

    public void modifyValueProduct(Worker<T,W> worker, double coefficient) {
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
        if (!(o instanceof TaskRequest<?, ?> that)) return false;
        return id == that.getId();
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    public void resetValueSum(Worker<T,W> eWorker) {
        mapWorkerTaskCost.computeIfAbsent(eWorker, k -> new TaskCost()).resetSum();
    }
    public void resetValueProduct(Worker<T,W> eWorker) {
        mapWorkerTaskCost.computeIfAbsent(eWorker, k -> new TaskCost()).resetProduct();
    }


    public void tenderCosts(Set<Worker<T,W>> unassignedWorkers) {

        for (Worker<T,W> worker:unassignedWorkers
             ) {
            tenderWorkerOffer(worker);
        }
    }
    public void tenderGroupingCosts(Set<WorkerGrouping<T,W>> unassignedWorkerGroupings) {

        for (WorkerGrouping<T,W> workerGrouping : unassignedWorkerGroupings
             ) {
            tenderWorkerGroupingOffer(workerGrouping);
        }
    }

    private void tenderWorkerOffer(Worker<T,W> worker) {
        TaskCost cost = worker.calculateBaseCost(this);
        if (cost.getFinalValue()==Double.POSITIVE_INFINITY)
            return;
        modifyValueSum(worker, cost.getFinalValue());
    }
    private void tenderWorkerGroupingOffer(WorkerGrouping<T,W> workerGrouping) {
        if (mapWorkerGroupingTaskCost.containsKey(workerGrouping))
            return;
        TaskCost cost = workerGrouping.calculateTotalCost(this);
        if (cost.getFinalValue()==Double.POSITIVE_INFINITY)
            return;
        modifyValueSum(workerGrouping, cost.getFinalValue());
    }


    public Map<Worker<T,W>, TaskCost> getWorkerMap() {
        return Collections.unmodifiableMap(new HashMap<>(mapWorkerTaskCost));
    }
    public Map<WorkerGrouping<T,W>, TaskCost> getWorkerGroupingMap() {
        return Collections.unmodifiableMap(new HashMap<>(mapWorkerGroupingTaskCost));
    }

    public boolean removeWorkerOffer(Worker<T,W> tWorker) {
        return (mapWorkerTaskCost.remove(tWorker)!=null);
    }
    public boolean removeWorkerGroupingOffer(WorkerGrouping<T,W> tWorker) {
        return (mapWorkerGroupingTaskCost.remove(tWorker)!=null);
    }

    public boolean noFiniteCostOffered() {
        return mapWorkerGroupingTaskCost.values().stream().allMatch(taskCost -> taskCost.getFinalValue()==Double.POSITIVE_INFINITY);
    }

    public EntryToken<T,W> getEntryToken() {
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
