package com.futuredyme.Data.Domain.EducationScheduling.Cycle.Metrics;

import com.futuredyme.Algorithms.HungarianAuction.Auction.Auction;
import com.futuredyme.Algorithms.HungarianAuction.TaskElements.TaskBatch;
import com.futuredyme.Algorithms.HungarianAuction.TaskElements.TaskRequest;
import com.futuredyme.Algorithms.HungarianAuction.TaskElements.TaskSource;
import com.futuredyme.Data.Domain.EducationScheduling.Cycle.CycleFactory;
import com.futuredyme.Data.Domain.EducationScheduling.Cycle.CycleWorkerGrouping;
import com.futuredyme.Algorithms.QueueTree.BuildMetricExtractor;

import java.util.*;

public class CycleBuildMetricExtractor implements BuildMetricExtractor<CycleFactory, CycleWorkerGrouping, BuildMetric> {
    private final BuildMetric buildMetric = new BuildMetric(UUID.randomUUID());

    private final Map<Integer, Integer> successMap = new HashMap<>();
    private final Map<Integer, Integer> failureMap = new HashMap<>();
    private Deque<TaskBatch<CycleFactory, CycleWorkerGrouping>> forwardsQueue;
    private Deque<TaskBatch<CycleFactory, CycleWorkerGrouping>> backwardsQueue;


    @Override
    public int getTotalAllocationLoops() {
        return buildMetric.getTotalAllocationLoops();
    }

    @Override
    public void incrementTotalAllocationLoops() {
        buildMetric.incrementTotalAllocationLoops();
    }



    @Override
    public void extractBuildMetrics(Auction.AuctionState taskQueueResult, Deque<TaskBatch<CycleFactory, CycleWorkerGrouping>> forwardsQueue, Deque<TaskBatch<CycleFactory, CycleWorkerGrouping>> backwardsQueue, List<Integer> queueProgress) {
        this.forwardsQueue = forwardsQueue;
        this.backwardsQueue = backwardsQueue;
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

    }

    @Override
    public BuildMetric getBuildMetric() {
        return buildMetric;
    }

    private void logFinalQueueMetrics() {
        Iterator<TaskBatch<CycleFactory,CycleWorkerGrouping>> taskBatchIterator;
        if (forwardsQueue.isEmpty()) {
            taskBatchIterator = backwardsQueue.descendingIterator();
        } else {
            taskBatchIterator = forwardsQueue.iterator();
        }
        int nodeCount = 0;
        while (taskBatchIterator.hasNext()) {
            TaskBatch<CycleFactory,CycleWorkerGrouping> next = taskBatchIterator.next();
            QueueTreeNode queueTreeNode = new QueueTreeNode(next, nodeCount, successMap.get(nodeCount), failureMap.get(nodeCount), buildMetric);
            buildMetric.getQueueTreeNodes().add(queueTreeNode);
            nodeCount++;
            next.getTasks().stream()
                    .map(TaskRequest::getTaskSource)
                    .map(TaskSource::getNodeLinks)
                    .flatMap(List::stream)
                    .map(CycleFactory::getCycleSubspanGroupCostCounts)
                    .flatMap(List::stream)
                    .distinct().forEach(buildMetric::addServiceProductCycleInfinityCount);
        }

    }

}
