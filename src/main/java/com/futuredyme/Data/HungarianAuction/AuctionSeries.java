package com.futuredyme.Data.HungarianAuction;

import java.util.Set;

public class AuctionSeries<E> {
    private final WorkerPool<E> workerPool;

    private final Set<TaskSource<E>> taskSourceSet;

    private final int tokenSize;
    public WorkerPool<E> getWorkerPool() {
        return workerPool;
    }

    public Set<TaskSource<E>> getTaskSourceSet() {
        return taskSourceSet;
    }

    public int getTokenSize() {
        return tokenSize;
    }


    public AuctionSeries(WorkerPool<E> workerPool, Set<TaskSource<E>> taskSourceSet, int tokenSize) {
        this.workerPool = workerPool;
        this.taskSourceSet = taskSourceSet;
        this.tokenSize = tokenSize;
    }

    /*
     * Add to this class to:
     * 1. Encapsulate local queue of auctions for this series.
     *      - currently a deque
     *      - consider if a priority queue would be more appropriate.
     * 2. Calculate ratio of Workers to TaskOfferings needing assigning.
     *      - Number of workers = workerPool.countAvailableWorkers
     *      - Number of required purchases = count the number of auction tokens collected by this series.
     * 3. Add a method to call the next auction in the queue for this series.
     * */
}
