package com.futuredyme.Data.EducationScheduling.School;

import com.futuredyme.Data.EducationScheduling.Boxes.*;
import com.futuredyme.Data.EducationScheduling.Cycle.Functions.CycleFactory;
import com.futuredyme.Data.EducationScheduling.Cycle.Functions.CycleFactoryWorkerGrouping;
import com.futuredyme.Data.EducationScheduling.Cycle.Functions.Metrics.BuildMetric;
import com.futuredyme.Data.EducationScheduling.Cycle.Functions.Metrics.QueueTreeNode;
import com.futuredyme.Data.HungarianAuction.Auction.AllocationAuction;
import com.futuredyme.Data.HungarianAuction.Auction.AuctionHouse;
import com.futuredyme.Data.HungarianAuction.Auction.FixedQueueAuctionHouse;
import com.futuredyme.Data.HungarianAuction.TaskElements.*;
import com.futuredyme.Data.HungarianAuction.WorkerElements.Worker;
import com.futuredyme.Data.HungarianAuction.WorkerElements.WorkerDomain;
import com.futuredyme.Data.HungarianAuction.WorkerElements.WorkerPool;
import org.jetbrains.annotations.NotNull;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.Duration;
import java.time.LocalTime;
import java.util.*;

public class PreComputedQueueProcessor {
    private static final Logger logger = LoggerFactory.getLogger(PreComputedQueueProcessor.class);
    private final AuctionHouse<CycleFactory, CycleFactoryWorkerGrouping> auctionHouse = new FixedQueueAuctionHouse<>();
    private final Deque<TaskBatch<CycleFactory, CycleFactoryWorkerGrouping>> forwardsQueue;
    private final Deque<TaskBatch<CycleFactory, CycleFactoryWorkerGrouping>> backwardsQueue = new ArrayDeque<>();
    private final Map<TaskBatch<CycleFactory, CycleFactoryWorkerGrouping>, MultiLayerCycleBox> batchToBoxMap;
    private boolean useDomainProxies = true;

    private final List<Integer> queueProgress = new ArrayList<>();

    public BuildMetric getBuildMetric() {
        return buildMetric;
    }

    private final BuildMetric buildMetric = new BuildMetric(UUID.randomUUID());

    private int loopCounter = 0;
    private final Map<Integer, Integer> successMap = new HashMap<>();
    private final Map<Integer, Integer> failureMap = new HashMap<>();


    public PreComputedQueueProcessor(TaskQueueBuilder taskQueueBuilder) {
        this.forwardsQueue = taskQueueBuilder.getTaskBatchForwardsDeque();
        this.batchToBoxMap = taskQueueBuilder.getBatchToBoxMap();

    }

    /**
     * RULES FOR ALLOCATION: <br/>
     * 1. It's faster to fail and backtrack than to try to forecast failure.<br/>
     * 2. Always include at least enough days to allocate a lesson time to every allocation entrant.<br/>
     * 3. Include days in tiers of the remaining availability of lesson times. Stop including tiers when days >= number of entrants.<br/>
     * 4. The default mode of allocation is to use proxies, limiting allocations to one per domain per auction.<br/>
     * 5. If auctions contain only a single entrant, or if the remaining periods are clustered on too few days, proxies are not used.
     */

    public AllocationAuction.AuctionState processTaskBatchQueue(int multiUndoIncrement, int timeOutInMs) {
        AllocationAuction.AuctionState taskQueueResult = getTaskQueueResult(multiUndoIncrement, timeOutInMs);
        extractBuildMetrics(taskQueueResult);
        logFinalQueueMetrics();
        return taskQueueResult;
    }

    private void extractBuildMetrics(AllocationAuction.AuctionState taskQueueResult) {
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
        if (taskQueueResult.equals(AllocationAuction.AuctionState.SUCCESS)) {
            successMap.put(previousNode, 1);
        }


    }

