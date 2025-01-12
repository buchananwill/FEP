package com.futuredyme.Scheduling.Cache;

import com.futuredyme.Algorithms.HungarianAuction.Auction.Auction;
import com.futuredyme.Entities.Metrics.BuildMetricExtractorWithScheduleContext;
import com.futuredyme.Scheduling.Build.TasksWithBoxes.TaskSourceBoxCache;
import org.jetbrains.annotations.Nullable;

import java.util.Set;

public interface SchedulingContext extends SchedulingFramework {

    Set<Long> getWorkSchemaIdSet();

    SchedulingLiveState getSchedulingLiveState();

    void setOutcome(Auction.AuctionState auctionState);

    @Nullable
    Auction.AuctionState getOutcome();

    TaskSourceBoxCache getTaskSourceBoxCache();

    BuildMetricExtractorWithScheduleContext getBuildMetricExtractor();

    boolean succeeded();
}
