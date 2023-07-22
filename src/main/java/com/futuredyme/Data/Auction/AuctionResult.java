package com.futuredyme.Data.Auction;

import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Stream;

public class AuctionResult<E> {
    private final Map<Buyer<E>, Biddable<E>> successfulBuyers;
    private final Set<Buyer<E>> failedBuyers;


    public AuctionResult(Map<Buyer<E>, Biddable<E>> successfulBuyersMap, Set<Buyer<E>> failedBuyers) {
        this.successfulBuyers = successfulBuyersMap;
        this.failedBuyers = failedBuyers;
    }

    // getters
    public Map<Buyer<E>, Biddable<E>> getWinningBuyerMap() {
        return successfulBuyers;
    }

    public Set<Buyer<E>> getFailedBuyers() {
        return failedBuyers;
    }

    public List<Biddable<E>> getSoldLots() {
        Stream<Buyer<E>> successfulBuyers = this.successfulBuyers.keySet().stream();
        return successfulBuyers.map(this.successfulBuyers::get).toList();
    }


}
