package com.futuredyme.Data.HungarianAuction.Process;

import com.futuredyme.Data.HungarianAuction.Elements.*;

import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Responsible for determining who is able to enter an auction series, on the basis of who has tokens of the stated size.
 * All auctions in the stack all called in LIFO order, as soon as the callRunningAuctions method is called.
 * */

public class NoQueueAuctionHouse<T> implements AuctionHouse<T> {
    AtomicInteger cancelledAuctionCounter = new AtomicInteger();

    // Initialise auction queue and finished auction list.
    private final Deque<AllocationAuction<T>> completedAuctions = new ArrayDeque<>();
    private final Deque<AllocationAuction<T>> voidedAuctions = new ArrayDeque<>();

    @Override
    public void holdAuction(WorkerPool<T> workerPool, TaskBatch<T> taskBatch, Set<ProtectedWorkers<T>> protectedResources) {

        AllocationAuction<T> auction = new AllocationAuction<>(workerPool, taskBatch);
        auction.setProtectedResources(protectedResources);
        auction.run();

        if (auction.getCurrentState() == AllocationAuction.AuctionState.COMPLETE_NULL) {
//                System.out.println("Run out of buyers.");
            return;
        }

        AuctionResult<T> result = auction.callAuction();
        if (auction.getCurrentState() != AllocationAuction.AuctionState.SUCCESS) {
            throw new IllegalStateException("Need to re-do handling failed auction series.");
        }

//        System.out.println("Calling auction.");
        Set<Assignment<T>> winningAssignmentSet = result.getAssignmentSet();

//        Assign the winning workers.
//            System.out.println("Selling Lots.");
            List<WorkerGrouping<T>> assignedWorkers = result.getAssignedWorkers();
            workerPool.assignAll(assignedWorkers);
            winningAssignmentSet.forEach(assignment -> {
                WorkerGrouping<T> workerGrouping = assignment.workers();
                TaskSource<T> taskSource = assignment.task().getTaskSource();
                taskSource.receiveWorkerGrouping(workerGrouping, assignment.task().getEntryToken());
                    }
            );

        completedAuctions.push(auction);
    }

    @Override
    public void holdAuction(WorkerPool<T> workerPool, Set<TaskSource<T>> taskSources, Set<ProtectedWorkers<T>> protectedResources, int currentTokenSize) {

    }


    @Override
    public Set<TaskSource<T>> getTaskSourcesFromLastAuction() {
        if (!completedAuctions.isEmpty()) {
            AllocationAuction<T> peek = completedAuctions.peek();
            return peek.getTaskSources();

        }
        else return new HashSet<>();
    }
}
