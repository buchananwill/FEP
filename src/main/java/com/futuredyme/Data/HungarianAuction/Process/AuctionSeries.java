package com.futuredyme.Data.HungarianAuction.Process;

import com.futuredyme.Data.HungarianAuction.Elements.ProtectedWorkers;
import com.futuredyme.Data.HungarianAuction.Elements.RedundantSeeming.TaskPool;
import com.futuredyme.Data.HungarianAuction.Elements.TaskSource;
import com.futuredyme.Data.HungarianAuction.Elements.WorkerPool;

import java.util.Set;

public class AuctionSeries<T> {
    private final WorkerPool<T> workerPool;

    private final TaskPool<T> taskPool;

    private Set<ProtectedWorkers<T>> protectedWorkersSet;
    public WorkerPool<T> getWorkerPool() {
        return workerPool;
    }

    public TaskPool<T> getTaskPool() {
        return taskPool;
    }




    public AuctionSeries(WorkerPool<T> workerPool, TaskPool<T> taskPool) {
        this.workerPool = workerPool;
        this.taskPool = taskPool;
    }

    public Set<TaskSource<T>> getTaskSources() {
        return taskPool.getSources();
    }

    public Set<ProtectedWorkers<T>> getProtectedWorkersSet() {
        return protectedWorkersSet;
    }

    public void setProtectedWorkersSet(Set<ProtectedWorkers<T>> protectedWorkersSet) {
        this.protectedWorkersSet = protectedWorkersSet;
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
