package com.futuredyme.Algorithms.QueueTree;

import com.futuredyme.Algorithms.HungarianAuction.TaskElements.TaskBatch;
import com.futuredyme.Algorithms.HungarianAuction.TaskElements.TaskSource;
import com.futuredyme.Algorithms.HungarianAuction.WorkerElements.WorkerGrouping;

import java.util.Deque;

public interface TaskQueueBuilder<T extends TaskSource<T,W>, W extends WorkerGrouping<T,W>> {
    Deque<TaskBatch<T, W>> getTaskBatchForwardsDeque();

    WorkerPoolManager<T, W> getWorkerPoolManager();
}
