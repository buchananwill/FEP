package com.futuredyme.Data.HungarianAuction.Process;

import com.futuredyme.Data.HungarianAuction.Elements.*;

public interface AuctionHouse<T> {

    boolean isKeepFailedAuctions();

    void setKeepFailedAuctions(boolean keepFailedAuctions);

    AllocationAuction.AuctionState branchFromLastSuccessfulAuction();

    AllocationAuction.AuctionState createTaskBatchAuction(WorkerPool<T> workerPool, TaskBatch<T> preMadeTaskBatch, boolean useDomainProxies);


    void undoSomeAuctions(int howManyToUndo);

}
