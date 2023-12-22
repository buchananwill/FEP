package com.futuredyme.Algorithms.HungarianAuction.Method;

import com.futuredyme.Algorithms.HungarianAuction.TaskElements.TaskRequest;
import com.futuredyme.Algorithms.HungarianAuction.TaskElements.TaskSource;
import com.futuredyme.Algorithms.HungarianAuction.WorkerElements.WorkerGrouping;

public record Assignment<T extends TaskSource<T,W>, W extends WorkerGrouping<T,W>>(TaskRequest<T, W> task, WorkerGrouping<T, W> workerGrouping) {
}
