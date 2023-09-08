package com.futuredyme.Data.HungarianAuction.Elements;

import java.util.Set;

public record ProtectedWorkers<T>(Set<WorkerGrouping<T>> protectedWorkerGroupings, int allocationLimit) {
}
