package com.futuredyme.Data.HungarianAuction.Process;

import com.futuredyme.Data.HungarianAuction.Elements.*;

/**
 * Responsible for determining who is able to enter an auction series, on the basis of who has tokens of the stated size.
 * All auctions in the stack all called in LIFO order, as soon as the callRunningAuctions method is called.
 * */

public class BreadthFirstAuctionHouse<T> extends AbstractAuctionHouse<T> {


    @Override
    public AllocationAuction.AuctionState createTaskBatchAuction(WorkerPool<T> workerPool, TaskBatch<T> preMadeTaskBatch, boolean useDomainProxies) {
        return processNewAuction(workerPool, preMadeTaskBatch);
    }
}
