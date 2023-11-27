package com.futuredyme.Data.EducationScheduling.School.Builders;

import com.futuredyme.Data.EducationScheduling.Boxes.*;
import com.futuredyme.Data.EducationScheduling.Cycle.Functions.CycleFactory;
import com.futuredyme.Data.EducationScheduling.School.TaskQueueBuilder;
import com.futuredyme.Data.HungarianAuction.Elements.*;
import com.futuredyme.Data.HungarianAuction.Process.*;
import org.jetbrains.annotations.NotNull;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.Duration;
import java.time.LocalTime;
import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;

public class PreComputedQueueProcessor {
    private static final Logger logger = LoggerFactory.getLogger(PreComputedQueueProcessor.class);
    private final AuctionHouse<CycleFactory> auctionHouse = new FixedQueueAuctionHouse<>();
    private final Deque<TaskBatch<CycleFactory>> forwardsQueue;
    private final Deque<TaskBatch<CycleFactory>> backwardsQueue = new ArrayDeque<>();
    private final Map<TaskBatch<CycleFactory>, MultiLayerCycleBox> batchToBoxMap;
    private final AtomicInteger totalAuctionCounter = new AtomicInteger();
    private boolean useDomainProxies = true;

    private final List<Integer> queueProgress = new ArrayList<>();

    private int loopCounter = 0;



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
        generateQueueLog(taskQueueResult);
        return taskQueueResult;
    }

    private void generateQueueLog(AllocationAuction.AuctionState taskQueueResult) {
        logger.info("Final queue result: " + taskQueueResult.toString());
        logger.info("Number of loops completed: " + totalAuctionCounter);
        Map<Integer, Integer> successMap = new HashMap<>();
        Map<Integer, Integer> failureMap = new HashMap<>();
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
        if (taskQueueResult.equals(AllocationAuction.AuctionState.SUCCESS)) successMap.put(previousNode, 1);
        logOutcomeMap(successMap, "Success");
        logOutcomeMap(failureMap, "Failure");
        logFinalQueueState();
    }

    private void logFinalQueueState() {
        Iterator<TaskBatch<CycleFactory>> taskBatchIterator;
        if (forwardsQueue.isEmpty()) {
            taskBatchIterator = backwardsQueue.descendingIterator();
        } else {
            taskBatchIterator = forwardsQueue.iterator();
        }
        int nodeCount = 0;
        while (taskBatchIterator.hasNext()) {
            logger.info("Node: "+ nodeCount + "; " + taskBatchIterator.next());
            nodeCount++;
        }

    }

    private static void logOutcomeMap(Map<Integer, Integer> outcomeMap, String outcome) {
        outcomeMap.forEach((node, outcomeCount) -> logger.info("Node: " + node + "; "+ outcome + "count: " + outcomeCount));
    }

    @NotNull
    private AllocationAuction.AuctionState getTaskQueueResult(int multiUndoIncrement, int timeOutInMs) {
        LocalTime start = LocalTime.now();
        boolean processForwards = true;
        int startingQueueSize = forwardsQueue.size();
        int multiUndo = multiUndoIncrement;
        while (!forwardsQueue.isEmpty()) {
            if (++loopCounter >= 100) {
                System.out.println("Next batch: " + backwardsQueue.size());
                loopCounter = 0;
            }
            queueProgress.add(backwardsQueue.size());
            assert forwardsQueue.size() + backwardsQueue.size() == startingQueueSize;
            totalAuctionCounter.incrementAndGet();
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
                    TaskBatch<CycleFactory> poll = backwardsQueue.poll();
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
        TaskBatch<CycleFactory> previousBatch = backwardsQueue.poll();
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
        TaskBatch<CycleFactory> nextBatch = forwardsQueue.poll();
        processForwards = allocateNextBatch(nextBatch);
        if (processForwards) {
            backwardsQueue.push(nextBatch);
        } else {
            forwardsQueue.push(nextBatch);
        }
        batchToBoxMap.get(nextBatch).notifyFullStack();
        return processForwards;
    }


    private boolean allocateNextBatch(TaskBatch<CycleFactory> nextBatch) {

        MultiLayerCycleBox personMultiLayerCycleBox = batchToBoxMap.get(nextBatch);

        // 2. Workers
        WorkerPool<CycleFactory> cycleFactoryWorkerPool = getCycleFactoryWorkerPool(personMultiLayerCycleBox);

        // Holding the auction.
        AllocationAuction.AuctionState auctionState = this.auctionHouse.taskBatchAuction(cycleFactoryWorkerPool, nextBatch, useDomainProxies);


        // Here is where we handle a auction that failed.
        if (auctionState != AllocationAuction.AuctionState.SUCCESS) {
            return false;
        }

        personMultiLayerCycleBox.notifyFullStack();

        return true;
    }



    @NotNull
    private WorkerPool<CycleFactory> getCycleFactoryWorkerPool(TessellationBox<CycleFactory> tessellationBox) {
        Set<Worker<CycleFactory>> unMappedWorkersFullHierarchy = tessellationBox.getUnMappedWorkersFullHierarchy();
        Set<WorkerDomain<CycleFactory>> tessellationBoxDomains = tessellationBox.getDomains();
        WorkerPool<CycleFactory> cycleFactoryWorkerPool = new WorkerPool<>(unMappedWorkersFullHierarchy);
        cycleFactoryWorkerPool.setDomains(tessellationBoxDomains);
        if (this.totalAuctionCounter.get() == 1 && cycleFactoryWorkerPool.countAvailableWorkers() == 0)
            throw new IllegalStateException("Why no workers?");
        return cycleFactoryWorkerPool;
    }

}

