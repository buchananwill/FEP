package com.futuredyme.DomainData.WorkshopScheduling;

import com.futuredyme.Algorithms.HungarianAuction.TaskElements.TaskBatch;
import com.futuredyme.Algorithms.HungarianAuction.WorkerElements.WorkerPool;
import com.futuredyme.Algorithms.QueueTree.WorkerPoolManager;

/**
 * <h3>Holds:</h3>
 * <ul>
 *     <li>a list of available ProviderPartyRoles</li>
 *     <li>the cycle model</li>
 *     <li>the available CycleSubspanGroups for each ProviderPartyRole</li>
 *     <li>List of schedules generated</li>
 *     <li>Cycle Boxes per schedule per ProviderPartyRole</li>
 * </ul>
 *
 * <h3>Dispenses:</h3>
 * <ul>
 *     <li>WorkshopTime objects for auctioning into the ServiceProductSeries</li>
 * </ul>
 * */
public class WorkshopWorkerPoolManager implements WorkerPoolManager<WorkshopSeriesBuilder, WorkshopTime> {

    @Override
    public WorkerPool<WorkshopSeriesBuilder, WorkshopTime> getWorkerPool(TaskBatch<WorkshopSeriesBuilder, WorkshopTime> taskBatch) {
        return null;
    }

    @Override
    public void notifyWorkerPoolSource(TaskBatch<WorkshopSeriesBuilder, WorkshopTime> taskBatch) {

    }
}
