package com.futuredyme.Data.HungarianAuction.WorkerElements;

import com.futuredyme.Data.HungarianAuction.TaskElements.TaskCost;
import com.futuredyme.Data.HungarianAuction.TaskElements.TaskRequest;

public interface Worker<T> extends Comparable<Worker<T>> {

    /**
     * Must return positive infinity if a worker is unable to carry out a task.
     */
    TaskCost calculateBaseCost(TaskRequest<T> taskRequest);

}
