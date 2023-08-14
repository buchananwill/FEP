package com.futuredyme.Data.HungarianAuction;

import java.util.Set;

public interface WorkerGrouping<T> {
    Set<Worker<T>> getWorkers();
    int getSize();

    TaskCost calculateMaxWorkerCost(TaskOffering<T> taskOffering);
    TaskCost calculateMinWorkerCost(TaskOffering<T> taskOffering);
    TaskCost calculateTotalCost(TaskOffering<T> taskOffering);



}
