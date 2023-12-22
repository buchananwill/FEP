package com.futuredyme.Algorithms.HungarianAuction.Auction;

import com.futuredyme.Algorithms.HungarianAuction.TaskElements.*;
import com.futuredyme.Algorithms.HungarianAuction.WorkerElements.WorkerGrouping;
import com.futuredyme.Algorithms.HungarianAuction.WorkerElements.WorkerPool;

public interface AuctionHouse<T extends TaskSource<T,W>, W extends WorkerGrouping<T,W>> {

    Auction.AuctionState branchFromLastSuccessfulAuction();

    Auction.AuctionState createNextAuction(WorkerPool<T,W> workerPool, TaskBatch<T,W> preMadeTaskBatch, boolean useDomainProxies);


    void undoSomeAuctions(int howManyToUndo);

}
