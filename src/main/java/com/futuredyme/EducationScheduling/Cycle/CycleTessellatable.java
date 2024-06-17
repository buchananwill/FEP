package com.futuredyme.EducationScheduling.Cycle;

import com.futuredyme.Algorithms.HungarianAuction.WorkerElements.Worker;
import com.futuredyme.Algorithms.Tessellation.CanTessellate;
import com.futuredyme.Entities.Scheduling.Series.Project.WorkProjectSeries;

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
        Comparator<CycleWorker> cycleWorkerComparator = Comparator.comparing(CycleWorker::getCycleSubSpan);
        TreeSet<CycleWorker> cycleWorkers = new TreeSet<>(cycleWorkerComparator);
        LinkedHashSet<Worker<WorkProjectSeriesFactory, CycleWorkerGrouping>> workers = new LinkedHashSet<>();
        workProjectSeries.getCycleSubspansCache().stream().map(CycleWorker::new).forEach(cycleWorkers::add);
        workers.addAll(cycleWorkers);
        return workers;
    }

    @Override
    public int getSize() {
        return workProjectSeries.getCycleSubspansCache().size();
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
