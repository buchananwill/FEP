package com.futuredyme.Data.HungarianAuction;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class WorkerPool<T> {
    private final Set<Worker<T>> availableWorkers;

    private final Set<Worker<T>> assignedWorkers;

    public WorkerPool(Set<? extends Worker<T>> availableWorkers) {
        this.availableWorkers = new HashSet<>(availableWorkers);
        assignedWorkers = new HashSet<>();
    }

    public void assignWorker(Worker<T> element) {
        if (availableWorkers.remove(element)) {
            assignedWorkers.add(element);
        } else throw new IllegalStateException("Cannot sell " + element + " wasn't for sale.");
    }

    public int countAvailableWorkers() {
        return availableWorkers.size();
    }


    public Set<Worker<T>> getAssignedWorkers() {
        return assignedWorkers;
    }

    public Set<Worker<T>> getAvailableWorkers() {
        return new HashSet<>(availableWorkers);
    }

    public void assignAll(List<Worker<T>> assignedWorkers) {
        assignedWorkers.forEach(this::assignWorker);
    }

    public void unassignWorker(Worker<T> worker) {
        assignedWorkers.remove(worker);
        availableWorkers.add(worker);
    }
}
