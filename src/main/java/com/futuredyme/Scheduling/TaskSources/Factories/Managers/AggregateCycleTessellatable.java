package com.futuredyme.Scheduling.TaskSources.Factories.Managers;

import com.futuredyme.Algorithms.HungarianAuction.TaskElements.EntryTokenManager;
import com.futuredyme.Algorithms.HungarianAuction.WorkerElements.Worker;
import com.futuredyme.Algorithms.Tessellation.CanTessellate;
import com.futuredyme.Scheduling.TaskSources.Artifacts.CycleWorkerGrouping;
import com.futuredyme.Scheduling.TaskSources.Factories.WorkProjectSeriesFactory;

import java.util.HashSet;
import java.util.Set;
import java.util.function.Supplier;

public class AggregateCycleTessellatable implements CanTessellate<WorkProjectSeriesFactory, CycleWorkerGrouping> {
    private final Set<Worker<WorkProjectSeriesFactory, CycleWorkerGrouping>> assignedWorkers = new HashSet<>();

    private final Supplier<EntryTokenManager<WorkProjectSeriesFactory, CycleWorkerGrouping>> entryTokenManagerSupplier;

    public AggregateCycleTessellatable(Supplier<EntryTokenManager<WorkProjectSeriesFactory, CycleWorkerGrouping>> entryTokenManagerSupplier) {
        this.entryTokenManagerSupplier = entryTokenManagerSupplier;
    }


    @Override
    public Set<Worker<WorkProjectSeriesFactory, CycleWorkerGrouping>> getShape() {
        return Set.copyOf(assignedWorkers);
    }

    @Override
    public int getSize() {
        return assignedWorkers.size();
    }

    public Set<Worker<WorkProjectSeriesFactory, CycleWorkerGrouping>> getAssignedWorkers() {
        return assignedWorkers;
    }
}
