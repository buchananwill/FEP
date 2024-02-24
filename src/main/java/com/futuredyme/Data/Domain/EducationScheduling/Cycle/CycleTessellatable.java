package com.futuredyme.Data.Domain.EducationScheduling.Cycle;

import com.futuredyme.Algorithms.HungarianAuction.WorkerElements.Worker;
import com.futuredyme.Algorithms.Tessellation.CanTessellate;
import com.futuredyme.Data.Generic.ServiceScheduling.WorkProjectSeries;

import java.util.*;
import java.util.stream.Collectors;

public class CycleTessellatable implements CanTessellate<CycleFactory, CycleWorkerGrouping> {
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
    public Set<Worker<CycleFactory, CycleWorkerGrouping>> getShape() {
        Comparator<CycleWorker> cycleWorkerComparator = Comparator.comparing(CycleWorker::getCycleSubSpan);
        TreeSet<CycleWorker> cycleWorkers = new TreeSet<>(cycleWorkerComparator);
        LinkedHashSet<Worker<CycleFactory, CycleWorkerGrouping>> workers = new LinkedHashSet<>();
        workProjectSeries.getAllCycleSubspans().stream().map(CycleWorker::new).forEach(cycleWorkers::add);
        workers.addAll(cycleWorkers);
        return workers;
    }

    @Override
    public int getSize() {
        return workProjectSeries.getAllCycleSubspans().size();
    }

    @Override
    public boolean getCompletedStatus() {
        return workProjectSeries.getCompletedStatus();
    }

    @Override
    public boolean overlaps(CanTessellate<CycleFactory, CycleWorkerGrouping> otherTessellatable) {
        Set<Worker<CycleFactory, CycleWorkerGrouping>> shape = this.getShape();
        Set<Worker<CycleFactory, CycleWorkerGrouping>> shape2 = otherTessellatable.getShape();

        return shape2.stream().anyMatch(shape::contains);
    }
}
