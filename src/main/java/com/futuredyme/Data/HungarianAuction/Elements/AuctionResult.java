package com.futuredyme.Data.HungarianAuction.Elements;

import org.jetbrains.annotations.NotNull;

import java.util.List;
import java.util.Set;

public class AuctionResult<T> {

    private final Set<Assignment<T>> assignmentSet;


    public AuctionResult(@NotNull Set<Assignment<T>> assignedWorkerGroupingList) {
        this.assignmentSet = Set.copyOf(assignedWorkerGroupingList);

    }

    // getters
    public Set<Assignment<T>> getAssignmentSet() {
        return assignmentSet;
    }

    public List<WorkerGrouping<T>> getAssignedWorkers() {
        return this.assignmentSet.stream().map(Assignment::workerGrouping).toList();

    }


}
