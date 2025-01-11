package com.futuredyme.Algorithms.HungarianAuction.Method.AssignmentProblem;

import com.futuredyme.Algorithms.HungarianAuction.Method.Assignment;
import com.futuredyme.Algorithms.HungarianAuction.Method.AssignmentProblemSolver;
import com.futuredyme.Algorithms.HungarianAuction.Method.Viability;
import com.futuredyme.Algorithms.HungarianAuction.TaskElements.TaskCost;
import com.futuredyme.Algorithms.HungarianAuction.TaskElements.TaskRequest;
import com.futuredyme.Algorithms.HungarianAuction.TaskElements.TaskSource;
import com.futuredyme.Algorithms.HungarianAuction.WorkerElements.WorkerGrouping;

import java.util.*;

public class SingletonAssignmentSolver<T extends TaskSource<T, W>, W extends WorkerGrouping<T, W>> implements AssignmentProblemSolver<T, W> {


    public static final int NO_ASSIGNMENT_YET = -1;
    private final TaskRequest<T, W> twTaskRequest;
    private final List<WorkerGrouping<T, W>> workers;
    private final int taskSize;
    private int assignedWorkerIndex = NO_ASSIGNMENT_YET;
    private Viability viability = null;

    public SingletonAssignmentSolver(TaskRequest<T, W> twTaskRequest, List<WorkerGrouping<T, W>> workers, int taskSize) {
        this.twTaskRequest = twTaskRequest;
        this.workers = new ArrayList<>(workers);
        this.taskSize = taskSize;

        computeBaseCosts();
        sortWorkersOnCost();
        checkViability();
    }

    private void computeBaseCosts() {
        twTaskRequest.tenderGroupingCosts(workers);
    }

    private void checkViability() {
        boolean atLeastOneCostIsFinite = twTaskRequest.getWorkerGroupingMap().values()
                .stream()
                .anyMatch(TaskCost::isFinite);
        if (atLeastOneCostIsFinite) {
            viability = Viability.LIVE;
        } else {
            viability = Viability.BASE_COSTS_CONTAINED_INFINITY_COLUMN;
            setAssignedIndexToOutOfRange();
        }
    }

    private void sortWorkersOnCost() {
        workers.sort(Comparator.comparing(this::getWorkerGroupingCost));
    }

    private double getWorkerGroupingCost(WorkerGrouping<T, W> w) {
        TaskCost taskCost = twTaskRequest.getWorkerGroupingMap().get(w);
        if (taskCost == null) {
            throw new IllegalStateException(String.format("Worker not found in cost map: %s", w));
        }
        return taskCost.getFinalValue();
    }

    private void setAssignedIndexToOutOfRange() {
        assignedWorkerIndex = workers.size();
    }

    /**
     * TODO: IN CONSTRUCTOR make a queue of workers based on cost (exclude infinity costs).
     * 1. Set the assignment to NO_ASSIGNMENT_YET constant.
     * 2. If there is a worker in the queue, set the assignment to be that worker and remove from queue.
     * 3. If no workers are in the queue, return false.
     */
    @Override
    public boolean applyAlgorithm() {
        return incrementAssignedWorkerIndex();
    }

    private boolean incrementAssignedWorkerIndex() {
        assignedWorkerIndex++;
        if (assignedWorkerIndexIsOutOfRange()) {
            return false;
        } else {
            boolean assignedWorkerHasFiniteCost = assignedWorkerHasFiniteCost();
            if (!assignedWorkerHasFiniteCost) {
                setAssignedIndexToOutOfRange();
                viability = Viability.COMBINATORIAL_SEARCH_EXHAUSTED;
            }
            return assignedWorkerHasFiniteCost;
        }
    }

    private boolean assignedWorkerIndexIsOutOfRange() {
        return assignedWorkerIndex >= workers.size();
    }

    private boolean assignedWorkerHasFiniteCost() {
        TaskCost taskCost = getCurrentTaskCost();
        return taskCost.isFinite();
    }

    private TaskCost getCurrentTaskCost() {
        return twTaskRequest.getWorkerGroupingMap().get(getAssignedWorker());
    }

    private WorkerGrouping<T, W> getAssignedWorker() {
        return workers.get(assignedWorkerIndex);
    }

    @Override
    public Set<Assignment<T, W>> getAssignedTasks() {
        checkAssignmentHasIncremented();
        if (assignedWorkerIndexIsOutOfRange())
            return Set.of();
        else
            return Set.of(new Assignment<>(twTaskRequest, getAssignedWorker()));
    }

    private void checkAssignmentHasIncremented() {
        if (assignedWorkerIndex == NO_ASSIGNMENT_YET) {
            throw new IllegalStateException("Assignment retrieved before being set.");
        }
    }

    @Override
    public double getSumOfAssignmentCosts() {
        return getCurrentTaskCost().getFinalValue();
    }

    @Override
    public Viability getViability() {
        return this.viability;
    }
}
