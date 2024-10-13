package com.futuredyme.Algorithms.HungarianAuction.Method;

import com.futuredyme.Algorithms.HungarianAuction.TaskElements.TaskRequest;
import com.futuredyme.Algorithms.HungarianAuction.TaskElements.TaskSource;
import com.futuredyme.Algorithms.HungarianAuction.WorkerElements.WorkerGrouping;

import java.util.Comparator;
import java.util.List;

public class AssignmentComparatorBuilder<T extends TaskSource<T, W>, W extends WorkerGrouping<T, W>> {


    private final List<WorkerGrouping<T, W>> workers;
    private final List<TaskRequest<T, W>> taskRequests;

    public AssignmentComparatorBuilder(List<WorkerGrouping<T,W>> workers, List<TaskRequest<T,W>> taskRequests) {
        this.workers = workers;
        this.taskRequests = taskRequests;
    }

    public Comparator<Assignment<T, W>> build() {
        return (assignment1, assignment2) -> {
            int crossedSum1 = getSumOfRowAndColumnForAssignment(assignment1);
            int crossedSum2 = getSumOfRowAndColumnForAssignment(assignment2);
            if (crossedSum1 == crossedSum2) return assignment1.hashCode() - assignment2.hashCode();
            else return Integer.compare(crossedSum1, crossedSum2);
        };
    }


    private int getSumOfRowAndColumnForAssignment(Assignment<T, W> assignment) {
        int sum = 0;
        TaskRequest<T, W> task = assignment.task();
        WorkerGrouping<T, W> tWorkerGrouping = assignment.workerGrouping();
        for (WorkerGrouping<T, W> worker : this.workers) {
            int cost = task.getCost(worker);
            if (cost < Integer.MAX_VALUE)
                sum += cost;
        }
        for (TaskRequest<T, W> taskRequest : this.taskRequests) {
            if (taskRequest == task) continue;
            int cost = taskRequest.getCost(tWorkerGrouping);
            if (cost < Integer.MAX_VALUE)
                sum += cost;
        }
        return sum;
    }
}
