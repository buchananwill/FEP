package com.futuredyme.Data.HungarianAuction.Auction;

import com.futuredyme.Data.HungarianAuction.TaskElements.*;
import com.futuredyme.Data.HungarianAuction.WorkerElements.WorkerDomain;
import com.futuredyme.Data.HungarianAuction.WorkerElements.WorkerGrouping;
import com.futuredyme.Data.HungarianAuction.WorkerElements.WorkerPool;

import java.util.HashSet;
import java.util.Map;
import java.util.Set;

/**
 * Responsible for determining who is able to enter an auction series, on the basis of who has tokens of the stated size.
 * All auctions in the stack all called in LIFO order, as soon as the callRunningAuctions method is called.
 * */

public class FixedQueueAuctionHouse<T> extends AbstractAuctionHouse<T> {


    @Override
    public AllocationAuction.AuctionState createNextAuction(WorkerPool<T> workerPool, TaskBatch<T> preMadeTaskBatch, boolean useDomainProxies) {
//        System.out.println("Current successful auction count: " + this.successfulAuctions.size());
        int currentTokenSize = preMadeTaskBatch.getTaskSize();
        Set<WorkerDomain<T>> unusedDomainsInThisFactoryBatch = new HashSet<>();
        for (TaskRequest<T> tTaskRequest : preMadeTaskBatch.getTasks()) {
            TaskSource<T> taskSource = tTaskRequest.getTaskSource();
            Set<WorkerDomain<T>> unusedDomains = taskSource.getUnusedDomains();
            unusedDomainsInThisFactoryBatch.addAll(unusedDomains);
        }
        WorkerPool<T> poolForThisAuction = null;

        Map<WorkerDomain<T>, Set<WorkerGrouping<T>>> availableWorkerGroupings = workerPool.getAvailableWorkerGroupings(currentTokenSize, preMadeTaskBatch.getBatchSize(), unusedDomainsInThisFactoryBatch);
        if (useDomainProxies && availableWorkerGroupings != null && preMadeTaskBatch.getBatchSize() != 1) {
            poolForThisAuction = createProxyPool(currentTokenSize, availableWorkerGroupings);
        } else {
            poolForThisAuction = workerPool;
        }

        return processNewAuction(poolForThisAuction, preMadeTaskBatch);
    }
}
