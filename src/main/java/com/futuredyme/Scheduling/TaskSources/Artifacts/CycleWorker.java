package com.futuredyme.Scheduling.TaskSources.Artifacts;

import com.futuredyme.Entities.Time.CycleSubspan;
import com.futuredyme.Algorithms.HungarianAuction.WorkerElements.Worker;
import com.futuredyme.Scheduling.TaskSources.Factories.WorkProjectSeriesFactory;
import lombok.Getter;

import java.util.Objects;

@Getter
public class CycleWorker implements Worker<WorkProjectSeriesFactory, CycleWorkerGrouping> {
    @Override
    public int getIndex() {
        return cycleSubSpanIndex;
    }

    private final Integer cycleSubSpanIndex;

    public CycleWorker(Integer cycleSubSpanIndex) {
        this.cycleSubSpanIndex = cycleSubSpanIndex;
    }


    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof CycleWorker that)) return false;
        return Objects.equals(cycleSubSpanIndex, that.getCycleSubSpanIndex());
    }

    @Override
    public int hashCode() {
        return Objects.hash(cycleSubSpanIndex);
    }

    @Override
    public String toString() {
        return "CycleWorker{" +
                "cycleSubSpan=" + cycleSubSpanIndex +
                '}';
    }
}
