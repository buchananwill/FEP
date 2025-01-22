package com.futuredyme.Scheduling.TaskSources.Factories.Managers;

import com.futuredyme.Algorithms.HungarianAuction.WorkerElements.Worker;
import com.futuredyme.Algorithms.Tessellation.CanTessellate;
import com.futuredyme.Scheduling.TaskSources.Artifacts.CycleWorkerGrouping;
import com.futuredyme.Scheduling.TaskSources.Factories.WorkProjectFactory;

import java.util.HashSet;
import java.util.Set;

public class AggregateCycleTessellatable implements CanTessellate<WorkProjectFactory, CycleWorkerGrouping> {
    private final Set<Worker<WorkProjectFactory, CycleWorkerGrouping>> assignedWorkers = new HashSet<>();

    public AggregateCycleTessellatable() {
    }


    @Override
    public Set<Worker<WorkProjectFactory, CycleWorkerGrouping>> getShape() {
        return Set.copyOf(assignedWorkers);
    }

    @Override
    public int getSize() {
        return assignedWorkers.size();
    }

    public Set<Worker<WorkProjectFactory, CycleWorkerGrouping>> getAssignedWorkers() {
        return assignedWorkers;
    }
}
