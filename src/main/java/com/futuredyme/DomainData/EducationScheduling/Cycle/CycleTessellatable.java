package com.futuredyme.DomainData.EducationScheduling.Cycle;

import com.futuredyme.Algorithms.HungarianAuction.WorkerElements.Worker;
import com.futuredyme.Algorithms.Tessellation.CanTessellate;
import com.futuredyme.Generic.Data.ServiceScheduling.ServiceProductSeries;

import java.util.Objects;
import java.util.Set;
import java.util.TreeSet;
import java.util.stream.Collectors;

public class CycleTessellatable implements CanTessellate<CycleFactory, CycleWorkerGrouping> {
    private final ServiceProductSeries serviceProductSeries;

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        CycleTessellatable that = (CycleTessellatable) o;
        return Objects.equals(serviceProductSeries, that.serviceProductSeries);
    }

    @Override
    public int hashCode() {
        return Objects.hash(serviceProductSeries);
    }

    public CycleTessellatable(ServiceProductSeries serviceProductSeries) {
        this.serviceProductSeries = serviceProductSeries;
    }

    public ServiceProductSeries getServiceProductSeries() {
        return serviceProductSeries;
    }


    @Override
    public Set<Worker<CycleFactory, CycleWorkerGrouping>> getShape() {
        return serviceProductSeries.getAllCycleSubspans().stream().map(CycleWorker::new).collect(Collectors.toCollection(TreeSet::new));
    }

    @Override
    public int getSize() {
        return serviceProductSeries.getAllCycleSubspans().size();
    }

    @Override
    public boolean getCompletedStatus() {
        return serviceProductSeries.getCompletedStatus();
    }

    @Override
    public boolean overlaps(CanTessellate<CycleFactory, CycleWorkerGrouping> otherTessellatable) {
        return otherTessellatable.getShape().stream().anyMatch(this.getShape()::contains);
    }
}
