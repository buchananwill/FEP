package com.futuredyme.Data.EducationScheduling.Cycle.Functions;

import com.futuredyme.Data.Generic.Scheduling.Models.CycleSubspan;
import com.futuredyme.Data.HungarianAuction.TaskElements.TaskCost;
import com.futuredyme.Data.HungarianAuction.TaskElements.TaskRequest;
import com.futuredyme.Data.HungarianAuction.WorkerElements.Worker;
import org.jetbrains.annotations.NotNull;

import java.util.Objects;

public class CycleFactoryWorker implements Worker<CycleFactory, CycleFactoryWorkerGrouping> {

    public CycleSubspan getCycleSubSpan() {
        return cycleSubSpan;
    }

    private final CycleSubspan cycleSubSpan;

    public CycleFactoryWorker(CycleSubspan cycleSubSpan) {
        this.cycleSubSpan = cycleSubSpan;
    }

    @Override
    public TaskCost calculateBaseCost(TaskRequest<CycleFactory, CycleFactoryWorkerGrouping> taskRequest) {
        CycleFactory cycleFactory = (CycleFactory) taskRequest.getTaskSource();
        double cost = cycleFactory.offerFee(this.cycleSubSpan.getSingletonGroup());
        return new TaskCost(cost);
    }

    @Override
    public int compareTo(@NotNull Worker<CycleFactory, CycleFactoryWorkerGrouping> other) {
        if (this.equals(other)) return 0;
        if (other instanceof CycleFactoryWorker cycleFactoryWorker) {
            CycleSubspan otherSubSpan = cycleFactoryWorker.getCycleSubSpan();
            if (cycleSubSpan.getZeroIndexedCycleDay() != otherSubSpan.getZeroIndexedCycleDay())
                return cycleSubSpan.getZeroIndexedCycleDay() - otherSubSpan.getZeroIndexedCycleDay();
            else return cycleSubSpan.getTimeSpan().compareTo(otherSubSpan.getTimeSpan());
        }
        else throw new IllegalArgumentException("Comparisons to other Worker implementations not supported.");
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof CycleFactoryWorker that)) return false;
        return Objects.equals(cycleSubSpan, that.getCycleSubSpan());
    }

    @Override
    public int hashCode() {
        return Objects.hash(cycleSubSpan);
    }
}
