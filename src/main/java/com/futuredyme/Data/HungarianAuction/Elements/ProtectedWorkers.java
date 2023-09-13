package com.futuredyme.Data.HungarianAuction.Elements;

import java.util.Set;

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
