package com.futuredyme.Data.Auction;

import java.util.*;
import java.util.concurrent.Callable;

public class TokenEntryAuction<E> implements Runnable, Callable<AuctionResult<E>> {

    public void cancel() {
//        System.out.println("Cancelling: " + this + this.currentState);
//            buyers.forEach(buyer -> buyer.resetTokens(tokenSize));
            this.currentState = AuctionState.CANCELLED;
    }

    public void undo() {
//        System.out.println("Undoing: " + this);
        if (getCurrentState() == AuctionState.COMPLETE_NULL) return;

        Map<Buyer<E>, Biddable<E>> winningBuyers = result.getWinningBuyerMap();
        winningBuyers.keySet().forEach(buyer -> {
            Biddable<E> eBiddable = winningBuyers.get(buyer);
            E element = eBiddable.getElement();
            buyer.recallPurchase(element);
//            buyer.resetTokens(tokenSize);
            inventory.reList(eBiddable);
        });

        currentState = AuctionState.CANCELLED;
    }

    public enum AuctionState {
        INITIALISED,
        INVITING_BUYERS,
        AWAITING_BIDS,
        ALLOCATING_WINS,
        SUCCESS, // Every buyer bought.
        FAILURE, // No buyers bought.
        COMPLETE_NULL, // No buyers joined the auction.

        CANCELLED // Cancelled due to the failure of an auction high in the stack.

    }

    private final int tokenSize;

    private AuctionResult<E> result;

    private AuctionState currentState;

    private final List<Buyer<E>> buyers = new ArrayList<>();
    private final Lot<E> inventory;
    private final PriorityQueue<BidQueue<E>> prioritizedBidQueues = new PriorityQueue<>(getPriorityQueueComparator());

    private Comparator<BidQueue<E>> getPriorityQueueComparator() {
        return (BidQueue<E> bidQueue, BidQueue<E> otherQueue) -> {
            if (bidQueue==otherQueue) return 0;
            int lengthComparison = bidQueue.size() - otherQueue.size();
            if (lengthComparison != 0) return lengthComparison;
            int valueComparison = (int) (bidQueue.peek() - otherQueue.peek());
            if (valueComparison != 0) return valueComparison;
//           TODO add more logic to determine buyer priority based on their bidQueue.
            return bidQueue.getBuyer().toString().compareTo(otherQueue.getBuyer().toString());
        };
    }

    private final Map<Buyer<E>, Biddable<E>> winningBuyerMap;

    private final Set<Buyer<E>> losingBuyerSet;

    public TokenEntryAuction(int tokenSize, Lot<E> inventory, List<Buyer<E>> potentialBuyers) {
        this.tokenSize = tokenSize;
        this.buyers.addAll(potentialBuyers);
        this.inventory = inventory;
        winningBuyerMap = new HashMap<>();
        losingBuyerSet = new HashSet<>();
        this.currentState = AuctionState.INITIALISED;
    }

    @Override
    public void run() {
//         1. Invite buyers to join the auction.
        currentState = AuctionState.INVITING_BUYERS;

        inviteBuyers();

        if (buyers.size() > inventory.countUnsoldElements())
            throw new IllegalArgumentException(this
                    + ": Number of buyers ("
                    + buyers.size()
                    + ") cannot exceed number of lots ("
                    + inventory.countUnsoldElements()
                    + ").");

//        If no buyers, end the auction.
        if (buyers.size() == 0) {
            currentState = AuctionState.COMPLETE_NULL;
            result = new AuctionResult<>(winningBuyerMap,losingBuyerSet);
        } else currentState = AuctionState.AWAITING_BIDS;
    }

    @Override
    public AuctionResult<E> call() {
        if (!currentState.equals(AuctionState.AWAITING_BIDS))
            throw new IllegalStateException("Auction not awaiting bids.");

//         1. Use buyer count to set maximum bid count.
//        normalisedBidValues = new PascalsTriangle(buyers.size() - 1);

//         2. Instruct Buyers to submit bids.
        requestBids();
        currentState = AuctionState.ALLOCATING_WINS;

//        3. Iterate until all traders have been allocated a sale.

        for (int buyer = 0; buyer < buyers.size(); buyer++) {
            if (!prioritizedBidQueues.isEmpty()){
//            Try to allocate the next winner.
                BidQueue<E> lowestBidderQueue = prioritizedBidQueues.poll();
                allocateNextWinner(lowestBidderQueue);
                }
            }

            currentState = losingBuyerSet.isEmpty() ? AuctionState.SUCCESS : AuctionState.FAILURE;

//              Return the result.
        result = new AuctionResult<>(winningBuyerMap, losingBuyerSet);
        return result;
    }

    private void allocateNextWinner(BidQueue<E> lowestBidderQueue) {
        // Check that the remaining queues all have bids.
        if (lowestBidderQueue.isEmpty()) {
            prioritizedBidQueues.add(lowestBidderQueue);
            handleFailedAuction();
            return;
        }


        // Pair the winning buyer with their purchase.
        Biddable<E> winningLot = lowestBidderQueue.poll();
        Buyer<E> winningBuyer = lowestBidderQueue.getBuyer();
        winningBuyerMap.put(winningBuyer, winningLot);

        // Remove this PrioritisedElement from any other queues.
        List<BidQueue<E>> remainingQueueList = prioritizedBidQueues.stream().toList();

        remainingQueueList.forEach(queue -> {
                    prioritizedBidQueues.remove(queue);
                    queue.lose(winningLot);
                    prioritizedBidQueues.add(queue);
                }
        );

    }

    private void handleFailedAuction() {
//        Empty the bid queue.
        while (prioritizedBidQueues.size()>0) {
            BidQueue<E> eBidQueue = prioritizedBidQueues.poll();
            losingBuyerSet. add(eBidQueue.getBuyer());
        }
    }

    private void requestBids() {

                buyers.forEach(buyer -> {
                    BidQueue<E> bidQ = buyer.assessValues(inventory);
                    prioritizedBidQueues.add(bidQ);
                });

        }

    private void inviteBuyers() {
        //            - trader assigned to buyers that join.
        HashSet<Buyer<E>> participatingBuyerSet = new HashSet<>();
        for (Buyer<E> buyer:buyers
             ) {
            if (buyer.joinAuction(tokenSize, inventory)) participatingBuyerSet.add(buyer);
        }
        buyers.retainAll(participatingBuyerSet);

    }

    public AuctionState getCurrentState() {
        return currentState;
    }
}