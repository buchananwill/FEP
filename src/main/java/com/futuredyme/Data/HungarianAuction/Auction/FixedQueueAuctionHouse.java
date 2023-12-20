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

public class FixedQueueAuctionHouse<T extends TaskSource<T,W>, W extends WorkerGrouping<T,W>> extends AbstractAuctionHouse<T, W> {


    @Override
    public AllocationAuction.AuctionState createNextAuction(WorkerPool<T,W> workerPool, TaskBatch<T,W> preMadeTaskBatch, boolean useDomainProxies) {
//        System.out.println("Current successful auction count: " + this.successfulAuctions.size());
        int currentTokenSize = preMadeTaskBatch.getTaskSize();
        Set<WorkerDomain<T,W>> unusedDomainsInThisFactoryBatch = new HashSet<>();
        for (TaskRequest<T,W> tTaskRequest : preMadeTaskBatch.getTasks()) {
            TaskSource<T,W> taskSource = tTaskRequest.getTaskSource();
            Set<WorkerDomain<T,W>> unusedDomains = taskSource.getUnusedDomains();
            unusedDomainsInThisFactoryBatch.addAll(unusedDomains);
        }
        WorkerPool<T,W> poolForThisAuction = null;

        Map<WorkerDomain<T,W>, Set<WorkerGrouping<T,W>>> availableWorkerGroupings = workerPool.getAvailableWorkerGroupings(currentTokenSize, preMadeTaskBatch.getBatchSize(), unusedDomainsInThisFactoryBatch);
        if (useDomainProxies && availableWorkerGroupings != null && preMadeTaskBatch.getBatchSize() != 1) {
            poolForThisAuction = createProxyPool(currentTokenSize, availableWorkerGroupings);
        } else {
            poolForThisAuction = workerPool;
        }

        return processNewAuction(poolForThisAuction, preMadeTaskBatch);
    }
}
