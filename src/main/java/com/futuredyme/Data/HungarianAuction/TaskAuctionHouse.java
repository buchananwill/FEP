package com.futuredyme.Data.HungarianAuction;

import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Collectors;

/**
 * Responsible for determining who is able to enter an auction series, on the basis of who has tokens of the stated size.
 * All auctions in the stack all called in LIFO order, as soon as the callRunningAuctions method is called.
 * */

public class TaskAuctionHouse<T> {
    AtomicInteger cancelledAuctionCounter = new AtomicInteger();

    // Initialise auction queue and finished auction list.
    private final Deque<TokenEntryAuction<T>> runningAuctions = new ArrayDeque<>();
    private final ArrayList<TokenEntryAuction<T>> completedAuctions = new ArrayList<>();



    Map<TokenEntryAuction<T>, AuctionSeries<T>> auctionSeriesMap = new HashMap<>();


    public void openAuctionSeries(Set<? extends Worker<T>> workerSet, Set<TaskSource<T>> potentialTaskSources, int tokenSize) {
        WorkerPool<T> workerPool = new WorkerPool<>(workerSet);

        Set<TaskSource<T>> actualTaskSources = potentialTaskSources
                .stream()
                .filter(source -> source.hasTokensOfSize(tokenSize))
                .collect(Collectors.toSet());

        AuctionSeries<T> auctionSeries = new AuctionSeries<>(workerPool, actualTaskSources, tokenSize);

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

    public void callRunningAuctions() {




        while (true) {
//            // List new auctions until there aren't any interested buyers
//            if (buyersHaveTokens(tokenSize, actualBuyers))



            // Call the results of the auctions until an auction comes back with unsuccessful buyers.
            if (runningAuctions.isEmpty()) {
                return;
            } else {
                callNextAuction();
            }

        }


    }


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


    private void callNextAuction() {
        // Everybody must leave the auction with a biddable or a rebate.

        TokenEntryAuction<T> auction = runningAuctions.pop();
        AuctionResult<T> result = auction.call();
        if (auction.getCurrentState() != TokenEntryAuction.AuctionState.SUCCESS) {
            runningAuctions.push(auction);
//            restartAuctionSeries();
            throw new IllegalStateException("Need to re-do handling failed auction series.");
        }

//        System.out.println("Calling auction.");
        Map<TaskOffering<T>, Worker<T>> winningWorkerMap = result.getAssignedWorkerMap();

        AuctionSeries<T> series = auctionSeriesMap.get(auction);

//        Assign the winning workers.
        if (winningWorkerMap != null) {
//            System.out.println("Selling Lots.");
            List<Worker<T>> assignedWorkers = result.getAssignedWorkers();
            series.getWorkerPool().assignAll(assignedWorkers);
            winningWorkerMap.keySet().forEach(taskOffering -> {
                Worker<T> worker = winningWorkerMap.get(taskOffering);
                TaskSource<T> taskSource = auction.getSource(taskOffering);
                taskSource.receiveWorker(worker);
                    }
            );
        }

        completedAuctions.add(auction);
    }

    private void createAuctions(AuctionSeries<T> auctionSeries) {
        Set<TaskSource<T>> actualTaskSources = auctionSeries.getTaskSourceSet();
        WorkerPool<T> inventory = auctionSeries.getWorkerPool();
        int tokenSize = auctionSeries.getTokenSize();
        int auctionSeriesLimit = inventory.countAvailableWorkers();

        //        Janky infinite loop risk.
        while (auctionSeriesLimit > 0) {
            TokenEntryAuction<T> tokenEntryAuction = new TokenEntryAuction<>(tokenSize, inventory, actualTaskSources);
            // Start the auction running.
            tokenEntryAuction.run();
            if (tokenEntryAuction.getCurrentState() == TokenEntryAuction.AuctionState.COMPLETE_NULL) {
//                System.out.println("Run out of buyers.");
                return;
            }
            // Add the auction to the top of the queue.
            else {
//                System.out.println("Adding auctions with buyers to the queue.");
                auctionSeriesMap.put(tokenEntryAuction, auctionSeries);
                runningAuctions.push(tokenEntryAuction);

                auctionSeriesLimit--;
            }
        }
    }
}
