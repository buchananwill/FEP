package com.futuredyme.Algorithms.QueueTree;

import com.futuredyme.Algorithms.HungarianAuction.TaskElements.TaskBatch;
import com.futuredyme.Algorithms.HungarianAuction.TaskElements.TaskSource;
import com.futuredyme.Algorithms.HungarianAuction.WorkerElements.WorkerGrouping;
import com.futuredyme.Algorithms.HungarianAuction.WorkerElements.WorkerPool;

public interface WorkerPoolManager<T extends TaskSource<T,W>, W extends WorkerGrouping<T,W>> {
    WorkerPool<T,W> getWorkerPool(TaskBatch<T,W> taskBatch);

    void notifyWorkerPoolSource(TaskBatch<T,W> taskBatch);
}
