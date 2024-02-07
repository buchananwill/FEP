package com.futuredyme.Data.Domain.EducationScheduling.Cycle;

import com.futuredyme.Algorithms.HungarianAuction.WorkerElements.Worker;
import com.futuredyme.Algorithms.Tessellation.CanTessellate;
import com.futuredyme.Data.Generic.ServiceScheduling.WorkProjectSeries;

import java.util.Objects;
import java.util.Set;
import java.util.TreeSet;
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
        return workProjectSeries.getAllCycleSubspans().stream().map(CycleWorker::new).collect(Collectors.toCollection(TreeSet::new));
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
        return otherTessellatable.getShape().stream().anyMatch(this.getShape()::contains);
    }
}
