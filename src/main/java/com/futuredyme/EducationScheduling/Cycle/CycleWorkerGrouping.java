package com.futuredyme.EducationScheduling.Cycle;

import com.futuredyme.Algorithms.HungarianAuction.TaskElements.TaskCost;
import com.futuredyme.Algorithms.HungarianAuction.TaskElements.TaskRequest;
import com.futuredyme.Algorithms.HungarianAuction.TaskElements.TaskSource;
import com.futuredyme.Algorithms.HungarianAuction.WorkerElements.Worker;
import com.futuredyme.Algorithms.HungarianAuction.WorkerElements.WorkerGrouping;
import com.futuredyme.Entities.Time.CycleSubspanGroup;

import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

public class CycleWorkerGrouping implements WorkerGrouping<WorkProjectSeriesFactory, CycleWorkerGrouping> {

    private final CycleSubspanGroup cycleSubSpanGroup;
    private Double scarcityFactor = 1D;

    public CycleWorkerGrouping(CycleSubspanGroup cycleSubSpanGroup) {
        this.cycleSubSpanGroup = cycleSubSpanGroup;
    }

    @Override
    public CycleWorkerGrouping unboxWorkerGrouping(TaskRequest<WorkProjectSeriesFactory, CycleWorkerGrouping> taskRequest) {
        return this;
    }

    @Override
    public Set<Worker<WorkProjectSeriesFactory, CycleWorkerGrouping>> getWorkers() {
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
    public TaskCost calculateMaxWorkerCost(TaskRequest<WorkProjectSeriesFactory, CycleWorkerGrouping> taskRequest) {
        TaskSource<WorkProjectSeriesFactory, CycleWorkerGrouping> taskSource = taskRequest.getTaskSource();
        if (taskSource instanceof AbstractSchemaNodeFactory nodeFactory) {
            double cost = nodeFactory.offerFee(this.cycleSubSpanGroup);
            return new TaskCost(cost);
        } else throw new IllegalArgumentException(String.format("Unsupported task source type: %s", taskSource.getClass()));
    }

    @Override
    public TaskCost calculateMinWorkerCost(TaskRequest<WorkProjectSeriesFactory, CycleWorkerGrouping> taskRequest) {
        return null;
    }

    @Override
    public TaskCost calculateTotalCost(TaskRequest<WorkProjectSeriesFactory, CycleWorkerGrouping> taskRequest) {
        TaskSource<WorkProjectSeriesFactory, CycleWorkerGrouping> taskSource = taskRequest.getTaskSource();
        if (taskSource instanceof AbstractSchemaNodeFactory nodeFactory) {
        double fee = nodeFactory.offerFee(this.cycleSubSpanGroup);
        TaskCost taskCost = new TaskCost(fee);
        taskCost.modifyProduct(this.scarcityFactor);
        return taskCost;
        }  else throw new IllegalArgumentException(String.format("Unsupported task source type: %s", taskSource.getClass()));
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

    @Override
    public boolean boxedWorkerGroupingIsEqual(CycleWorkerGrouping workerGroup) {
        return workerGroup.getCycleSubspanGroup().equals(this.cycleSubSpanGroup);
    }
}
