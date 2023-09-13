package com.futuredyme.Data.HungarianAuction.Process;

import com.futuredyme.Data.HungarianAuction.Elements.*;
import com.futuredyme.Data.HungarianAuction.Elements.RedundantSeeming.TaskPool;

import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Responsible for determining who is able to enter an auction series, on the basis of who has tokens of the stated size.
 * All auctions in the stack all called in LIFO order, as soon as the callRunningAuctions method is called.
 * */

public class TaskAuctionHouse<T> {
    AtomicInteger cancelledAuctionCounter = new AtomicInteger();

    // Initialise auction queue and finished auction list.
    private final Queue<AllocationAuction<T>> runningAuctions = new PriorityQueue<>();
    private final Deque<AllocationAuction<T>> completedAuctions = new ArrayDeque<>();


    public int countRunningAuctions() {
        return runningAuctions.size();
    }

    Map<AllocationAuction<T>, AuctionSeries<T>> auctionSeriesMap = new HashMap<>();


    public void openAuctionSeries(WorkerPool<T> workerPool, TaskPool<T> taskPool, Set<ProtectedWorkers<T>> protectedResources) {

        AuctionSeries<T> auctionSeries = new AuctionSeries<>(workerPool, taskPool);
        auctionSeries.setProtectedWorkersSet(protectedResources);
        createAuctions(auctionSeries);

    }

//    public void singleAuction(Set<E> lotSet, Set<Buyer<E>> potentialBuyers, int tokenSize) {
//        inventory = new Lot<>(
//                lotSet.stream().map(Biddable::new).collect(Collectors.toSet())
//        );
////        auctionSeriesLimit = 1;
//        createAuctionSeries(potentialBuyers, tokenSize);
//
//    }




    private boolean buyersHaveTokens(int tokenSize, List<TaskSource<T>> actualTaskSources) {
        return actualTaskSources.stream().anyMatch(ebuyer -> ebuyer.hasTokensOfSize(tokenSize));
    }

    /*
    private void restartAuctionSeries(List<TaskSource<T>> actualTaskSources, int tokenSize) {
//        Do something to void the purchases so far and return the most constrained success.

        runningAuctions.forEach(eTokenEntryAuction -> {
            eTokenEntryAuction.cancel();
            cancelledAuctionCounter.getAndIncrement();
        });
        runningAuctions.clear();

        completedAuctions.forEach(eTokenEntryAuction -> {
            eTokenEntryAuction.undo();
            cancelledAuctionCounter.getAndIncrement();
        });
        completedAuctions.clear();

        actualTaskSources.forEach(ebuyer -> ebuyer.resetTokens(tokenSize));
    }
*/


    public void callNextAuction() {
        // Everybody must leave the auction with a biddable or a rebate.
        if (runningAuctions.isEmpty()) return;
        AllocationAuction<T> auction = runningAuctions.poll();
        AuctionResult<T> result = auction.callAuction();
        if (auction.getCurrentState() != AllocationAuction.AuctionState.SUCCESS) {
            runningAuctions.add(auction);
//            restartAuctionSeries();
            throw new IllegalStateException("Need to re-do handling failed auction series.");
        }

//        System.out.println("Calling auction.");
        Set<Assignment<T>> winningAssignmentSet = result.getAssignmentSet();

        AuctionSeries<T> series = auctionSeriesMap.get(auction);

//        Assign the winning workers.
        if (winningAssignmentSet != null) {
//            System.out.println("Selling Lots.");
            List<WorkerGrouping<T>> assignedWorkers = result.getAssignedWorkers();
            series.getWorkerPool().assignAll(assignedWorkers);
            winningAssignmentSet.forEach(assignment -> {
                WorkerGrouping<T> workerGrouping = assignment.workers();
                TaskSource<T> taskSource = assignment.task().getTaskSource();
                taskSource.receiveWorkerGrouping(workerGrouping, assignment.task().getEntryToken());
                    }
            );
        }

        completedAuctions.push(auction);
    }

    private void createAuctions(AuctionSeries<T> auctionSeries) {
        TaskPool<T> taskPool = auctionSeries.getTaskPool();
        WorkerPool<T> workerPool = auctionSeries.getWorkerPool();


        while (taskPool.hasNextTaskBatch()) {
            TaskBatch<T> nextBatch = taskPool.getNextTaskBatch();
            AllocationAuction<T> allocationAuction = new AllocationAuction<>(workerPool, nextBatch);
            // Start the auction running.
            allocationAuction.setProtectedResources(auctionSeries.getProtectedWorkersSet());
            allocationAuction.run();
            if (allocationAuction.getCurrentState() == AllocationAuction.AuctionState.COMPLETE_NULL) {
//                System.out.println("Run out of buyers.");
                return;
            }
            // Add the auction to the top of the queue.
            else {
//                System.out.println("Adding auctions with buyers to the queue.");
                auctionSeriesMap.put(allocationAuction, auctionSeries);
                runningAuctions.add(allocationAuction);

            }
        }
    }

    public Set<TaskSource<T>> getTaskSourcesFromLastAuction() {
        if (!completedAuctions.isEmpty()) {
            AllocationAuction<T> peek = completedAuctions.peek();
            AuctionSeries<T> tAuctionSeries = auctionSeriesMap.get(peek);
            return tAuctionSeries.getTaskSources();
        }
        else return new HashSet<>();
    }
}
