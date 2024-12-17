package com.futuredyme.Algorithms.QueueTree;

import com.futuredyme.Algorithms.HungarianAuction.Auction.Auction;
import com.futuredyme.Algorithms.HungarianAuction.TaskElements.TaskBatch;
import com.futuredyme.Algorithms.HungarianAuction.TaskElements.TaskSource;
import com.futuredyme.Algorithms.HungarianAuction.WorkerElements.WorkerGrouping;

import java.util.Deque;
import java.util.List;

public interface BuildMetricExtractor<T extends TaskSource<T,W>, W extends WorkerGrouping<T,W>, B extends GenericBuildMetric<T,W>> {
    B getBuildMetric();


    void incrementTotalAllocationLoops();

    void cacheTaskQueueResult(Auction.AuctionState taskQueueResult, Deque<TaskBatch<T, W>> forwardsQueue, Deque<TaskBatch<T, W>> backwardsQueue, List<Integer> queueProgress);

    int getTotalAllocationLoops();
}
