package com.futuredyme.Data.HungarianAuction.Auction;

import com.futuredyme.Data.HungarianAuction.TaskElements.*;
import com.futuredyme.Data.HungarianAuction.WorkerElements.WorkerGrouping;
import com.futuredyme.Data.HungarianAuction.WorkerElements.WorkerPool;

public interface AuctionHouse<T extends TaskSource<T,W>, W extends WorkerGrouping<T,W>> {

    Auction.AuctionState branchFromLastSuccessfulAuction();

    Auction.AuctionState createNextAuction(WorkerPool<T,W> workerPool, TaskBatch<T,W> preMadeTaskBatch, boolean useDomainProxies);


    void undoSomeAuctions(int howManyToUndo);

}
