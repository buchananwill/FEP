package com.futuredyme.Algorithms.HungarianAuction.WorkerElements;

import com.futuredyme.Algorithms.HungarianAuction.TaskElements.TaskCost;
import com.futuredyme.Algorithms.HungarianAuction.TaskElements.TaskRequest;
import com.futuredyme.Algorithms.HungarianAuction.TaskElements.TaskSource;

import java.util.BitSet;
import java.util.Set;

/**
 * Would this interface be more useful if it explicitly incorporated other aspects of assignment, e.g. AssetRole, ProviderRole?
 * Or is it best to keep it lean?
 * */
public interface WorkerGrouping<T extends TaskSource<T,W>, W extends WorkerGrouping<T,W>> {
    Set<? extends Worker<T, W>> getWorkers();

    /**
     * Returns a copy of the Worker BitSet.
     * */
    BitSet getWorkerBitSet();
    int getSize();

    void setScarcityFactor(double scarcityFactor);

    double getScarcityFactor();

    TaskCost calculateMaxWorkerCost(TaskRequest<T,W> taskRequest);
    TaskCost calculateMinWorkerCost(TaskRequest<T,W> taskRequest);
    TaskCost calculateTotalCost(TaskRequest<T,W> taskRequest);

    W unboxWorkerGrouping(TaskRequest<T,W> taskRequest);

    boolean boxedWorkerGroupingIsEqual(W workerGroup);

}
