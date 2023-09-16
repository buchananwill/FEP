package com.futuredyme.Data.HungarianAuction.Process;

import com.futuredyme.Data.HungarianAuction.Elements.*;

import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Collectors;

/**
 * Responsible for determining who is able to enter an auction series, on the basis of who has tokens of the stated size.
 * All auctions in the stack all called in LIFO order, as soon as the callRunningAuctions method is called.
 * */

public class DomainLimitedAuctionHouse<T> implements AuctionHouse<T> {
    AtomicInteger cancelledAuctionCounter = new AtomicInteger();

    // Initialise auction queue and finished auction list.
    private final Deque<AllocationAuction<T>> completedAuctions = new ArrayDeque<>();
    private final Deque<AllocationAuction<T>> failedAuctions = new ArrayDeque<>();
    private final List<AllocationAuction<T>> voidedAuctions = new ArrayList<>();

    @Override
    public AllocationAuction.AuctionState holdAuction(WorkerPool<T> workerPool, TaskBatch<T> taskBatch, Set<ProtectedWorkers<T>> protectedResources) {
        return AllocationAuction.AuctionState.COMPLETE_NULL;
    }

    @Override
    public AllocationAuction.AuctionState holdAuction(WorkerPool<T> workerPool, Set<TaskSource<T>> taskSourceSet, Set<ProtectedWorkers<T>> protectedResources, int currentTokenSize) {
        Set<WorkerDomain<T>> unusedDomainsInThisFactoryBatch = taskSourceSet.stream().map(TaskSource::getUnusedDomains).flatMap(Set::stream).collect(Collectors.toSet());

        Map<WorkerDomain<T>, Set<WorkerGrouping<T>>> availableWorkerGroupings = workerPool.getAvailableWorkerGroupings(currentTokenSize, taskSourceSet.size(), unusedDomainsInThisFactoryBatch);

        Set<DomainProxy<T>> domainProxies = availableWorkerGroupings.values().stream().map(workerGroupings -> new DomainProxy<>(workerGroupings, currentTokenSize)).collect(Collectors.toSet());

        Set<WorkerGrouping<T>> workerGroupingSet = domainProxies.stream().map(domainProxy -> (WorkerGrouping<T>) domainProxy).collect(Collectors.toSet());

        WorkerPool<T> proxyPool = new WorkerPool<>(domainProxies.stream().map(DomainProxy::getWorkerUnits).flatMap(Set::stream).collect(Collectors.toSet()));

        proxyPool.addValidWorkerGroupings(workerGroupingSet);

        TaskBatch<T> tTaskBatch = new TaskBatch<>(taskSourceSet.stream().map(TaskSource::getLargestUnallocatedTask).collect(Collectors.toSet()));

        AllocationAuction<T> auction = new AllocationAuction<>(proxyPool, tTaskBatch);
        auction.setProtectedResources(protectedResources);
        auction.validateState();

        AllocationAuction.AuctionState auctionState = auction.callAuction();
        if (auctionState != AllocationAuction.AuctionState.SUCCESS) {
            return auctionState;
        }

        AuctionResult<T> result = auction.getResult();
        Set<Assignment<T>> winningAssignmentSet = result.getAssignmentSet();

//        Assign the winning workerGroupings.
            winningAssignmentSet.forEach(assignment -> {
                        confirmAssignment(workerPool, assignment);
                    }
            );

        completedAuctions.push(auction);
        return auctionState;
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
        if (!completedAuctions.isEmpty()) {
            AllocationAuction<T> peek = completedAuctions.peek();
            return peek.getTaskSources();

        }
        else return new HashSet<>();
    }

    @Override
    public boolean rebateTokensForLastFailedAuctions() {
        if (failedAuctions.isEmpty()) return false;
        AllocationAuction<T> lastFailedAuction = failedAuctions.poll();
        lastFailedAuction.rebateTaskSources();
        return true;
    }

    @Override
    public boolean revokeAssignmentsForLastSuccessfulAuction() {
        if (completedAuctions.isEmpty()) return false;
        AllocationAuction<T> lastSuccessfulAuction = completedAuctions.peek();
        Set<Assignment<T>> assignmentSet = lastSuccessfulAuction.getResult().getAssignmentSet();
        WorkerPool<T> workerPool = lastSuccessfulAuction.getWorkerPool();
        assignmentSet.forEach(assignment -> revokeAssignment(workerPool, assignment));
        return true;
    }

    @Override
    public AllocationAuction.AuctionState branchFromLastSuccessfulAuction() {
        if (completedAuctions.isEmpty()) return AllocationAuction.AuctionState.TREE_FAILURE;
        // TODO create the logic to successfully find a new branch from which to proceed.
        return AllocationAuction.AuctionState.SUCCESS;
    }
}
