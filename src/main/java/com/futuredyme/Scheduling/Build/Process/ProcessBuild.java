package com.futuredyme.Scheduling.Build.Process;

import com.futuredyme.Algorithms.HungarianAuction.Auction.Auction;
import com.futuredyme.Algorithms.QueueTree.BuildMetricExtractor;
import com.futuredyme.Algorithms.QueueTree.PreComputedQueueProcessor;
import com.futuredyme.Algorithms.QueueTree.TaskQueueBuilder;
import com.futuredyme.Scheduling.TaskSources.Artifacts.CycleWorkerGrouping;
import com.futuredyme.Scheduling.TaskSources.Factories.WorkProjectFactory;
import com.futuredyme.Entities.Metrics.BuildMetric;

public class ProcessBuild {

    private final TaskQueueBuilder<WorkProjectFactory, CycleWorkerGrouping> taskQueueBuilder;

    private final BuildMetricExtractor<WorkProjectFactory, CycleWorkerGrouping, BuildMetric> metricExtractor;

    private Auction.AuctionState auctionState = null;

    public ProcessBuild(TaskQueueBuilder<WorkProjectFactory, CycleWorkerGrouping> taskQueueBuilder, BuildMetricExtractor<WorkProjectFactory, CycleWorkerGrouping, BuildMetric> metricExtractor) {
        this.taskQueueBuilder = taskQueueBuilder;
        this.metricExtractor = metricExtractor;
    }

    public Auction.AuctionState doBuild(int multiUndoIncrement, int timeout) {
        if (auctionState != null) return auctionState;
        PreComputedQueueProcessor<WorkProjectFactory, CycleWorkerGrouping, BuildMetric> queueProcessor = new PreComputedQueueProcessor<>(taskQueueBuilder, metricExtractor, new LatchingQueueProcessInterceptor());
        auctionState = queueProcessor.processTaskBatchQueue(multiUndoIncrement, timeout);
        return auctionState;
    }
}
