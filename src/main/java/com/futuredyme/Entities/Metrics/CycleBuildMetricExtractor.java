package com.futuredyme.Entities.Metrics;

import com.futuredyme.Algorithms.HungarianAuction.Auction.Auction;
import com.futuredyme.Algorithms.HungarianAuction.TaskElements.TaskBatch;
import com.futuredyme.Algorithms.HungarianAuction.TaskElements.TaskRequest;
import com.futuredyme.Algorithms.HungarianAuction.TaskElements.TaskSource;
import com.futuredyme.Scheduling.TaskSources.Factories.WorkProjectSeriesFactory;
import com.futuredyme.Scheduling.TaskSources.Artifacts.CycleWorkerGrouping;
import com.futuredyme.Algorithms.QueueTree.BuildMetricExtractor;

import java.util.*;

public class CycleBuildMetricExtractor implements BuildMetricExtractor<WorkProjectSeriesFactory, CycleWorkerGrouping, BuildMetric>, SuccessFailureExtractor {
    private final BuildMetric buildMetric = new BuildMetric();

    private final Map<Integer, Integer> successMap = new HashMap<>();
    private final Map<Integer, Integer> failureMap = new HashMap<>();
    private Auction.AuctionState taskQueueResult;
    private Deque<TaskBatch<WorkProjectSeriesFactory, CycleWorkerGrouping>> forwardsQueue;
    private Deque<TaskBatch<WorkProjectSeriesFactory, CycleWorkerGrouping>> backwardsQueue;
    private List<Integer> queueProgress;


    @Override
    public int getTotalAllocationLoops() {
        return buildMetric.getTotalAllocationLoops();
    }

    @Override
    public void incrementTotalAllocationLoops() {
        buildMetric.incrementTotalAllocationLoops();
    }



    @Override
    public void cacheTaskQueueResult(Auction.AuctionState taskQueueResult, Deque<TaskBatch<WorkProjectSeriesFactory, CycleWorkerGrouping>> forwardsQueue, Deque<TaskBatch<WorkProjectSeriesFactory, CycleWorkerGrouping>> backwardsQueue, List<Integer> queueProgress) {
        this.taskQueueResult = taskQueueResult;
        this.forwardsQueue = forwardsQueue;
        this.backwardsQueue = backwardsQueue;
        this.queueProgress = queueProgress;
    }

    @Override
    public BuildMetric getBuildMetric() {
        buildMetric.setFinalState(taskQueueResult);
        Integer previousNode = null;
        for (Integer node : queueProgress) {
            if (previousNode != null) {
                if (previousNode < node) {
                    successMap.compute(previousNode, (key, oldValue) -> oldValue == null ? 1 : oldValue + 1);
                } else {
                    failureMap.compute(previousNode, (key, oldValue) -> oldValue == null ? 1 : oldValue + 1);
                }
            }
            previousNode = node;
        }
        if (taskQueueResult.equals(Auction.AuctionState.SUCCESS)) {
            successMap.put(previousNode, 1);
        }

        logFinalQueueMetrics();
        return buildMetric;
    }

    private void logFinalQueueMetrics() {
        Iterator<TaskBatch<WorkProjectSeriesFactory,CycleWorkerGrouping>> taskBatchIterator;
        if (forwardsQueue.isEmpty()) {
            taskBatchIterator = backwardsQueue.descendingIterator();
        } else {
            taskBatchIterator = forwardsQueue.iterator();
        }
        int nodeCount = 0;
        while (taskBatchIterator.hasNext()) {
            TaskBatch<WorkProjectSeriesFactory,CycleWorkerGrouping> next = taskBatchIterator.next();
            QueueTreeNode queueTreeNode = buildMetric.addNode(nodeCount, this);
            queueTreeNode.addTasks(next);
            nodeCount++;
            next.getTasks().stream()
                    .map(TaskRequest::getTaskSource)
                    .map(TaskSource::getNodeLinks)
                    .flatMap(List::stream)
                    .distinct()
                    .forEach(cycleFactory -> cycleFactory.linkWorkProjectSeriesMetrics(buildMetric));
        }

    }

    @Override
    public int getSuccessCount(int nodeNumber) {
        return successMap.getOrDefault(nodeNumber, 0);
    }

    @Override
    public int getFailureCount(int nodeNumber) {
        return failureMap.getOrDefault(nodeNumber, 0);
    }
}
