package com.futuredyme.Scheduling.Build.Process;

import com.futuredyme.Algorithms.HungarianAuction.Auction.Auction;
import com.futuredyme.Algorithms.QueueTree.BuildMetricExtractor;
import com.futuredyme.Algorithms.QueueTree.PreComputedQueueProcessor;
import com.futuredyme.Algorithms.QueueTree.TaskQueueBuilder;
import com.futuredyme.Scheduling.TaskSources.Artifacts.CycleWorkerGrouping;
import com.futuredyme.Scheduling.TaskSources.Factories.WorkProjectSeriesFactory;
import com.futuredyme.Entities.Metrics.BuildMetric;

public class ProcessBuild {

    private final TaskQueueBuilder<WorkProjectSeriesFactory, CycleWorkerGrouping> taskQueueBuilder;

    private final BuildMetricExtractor<WorkProjectSeriesFactory, CycleWorkerGrouping, BuildMetric> metricExtractor;

    private Auction.AuctionState auctionState = null;

    public ProcessBuild(TaskQueueBuilder<WorkProjectSeriesFactory, CycleWorkerGrouping> taskQueueBuilder, BuildMetricExtractor<WorkProjectSeriesFactory, CycleWorkerGrouping, BuildMetric> metricExtractor) {
        this.taskQueueBuilder = taskQueueBuilder;
        this.metricExtractor = metricExtractor;
    }

    public Auction.AuctionState doBuild(int multiUndoIncrement, int timeout) {
        if (auctionState != null) return auctionState;
        PreComputedQueueProcessor<WorkProjectSeriesFactory, CycleWorkerGrouping, BuildMetric> queueProcessor = new PreComputedQueueProcessor<>(taskQueueBuilder, metricExtractor, new LatchingQueueProcessInterceptor());
        auctionState = queueProcessor.processTaskBatchQueue(multiUndoIncrement, timeout);
        return auctionState;
    }
}
