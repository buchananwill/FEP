package com.futuredyme.Data.HungarianAuction.Elements;

import java.util.Set;

public interface WorkerGrouping<T> {
    Set<Worker<T>> getWorkers();
    int getSize();

    void setScarcityFactor(double scarcityFactor);

    double getScarcityFactor();

    TaskCost calculateMaxWorkerCost(TaskRequest<T> taskRequest);
    TaskCost calculateMinWorkerCost(TaskRequest<T> taskRequest);
    TaskCost calculateTotalCost(TaskRequest<T> taskRequest);



}
