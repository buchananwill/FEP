package com.futuredyme.DomainData.EducationScheduling.Cycle;

import com.futuredyme.GenericData.Scheduling.Models.CycleSubspan;
import com.futuredyme.Algorithms.HungarianAuction.TaskElements.TaskCost;
import com.futuredyme.Algorithms.HungarianAuction.TaskElements.TaskRequest;
import com.futuredyme.Algorithms.HungarianAuction.WorkerElements.Worker;
import org.jetbrains.annotations.NotNull;

import java.util.Objects;

public class CycleWorker implements Worker<CycleFactory, CycleWorkerGrouping> {

    public CycleSubspan getCycleSubSpan() {
        return cycleSubSpan;
    }

    private final CycleSubspan cycleSubSpan;

    public CycleWorker(CycleSubspan cycleSubSpan) {
        this.cycleSubSpan = cycleSubSpan;
    }

    @Override
    public TaskCost calculateBaseCost(TaskRequest<CycleFactory, CycleWorkerGrouping> taskRequest) {
        CycleFactory cycleFactory = (CycleFactory) taskRequest.getTaskSource();
        double cost = cycleFactory.offerFee(this.cycleSubSpan.getSingletonGroup());
        return new TaskCost(cost);
    }



    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof CycleWorker that)) return false;
        return Objects.equals(cycleSubSpan, that.getCycleSubSpan());
    }

    @Override
    public int hashCode() {
        return Objects.hash(cycleSubSpan);
    }
}
