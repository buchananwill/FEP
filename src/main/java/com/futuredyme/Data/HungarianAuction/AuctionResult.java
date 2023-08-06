package com.futuredyme.Data.HungarianAuction;

import java.util.List;
import java.util.Map;
import java.util.stream.Stream;

public class AuctionResult<T> {
    private final Map<TaskOffering<T>, Worker<T>> taskOfferingsAssignments;


    public AuctionResult(Map<TaskOffering<T>, Worker<T>> assignedWorkerMap) {
        this.taskOfferingsAssignments = assignedWorkerMap;

    }

    // getters
    public Map<TaskOffering<T>, Worker<T>> getAssignedWorkerMap() {
        return taskOfferingsAssignments;
    }

    public List<Worker<T>> getAssignedWorkers() {
        Stream<TaskOffering<T>> assignedTasks = this.taskOfferingsAssignments.keySet().stream();
        return assignedTasks.map(this.taskOfferingsAssignments::get).toList();
    }


}
