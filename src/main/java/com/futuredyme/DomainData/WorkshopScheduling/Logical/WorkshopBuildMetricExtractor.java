package com.futuredyme.DomainData.WorkshopScheduling.Logical;

import com.futuredyme.Algorithms.HungarianAuction.Auction.Auction;
import com.futuredyme.Algorithms.HungarianAuction.TaskElements.TaskBatch;
import com.futuredyme.Algorithms.QueueTree.BuildMetricExtractor;

import java.util.Deque;
import java.util.List;

public class WorkshopBuildMetricExtractor implements BuildMetricExtractor<WorkshopSeriesBuilder, WorkshopTime, WorkshopBuildMetric> {

    private final WorkshopBuildMetric workshopBuildMetric = new WorkshopBuildMetric();
    @Override
    public WorkshopBuildMetric getBuildMetric() {
        return null;
    }

    @Override
    public void incrementTotalAllocationLoops() {

    }

    @Override
    public void extractBuildMetrics(Auction.AuctionState taskQueueResult, Deque<TaskBatch<WorkshopSeriesBuilder, WorkshopTime>> forwardsQueue, Deque<TaskBatch<WorkshopSeriesBuilder, WorkshopTime>> backwardsQueue, List<Integer> queueProgress) {

    }

    @Override
    public int getTotalAllocationLoops() {
        return 0;
    }
}
