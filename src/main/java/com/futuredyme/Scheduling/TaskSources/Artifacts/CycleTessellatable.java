package com.futuredyme.Scheduling.TaskSources.Artifacts;

import com.futuredyme.Algorithms.HungarianAuction.WorkerElements.Worker;
import com.futuredyme.Algorithms.Tessellation.CanTessellate;
import com.futuredyme.Entities.Scheduling.Series.Project.WorkProjectSeries;
import com.futuredyme.Scheduling.TaskSources.Factories.WorkProjectSeriesFactory;

import java.util.*;

public class CycleTessellatable implements CanTessellate<WorkProjectSeriesFactory, CycleWorkerGrouping> {
    private final WorkProjectSeries workProjectSeries;

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        CycleTessellatable that = (CycleTessellatable) o;
        return Objects.equals(workProjectSeries, that.workProjectSeries);
    }

    @Override
    public int hashCode() {
        return Objects.hash(workProjectSeries);
    }

    public CycleTessellatable(WorkProjectSeries workProjectSeries) {
        this.workProjectSeries = workProjectSeries;
    }

    public WorkProjectSeries getServiceProductSeries() {
        return workProjectSeries;
    }


    @Override
    public Set<Worker<WorkProjectSeriesFactory, CycleWorkerGrouping>> getShape() {
        Set<CycleWorker> cycleWorkers = new HashSet<>();
        workProjectSeries.getCycleSubspanSetCache().stream().map(CycleWorker::new).forEach(cycleWorkers::add);
        return new HashSet<>(cycleWorkers);
    }

    @Override
    public int getSize() {
        return workProjectSeries.getCycleSubspanSetCache().size();
    }

    @Override
    public boolean getCompletedStatus() {
        return workProjectSeries.getCompletedStatus();
    }

    @Override
    public boolean overlaps(CanTessellate<WorkProjectSeriesFactory, CycleWorkerGrouping> otherTessellatable) {
        Set<Worker<WorkProjectSeriesFactory, CycleWorkerGrouping>> shape = this.getShape();
        Set<Worker<WorkProjectSeriesFactory, CycleWorkerGrouping>> shape2 = otherTessellatable.getShape();

        return shape2.stream().anyMatch(shape::contains);
    }
}
