package com.futuredyme.Data.HungarianAuction.Process;

import com.futuredyme.Data.HungarianAuction.Elements.*;

import java.util.Set;

public interface AuctionHouse<T> {
    AllocationAuction.AuctionState suDokuAuction(WorkerPool<T> workerPool, TaskBatch<T> taskBatch);

    AllocationAuction.AuctionState openAuction(WorkerPool<T> workerPool, Set<TaskSource<T>> taskSourceSet, int currentTokenSize);

    Set<TaskSource<T>> getTaskSourcesFromLastAuction();

    boolean rebateTokensForFailedAuction();

    AllocationAuction.AuctionState branchFromLastSuccessfulAuction();

    void ringFenceCompletedAuctions();
}
