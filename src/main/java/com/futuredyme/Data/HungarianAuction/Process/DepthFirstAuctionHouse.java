package com.futuredyme.Data.HungarianAuction.Process;

import com.futuredyme.Data.HungarianAuction.Elements.*;

public class DepthFirstAuctionHouse<T> extends AbstractAuctionHouse<T> {

    @Override
    public AllocationAuction.AuctionState taskBatchAuction(WorkerPool<T> workerPool, TaskBatch<T> preMadeTaskBatch, boolean useDomainProxies) {
        return processAuction(workerPool ,preMadeTaskBatch);
    }

}
