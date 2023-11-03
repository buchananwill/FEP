package com.futuredyme.Data.EducationScheduling.Cycle.Functions;

import com.futuredyme.Data.Generic.Scheduling.Models.CombinedCycleSubSpan;
import com.futuredyme.Data.HungarianAuction.Elements.TaskCost;
import com.futuredyme.Data.HungarianAuction.Elements.TaskRequest;
import com.futuredyme.Data.HungarianAuction.Elements.Worker;
import com.futuredyme.Data.HungarianAuction.Elements.WorkerGrouping;

import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

public class CycleFactoryWorkerGrouping implements WorkerGrouping<CycleFactory> {

    public CombinedCycleSubSpan getCombinedCycleSubSpan() {
        return combinedCycleSubSpan;
    }

    private final CombinedCycleSubSpan combinedCycleSubSpan;



    public CycleFactoryWorkerGrouping(CombinedCycleSubSpan combinedCycleSubSpan) {
        this.combinedCycleSubSpan = combinedCycleSubSpan;
    }

    @Override
    public Set<Worker<CycleFactory>> getWorkers() {
        return combinedCycleSubSpan.getCycleSubSpans().stream().map(CycleFactoryWorker::new).collect(Collectors.toSet());
    }

    @Override
    public int getSize() {
        return combinedCycleSubSpan.getSize();
    }

    @Override
    public TaskCost calculateMaxWorkerCost(TaskRequest<CycleFactory> taskRequest) {
        CycleFactory cycleFactory = (CycleFactory) taskRequest.getTaskSource();
        double cost = cycleFactory.offerFee(this.combinedCycleSubSpan);
        return new TaskCost(cost);
    }

    @Override
    public TaskCost calculateMinWorkerCost(TaskRequest<CycleFactory> taskRequest) {
        return null;
    }

    @Override
    public TaskCost calculateTotalCost(TaskRequest<CycleFactory> taskRequest) {
        CycleFactory taskSource = (CycleFactory) taskRequest.getTaskSource();
        double fee = taskSource.offerFee(this.combinedCycleSubSpan);
        return new TaskCost(fee);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof CycleFactoryWorkerGrouping that)) return false;
        return Objects.equals(combinedCycleSubSpan, that.combinedCycleSubSpan);
    }

    @Override
    public int hashCode() {
        return Objects.hash(combinedCycleSubSpan);
    }
}
