package com.futuredyme.Data.HungarianAuction.Process;

import com.futuredyme.Data.HungarianAuction.Elements.*;

import java.util.Set;

public interface AuctionHouse<T> {
    AllocationAuction.AuctionState holdAuction(WorkerPool<T> workerPool, TaskBatch<T> taskBatch, Set<ProtectedWorkers<T>> protectedResources);

    AllocationAuction.AuctionState holdAuction(WorkerPool<T> workerPool, Set<TaskSource<T>> taskSourceSet, Set<ProtectedWorkers<T>> protectedResources, int currentTokenSize);

    Set<TaskSource<T>> getTaskSourcesFromLastAuction();

    boolean rebateTokensForLastFailedAuctions();

    boolean revokeAssignmentsForLastSuccessfulAuction();

    AllocationAuction.AuctionState branchFromLastSuccessfulAuction();
}
