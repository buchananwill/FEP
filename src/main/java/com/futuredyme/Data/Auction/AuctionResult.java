package com.futuredyme.Data.Auction;

import java.util.List;
import java.util.Map;
import java.util.stream.Stream;

public class AuctionResult<E> {
    private final Map<Buyer<E>, Biddable<E>> successfulBuyers;
    private final List<Buyer<E>> failedBuyers;


    public AuctionResult(Map<Buyer<E>, Biddable<E>> successfulBuyersMap, List<Buyer<E>> failedBuyers) {
        this.successfulBuyers = successfulBuyersMap;
        this.failedBuyers = failedBuyers;
    }

    // getters
    public Map<Buyer<E>, Biddable<E>> getSuccessfulBuyerMap() {
        return successfulBuyers;
    }

    public List<Buyer<E>> getFailedBuyers() {
        return failedBuyers;
    }

    public List<Biddable<E>> getSoldLots() {
        Stream<Buyer<E>> successfulBuyers = this.successfulBuyers.keySet().stream();
        return successfulBuyers.map(this.successfulBuyers::get).toList();
    }


}
