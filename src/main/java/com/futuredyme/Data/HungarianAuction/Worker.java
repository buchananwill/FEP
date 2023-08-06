package com.futuredyme.Data.HungarianAuction;

public abstract class Worker<T> {

    /**
     * Must return positive infinity if a worker is unable to carry out a task.
     */
    public abstract TaskCost calculateBaseCost(TaskOffering<T> taskOffering);

}
