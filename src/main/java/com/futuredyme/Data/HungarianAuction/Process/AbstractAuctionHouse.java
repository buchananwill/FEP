package com.futuredyme.Data.HungarianAuction.Process;

import com.futuredyme.Data.HungarianAuction.Elements.*;
import org.jetbrains.annotations.NotNull;

import java.util.*;
import java.util.stream.Collectors;

public abstract class AbstractAuctionHouse<T> implements AuctionHouse<T> {
    // Initialise auction queue and finished auction list.
    protected final Deque<AllocationAuction<T>> successfulAuctions = new ArrayDeque<>();
    protected final Deque<AllocationAuction<T>> failedAuctions = new ArrayDeque<>();
    protected final List<AllocationAuction<T>> voidedAuctions = new ArrayList<>();
    protected final List<List<AllocationAuction<T>>> auctionSeries = new ArrayList<>();

    @NotNull
    protected static <T> WorkerPool<T> createProxyPool(int currentTokenSize, Map<WorkerDomain<T>, Set<WorkerGrouping<T>>> availableWorkerGroupings) {
        WorkerPool<T> poolForThisAuction;
        Set<DomainProxy<T>> domainProxies = availableWorkerGroupings.values().stream().map(workerGroupings -> new DomainProxy<>(workerGroupings, currentTokenSize)).collect(Collectors.toSet());
        Set<WorkerGrouping<T>> workerGroupingSet = domainProxies.stream().map(domainProxy -> (WorkerGrouping<T>) domainProxy).collect(Collectors.toSet());
        WorkerPool<T> proxyPool = new WorkerPool<>(domainProxies.stream().map(DomainProxy::getWorkerUnits).flatMap(Set::stream).collect(Collectors.toSet()));
        proxyPool.addValidWorkerGroupings(workerGroupingSet);
        poolForThisAuction = proxyPool;
        return poolForThisAuction;
    }


    @Override
    public abstract AllocationAuction.AuctionState openAuction(WorkerPool<T> workerPool, Set<TaskSource<T>> taskSourceSet, int currentTokenSize);

    protected void processSuccessfulAuction(AllocationAuction<T> auction) {
        AuctionResult<T> result = auction.getResult();
        Set<Assignment<T>> winningAssignmentSet = result.getAssignmentSet();
        WorkerPool<T> workerPool = auction.getWorkerPool();

//        Assign the winning workerGroupings.
        winningAssignmentSet.forEach(assignment -> {
                    AbstractAuctionHouse.confirmAssignment(workerPool, assignment);
                }
        );

        successfulAuctions.push(auction);
    }

    protected static <T> void confirmAssignment(WorkerPool<T> workerPool, Assignment<T> assignment) {
        WorkerGrouping<T> workerGrouping = assignment.workerGrouping();
        TaskSource<T> taskSource = assignment.task().getTaskSource();
        if (workerGrouping instanceof DomainProxy<T> domainProxy) {
            workerGrouping = domainProxy.getOptimalWorkerGrouping(assignment.task());
        }
        taskSource.receiveWorkerGrouping(workerGrouping, assignment.task().getEntryToken());
        workerPool.assignAll(List.of(workerGrouping));
    }

    @Override
    public boolean rebateTokensForFailedAuction() {
        if (failedAuctions.isEmpty()) return false;
        while (!failedAuctions.isEmpty()) {
            AllocationAuction<T> lastFailedAuction = failedAuctions.poll();
            lastFailedAuction.rebateTaskSources();
            lastFailedAuction.getWorkerPool().resetWorkerAvailability();
            voidedAuctions.add(lastFailedAuction);

        }
        return true;
    }

    @Override
    public AllocationAuction.AuctionState branchFromLastSuccessfulAuction() {
        if (successfulAuctions.isEmpty())
            return AllocationAuction.AuctionState.TREE_FAILURE;

        AllocationAuction<T> lastSuccessfulAuction = successfulAuctions.poll();
        AbstractAuctionHouse.undoAuction(lastSuccessfulAuction);
        AllocationAuction.AuctionState stateAfterAlternativeSearch = lastSuccessfulAuction.findAlternativeAllocation();
        if (stateAfterAlternativeSearch == AllocationAuction.AuctionState.SUCCESS) {
            processSuccessfulAuction(lastSuccessfulAuction);
        } else {
            pushOntoFailedStack(lastSuccessfulAuction);
        }
        return stateAfterAlternativeSearch;
    }

    private void pushOntoFailedStack(AllocationAuction<T> failedAuction) {
        failedAuctions.push(failedAuction);
        if (failedAuctions.size() > 100) failedAuctions.pollLast();
    }

    protected static <T> void undoAuction(AllocationAuction<T> successfulAuction) {
        Set<Assignment<T>> assignmentSet = successfulAuction.getResult().getAssignmentSet();
        WorkerPool<T> workerPool = successfulAuction.getWorkerPool();
        assignmentSet.forEach(AbstractAuctionHouse::revokeAssignment);
        workerPool.resetWorkerAvailability();
    }

    protected static <T> void revokeAssignment(Assignment<T> assignment) {
        WorkerGrouping<T> workerGrouping = assignment.workerGrouping();
        TaskSource<T> taskSource = assignment.task().getTaskSource();
        if (workerGrouping instanceof DomainProxy<T> domainProxy) {
            workerGrouping = domainProxy.getOptimalWorkerGrouping(assignment.task());
        }
        taskSource.recallWorkerGrouping(workerGrouping, assignment.task().getEntryToken());
    }

    @Override
    public void ringFenceCompletedAuctions() {
        this.auctionSeries.add(new ArrayList<>(this.successfulAuctions));
        successfulAuctions.clear();
    }

    protected AllocationAuction.AuctionState processAuction(WorkerPool<T> workerPool, TaskBatch<T> tTaskBatch) {
        AllocationAuction<T> auction = new AllocationAuction<>(workerPool, tTaskBatch);
        auction.validateState();

        AllocationAuction.AuctionState auctionState = auction.callAuction();
        if (auctionState != AllocationAuction.AuctionState.SUCCESS) {
            pushOntoFailedStack(auction);
            return auctionState;
        }

        processSuccessfulAuction(auction);
        return auctionState;
    }

    public enum AuctionOrientation {
        TOP_HEAVY,
        BOTTOM_HEAVY
    }

    @Override
    public void undoAllAuctions() {
        while (!successfulAuctions.isEmpty()) {
            AllocationAuction<T> allocationAuction = successfulAuctions.poll();
            undoAuction(allocationAuction);
            failedAuctions.push(allocationAuction);
        }
    }

    @Override
    public void undoSomeAuctions(int howManyToUndo) {
        for (int i = 0; i < howManyToUndo; i++) {
            AllocationAuction<T> allocationAuction = successfulAuctions.poll();
            if (allocationAuction != null) {
                undoAuction(allocationAuction);
                failedAuctions.push(allocationAuction);
            } else return;
        }
    }
}
