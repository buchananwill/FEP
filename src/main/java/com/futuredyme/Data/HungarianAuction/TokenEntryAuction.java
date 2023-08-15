package com.futuredyme.Data.HungarianAuction;

import java.util.*;
import java.util.concurrent.Callable;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Collectors;

/**
 * Within the allocation framework, TokenEntryAuction handles the decisions of:
 * - Who joins this allocation round, on the basis of who has tokens remaining.
 * The actual allocation decision is deferred to the Hungarian Algorithm.
 */

public class TokenEntryAuction<T> implements Runnable, Callable<AuctionResult<T>> {

    private static final AtomicInteger auctionCounter = new AtomicInteger(0);

    public int getAuctionId() {
        return auctionId;
    }

    private final int auctionId;

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof TokenEntryAuction<?> that)) return false;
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
        return taskSources.size();
    }

    public TaskSource<T> getSource(TaskOffering<T> taskOffering) {
        return offeringTaskSourceMap.get(taskOffering);
    }

    public enum AuctionState {
        INITIALISED, INVITING_BUYERS, AWAITING_BIDS, ALLOCATING_WINS, SUCCESS, // Every buyer bought.
        FAILURE, // No buyers bought.
        COMPLETE_NULL, // No buyers joined the auction.

        CANCELLED // Cancelled due to the failure of an auction high in the stack.

    }

    private final int tokenSize;

    private AuctionResult<T> result;

    private AuctionState currentState;

    private final List<TaskSource<T>> taskSources = new ArrayList<>();

    private final Map<TaskOffering<T>, TaskSource<T>> offeringTaskSourceMap = new HashMap<>();
    private final WorkerPool<T> workerPool;


    public TokenEntryAuction(int tokenSize, WorkerPool<T> workerPool, Set<TaskSource<T>> potentialTaskSources) {
        this.tokenSize = tokenSize;
        this.taskSources.addAll(potentialTaskSources);
        this.workerPool = workerPool;
        this.currentState = AuctionState.INITIALISED;
        this.auctionId = auctionCounter.incrementAndGet();
    }

    @Override
    public void run() {
//         1. Invite buyers to join the auction.
        currentState = AuctionState.INVITING_BUYERS;

        inviteBuyers();

        if (taskSources.size() > workerPool.countAvailableWorkerGroupings(tokenSize))
            throw new IllegalArgumentException(
                    this + ": Number of buyers (" +
                            taskSources.size() +
                            ") cannot exceed number of lots (" +
                            workerPool.countAvailableWorkerGroupings(tokenSize) +
                            ").");

//        If no buyers, end the auction.
        if (taskSources.isEmpty()) {
            currentState = AuctionState.COMPLETE_NULL;
        } else currentState = AuctionState.AWAITING_BIDS;
    }

    @Override
    public AuctionResult<T> call() {
        if (!currentState.equals(AuctionState.AWAITING_BIDS))
            throw new IllegalStateException("Auction not awaiting bids.");
        List<WorkerGrouping<T>> workerList = new ArrayList<>(this.workerPool.getAvailableWorkerGroupings(tokenSize));

        taskSources.forEach(tTaskSource -> tTaskSource.getFeasibilitySurplus(workerList, tokenSize));

//      Use Hungarian Algorithm to Allocate tasks.
        List<TaskOffering<T>> taskOfferingList = new ArrayList<>();
        taskSources.forEach(taskSource -> {
            TaskOffering<T> taskOffering = taskSource.getTask();
            offeringTaskSourceMap.put(taskOffering, taskSource);
            taskOfferingList.add(taskOffering);
        });
        // TODO Check through this logic - why are groupings try to assign that shouldn't be available?
        HungarianGroupingAllocator<T> hungarianAllocator = new HungarianGroupingAllocator<>(workerList, taskOfferingList);

        TaskOffering<T> tTaskOffering = taskOfferingList.get(0);
        Set<Assignment<T>> invalidAssignmentSet = workerList.stream()
                .limit(1)
                .map(workerGrouping -> new Assignment<>(tTaskOffering, workerGrouping))
                .collect(Collectors.toSet());

        hungarianAllocator.addInvalidAssignmentSet(invalidAssignmentSet);

        hungarianAllocator.applyAlgorithm();

        this.result = new AuctionResult<>(hungarianAllocator.getAssignedTasks());

        this.currentState = AuctionState.SUCCESS;

        return result;
    }


    private void inviteBuyers() {
        //            - trader assigned to buyers that join.
        HashSet<TaskSource<T>> participatingTaskSourceSet = new HashSet<>();
        for (TaskSource<T> taskSource : taskSources) {
            if (taskSource.joinAuction(tokenSize, workerPool)) participatingTaskSourceSet.add(taskSource);
        }
        taskSources.retainAll(participatingTaskSourceSet);

    }

    public AuctionState getCurrentState() {
        return currentState;
    }
}