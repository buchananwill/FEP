package com.futuredyme.Scheduling.TaskSources.Artifacts;

import com.futuredyme.Algorithms.HungarianAuction.TaskElements.TaskSource;
import com.futuredyme.Entities.Time.CycleSubspan;
import com.futuredyme.Algorithms.HungarianAuction.TaskElements.TaskCost;
import com.futuredyme.Algorithms.HungarianAuction.TaskElements.TaskRequest;
import com.futuredyme.Algorithms.HungarianAuction.WorkerElements.Worker;
import com.futuredyme.Scheduling.TaskSources.Factories.WorkProjectSeriesFactory;

import java.util.Objects;

public class CycleWorker implements Worker<WorkProjectSeriesFactory, CycleWorkerGrouping> {

    // TODO Replace with Long i.e. CycleSubspan.id
    private final CycleSubspan cycleSubSpan;

    public CycleWorker(CycleSubspan cycleSubSpan) {
        this.cycleSubSpan = cycleSubSpan;
    }

    public CycleSubspan getCycleSubSpan() {
        return cycleSubSpan;
    }

    @Override
    public TaskCost calculateBaseCost(TaskRequest<WorkProjectSeriesFactory, CycleWorkerGrouping> taskRequest) {
        TaskSource<WorkProjectSeriesFactory, CycleWorkerGrouping> taskSource = taskRequest.getTaskSource();
        double cost = taskSource.offerFee(new CycleWorkerGrouping(this.cycleSubSpan.getSingletonGroup()), taskRequest);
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

    @Override
    public String toString() {
        return "CycleWorker{" +
                "cycleSubSpan=" + cycleSubSpan +
                '}';
    }
}
