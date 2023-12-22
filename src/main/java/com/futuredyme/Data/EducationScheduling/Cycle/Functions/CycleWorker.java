package com.futuredyme.Data.EducationScheduling.Cycle.Functions;

import com.futuredyme.Data.Generic.Scheduling.Models.CycleSubspan;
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
    public int compareTo(@NotNull Worker<CycleFactory, CycleWorkerGrouping> other) {
        if (this.equals(other)) return 0;
        if (other instanceof CycleWorker cycleWorker) {
            CycleSubspan otherSubSpan = cycleWorker.getCycleSubSpan();
            if (cycleSubSpan.getZeroIndexedCycleDay() != otherSubSpan.getZeroIndexedCycleDay())
                return cycleSubSpan.getZeroIndexedCycleDay() - otherSubSpan.getZeroIndexedCycleDay();
            else return cycleSubSpan.getTimeSpan().compareTo(otherSubSpan.getTimeSpan());
        }
        else throw new IllegalArgumentException("Comparisons to other Worker implementations not supported.");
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
