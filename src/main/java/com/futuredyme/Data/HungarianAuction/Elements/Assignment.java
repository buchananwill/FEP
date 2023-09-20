package com.futuredyme.Data.HungarianAuction.Elements;

public record Assignment<T>(TaskRequest<T> task, WorkerGrouping<T> workerGrouping) {
}
