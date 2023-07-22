package com.futuredyme.Data.Auction;

import java.util.List;

public interface Buyer<E> {
    public BidQueue<E> assessValues(Lot<E> inventory);

    public boolean joinAuction(int tokenSize, Lot<E> inventory);

    void receivePurchase(E purchase);

    List<Integer> getRemainingTokens();

    void resetTokens(int tokenSize);

    boolean hasTokensOfSize(int tokenSize);

    int checkFeasibilityCount(Lot<E> inventory, int tokenSize);

    List<Biddable<E>> getEssentialBiddables();

    void recallPurchase(E element);

    boolean hasEnoughBiddablesOfSize(int tokenSize);
}
