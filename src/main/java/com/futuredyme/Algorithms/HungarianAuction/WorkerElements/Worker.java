package com.futuredyme.Algorithms.HungarianAuction.WorkerElements;

import com.futuredyme.Algorithms.HungarianAuction.TaskElements.TaskCost;
import com.futuredyme.Algorithms.HungarianAuction.TaskElements.TaskRequest;
import com.futuredyme.Algorithms.HungarianAuction.TaskElements.TaskSource;

public interface Worker<T extends TaskSource<T,W>, W extends WorkerGrouping<T,W>> extends Comparable<Worker<T, W>> {

    /**
     * Must return positive infinity if a worker is unable to carry out a task.
     */
    TaskCost calculateBaseCost(TaskRequest<T, W> taskRequest);

}
