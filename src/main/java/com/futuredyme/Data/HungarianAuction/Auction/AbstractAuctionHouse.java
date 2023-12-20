package com.futuredyme.Data.HungarianAuction.Auction;

import com.futuredyme.Data.HungarianAuction.Method.Assignment;
import com.futuredyme.Data.HungarianAuction.TaskElements.*;
import com.futuredyme.Data.HungarianAuction.WorkerElements.DomainProxy;
import com.futuredyme.Data.HungarianAuction.WorkerElements.WorkerDomain;
import com.futuredyme.Data.HungarianAuction.WorkerElements.WorkerGrouping;
import com.futuredyme.Data.HungarianAuction.WorkerElements.WorkerPool;
import org.jetbrains.annotations.NotNull;

import java.util.*;
import java.util.stream.Collectors;

public abstract class AbstractAuctionHouse<T extends TaskSource<T,W>, W extends WorkerGrouping<T,W>> implements AuctionHouse<T,W> {
    // Initialise auction queue and finished auction list.
    protected final Deque<AllocationAuction<T,W>> successfulAuctions = new ArrayDeque<>();
    protected final Deque<AllocationAuction<T,W>> failedAuctions = new ArrayDeque<>();


    @NotNull
    protected static <T extends TaskSource<T,W>, W extends WorkerGrouping<T,W>> WorkerPool<T, W> createProxyPool(int currentTokenSize, Map<WorkerDomain<T,W>, Set<WorkerGrouping<T,W>>> availableWorkerGroupings) {
        WorkerPool<T,W> poolForThisAuction;
        Set<DomainProxy<T,W>> domainProxies = availableWorkerGroupings.values().stream().map(workerGroupings -> new DomainProxy<>(workerGroupings, currentTokenSize)).collect(Collectors.toSet());
        Set<WorkerGrouping<T,W>> workerGroupingSet = domainProxies.stream().map(domainProxy -> (WorkerGrouping<T,W>) domainProxy).collect(Collectors.toSet());
        WorkerPool<T,W> proxyPool = new WorkerPool<>(domainProxies.stream().map(DomainProxy::getWorkers).flatMap(Set::stream).collect(Collectors.toSet()));
        proxyPool.addValidWorkerGroupings(workerGroupingSet);
        poolForThisAuction = proxyPool;
        return poolForThisAuction;
    }


    protected void processSuccessfulAuction(AllocationAuction<T,W> auction) {
        AuctionResult<T,W> result = auction.getResult();
        Set<Assignment<T,W>> winningAssignmentSet = result.getAssignmentSet();
        WorkerPool<T,W> workerPool = auction.getWorkerPool();

//        Assign the winning workerGroupings.
        winningAssignmentSet.forEach(assignment -> {
                    AbstractAuctionHouse.confirmAssignment(workerPool, assignment);
                }
        );

        successfulAuctions.push(auction);
    }

    protected static <T extends TaskSource<T,W>, W extends WorkerGrouping<T,W>> void confirmAssignment(WorkerPool<T,W> workerPool, Assignment<T,W> assignment) {
        WorkerGrouping<T,W> workerGrouping = assignment.workerGrouping();
        TaskSource<T,W> taskSource = assignment.task().getTaskSource();
        if (workerGrouping instanceof DomainProxy<T,W> domainProxy) {
            workerGrouping = domainProxy.getOptimalWorkerGrouping(assignment.task());
        }
        taskSource.receiveWorkerGrouping(workerGrouping, assignment.task().getEntryToken());
        workerPool.assignAll(List.of(workerGrouping));
    }

    @Override
    public AllocationAuction.AuctionState branchFromLastSuccessfulAuction() {
        if (successfulAuctions.isEmpty())
            return AllocationAuction.AuctionState.TREE_FAILURE;

        AllocationAuction<T,W> lastSuccessfulAuction = successfulAuctions.poll();
        AbstractAuctionHouse.undoAuction(lastSuccessfulAuction);
        AllocationAuction.AuctionState stateAfterAlternativeSearch = lastSuccessfulAuction.findAlternativeAllocation();
        if (stateAfterAlternativeSearch == AllocationAuction.AuctionState.SUCCESS) {
            processSuccessfulAuction(lastSuccessfulAuction);
        } else {
            pushOntoFailedStack(lastSuccessfulAuction);
        }
        return stateAfterAlternativeSearch;
    }

    private void pushOntoFailedStack(AllocationAuction<T,W> failedAuction) {
        failedAuctions.push(failedAuction);
        if (failedAuctions.size() > 5) failedAuctions.pollLast();
    }

    protected static <T extends TaskSource<T,W>, W extends WorkerGrouping<T,W>> void undoAuction(AllocationAuction<T,W> successfulAuction) {
        Set<Assignment<T,W>> assignmentSet = successfulAuction.getResult().getAssignmentSet();
        WorkerPool<T,W> workerPool = successfulAuction.getWorkerPool();
        assignmentSet.forEach(AbstractAuctionHouse::revokeAssignment);
        workerPool.resetWorkerAvailability();
    }

    protected static <T extends TaskSource<T,W>, W extends WorkerGrouping<T,W>> void revokeAssignment(Assignment<T,W> assignment) {
        WorkerGrouping<T,W> workerGrouping = assignment.workerGrouping();
        TaskSource<T,W> taskSource = assignment.task().getTaskSource();
        if (workerGrouping instanceof DomainProxy<T,W> domainProxy) {
            workerGrouping = domainProxy.getOptimalWorkerGrouping(assignment.task());
        }
        taskSource.recallWorkerGrouping(workerGrouping, assignment.task().getEntryToken());
    }

    protected AllocationAuction.AuctionState processNewAuction(WorkerPool<T,W> workerPool, TaskBatch<T,W> tTaskBatch) {
        AllocationAuction<T,W> auction = new AllocationAuction<>(workerPool, tTaskBatch);
        auction.validateState();

        AllocationAuction.AuctionState auctionState = auction.callAuction();
        if (auctionState != AllocationAuction.AuctionState.SUCCESS) {
            pushOntoFailedStack(auction);
            return auctionState;
        }

        processSuccessfulAuction(auction);
        return auctionState;
    }

    @Override
    public void undoSomeAuctions(int howManyToUndo) {
        for (int i = 0; i < howManyToUndo; i++) {
            AllocationAuction<T,W> allocationAuction = successfulAuctions.poll();
            if (allocationAuction != null) {
                undoAuction(allocationAuction);
                pushOntoFailedStack(allocationAuction);
            } else return;
        }
    }
}
