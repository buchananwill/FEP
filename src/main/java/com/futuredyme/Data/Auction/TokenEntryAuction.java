package com.futuredyme.Data.Auction;

import com.futuredyme.Utils.PascalsTriangle;

import java.util.*;
import java.util.concurrent.Callable;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public class TokenEntryAuction<E> implements Runnable, Callable<AuctionResult<E>> {

    public enum AuctionState {
        INITIALISED,
        INVITING_BUYERS,
        AWAITING_BIDS,
        ALLOCATING_WINS,
        COMPLETE_SUCCESS, // Every buyer bought.
        COMPLETE_FAILURE, // No buyers bought.
        PARTIAL_SUCCESS, // Some buyers bought.
        COMPLETE_NULL // No buyers joined the auction.

    }

    private final int tokenSize;

    private AuctionResult<E> result;

    private AuctionState currentState;

    private final Set<Biddable<E>> lots = new HashSet<>();
    private final List<Buyer<E>> buyers = new ArrayList<>();
    private final Lot<E> inventory;

    private Map<Boolean, List<Buyer<E>>> participatingBuyerMap;
    private PascalsTriangle normalisedBidValues;
    private final List<Trader<E>> traders = new ArrayList<>();

    // TODO could this map be extracted to a Priority Queue of BPQs mapped to their owners?
    private final Map<BidQueue<E>, Trader<E>> mapBidsToTraders = new HashMap<>();

    private final Map<Buyer<E>, Biddable<E>> winningBuyerMap;

    public TokenEntryAuction(int tokenSize, Lot<E> inventory, List<Buyer<E>> potentialBuyers) {
        this.tokenSize = tokenSize;
        this.buyers.addAll(potentialBuyers);
        this.inventory = inventory;
        winningBuyerMap = new HashMap<>();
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
            result = new AuctionResult<>(null, null);
        } else currentState = AuctionState.AWAITING_BIDS;
    }

    @Override
    public AuctionResult<E> call() {
        if (!currentState.equals(AuctionState.AWAITING_BIDS))
            throw new IllegalStateException("Auction not awaiting bids.");

//         2. Use buyer count to set maximum bid count.
        normalisedBidValues = new PascalsTriangle(buyers.size() - 1);

//         3. Instruct traders to submit bids (traders request valuation from the buyer).
        requestBids();

//        4. Iterate until all traders have been allocated a sale.
        currentState = AuctionState.ALLOCATING_WINS;
        while (!mapBidsToTraders.isEmpty()) {
            if(!allocateNextWinner()) return result;
        }

//        5. Reaching here assumes a successful auction.
        currentState = AuctionState.COMPLETE_SUCCESS;
//        Return the result to update the pool of available PrioritisedElements.
        return new AuctionResult<>(winningBuyerMap, null);

    }

    private boolean allocateNextWinner() {
        // Check that the remaining queues all have bids.
        if (mapBidsToTraders.keySet().stream().allMatch(BidQueue::isEmpty)) {
            handleFailedAuction();
            return false;
        }

        // Find queue with the highest top bid.
        Comparator<BidQueue<E>> queuePeek = Comparator.comparingDouble(BidQueue::peek);
        Optional<BidQueue<E>> highestBidderQueue = mapBidsToTraders.keySet().stream().max(queuePeek);

        if (highestBidderQueue.isEmpty()) throw new IllegalArgumentException("Winning Bidder Not Found");

        // Check for tied bids and award to the buyer with the fewest lots remaining in the pool.
        BidQueue<E> winningQueue;
        Comparator<BidQueue<E>> queueLength = Comparator.comparingInt(BidQueue::size);

        double highestBid = highestBidderQueue.get().peek();

        AtomicInteger numberOfTiedBidders = new AtomicInteger();
        Stream<BidQueue<E>> tiedBidders = mapBidsToTraders.keySet()
                .stream()
                .filter(queue -> queue.peek() == highestBid)
                .peek(queue -> numberOfTiedBidders.getAndIncrement());
        if (numberOfTiedBidders.get() > 1) {
            var shortestWinningQueue = tiedBidders.min(queueLength);
            winningQueue = shortestWinningQueue.orElseGet(highestBidderQueue::get);
        } else winningQueue = highestBidderQueue.get();


        // Unite winning buyer with their purchase.
        Biddable<E> winningLot = winningQueue.poll();
        Trader<E> winningTrader = mapBidsToTraders.get(winningQueue);
        Buyer<E> winningBuyer = winningTrader.getBuyer();
        winningBuyer.receivePurchase(winningLot.getElement());
        winningBuyerMap.put(winningBuyer, winningLot);

        // Remove the queue that has been fulfilled.
        mapBidsToTraders.remove(winningQueue);

        // Remove this PrioritisedElement from any other queues.
        mapBidsToTraders.keySet().forEach(queue -> queue.lose(winningLot));

        return true;
    }

    private void handleFailedAuction() {
        // Set end state
        currentState = winningBuyerMap.size() == 0 ? AuctionState.COMPLETE_FAILURE : AuctionState.PARTIAL_SUCCESS;
        var remainingKeys = mapBidsToTraders.keySet();

        List<Buyer<E>> failedBuyerList = new ArrayList<>(remainingKeys
                .stream()
                .filter(BidQueue::isEmpty)
                .map(bidQ -> mapBidsToTraders.get(bidQ).getBuyer())
                .toList()
        );

        result = new AuctionResult<>(winningBuyerMap, failedBuyerList);
    }

    private void requestBids() {
        participatingBuyerMap.get(true)
                .forEach(eBuyer -> traders.add(new Trader<>(eBuyer, inventory)));

        for (int trader = 0; trader < traders.size(); trader++) {
            var bidQueue = traders.get(0).calculateBids(buyers.size(), normalisedBidValues);
                mapBidsToTraders.put(bidQueue, traders.get(trader));
            }
        }

    private void inviteBuyers() {
        //            - trader assigned to buyers that join.

        participatingBuyerMap = buyers
                .stream()
                .collect(Collectors.partitioningBy(
                        eBuyer -> eBuyer.joinAuction(tokenSize, inventory)
                        )
                );

        buyers.removeAll(participatingBuyerMap.get(false));

    }

    public AuctionState getCurrentState() {
        return currentState;
    }
}