package com.futuredyme.Data.HungarianAuction.Auction;

import com.futuredyme.Data.HungarianAuction.TaskElements.*;
import com.futuredyme.Data.HungarianAuction.WorkerElements.WorkerPool;

public interface AuctionHouse<T> {

    AllocationAuction.AuctionState branchFromLastSuccessfulAuction();

    AllocationAuction.AuctionState createNextAuction(WorkerPool<T> workerPool, TaskBatch<T> preMadeTaskBatch, boolean useDomainProxies);


    void undoSomeAuctions(int howManyToUndo);

}
