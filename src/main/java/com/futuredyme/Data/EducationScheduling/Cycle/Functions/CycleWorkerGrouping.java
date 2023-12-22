package com.futuredyme.Data.EducationScheduling.Cycle.Functions;

import com.futuredyme.Data.Generic.Scheduling.Models.CycleSubspanGroup;
import com.futuredyme.Algorithms.HungarianAuction.TaskElements.TaskCost;
import com.futuredyme.Algorithms.HungarianAuction.TaskElements.TaskRequest;
import com.futuredyme.Algorithms.HungarianAuction.WorkerElements.Worker;
import com.futuredyme.Algorithms.HungarianAuction.WorkerElements.WorkerGrouping;

import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

public class CycleWorkerGrouping implements WorkerGrouping<CycleFactory, CycleWorkerGrouping> {

    private final CycleSubspanGroup cycleSubSpanGroup;
    private Double scarcityFactor = 1D;

    public CycleWorkerGrouping(CycleSubspanGroup cycleSubSpanGroup) {
        this.cycleSubSpanGroup = cycleSubSpanGroup;
    }

    @Override
    public CycleWorkerGrouping unboxWorkerGrouping(TaskRequest<CycleFactory, CycleWorkerGrouping> taskRequest) {
        return this;
    }

    @Override
    public Set<Worker<CycleFactory, CycleWorkerGrouping>> getWorkers() {
        return cycleSubSpanGroup.getCycleSubSpans().stream().map(CycleWorker::new).collect(Collectors.toSet());
    }

    @Override
    public int getSize() {
        return cycleSubSpanGroup.getSize();
    }

    @Override
    public double getScarcityFactor() {
        return scarcityFactor;
    }

    @Override
    public void setScarcityFactor(double scarcityFactor) {
        this.scarcityFactor = scarcityFactor;
    }

    @Override
    public TaskCost calculateMaxWorkerCost(TaskRequest<CycleFactory, CycleWorkerGrouping> taskRequest) {
        CycleFactory cycleFactory = (CycleFactory) taskRequest.getTaskSource();
        double cost = cycleFactory.offerFee(this.cycleSubSpanGroup);
        return new TaskCost(cost);
    }

    @Override
    public TaskCost calculateMinWorkerCost(TaskRequest<CycleFactory, CycleWorkerGrouping> taskRequest) {
        return null;
    }

    @Override
    public TaskCost calculateTotalCost(TaskRequest<CycleFactory, CycleWorkerGrouping> taskRequest) {
        CycleFactory taskSource = (CycleFactory) taskRequest.getTaskSource();
        double fee = taskSource.offerFee(this.cycleSubSpanGroup);
        TaskCost taskCost = new TaskCost(fee);
        taskCost.modifyProduct(this.scarcityFactor);
        return taskCost;
    }

    @Override
    public int hashCode() {
        return Objects.hash(cycleSubSpanGroup);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof CycleWorkerGrouping that)) return false;
        return Objects.equals(cycleSubSpanGroup, that.getCycleSubspanGroup());
    }

    public CycleSubspanGroup getCycleSubspanGroup() {
        return cycleSubSpanGroup;
    }
}
