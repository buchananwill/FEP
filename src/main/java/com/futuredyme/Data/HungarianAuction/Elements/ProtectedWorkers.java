package com.futuredyme.Data.HungarianAuction.Elements;

import java.util.HashSet;
import java.util.Objects;
import java.util.Set;
import java.util.concurrent.atomic.AtomicInteger;

public record ProtectedWorkers<T>(Set<WorkerGrouping<T>> protectedWorkerGroupings, Set<TaskSource<T>> claimants) {

    public int allocationLimit() {
        return protectedWorkerGroupings.size() - claimants.size();
    }

    @Override
    public String toString() {
        return "ProtectedWorkers[" +
                "protectedWorkerGroupings=" + protectedWorkerGroupings + ", " +
                "claimants=" + claimants;
    }

}
