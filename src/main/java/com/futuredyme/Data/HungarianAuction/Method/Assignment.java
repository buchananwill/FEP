package com.futuredyme.Data.HungarianAuction.Method;

import com.futuredyme.Data.HungarianAuction.TaskElements.TaskRequest;
import com.futuredyme.Data.HungarianAuction.WorkerElements.WorkerGrouping;

public record Assignment<T>(TaskRequest<T> task, WorkerGrouping<T> workerGrouping) {
}
