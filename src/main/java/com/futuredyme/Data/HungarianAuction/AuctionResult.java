package com.futuredyme.Data.HungarianAuction;

import java.util.List;
import java.util.Map;
import java.util.stream.Stream;

public class AuctionResult<T> {
    private final Map<TaskOffering<T>, WorkerGrouping<T>> taskOfferingsAssignments;


    public AuctionResult(Map<TaskOffering<T>, WorkerGrouping<T>> assignedWorkerGroupingMap) {
        this.taskOfferingsAssignments = assignedWorkerGroupingMap;

    }

    // getters
    public Map<TaskOffering<T>, WorkerGrouping<T>> getAssignedWorkerMap() {
        return taskOfferingsAssignments;
    }

    public List<WorkerGrouping<T>> getAssignedWorkers() {
        Stream<TaskOffering<T>> assignedTasks = this.taskOfferingsAssignments.keySet().stream();
        return assignedTasks.map(this.taskOfferingsAssignments::get).toList();
    }


}
