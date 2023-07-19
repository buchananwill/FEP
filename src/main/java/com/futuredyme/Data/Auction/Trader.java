package com.futuredyme.Data.Auction;

import com.futuredyme.Utils.PascalsTriangle;

import java.util.*;

public class Trader<E> {

    private final Buyer<E> buyer;

    private final Lot<E> inventory;

    public Trader(Buyer<E> buyer, Lot<E> inventory) {
        this.buyer = buyer;
        this.inventory = inventory;
    }

    public BidQueue<E> calculateBids(int maxBidCount, PascalsTriangle triangle) {
        BidQueue<E> bidQueue = new BidQueue<>(maxBidCount, buyer);
        /**
         * 1. Fetch a bounded priority queue of keys.
         * 2. Fetch the fractions for the triangle row with corresponding number of values.
         * 3. Associate the keys with the values.
         * **/
        BidQueue<E> valuedLotQueue;

        valuedLotQueue = buyer.assessValues(maxBidCount, inventory);
        return valuedLotQueue;

//        int numberOfBids = valuedLotQueue.size();
//        List<Double> bidValueList = new LinkedList<>(triangle.getRowFractions(numberOfBids-1));
//        bidValueList.sort(Comparator.reverseOrder());
//
//        for (int bids = 0; bids < numberOfBids; bids++) {
//            double bidValue = bidValueList.remove(0);
//            var lot = valuedLotQueue.poll();
//            lot.setValue(buyer, bidValue);
//            bidQueue.offer(lot);
//        }
//
//        return Optional.of(bidQueue);
    }
    public Buyer<E> getBuyer() {
        return buyer;
    }

}
