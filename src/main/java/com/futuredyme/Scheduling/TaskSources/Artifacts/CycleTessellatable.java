package com.futuredyme.Scheduling.TaskSources.Artifacts;

import com.futuredyme.Algorithms.HungarianAuction.WorkerElements.Worker;
import com.futuredyme.Algorithms.Tessellation.CanTessellate;
import com.futuredyme.Scheduling.TaskSources.Factories.WorkProjectSeriesFactory;

import java.util.*;

public class CycleTessellatable implements CanTessellate<WorkProjectSeriesFactory, CycleWorkerGrouping> {
    private final Set<CycleWorker> cycleWorkerSet;

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        CycleTessellatable that = (CycleTessellatable) o;
        return Objects.equals(cycleWorkerSet, that.cycleWorkerSet);
    }

    @Override
    public int hashCode() {
        return Objects.hash(cycleWorkerSet);
    }

    public CycleTessellatable(Set<CycleWorker> cycleWorkerSet) {
        this.cycleWorkerSet = cycleWorkerSet;
    }


    @Override
    public Set<Worker<WorkProjectSeriesFactory, CycleWorkerGrouping>> getShape() {
        return Set.copyOf(cycleWorkerSet);
    }

    @Override
    public int getSize() {
        return cycleWorkerSet.size();
    }

}
