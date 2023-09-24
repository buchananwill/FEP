package com.futuredyme.Data.HungarianAuction.Process;

import com.futuredyme.Data.HungarianAuction.Elements.*;

import java.util.Set;
import java.util.stream.Collectors;

public class DepthFirstAuctionHouse<T> extends AbstractAuctionHouse<T> {
    @Override
    public AllocationAuction.AuctionState openAuction(WorkerPool<T> workerPool, Set<TaskSource<T>> taskSources, int currentTokenSize) {
        System.out.println("Current successful auction count: " + this.successfulAuctions.size());

        TaskBatch<T> tTaskBatch = new TaskBatch<>(taskSources.stream().map(tTaskSource -> tTaskSource.getTaskOfSize(currentTokenSize)).collect(Collectors.toSet()));

        return processAuction(workerPool, tTaskBatch);
    }

    @Override
    public AllocationAuction.AuctionState taskBatchAuction(WorkerPool<T> workerPool, TaskBatch<T> preMadeTaskBatch, boolean useDomainProxies) {
        return processAuction(workerPool ,preMadeTaskBatch);
    }

}
