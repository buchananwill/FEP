package com.futuredyme.Data.HungarianAuction;

import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Collectors;

public class WorkerPool<T> {
    private final static AtomicInteger workerPoolCounter = new AtomicInteger(0);

    private final int poolID;
    private final Set<Worker<T>> availableWorkers;

    private final Set<WorkerGrouping<T>> setValidWorkerGroupings = new HashSet<>();

    private final Set<Worker<T>> assignedWorkers;

    public WorkerPool(Set<? extends Worker<T>> availableWorkers) {
        this.availableWorkers = new HashSet<>(availableWorkers);
        assignedWorkers = new HashSet<>();
        poolID = workerPoolCounter.incrementAndGet();
    }

    public boolean assignWorker(Worker<T> worker) {
        if (availableWorkers.remove(worker)) {
            assignedWorkers.add(worker);
            return true;
        } else throw new IllegalStateException("Cannot assign " + worker + " - wasn't available.");
    }

    public int countAvailableWorkerGroupings(int groupingSize) {

        return availableWorkers.size();
    }


    public Set<Worker<T>> getAssignedWorkers() {
        return assignedWorkers;
    }

    public Set<WorkerGrouping<T>> getAvailableWorkerGroupings(int groupingSize) {
        // TODO check this logic
        HashSet<WorkerGrouping<T>> workerGroupings = new HashSet<>(setValidWorkerGroupings.stream() .filter(tWorkerGrouping -> tWorkerGrouping.getSize()==groupingSize).toList());
        HashSet<WorkerGrouping<T>> availableWorkerGroupings = new HashSet<>();
        for (WorkerGrouping<T> grouping:workerGroupings) {
            boolean addThisGrouping = true;
            for (Worker<T> worker:grouping.getWorkers()
                 ) {
                if (!availableWorkers.contains(worker)) {
                    addThisGrouping = false;
                    break;
                }
            }
                if (addThisGrouping) availableWorkerGroupings.add(grouping);
        }
        return availableWorkerGroupings;
//        return setValidWorkerGroupings.stream()
//                .filter(tWorkerGrouping -> tWorkerGrouping.getSize()==groupingSize)
//                .filter(workerGrouping -> availableWorkers.containsAll(workerGrouping.getWorkers()))
//                .collect(Collectors.toSet());
    }

    public void assignAll(List<WorkerGrouping<T>> assignedWorkers) {
        assignedWorkers.stream()
                .flatMap(workerGrouping -> workerGrouping.getWorkers().stream())
                .forEach(this::assignWorker);
    }

    public void unassignWorker(Worker<T> worker) {
        assignedWorkers.remove(worker);
        availableWorkers.add(worker);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        WorkerPool<?> that = (WorkerPool<?>) o;
        return poolID == that.poolID;
    }

    @Override
    public int hashCode() {
        return Objects.hash(poolID);
    }

    public boolean addValidWorkerGroupings(Set<WorkerGrouping<T>> lessonTimeWorkers) {
        return setValidWorkerGroupings.addAll(lessonTimeWorkers);
    }
}
