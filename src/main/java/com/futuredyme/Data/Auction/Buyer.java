package com.futuredyme.Data.Auction;

import java.util.List;

public interface Buyer<E> {
    public BidQueue<E> assessValues(int maxBidCount, Lot<E> inventory);

    public boolean joinAuction(int tokenSize, Lot<E> inventory);

    void receivePurchase(E purchase);

    List<Integer> getRemainingTokens();

    void rebateToken(int tokenSize);
}
