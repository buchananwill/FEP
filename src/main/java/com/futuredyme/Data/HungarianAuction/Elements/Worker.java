package com.futuredyme.Data.HungarianAuction.Elements;

public interface Worker<T> extends Comparable<Worker<T>> {

    /**
     * Must return positive infinity if a worker is unable to carry out a task.
     */
    TaskCost calculateBaseCost(TaskOffering<T> taskOffering);

}
