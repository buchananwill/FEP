package com.futuredyme.Data.HungarianAuction.Process;

import com.futuredyme.Data.HungarianAuction.Elements.*;

import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Responsible for determining who is able to enter an auction series, on the basis of who has tokens of the stated size.
 * All auctions in the stack all called in LIFO order, as soon as the callRunningAuctions method is called.
 * */

public class FixedQueueAuctionHouse<T> extends AbstractAuctionHouse<T> {


    @Override
    public AllocationAuction.AuctionState openAuction(WorkerPool<T> workerPool, Set<TaskSource<T>> taskSourceSet, int currentTokenSize) {
//        System.out.println("Current successful auction count: " + this.successfulAuctions.size());
        Set<WorkerDomain<T>> unusedDomainsInThisFactoryBatch = taskSourceSet.stream().map(TaskSource::getUnusedDomains).flatMap(Set::stream).collect(Collectors.toSet());
        WorkerPool<T> poolForThisAuction = null;

        Map<WorkerDomain<T>, Set<WorkerGrouping<T>>> availableWorkerGroupings = workerPool.getAvailableWorkerGroupings(currentTokenSize, taskSourceSet.size(), unusedDomainsInThisFactoryBatch);
        if (availableWorkerGroupings != null && taskSourceSet.size() != 1) {
            poolForThisAuction = createProxyPool(currentTokenSize, availableWorkerGroupings);
        } else {
            poolForThisAuction = workerPool;
        }

        TaskBatch<T> tTaskBatch = new TaskBatch<>(taskSourceSet.stream().map(TaskSource::getLargestUnallocatedTask).collect(Collectors.toSet()));

        return processAuction(poolForThisAuction, tTaskBatch);
    }

    @Override
    public AllocationAuction.AuctionState taskBatchAuction(WorkerPool<T> workerPool, TaskBatch<T> preMadeTaskBatch, boolean useDomainProxies) {
//        System.out.println("Current successful auction count: " + this.successfulAuctions.size());
        int currentTokenSize = preMadeTaskBatch.getTaskLength();
        Set<WorkerDomain<T>> unusedDomainsInThisFactoryBatch = new HashSet<>();
        for (TaskRequest<T> tTaskRequest : preMadeTaskBatch.getTasks()) {
            TaskSource<T> taskSource = tTaskRequest.getTaskSource();
            Set<WorkerDomain<T>> unusedDomains = taskSource.getUnusedDomains();
            unusedDomainsInThisFactoryBatch.addAll(unusedDomains);
        }
        WorkerPool<T> poolForThisAuction = null;

        Map<WorkerDomain<T>, Set<WorkerGrouping<T>>> availableWorkerGroupings = workerPool.getAvailableWorkerGroupings(currentTokenSize, preMadeTaskBatch.size(), unusedDomainsInThisFactoryBatch);
        if (useDomainProxies && availableWorkerGroupings != null && preMadeTaskBatch.size() != 1) {
            poolForThisAuction = createProxyPool(currentTokenSize, availableWorkerGroupings);
        } else {
            poolForThisAuction = workerPool;
        }

        return processAuction(poolForThisAuction, preMadeTaskBatch);
    }
}
