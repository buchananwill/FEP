package com.futuredyme.Scheduling.Cache;

import com.futuredyme.Algorithms.HungarianAuction.Auction.Auction;
import org.jetbrains.annotations.Nullable;

import java.util.Set;

public interface SchedulingContext extends SchedulingFramework {

    Set<Long> getWorkProjectSeriesSchemaIdSet();

    SchedulingLiveState getSchedulingLiveState();

    void setOutcome(Auction.AuctionState auctionState);

    @Nullable
    Auction.AuctionState getOutcome();
}
