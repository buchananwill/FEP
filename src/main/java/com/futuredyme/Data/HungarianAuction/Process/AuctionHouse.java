package com.futuredyme.Data.HungarianAuction.Process;

import com.futuredyme.Data.HungarianAuction.Elements.ProtectedWorkers;
import com.futuredyme.Data.HungarianAuction.Elements.TaskBatch;
import com.futuredyme.Data.HungarianAuction.Elements.TaskSource;
import com.futuredyme.Data.HungarianAuction.Elements.WorkerPool;

import java.util.Set;

public interface AuctionHouse<T> {
    void holdAuction(WorkerPool<T> workerPool, TaskBatch<T> taskBatch, Set<ProtectedWorkers<T>> protectedResources);

    void holdAuction(WorkerPool<T> workerPool, Set<TaskSource<T>> taskSourceSet, Set<ProtectedWorkers<T>> protectedResources, int currentTokenSize);

    Set<TaskSource<T>> getTaskSourcesFromLastAuction();
}
