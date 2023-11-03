package com.futuredyme.Data.EducationScheduling.Cycle.Functions;

import com.futuredyme.Data.Generic.Scheduling.Models.CombinedCycleSubSpan;
import com.futuredyme.Data.Generic.Scheduling.Models.CycleSubSpan;
import com.futuredyme.Data.HungarianAuction.Elements.TaskCost;
import com.futuredyme.Data.HungarianAuction.Elements.TaskRequest;
import com.futuredyme.Data.HungarianAuction.Elements.Worker;
import org.jetbrains.annotations.NotNull;

import java.util.Objects;

public class CycleFactoryWorker implements Worker<CycleFactory> {

    public CycleSubSpan getCycleSubSpan() {
        return cycleSubSpan;
    }

    private final CycleSubSpan cycleSubSpan;

    public CycleFactoryWorker(CycleSubSpan cycleSubSpan) {
        this.cycleSubSpan = cycleSubSpan;
    }

    @Override
    public TaskCost calculateBaseCost(TaskRequest<CycleFactory> taskRequest) {
        CycleFactory cycleFactory = (CycleFactory) taskRequest.getTaskSource();
        double cost = cycleFactory.offerFee(new CombinedCycleSubSpan(this.cycleSubSpan));
        return new TaskCost(cost);
    }

    @Override
    public int compareTo(@NotNull Worker<CycleFactory> other) {
        if (this.equals(other)) return 0;
        if (other instanceof CycleFactoryWorker cycleFactoryWorker) {
            CycleSubSpan otherSubSpan = cycleFactoryWorker.getCycleSubSpan();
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
        return Objects.equals(cycleSubSpan, that.cycleSubSpan);
    }

    @Override
    public int hashCode() {
        return Objects.hash(cycleSubSpan);
    }
}
