package com.futuredyme.EducationScheduling.ResourceTestSchedule;

import com.futuredyme.Algorithms.HungarianAuction.TaskElements.TaskCost;
import com.futuredyme.Algorithms.HungarianAuction.TaskElements.TaskRequest;
import com.futuredyme.Algorithms.HungarianAuction.WorkerElements.Worker;
import com.futuredyme.EducationScheduling.WorkSchemaNodeFactory.CycleWorkerGrouping;
import com.futuredyme.EducationScheduling.WorkSchemaNodeFactory.WorkProjectSeriesFactory;
import com.futuredyme.Entities.Party.Party;

import java.util.Objects;

public class PartySpecificCycleWorker implements Worker<WorkProjectSeriesFactory, CycleWorkerGrouping> {

    private final Worker<WorkProjectSeriesFactory, CycleWorkerGrouping> cycleWorker;

    public Party getParty() {
        return party;
    }

    private final Party party;

    private final ResourceTestWorkerPoolManager resourceTestWorkerPoolManager;

    @Override
    public String toString() {
        return "PartySpecificCycleWorker{" +
                "party=" + party +
                ", cycleWorker=" + cycleWorker +
                '}';
    }

    public PartySpecificCycleWorker(Worker<WorkProjectSeriesFactory, CycleWorkerGrouping> cycleWorker, Party party, ResourceTestWorkerPoolManager resourceTestWorkerPoolManager) {
        this.cycleWorker = cycleWorker;
        this.party = party;
        this.resourceTestWorkerPoolManager = resourceTestWorkerPoolManager;
    }

    @Override
    public TaskCost calculateBaseCost(TaskRequest<WorkProjectSeriesFactory, CycleWorkerGrouping> taskRequest) {
        TaskCost taskCost = cycleWorker.calculateBaseCost(taskRequest);
        this.applyVersatilityMultiplier(taskCost);
        return taskCost;
    }

    private void applyVersatilityMultiplier(TaskCost taskCost) {
        taskCost.modifyProduct(resourceTestWorkerPoolManager.getPartyVersatilityValue(this.party));
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof PartySpecificCycleWorker that)) return false;
        return Objects.equals(cycleWorker, that.cycleWorker) && Objects.equals(party, that.party);
    }

    @Override
    public int hashCode() {
        return Objects.hash(cycleWorker, party);
    }


}