    private void logFinalQueueMetrics() {
        Iterator<TaskBatch<CycleFactory, CycleFactoryWorkerGrouping>> taskBatchIterator;
        if (forwardsQueue.isEmpty()) {
            taskBatchIterator = backwardsQueue.descendingIterator();
        } else {
            taskBatchIterator = forwardsQueue.iterator();
        }
        int nodeCount = 0;
        while (taskBatchIterator.hasNext()) {
            TaskBatch<CycleFactory, CycleFactoryWorkerGrouping> next = taskBatchIterator.next();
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



    @NotNull
    private AllocationAuction.AuctionState getTaskQueueResult(int multiUndoIncrement, int timeOutInMs) {
        LocalTime start = LocalTime.now();
        boolean processForwards = true;
        int startingQueueSize = forwardsQueue.size();
        int multiUndo = multiUndoIncrement;
        while (!forwardsQueue.isEmpty()) {
            if (++loopCounter >= 20) {
                System.out.println("Next batch: " + backwardsQueue.size());
                loopCounter = 0;
            }
            queueProgress.add(backwardsQueue.size());
            assert forwardsQueue.size() + backwardsQueue.size() == startingQueueSize;
            buildMetric.incrementTotalAllocationLoops();
            if (!processForwards && backwardsQueue.isEmpty()) {
                if (!useDomainProxies) {
                    return AllocationAuction.AuctionState.TREE_FAILURE;
                } else {
                    useDomainProxies = false;
                    processForwards = true;
                    continue;
                }
            }

            processForwards = processForwards ? resultOfProcessForwards() : resultOfProcessBackwards();

            if (Duration.between(start, LocalTime.now()).toMillis() > timeOutInMs) {
                System.out.println("Time out!");
                int undoTarget = multiUndo;
                multiUndo += multiUndoIncrement;
                auctionHouse.undoSomeAuctions(undoTarget);
                int undoCounter = 0;
                while (!backwardsQueue.isEmpty() && undoCounter < undoTarget) {
                    TaskBatch<CycleFactory, CycleFactoryWorkerGrouping> poll = backwardsQueue.poll();
                    batchToBoxMap.get(poll).notifyFullStack();
                    forwardsQueue.push(poll);
                    undoCounter++;
                }
                start = LocalTime.now();
            }
        }


        return AllocationAuction.AuctionState.SUCCESS;
    }

    private boolean resultOfProcessBackwards() {
        boolean processForwards = false;
        TaskBatch<CycleFactory, CycleFactoryWorkerGrouping> previousBatch = backwardsQueue.poll();
        AllocationAuction.AuctionState auctionState = auctionHouse.branchFromLastSuccessfulAuction();
        if (auctionState == AllocationAuction.AuctionState.SUCCESS) {
            backwardsQueue.push(previousBatch);
            processForwards = true;
        } else {
            forwardsQueue.push(previousBatch);
        }
        batchToBoxMap.get(previousBatch).notifyFullStack();
        return processForwards;
    }

    private boolean resultOfProcessForwards() {
        boolean processForwards;
        TaskBatch<CycleFactory, CycleFactoryWorkerGrouping> nextBatch = forwardsQueue.poll();
        processForwards = allocateNextBatch(nextBatch);
        if (processForwards) {
            backwardsQueue.push(nextBatch);
        } else {
            forwardsQueue.push(nextBatch);
        }
        batchToBoxMap.get(nextBatch).notifyFullStack();
        return processForwards;
    }


    private boolean allocateNextBatch(TaskBatch<CycleFactory, CycleFactoryWorkerGrouping> nextBatch) {

        MultiLayerCycleBox personMultiLayerCycleBox = batchToBoxMap.get(nextBatch);

        // 2. Workers
        WorkerPool<CycleFactory, CycleFactoryWorkerGrouping> cycleFactoryWorkerPool = getCycleFactoryWorkerPool(personMultiLayerCycleBox);

        // Holding the auction.
        AllocationAuction.AuctionState auctionState = this.auctionHouse.createNextAuction(cycleFactoryWorkerPool, nextBatch, useDomainProxies);


        // Here is where we handle a auction that failed.
        return auctionState == AllocationAuction.AuctionState.SUCCESS;
    }



    @NotNull
    private WorkerPool<CycleFactory, CycleFactoryWorkerGrouping> getCycleFactoryWorkerPool(TessellationBox<CycleFactory, CycleFactoryWorkerGrouping> tessellationBox) {
        Set<Worker<CycleFactory, CycleFactoryWorkerGrouping>> unMappedWorkersFullHierarchy = tessellationBox.getUnMappedWorkersFullHierarchy();
        Set<WorkerDomain<CycleFactory, CycleFactoryWorkerGrouping>> tessellationBoxDomains = tessellationBox.getDomains();
        WorkerPool<CycleFactory, CycleFactoryWorkerGrouping> cycleFactoryWorkerPool = new WorkerPool<>(unMappedWorkersFullHierarchy);
        cycleFactoryWorkerPool.setDomains(tessellationBoxDomains);
        if (buildMetric.getTotalAllocationLoops() == 1 && cycleFactoryWorkerPool.countAvailableWorkers() == 0)
            throw new IllegalStateException("Why no workers?");
        return cycleFactoryWorkerPool;
    }

}

