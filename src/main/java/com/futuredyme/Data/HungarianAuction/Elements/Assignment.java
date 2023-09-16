package com.futuredyme.Data.HungarianAuction.Elements;

public record Assignment<T>(TaskOffering<T> task, WorkerGrouping<T> workerGrouping) {
}
