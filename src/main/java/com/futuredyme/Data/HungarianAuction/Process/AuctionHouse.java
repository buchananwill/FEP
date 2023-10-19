package com.futuredyme.Data.HungarianAuction.Process;

import com.futuredyme.Data.HungarianAuction.Elements.*;

import java.util.Set;

public interface AuctionHouse<T> {

    AllocationAuction.AuctionState openAuction(WorkerPool<T> workerPool, Set<TaskSource<T>> taskSourceSet, int currentTokenSize);

    boolean rebateTokensForFailedAuction();

    AllocationAuction.AuctionState branchFromLastSuccessfulAuction();

    void ringFenceCompletedAuctions();

    AllocationAuction.AuctionState taskBatchAuction(WorkerPool<T> workerPool, TaskBatch<T> preMadeTaskBatch, boolean useDomainProxies);


    void undoAllAuctions();

    void undoSomeAuctions(int howManyToUndo);
}
