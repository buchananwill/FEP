package com.futuredyme.Algorithms.HungarianAuction.Method.AssignmentProblem;

import com.futuredyme.Algorithms.HungarianAuction.Method.Assignment;
import com.futuredyme.Algorithms.HungarianAuction.Method.AssignmentProblemSolver;
import com.futuredyme.Algorithms.HungarianAuction.Method.Viability;
import com.futuredyme.Algorithms.HungarianAuction.TaskElements.TaskRequest;
import com.futuredyme.Algorithms.HungarianAuction.TaskElements.TaskSource;
import com.futuredyme.Algorithms.HungarianAuction.WorkerElements.WorkerGrouping;

import java.util.*;

public class SingletonAssignmentSolver<T extends TaskSource<T, W>, W extends WorkerGrouping<T, W>> implements AssignmentProblemSolver<T, W> {


    private final TaskRequest<T, W> twTaskRequest;
    private final List<WorkerGrouping<T, W>> workers;
    private final int taskSize;
    private Viability viability = null;

    public SingletonAssignmentSolver(TaskRequest<T, W> twTaskRequest, List<WorkerGrouping<T, W>> workers, int taskSize) {
        this.twTaskRequest = twTaskRequest;
        this.workers = new ArrayList<>(workers);
        this.taskSize = taskSize;

        computeBaseCosts();
        checkViability();
    }

    private void computeBaseCosts() {
        twTaskRequest.tenderGroupingCosts(new HashSet<>(workers));
        sortWorkersOnCost();
    }

    private void checkViability() {
        boolean atLeastOneCostIsFinite = twTaskRequest.getWorkerGroupingMap().values()
                .stream()
                .anyMatch(cost -> cost.getFinalValue() != Double.POSITIVE_INFINITY);
        if (atLeastOneCostIsFinite) {
            viability = Viability.LIVE;
        } else {
            viability = Viability.BASE_COSTS_CONTAINED_INFINITY_COLUMN;
        }
    }

    private void sortWorkersOnCost() {
        workers.sort(Comparator.comparing(w -> twTaskRequest.getWorkerGroupingMap().get(w).getFinalValue()));
    }

    /**
     * TODO: IN CONSTRUCTOR make a queue of workers based on cost (exclude infinity costs).
     * 1. Set the assignment to null
     * 2. If there is a worker in the queue, set the assignment to be that worker and remove from queue.
     * 3. If no workers are in the queue, return false.
     */
    @Override
    public boolean applyAlgorithm() {

        return false;
    }

    @Override
    public Set<Assignment<T, W>> getAssignedTasks() {
        return Set.of();
    }

    @Override
    public double getSumOfAssignmentCosts() {
        return 0;
    }

    @Override
    public Viability getViability() {
        return this.viability;
    }
}
