package com.futuredyme.Data.HungarianAuction.Process;

import com.futuredyme.Data.HungarianAuction.Elements.*;

import java.util.Set;

public interface AuctionHouse<T> {

    boolean isKeepFailedAuctions();

    void setKeepFailedAuctions(boolean keepFailedAuctions);

    AllocationAuction.AuctionState branchFromLastSuccessfulAuction();

    AllocationAuction.AuctionState taskBatchAuction(WorkerPool<T> workerPool, TaskBatch<T> preMadeTaskBatch, boolean useDomainProxies);


    void undoSomeAuctions(int howManyToUndo);

}
