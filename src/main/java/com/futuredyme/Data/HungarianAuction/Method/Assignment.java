package com.futuredyme.Data.HungarianAuction.Method;

import com.futuredyme.Data.HungarianAuction.TaskElements.TaskRequest;
import com.futuredyme.Data.HungarianAuction.TaskElements.TaskSource;
import com.futuredyme.Data.HungarianAuction.WorkerElements.WorkerGrouping;

public record Assignment<T extends TaskSource<T,W>, W extends WorkerGrouping<T,W>>(TaskRequest<T, W> task, WorkerGrouping<T, W> workerGrouping) {
}
