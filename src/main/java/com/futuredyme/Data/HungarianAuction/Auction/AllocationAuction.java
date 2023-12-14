package com.futuredyme.Data.HungarianAuction.Auction;

import com.futuredyme.Data.HungarianAuction.Method.Assignment;
import com.futuredyme.Data.HungarianAuction.Method.HungarianGroupingAllocator;
import com.futuredyme.Data.HungarianAuction.TaskElements.*;
import com.futuredyme.Data.HungarianAuction.WorkerElements.WorkerGrouping;
import com.futuredyme.Data.HungarianAuction.WorkerElements.WorkerPool;
import org.jetbrains.annotations.NotNull;

import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Within the allocation framework, AllocationAuction acts as:
 * <ol>
 * <li>
 * A node with the decision tree. Alternative allocation outcomes can be explored by adding invalid assignment sets and re-running the auction.
 * </li>
 * <li>
 * Ranking of the allocations in some algorithms.
 * </li>
 * </ol>
 * The CompareTo method is its core feature.
 * The actual allocation decision is deferred to the Hungarian Algorithm.
 */

public class AllocationAuction<T> {

    private static final AtomicInteger auctionCounter = new AtomicInteger(0);
    private final int id;
    private final int taskSize;
    private final TaskBatch<T> taskBatch;
    private final WorkerPool<T> workerPool;
    private final List<Set<Assignment<T>>> unviableAssignmentSets = new ArrayList<>();
    private HungarianGroupingAllocator<T> hungarianGroupingAllocator = null;
    private AuctionResult<T> currentResult;
    private AuctionState currentState;
    private String failureMessage = "";

    public AllocationAuction(WorkerPool<T> workerPool, @NotNull TaskBatch<T> taskBatch) {
        this.taskBatch = taskBatch;
        taskBatch.getTasks().forEach(TaskRequest::resetAllCosts);
        this.workerPool = workerPool;
        this.currentState = AuctionState.INITIALISED;
        this.id = auctionCounter.incrementAndGet();
        this.taskSize = taskBatch.getTaskSize();
    }

    public String getFailureMessage() {
        return failureMessage;
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof AllocationAuction<?> that)) return false;
        return id == that.getId();
    }

    public int getId() {
        return id;
    }

    @Override
    public String toString() {
        return "AllocationAuction{" + "auctionId=" + id + ", taskBatch=" + taskBatch + '}';
    }

    public void addUnviableAssignmentSet(Set<Assignment<T>> unviableAssignmentSet) {
        Set<Set<Assignment<T>>> sets = new HashSet<>(unviableAssignmentSets);
        if (sets.contains(unviableAssignmentSet)) return;
        unviableAssignmentSets.add(unviableAssignmentSet);
    }

    public void validateState() {
        currentState = AuctionState.VALIDATING_TASKS;

        if (taskBatch.getBatchSize() > workerPool.countAvailableWorkerGroupings(taskSize)) {
            failureMessage = "%s: Number of buyers (%d) cannot exceed number of lots (%d).".formatted(this, taskBatch.getBatchSize(), workerPool.countAvailableWorkerGroupings(taskSize));
            setStateFailed();
            return;
        }

//        If no buyers, end the auction.
        if (taskBatch.getBatchSize() == 0) {
            currentState = AuctionState.COMPLETE_NULL;
        } else currentState = AuctionState.READY_TO_CALL;
    }

    private void setStateFailed() {
        currentState = AuctionState.FAILURE;
    }

    public AuctionState findAlternativeAllocation() {
        currentResult = null;
        currentState = AuctionState.READY_TO_CALL;
        if (hungarianGroupingAllocator != null && hungarianGroupingAllocator.getViability() == HungarianGroupingAllocator.AllocationViability.LIVE) {
        AuctionState nextResult = this.callAuction();
        } else if (hungarianGroupingAllocator != null && hungarianGroupingAllocator.getViability() == HungarianGroupingAllocator.AllocationViability.REAL_TASKS_ALLOCATED) {
            this.currentState = AuctionState.FAILURE;
        }


        return this.currentState;
    }

    public AuctionState callAuction() {
        setEntryTokensLive(true);

        switch (currentState) {
            case READY_TO_CALL -> {
                break;
            }
            case FAILURE, COMPLETE_NULL -> {
                setEntryTokensLive(false);
                return getCurrentState();
            }
            default -> {
                // other logic needed to handle different states?
            }
        }


        if (hungarianGroupingAllocator == null) {
            initializeHungarianGroupingAllocator();
            if (this.currentState == AuctionState.FAILURE) {
                setEntryTokensLive(false);
                return this.currentState;
            }
        }

        boolean attempt = this.hungarianGroupingAllocator.applyAlgorithm();
        if (attempt) {
            this.currentResult = new AuctionResult<>(this.hungarianGroupingAllocator.getAssignedTasks());
            if (this.currentResult.getAssignmentSet().size() == taskBatch.getBatchSize()) {
                this.currentState = AuctionState.SUCCESS;
                taskBatch.setOutcome(currentResult.getAssignmentSet());
            }
            else setStateFailed();
        } else setStateFailed();

        setEntryTokensLive(false);

        return this.currentState;
    }

    private void setEntryTokensLive(boolean state) {
        taskBatch.getTasks().stream().map(TaskRequest::getEntryToken).forEach(entryToken -> entryToken.setAuctionIsLive(state));
    }

    public AuctionState getCurrentState() {
        return currentState;
    }

    private void initializeHungarianGroupingAllocator() {
        List<WorkerGrouping<T>> workerList = new ArrayList<>(this.workerPool.getAvailableWorkerGroupings(taskSize));

        //  Use Hungarian Algorithm to Allocate tasks.
        List<TaskRequest<T>> taskRequestList = new ArrayList<>(taskBatch.getTasks());

        this.hungarianGroupingAllocator = new HungarianGroupingAllocator<>(workerList, taskRequestList, taskSize);

        if (this.hungarianGroupingAllocator.getViability() == HungarianGroupingAllocator.AllocationViability.BASE_COSTS_CONTAINED_INFINITY_COLUMN || this.hungarianGroupingAllocator.getViability() == HungarianGroupingAllocator.AllocationViability.UNKNOWN_ERROR) {
            setStateFailed();
            return;
        }
    }

    public AuctionResult<T> getResult() {
        return this.currentResult;
    }

    public void rebateTaskSources() {
        taskBatch.getTasks().forEach(taskRequest -> {
            TaskSource<T> taskSource = taskRequest.getTaskSource();
            EntryToken<T> entryToken = taskRequest.getEntryToken();
            taskSource.rebateToken(entryToken);
        });
    }

    public WorkerPool<T> getWorkerPool() {
        return this.workerPool;
    }

    public enum AuctionState {
        INITIALISED, VALIDATING_TASKS, READY_TO_CALL, SUCCESS, // Normal state sequence.
        FAILURE, // E.g. not enough workerGroupings, one or more tasks have no valid workerGroupings.
        TREE_FAILURE, // When we reach the root of an Allocation Tree without finding a viable path to completion.
        COMPLETE_NULL, // No tasks in the batch provided.
    }
}