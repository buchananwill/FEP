package com.futuredyme.Data.Auction;

import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Collectors;

public class PascalsAuctionHouse<E> {
    AtomicInteger cancelledAuctionCounter = new AtomicInteger();

    // Initialise auction queue and finished auction list.
    Deque<TokenEntryAuction<E>> runningAuctions;
    ArrayList<TokenEntryAuction<E>> completedAuctions;

    Map<Integer, List<TokenEntryAuction<E>>> completedSeries = new HashMap<>();

    public void holdAuctionSeries(List<E> lotList, List<Buyer<E>> potentialBuyers, int tokenSize) {
        runningAuctions = new ArrayDeque<>();
        completedAuctions = new ArrayList<>();
        Lot<E> inventory = new Lot<>(
                lotList.stream().map(Biddable::new).collect(Collectors.toSet())
        );
        List<Buyer<E>> actualBuyers = potentialBuyers
                .stream()
                .filter(buyer -> buyer.hasTokensOfSize(tokenSize))
                .toList();


        while (true) {
            // List new auctions until there aren't any interested buyers
            if (buyersHaveTokens(tokenSize, actualBuyers))
                createAuctions(actualBuyers, tokenSize, inventory);


            // Call the results of the auctions until an auction comes back with unsuccessful buyers.
            if (runningAuctions.size() == 0 &&
                    buyersHaveEnoughBiddables(actualBuyers, tokenSize)) {
                if (completedSeries.containsKey(tokenSize)) {
                    List<TokenEntryAuction<E>> seriesForTokenSize = completedSeries.get(tokenSize);
                    seriesForTokenSize.addAll(completedAuctions);
                } else {
                    completedSeries.put(tokenSize, new ArrayList<>(completedAuctions));
                }
                return;
            } else {
                callNextAuction(tokenSize, inventory, actualBuyers);
            }

//            giveToTheNeedy(actualBuyers, inventory, tokenSize);
        }


    }

    private boolean buyersHaveEnoughBiddables(List<Buyer<E>> actualBuyers, int tokenSize) {
        if (actualBuyers.stream().allMatch(buyer -> buyer.hasEnoughBiddablesOfSize(tokenSize)))
            return true;
        else {
            restartAuctionSeries(actualBuyers, tokenSize);
            return false;
        }
    }

    private boolean buyersHaveTokens(int tokenSize, List<Buyer<E>> actualBuyers) {
        return actualBuyers.stream().anyMatch(ebuyer -> ebuyer.hasTokensOfSize(tokenSize));
    }

//    private void giveToTheNeedy(List<Buyer<E>> actualBuyers, Lot<E> inventory, int tokenSize) {
//        // TODO Check that buyers will have enough tokens when they get here.
//        for (Buyer<E> needyBuyer : actualBuyers
//        ) {
//            int neediness = needyBuyer.checkFeasibilityCount(inventory, tokenSize);
//            if (neediness < 0) {
//                restartAuctionSeries(actualBuyers, tokenSize);
//                return;
//            } else if (neediness == 0) {
////                List<E> essentialNeeds = needyBuyer.getEssentialBiddables().stream().map(Biddable::getElement).toList();
////
////                holdAuctionSeries(essentialNeeds, Collections.singletonList(needyBuyer), tokenSize);
//                restartAuctionSeries(actualBuyers, tokenSize);
//            }
//        }
//    }


    private void restartAuctionSeries(List<Buyer<E>> actualBuyers, int tokenSize) {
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

        actualBuyers.forEach(ebuyer -> ebuyer.resetTokens(tokenSize));
    }

    private void callNextAuction(int tokenSize, Lot<E> inventory, List<Buyer<E>> actualBuyers) {
        // Everybody must leave the auction with a biddable or a rebate.

        TokenEntryAuction<E> auction = runningAuctions.pop();
        AuctionResult<E> result = auction.call();
        if (auction.getCurrentState() != TokenEntryAuction.AuctionState.SUCCESS) {
            runningAuctions.push(auction);
            restartAuctionSeries(actualBuyers, tokenSize);
            return;
        }

//        System.out.println("Calling auction.");
        Map<Buyer<E>, Biddable<E>> winningBuyerMap = result.getWinningBuyerMap();

//        Sell the winning lots.
        if (winningBuyerMap != null) {
//            System.out.println("Selling Lots.");
            List<Biddable<E>> soldElements = result.getSoldLots();
            inventory.sellAll(soldElements);
            winningBuyerMap.keySet().forEach(buyer -> {
                Biddable<E> eBiddable = winningBuyerMap.get(buyer);
                buyer.receivePurchase(eBiddable.getElement());
                    }
            );
        }

        completedAuctions.add(auction);
    }

    private void createAuctions(List<Buyer<E>> potentialBuyers, int tokenSize, Lot<E> inventory) {

        //        Janky infinite loop risk.
        while (true) {
            TokenEntryAuction<E> tokenEntryAuction = new TokenEntryAuction<>(tokenSize, inventory, potentialBuyers);

            // Start the auction running.
            tokenEntryAuction.run();
            if (tokenEntryAuction.getCurrentState() == TokenEntryAuction.AuctionState.COMPLETE_NULL) {
//                System.out.println("Run out of buyers.");
                return;
            }
            // Add the auction to the top of the queue.
            else {
//                System.out.println("Adding auctions with buyers to the queue.");
                runningAuctions.push(tokenEntryAuction);
            }
        }
    }
}
