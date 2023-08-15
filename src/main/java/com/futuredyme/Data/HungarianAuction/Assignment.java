package com.futuredyme.Data.HungarianAuction;

public record Assignment<T>(TaskOffering<T> task, WorkerGrouping<T> workers) {
}
