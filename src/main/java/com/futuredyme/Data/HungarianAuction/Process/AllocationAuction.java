package com.futuredyme.Data.HungarianAuction.Process;

import com.futuredyme.Data.HungarianAuction.Elements.*;

import java.util.*;
import java.util.concurrent.Callable;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Collectors;

/**
 * Within the allocation framework, AllocationAuction handles priority ranking of the allocations.
 * The CompareTo method is its core feature.
 * The actual allocation decision is deferred to the Hungarian Algorithm.
 */

public class AllocationAuction<T> implements Runnable, Callable<AuctionResult<T>>, Comparable<AllocationAuction<T>>{

    private static final AtomicInteger auctionCounter = new AtomicInteger(0);
    private Set<ProtectedWorkers<T>> protectedWorkersSet;

    public int getAuctionId() {
        return auctionId;
    }

    private final int auctionId;

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof AllocationAuction<?> that)) return false;
        return auctionId == that.auctionId;
    }

    @Override
    public int hashCode() {
        return Objects.hash(auctionId);
    }

    /* CANCEL AND UNDO
       public void cancel() {
   //        System.out.println("Cancelling: " + this + this.currentState);
   //            buyers.forEach(buyer -> buyer.resetTokens(tokenSize));
               this.currentState = AuctionState.CANCELLED;
       }


       public void undo() {
   //        System.out.println("Undoing: " + this);
           if (getCurrentState() == AuctionState.COMPLETE_NULL) return;

           Map<TaskSource<E>, Biddable<E>> winningBuyers = result.getWinningBuyerMap();
           winningBuyers.keySet().forEach(buyer -> {
               Biddable<E> eBiddable = winningBuyers.get(buyer);
               E element = eBiddable.getElement();
               buyer.recallWorker(element);
   //            buyer.resetTokens(tokenSize);
               inventory.unassignWorker(eBiddable);
           });

           currentState = AuctionState.CANCELLED;
       }
   */
    public int countBuyers() {
        return taskBatch.size();
    }

    @Override
    public int compareTo(AllocationAuction<T> otherAuction) {
        if (otherAuction.equals(this)) return 0;
        return (taskBatch.compareTo(otherAuction.taskBatch));
    }

    public void setProtectedResources(Set<ProtectedWorkers<T>> protectedWorkersSet) {
        this.protectedWorkersSet = protectedWorkersSet;
    }

    public Set<TaskSource<T>> getTaskSources() {
        return taskBatch.getTasks().stream().map(TaskOffering::getTaskSource).collect(Collectors.toSet());
    }

    public enum AuctionState {
        INITIALISED, VALIDATING_TASKS, AWAITING_BIDS, ALLOCATING_WINS, SUCCESS, // Every buyer bought.
        FAILURE, // No buyers bought.
        COMPLETE_NULL, // No buyers joined the auction.

        CANCELLED // Cancelled due to the failure of an auction high in the stack.

    }

    private final int taskSize;

    private AuctionResult<T> result;

    private AuctionState currentState;

    private final TaskBatch<T> taskBatch;

    private final Map<TaskOffering<T>, TaskSource<T>> offeringTaskSourceMap = new HashMap<>();
    private final WorkerPool<T> workerPool;


    public AllocationAuction(WorkerPool<T> workerPool, TaskBatch<T> taskBatch) {
        this.taskBatch = taskBatch;
        this.workerPool = workerPool;
        this.currentState = AuctionState.INITIALISED;
        this.auctionId = auctionCounter.incrementAndGet();
        this.taskSize = taskBatch.getTaskSize();
    }

    @Override
    public void run() {
//         1. Invite buyers to join the auction.
        currentState = AuctionState.VALIDATING_TASKS;

        if (taskBatch.size() > workerPool.countAvailableWorkerGroupings(taskSize))
            throw new IllegalArgumentException(
                    this + ": Number of buyers (" +
                            taskBatch.size() +
                            ") cannot exceed number of lots (" +
                            workerPool.countAvailableWorkerGroupings(taskSize) +
                            ").");

//        If no buyers, end the auction.
        if (taskBatch.size() == 0) {
            currentState = AuctionState.COMPLETE_NULL;
        } else currentState = AuctionState.AWAITING_BIDS;
    }

    @Override
    public String toString() {
        return "AllocationAuction{" +
                "auctionId=" + auctionId +
                ", taskBatch=" + taskBatch +
                '}';
    }

    @Override
    public AuctionResult<T> call() {
        if (!currentState.equals(AuctionState.AWAITING_BIDS))
            throw new IllegalStateException("Auction not awaiting bids.");
        List<WorkerGrouping<T>> workerList = new ArrayList<>(this.workerPool.getAvailableWorkerGroupings(taskSize));



//        taskBatch.forEach(tTaskSource -> tTaskSource.getFeasibilitySurplus(workerList, tokenSize));

//      Use Hungarian Algorithm to Allocate tasks.
        List<TaskOffering<T>> taskOfferingList = new ArrayList<>(taskBatch.getTasks());

        HungarianGroupingAllocator<T> hungarianAllocator = new HungarianGroupingAllocator<>(workerList, taskOfferingList, taskSize);

        // Here is where invalid assignment sets need to be added.
        hungarianAllocator.addProtectedWorkers(this.protectedWorkersSet);
        hungarianAllocator.applyAlgorithm();

        this.result = new AuctionResult<>(hungarianAllocator.getAssignedTasks());

        this.currentState = AuctionState.SUCCESS;

        return result;
    }

    public AuctionState getCurrentState() {
        return currentState;
    }
}