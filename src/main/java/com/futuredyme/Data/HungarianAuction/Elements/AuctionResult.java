package com.futuredyme.Data.HungarianAuction.Elements;

import org.jetbrains.annotations.NotNull;

import java.time.LocalTime;
import java.util.List;
import java.util.Set;
import java.util.concurrent.atomic.AtomicInteger;

public class AuctionResult<T> {

    private final Set<Assignment<T>> assignmentSet;

    private final LocalTime timestamp;


    public AuctionResult(@NotNull Set<Assignment<T>> assignedWorkerGroupingList) {
        this.assignmentSet = Set.copyOf(assignedWorkerGroupingList);
        timestamp = LocalTime.now();
    }

    // getters
    public Set<Assignment<T>> getAssignmentSet() {
        return assignmentSet;
    }

    public List<WorkerGrouping<T>> getAssignedWorkers() {
        return this.assignmentSet.stream().map(Assignment::workerGrouping).toList();

    }


    public LocalTime getTimestamp() {
        return timestamp;
    }
}
