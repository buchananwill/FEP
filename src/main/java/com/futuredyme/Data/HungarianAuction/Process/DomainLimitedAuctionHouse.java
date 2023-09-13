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
    private final Deque<AllocationAuction<T>> voidedAuctions = new ArrayDeque<>();

    @Override
    public void holdAuction(WorkerPool<T> workerPool, TaskBatch<T> taskBatch, Set<ProtectedWorkers<T>> protectedResources) {

    }

    @Override
    public void holdAuction(WorkerPool<T> workerPool, Set<TaskSource<T>> taskSourceSet, Set<ProtectedWorkers<T>> protectedResources, int currentTokenSize) {
        Set<WorkerDomain<T>> unusedDomainsInThisFactoryBatch = taskSourceSet.stream().map(TaskSource::getUnusedDomains).flatMap(Set::stream).collect(Collectors.toSet());

        Map<WorkerDomain<T>, Set<WorkerGrouping<T>>> availableWorkerGroupings = workerPool.getAvailableWorkerGroupings(currentTokenSize, taskSourceSet.size(), unusedDomainsInThisFactoryBatch);

        Set<DomainProxy<T>> domainProxies = availableWorkerGroupings.values().stream().map(workerGroupings -> new DomainProxy<>(workerGroupings, currentTokenSize)).collect(Collectors.toSet());

        Set<WorkerGrouping<T>> workerGroupingSet = domainProxies.stream().map(domainProxy -> (WorkerGrouping<T>) domainProxy).collect(Collectors.toSet());

        WorkerPool<T> proxyPool = new WorkerPool<>(domainProxies.stream().map(DomainProxy::getWorkerUnits).flatMap(Set::stream).collect(Collectors.toSet()));

        proxyPool.addValidWorkerGroupings(workerGroupingSet);

        TaskBatch<T> tTaskBatch = new TaskBatch<>(taskSourceSet.stream().map(TaskSource::getLargestUnallocatedTask).collect(Collectors.toSet()));

        AllocationAuction<T> auction = new AllocationAuction<>(proxyPool, tTaskBatch);
        auction.setProtectedResources(protectedResources);
        auction.run();

        if (auction.getCurrentState() == AllocationAuction.AuctionState.COMPLETE_NULL) {
//                System.out.println("Run out of buyers.");
            return;
        }

        AuctionResult<T> result = auction.callAuction();
        if (auction.getCurrentState() != AllocationAuction.AuctionState.SUCCESS) {
            throw new IllegalStateException("Need to re-do handling failed auction series.");
        }

//        System.out.println("Calling auction.");
        Set<Assignment<T>> winningAssignmentSet = result.getAssignmentSet();

//        Assign the winning workers.
//            System.out.println("Selling Lots.");

            winningAssignmentSet.forEach(assignment -> {
                WorkerGrouping<T> workerGrouping = assignment.workers();
                TaskSource<T> taskSource = assignment.task().getTaskSource();
                if (workerGrouping instanceof DomainProxy<T> domainProxy) {
                    workerGrouping = domainProxy.getOptimalWorkerGrouping(assignment.task());
                }
                taskSource.receiveWorkerGrouping(workerGrouping, assignment.task().getEntryToken());
                workerPool.assignAll(List.of(workerGrouping));
                    }
            );

        completedAuctions.push(auction);
    }


    public Set<TaskSource<T>> getTaskSourcesFromLastAuction() {
        if (!completedAuctions.isEmpty()) {
            AllocationAuction<T> peek = completedAuctions.peek();
            return peek.getTaskSources();

        }
        else return new HashSet<>();
    }
}
