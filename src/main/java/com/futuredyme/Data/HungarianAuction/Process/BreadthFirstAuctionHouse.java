package com.futuredyme.Data.HungarianAuction.Process;

import com.futuredyme.Data.HungarianAuction.Elements.*;

import java.util.*;
import java.util.stream.Collectors;

/**
 * Responsible for determining who is able to enter an auction series, on the basis of who has tokens of the stated size.
 * All auctions in the stack all called in LIFO order, as soon as the callRunningAuctions method is called.
 * */

public class BreadthFirstAuctionHouse<T> extends AbstractAuctionHouse<T> {


    @Override
    public AllocationAuction.AuctionState openAuction(WorkerPool<T> workerPool, Set<TaskSource<T>> taskSourceSet, int currentTokenSize) {
//        System.out.println("Current successful auction count: " + this.successfulAuctions.size());
        Set<WorkerDomain<T>> unusedDomainsInThisFactoryBatch = taskSourceSet.stream().map(TaskSource::getUnusedDomains).flatMap(Set::stream).collect(Collectors.toSet());
        WorkerPool<T> poolForThisAuction = null;

        Map<WorkerDomain<T>, Set<WorkerGrouping<T>>> availableWorkerGroupings = workerPool.getAvailableWorkerGroupings(currentTokenSize, taskSourceSet.size(), unusedDomainsInThisFactoryBatch);
        if (availableWorkerGroupings != null && taskSourceSet.size() != 1) {
            Set<DomainProxy<T>> domainProxies = availableWorkerGroupings.values().stream().map(workerGroupings -> new DomainProxy<>(workerGroupings, currentTokenSize)).collect(Collectors.toSet());
            Set<WorkerGrouping<T>> workerGroupingSet = domainProxies.stream().map(domainProxy -> (WorkerGrouping<T>) domainProxy).collect(Collectors.toSet());
            WorkerPool<T> proxyPool = new WorkerPool<>(domainProxies.stream().map(DomainProxy::getWorkerUnits).flatMap(Set::stream).collect(Collectors.toSet()));
            proxyPool.addValidWorkerGroupings(workerGroupingSet);
            poolForThisAuction = proxyPool;
        } else {
            poolForThisAuction = workerPool;
        }


        TaskBatch<T> tTaskBatch = new TaskBatch<>(taskSourceSet.stream().map(TaskSource::getLargestUnallocatedTask).collect(Collectors.toSet()));

        return processAuction(poolForThisAuction, tTaskBatch);
    }
}
