package com.futuredyme.Algorithms.QueueTree;

import com.futuredyme.Algorithms.HungarianAuction.TaskElements.TaskBatch;
import com.futuredyme.Algorithms.HungarianAuction.TaskElements.TaskSource;
import com.futuredyme.Algorithms.HungarianAuction.WorkerElements.WorkerGrouping;
import com.futuredyme.Algorithms.Tessellation.TessellationBox;

import java.util.Deque;
import java.util.Map;

public interface TaskQueueBuilder<T extends TaskSource<T,W>, W extends WorkerGrouping<T,W>> {
    Deque<TaskBatch<T, W>> getTaskBatchForwardsDeque();

    Map<TaskBatch<T, W>, TessellationBox<T,W>> getBatchToBoxMap();
}
