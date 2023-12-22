package com.futuredyme.Algorithms.QueueTree;

import com.futuredyme.Algorithms.HungarianAuction.WorkerElements.WorkerGrouping;
import com.futuredyme.Algorithms.HungarianAuction.Auction.Auction;
import com.futuredyme.Algorithms.HungarianAuction.Auction.AuctionHouse;
import com.futuredyme.Algorithms.HungarianAuction.Auction.FixedQueueAuctionHouse;
import com.futuredyme.Algorithms.HungarianAuction.TaskElements.*;
import com.futuredyme.Algorithms.HungarianAuction.WorkerElements.Worker;
import com.futuredyme.Algorithms.HungarianAuction.WorkerElements.WorkerDomain;
import com.futuredyme.Algorithms.HungarianAuction.WorkerElements.WorkerPool;
import com.futuredyme.Algorithms.Tessellation.TessellationBox;
import org.jetbrains.annotations.NotNull;

import java.time.Duration;
import java.time.LocalTime;
import java.util.*;

public class PreComputedQueueProcessor<T extends TaskSource<T,W>, W extends WorkerGrouping<T,W>, B extends GenericBuildMetric<T,W>> {
    private final AuctionHouse<T,W> auctionHouse = new FixedQueueAuctionHouse<>();
    private final Deque<TaskBatch<T,W>> forwardsQueue;
    private final Deque<TaskBatch<T,W>> backwardsQueue = new ArrayDeque<>();
    private final Map<TaskBatch<T,W>, TessellationBox<T,W>> batchToBoxMap;
    private boolean useDomainProxies = true;

    private final List<Integer> queueProgress = new ArrayList<>();

    public B getBuildMetric() {
        return buildMetricExtractor.getBuildMetric();
    }

    private final BuildMetricExtractor<T,W, B> buildMetricExtractor;


    private int loopCounter = 0;


    public PreComputedQueueProcessor(TaskQueueBuilder<T,W> taskQueueBuilder, BuildMetricExtractor<T, W, B> buildMetricExtractor) {
        this.forwardsQueue = taskQueueBuilder.getTaskBatchForwardsDeque();
        this.batchToBoxMap = taskQueueBuilder.getBatchToBoxMap();

        this.buildMetricExtractor = buildMetricExtractor;
    }

    /**
     * RULES FOR ALLOCATION: <br/>
     * 1. It's faster to fail and backtrack than to try to forecast failure.<br/>
     * 2. Always include at least enough days to allocate a lesson time to every allocation entrant.<br/>
     * 3. Include days in tiers of the remaining availability of lesson times. Stop including tiers when days >= number of entrants.<br/>
     * 4. The default mode of allocation is to use proxies, limiting allocations to one per domain per auction.<br/>
     * 5. If auctions contain only a single entrant, or if the remaining periods are clustered on too few days, proxies are not used.
     */

    public Auction.AuctionState processTaskBatchQueue(int multiUndoIncrement, int timeOutInMs) {
        Auction.AuctionState taskQueueResult = getTaskQueueResult(multiUndoIncrement, timeOutInMs);
        buildMetricExtractor.extractBuildMetrics(taskQueueResult, forwardsQueue, backwardsQueue, queueProgress);
        return taskQueueResult;
    }





    @NotNull
    private Auction.AuctionState getTaskQueueResult(int multiUndoIncrement, int timeOutInMs) {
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
            buildMetricExtractor.incrementTotalAllocationLoops();
            if (!processForwards && backwardsQueue.isEmpty()) {
                if (!useDomainProxies) {
                    return Auction.AuctionState.TREE_FAILURE;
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
                    TaskBatch<T,W> poll = backwardsQueue.poll();
                    batchToBoxMap.get(poll).notifyFullStack();
                    forwardsQueue.push(poll);
                    undoCounter++;
                }
                start = LocalTime.now();
            }
        }


        return Auction.AuctionState.SUCCESS;
    }

    private boolean resultOfProcessBackwards() {
        boolean processForwards = false;
        TaskBatch<T,W> previousBatch = backwardsQueue.poll();
        Auction.AuctionState auctionState = auctionHouse.branchFromLastSuccessfulAuction();
        if (auctionState == Auction.AuctionState.SUCCESS) {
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
        TaskBatch<T,W> nextBatch = forwardsQueue.poll();
        processForwards = allocateNextBatch(nextBatch);
        if (processForwards) {
            backwardsQueue.push(nextBatch);
        } else {
            forwardsQueue.push(nextBatch);
        }
        batchToBoxMap.get(nextBatch).notifyFullStack();
        return processForwards;
    }


    private boolean allocateNextBatch(TaskBatch<T,W> nextBatch) {

        TessellationBox<T, W> personMultiLayerCycleBox = batchToBoxMap.get(nextBatch);

        // 2. Workers
        WorkerPool<T,W> cycleFactoryWorkerPool = getCycleFactoryWorkerPool(personMultiLayerCycleBox);

        // Holding the auction.
        Auction.AuctionState auctionState = this.auctionHouse.createNextAuction(cycleFactoryWorkerPool, nextBatch, useDomainProxies);


        // Here is where we handle a auction that failed.
        return auctionState == Auction.AuctionState.SUCCESS;
    }



    @NotNull
    private WorkerPool<T,W> getCycleFactoryWorkerPool(TessellationBox<T,W> tessellationBox) {
        Set<Worker<T,W>> unMappedWorkersFullHierarchy = tessellationBox.getUnMappedWorkersFullHierarchy();
        Set<WorkerDomain<T,W>> tessellationBoxDomains = tessellationBox.getDomains();
        WorkerPool<T,W> cycleFactoryWorkerPool = new WorkerPool<>(unMappedWorkersFullHierarchy);
        cycleFactoryWorkerPool.setDomains(tessellationBoxDomains);
        if (buildMetricExtractor.getTotalAllocationLoops() == 1 && cycleFactoryWorkerPool.countAvailableWorkers() == 0)
            throw new IllegalStateException("Why no workers?");
        return cycleFactoryWorkerPool;
    }

}

