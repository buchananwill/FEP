package com.futuredyme.Data.HungarianAuction.Process;

import com.futuredyme.Data.HungarianAuction.Elements.*;
import org.jetbrains.annotations.NotNull;

import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Collectors;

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
    private final int auctionId;
    private final int taskSize;
    private final TaskBatch<T> taskBatch;
    private final WorkerPool<T> workerPool;
    private Set<ProtectedWorkers<T>> protectedWorkersSet;
    private final List<Set<Assignment<T>>> unviableAssignmentSets = new ArrayList<>();
    private HungarianGroupingAllocator<T> hungarianGroupingAllocator = null;
    private AuctionResult<T> currentResult;
    private AuctionState currentState;
    private Set<AuctionResult<T>> unviableResults = new TreeSet<>(Comparator.comparing(AuctionResult::getTimestamp));

    public String getFailureMessage() {
        return failureMessage;
    }

    private String failureMessage = "";

    public AllocationAuction(WorkerPool<T> workerPool, @NotNull TaskBatch<T> taskBatch) {
        this.taskBatch = taskBatch;
        taskBatch.getTasks().forEach(TaskRequest::resetAllCosts);
        this.workerPool = workerPool;
        this.currentState = AuctionState.INITIALISED;
        this.auctionId = auctionCounter.incrementAndGet();
        this.taskSize = taskBatch.getTaskLength();
    }

    public int getAuctionId() {
        return auctionId;
    }

    @Override
    public int hashCode() {
        return Objects.hash(auctionId);
    }

    public void addUnviableAssignmentSet(Set<Assignment<T>> unviableAssignmentSet) {
        Set<Set<Assignment<T>>> sets = new HashSet<>(unviableAssignmentSets);
        if (sets.contains(unviableAssignmentSet)) return;
        unviableAssignmentSets.add(unviableAssignmentSet);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof AllocationAuction<?> that)) return false;
        return auctionId == that.auctionId;
    }

    @Override
    public String toString() {
        return "AllocationAuction{" +
                "auctionId=" + auctionId +
                ", taskBatch=" + taskBatch +
                '}';
    }

    public int countBuyers() {
        return taskBatch.size();
    }


    public void setProtectedResources(Set<ProtectedWorkers<T>> protectedWorkersSet) {
        this.protectedWorkersSet = protectedWorkersSet;
    }

    public Set<TaskSource<T>> getTaskSources() {
        return taskBatch.getTasks().stream().map(TaskRequest::getTaskSource).collect(Collectors.toSet());
    }

    public void validateState() {
        currentState = AuctionState.VALIDATING_TASKS;

        if (taskBatch.size() > workerPool.countAvailableWorkerGroupings(taskSize)) {
            failureMessage = "%s: Number of buyers (%d) cannot exceed number of lots (%d).".formatted(
                    this,
                    taskBatch.size(),
                    workerPool.countAvailableWorkerGroupings(taskSize));
            currentState = AuctionState.FAILURE;
            return;
        }

//        If no buyers, end the auction.
        if (taskBatch.size() == 0) {
            currentState = AuctionState.COMPLETE_NULL;
        } else currentState = AuctionState.AWAITING_BIDS;
    }

    public AuctionState callAuction() {
        setEntryTokensLive(true);

        switch (currentState) {
            case AWAITING_BIDS -> {
                break;
            }
            case FAILURE, COMPLETE_NULL, CANCELLED -> {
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
            if (this.currentResult.getAssignmentSet().size() == taskBatch.size())
                this.currentState = AuctionState.SUCCESS;
            else this.currentState = AuctionState.FAILURE;
        } else
            this.currentState = AuctionState.FAILURE;

        setEntryTokensLive(false);

        return this.currentState;
    }

    private void setEntryTokensLive(boolean state) {
        taskBatch.getTasks().stream()
                .map(TaskRequest::getEntryToken)
                .forEach(entryToken -> entryToken.setAuctionIsLive(state));
    }

    private void initializeHungarianGroupingAllocator() {
        List<WorkerGrouping<T>> workerList = new ArrayList<>(this.workerPool.getAvailableWorkerGroupings(taskSize));

        //  Use Hungarian Algorithm to Allocate tasks.
        List<TaskRequest<T>> taskRequestList = new ArrayList<>(taskBatch.getTasks());

        this.hungarianGroupingAllocator = new HungarianGroupingAllocator<>(workerList, taskRequestList, taskSize);

        if (this.hungarianGroupingAllocator.getViability() == HungarianGroupingAllocator.AllocationViability.BASE_COSTS_CONTAINED_INFINITY_COLUMN) {
            this.currentState = AuctionState.FAILURE;
            return;
        }
        // Here is where protected workers and unviable assignment sets need to be added.

        unviableAssignmentSets.forEach(this.hungarianGroupingAllocator::addUnviableAssignmentSet);
    }

    public AuctionState findAlternativeAllocation() {

        boolean lookForAlternative = true;
        while (lookForAlternative) {
            if (this.currentState==AuctionState.SUCCESS) {
                Set<Assignment<T>> assignmentSet = currentResult.getAssignmentSet();
                this.hungarianGroupingAllocator.addUnviableAssignmentSet(assignmentSet);
                this.unviableResults.add(currentResult);
                this.addUnviableAssignmentSet(assignmentSet);
                currentResult = null;
            }
            currentState = AuctionState.AWAITING_BIDS;
            AuctionState nextResult = this.callAuction();
            if (this.currentState == AuctionState.SUCCESS) {
                lookForAlternative = false;
            } else if (!this.hungarianGroupingAllocator.getViability().equals(HungarianGroupingAllocator.AllocationViability.LIVE)) {
                lookForAlternative = false;
            } else {
                System.out.println("Searching for an alternative allocation...");
            }
        }


        return this.currentState;
    }

    public AuctionState getCurrentState() {
        return currentState;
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
        INITIALISED, VALIDATING_TASKS, AWAITING_BIDS, ALLOCATING_WINS, SUCCESS, // Normal state sequence.
        FAILURE, // E.g. not enough workerGroupings, one or more tasks have no valid workerGroupings.
        TREE_FAILURE, // When we reach the root of an Allocation Tree without finding a viable path to completion.
        COMPLETE_NULL, // No tasks in the batch provided.
        CANCELLED // Cancelled due to the failure of an auction higher up in the stack.
    }
}