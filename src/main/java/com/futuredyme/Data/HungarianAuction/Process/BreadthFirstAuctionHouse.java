package com.futuredyme.Data.HungarianAuction.Process;

import com.futuredyme.Data.HungarianAuction.Elements.*;

import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Collectors;

/**
 * Responsible for determining who is able to enter an auction series, on the basis of who has tokens of the stated size.
 * All auctions in the stack all called in LIFO order, as soon as the callRunningAuctions method is called.
 * */

public class BreadthFirstAuctionHouse<T> implements AuctionHouse<T> {
    AtomicInteger cancelledAuctionCounter = new AtomicInteger();

    // Initialise auction queue and finished auction list.
    private final Deque<AllocationAuction<T>> successfulAuctions = new ArrayDeque<>();
    private final Deque<AllocationAuction<T>> failedAuctions = new ArrayDeque<>();
    private final List<AllocationAuction<T>> voidedAuctions = new ArrayList<>();
    private final List<List<AllocationAuction<T>>> auctionSeries= new ArrayList<>();

    @Override
    public AllocationAuction.AuctionState holdAuction(WorkerPool<T> workerPool, TaskBatch<T> taskBatch, Set<ProtectedWorkers<T>> protectedResources) {
        throw new IllegalArgumentException("This house does not support this auction");
    }

    @Override
    public AllocationAuction.AuctionState holdAuction(WorkerPool<T> workerPool, Set<TaskSource<T>> taskSourceSet, Set<ProtectedWorkers<T>> protectedResources, int currentTokenSize) {
        System.out.println("Current successful auction count: " + this.successfulAuctions.size());
        Set<WorkerDomain<T>> unusedDomainsInThisFactoryBatch = taskSourceSet.stream().map(TaskSource::getUnusedDomains).flatMap(Set::stream).collect(Collectors.toSet());
        WorkerPool<T> poolForThisAuction = null;

        Map<WorkerDomain<T>, Set<WorkerGrouping<T>>> availableWorkerGroupings = workerPool.getAvailableWorkerGroupings(currentTokenSize, taskSourceSet.size(), unusedDomainsInThisFactoryBatch);
        if (availableWorkerGroupings!=null && taskSourceSet.size()!=1) {
            Set<DomainProxy<T>> domainProxies = availableWorkerGroupings.values().stream().map(workerGroupings -> new DomainProxy<>(workerGroupings, currentTokenSize)).collect(Collectors.toSet());
            Set<WorkerGrouping<T>> workerGroupingSet = domainProxies.stream().map(domainProxy -> (WorkerGrouping<T>) domainProxy).collect(Collectors.toSet());
            WorkerPool<T> proxyPool = new WorkerPool<>(domainProxies.stream().map(DomainProxy::getWorkerUnits).flatMap(Set::stream).collect(Collectors.toSet()));
            proxyPool.addValidWorkerGroupings(workerGroupingSet);
            poolForThisAuction = proxyPool;
        } else {
            poolForThisAuction = workerPool;
        }



        TaskBatch<T> tTaskBatch = new TaskBatch<>(taskSourceSet.stream().map(TaskSource::getLargestUnallocatedTask).collect(Collectors.toSet()));

        AllocationAuction<T> auction = new AllocationAuction<>(poolForThisAuction, tTaskBatch);
        auction.setProtectedResources(protectedResources);
        auction.validateState();

        AllocationAuction.AuctionState auctionState = auction.callAuction();
        if (auctionState != AllocationAuction.AuctionState.SUCCESS) {
            failedAuctions.push(auction);
            return auctionState;
        }

        processSuccessfulAuction(auction);
        return auctionState;
    }

    private void processSuccessfulAuction(AllocationAuction<T> auction) {
        AuctionResult<T> result = auction.getResult();
        Set<Assignment<T>> winningAssignmentSet = result.getAssignmentSet();
        WorkerPool<T> workerPool = auction.getWorkerPool();

//        Assign the winning workerGroupings.
        winningAssignmentSet.forEach(assignment -> {
                    confirmAssignment(workerPool, assignment);
                }
        );

        successfulAuctions.push(auction);
    }

    private static <T> void confirmAssignment(WorkerPool<T> workerPool, Assignment<T> assignment) {
        WorkerGrouping<T> workerGrouping = assignment.workerGrouping();
        TaskSource<T> taskSource = assignment.task().getTaskSource();
        if (workerGrouping instanceof DomainProxy<T> domainProxy) {
            workerGrouping = domainProxy.getOptimalWorkerGrouping(assignment.task());
        }
        taskSource.receiveWorkerGrouping(workerGrouping, assignment.task().getEntryToken());
        workerPool.assignAll(List.of(workerGrouping));
    }

    private static <T> void revokeAssignment(WorkerPool<T> workerPool, Assignment<T> assignment) {
        WorkerGrouping<T> workerGrouping = assignment.workerGrouping();
        TaskSource<T> taskSource = assignment.task().getTaskSource();
        if (workerGrouping instanceof DomainProxy<T> domainProxy) {
            workerGrouping = domainProxy.getOptimalWorkerGrouping(assignment.task());
        }
        taskSource.recallWorkerGrouping(workerGrouping, assignment.task().getEntryToken());
        workerPool.resetWorkerAvailability();
    }


    public Set<TaskSource<T>> getTaskSourcesFromLastAuction() {
        if (!successfulAuctions.isEmpty()) {
            AllocationAuction<T> peek = successfulAuctions.peek();
            return peek.getTaskSources();

        }
        else return new HashSet<>();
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


    private static <T> void revokeAssignments(AllocationAuction<T> successfulAuction) {
        Set<Assignment<T>> assignmentSet = successfulAuction.getResult().getAssignmentSet();
        WorkerPool<T> workerPool = successfulAuction.getWorkerPool();
        assignmentSet.forEach(assignment -> revokeAssignment(workerPool, assignment));

    }

    @Override
    public AllocationAuction.AuctionState branchFromLastSuccessfulAuction() {
        if (successfulAuctions.isEmpty())
            return AllocationAuction.AuctionState.TREE_FAILURE;

        AllocationAuction<T> lastSuccessfulAuction = successfulAuctions.poll();
        revokeAssignments(lastSuccessfulAuction);
        AllocationAuction.AuctionState stateAfterAlternativeSearch = lastSuccessfulAuction.findAlternativeAllocation();
        if (stateAfterAlternativeSearch == AllocationAuction.AuctionState.SUCCESS) {
            processSuccessfulAuction(lastSuccessfulAuction);
        } else {
            failedAuctions.push(lastSuccessfulAuction);
        }
        return stateAfterAlternativeSearch;
    }

    @Override
    public void ringFenceCompletedAuctions() {
        this.auctionSeries.add(new ArrayList<>(this.successfulAuctions));
        successfulAuctions.clear();
    }
}
