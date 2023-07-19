package com.futuredyme.Data.Auction;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;
import java.util.stream.Collectors;

public class PascalsAuctionHouse<E> {
    public ArrayList<TokenEntryAuction<E>> holdAuctionSeries(List<E> lotList, List<Buyer<E>> potentialBuyers, int tokenSize) {
        Lot<E> inventory = new Lot<>(
                lotList.stream().map(Biddable::new).collect(Collectors.toSet())
        );

        // Initialise auction queue and finished auction list.
        Deque<TokenEntryAuction<E>> runningAuctions = new ArrayDeque<>();
        ArrayList<TokenEntryAuction<E>> finishedAuctions = new ArrayList<>();


        while(true) {
            // List new auctions until there aren't any interested buyers
            createAuctions(potentialBuyers, tokenSize, inventory, runningAuctions);

            // Call the results of the auctions until an auction comes back with unsuccessful buyers.

            if (runningAuctions.size() == 0) return finishedAuctions;

            callNextAuction(tokenSize, inventory, runningAuctions);
        }



    }

    private void callNextAuction(int tokenSize, Lot<E> inventory, Deque<TokenEntryAuction<E>> runningAuctions) {
        TokenEntryAuction<E> auction = runningAuctions.pop();
        AuctionResult<E> result = auction.call();
//        System.out.println("Calling auction.");

//        Sell the winning lots.
        if (result.getSuccessfulBuyerMap() != null) {
//            System.out.println("Selling Lots.");
            List<Biddable<E>> soldElements = result.getSoldLots();
            inventory.sellAll(soldElements);
        }
        // If there are unsuccessful buyers, rebate them.
        if (result.getFailedBuyers() != null) {
//            System.out.println("Rebating buyers.");
            rebateUnsuccessfulBuyers(result, tokenSize);
        }
    }

    private void rebateUnsuccessfulBuyers(AuctionResult<E> result, int tokenSize) {
        List<Buyer<E>> unsuccessfulBuyers = new ArrayList<>(result.getFailedBuyers());

        unsuccessfulBuyers.forEach(eBuyer -> eBuyer.rebateToken(tokenSize));

    }

    private void createAuctions(List<Buyer<E>> potentialBuyers, int tokenSize, Lot<E> inventory, Deque<TokenEntryAuction<E>> runningAuctions) {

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
