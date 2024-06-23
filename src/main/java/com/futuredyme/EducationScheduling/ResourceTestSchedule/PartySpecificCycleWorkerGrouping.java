package com.futuredyme.EducationScheduling.ResourceTestSchedule;

import com.futuredyme.Algorithms.HungarianAuction.TaskElements.TaskCost;
import com.futuredyme.Algorithms.HungarianAuction.TaskElements.TaskRequest;
import com.futuredyme.Algorithms.HungarianAuction.WorkerElements.Worker;
import com.futuredyme.Algorithms.HungarianAuction.WorkerElements.WorkerGrouping;
import com.futuredyme.EducationScheduling.WorkSchemaNodeFactory.CycleWorkerGrouping;
import com.futuredyme.EducationScheduling.WorkSchemaNodeFactory.WorkProjectSeriesFactory;
import com.futuredyme.Entities.Party.Party;

import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;

public class PartySpecificCycleWorkerGrouping implements WorkerGrouping<WorkProjectSeriesFactory, CycleWorkerGrouping> {

    private final CycleWorkerGrouping cycleWorkerGrouping;
    private final Party party;
    private final ResourceTestWorkerPoolManager resourceTestWorkerPoolManager;
    private final Set<Worker<WorkProjectSeriesFactory, CycleWorkerGrouping>> workerSet;

    public PartySpecificCycleWorkerGrouping(CycleWorkerGrouping cycleWorkerGrouping, Party party, ResourceTestWorkerPoolManager resourceTestWorkerPoolManager) {
        this.cycleWorkerGrouping = cycleWorkerGrouping;
        this.party = party;
        this.resourceTestWorkerPoolManager = resourceTestWorkerPoolManager;
        List<PartySpecificCycleWorker> workers = cycleWorkerGrouping.getWorkers().stream().map(worker -> new PartySpecificCycleWorker(worker, party, resourceTestWorkerPoolManager)).toList();
        workerSet = new HashSet<>(workers);
    }

    public CycleWorkerGrouping getCycleWorkerGrouping() {
        return cycleWorkerGrouping;
    }

    public Party getParty() {
        return party;
    }

    @Override
    public Set<Worker<WorkProjectSeriesFactory, CycleWorkerGrouping>> getWorkers() {
        return Set.copyOf(workerSet);
    }

    @Override
    public int getSize() {
        return cycleWorkerGrouping.getSize();
    }

    @Override
    public int hashCode() {
        return Objects.hash(cycleWorkerGrouping, party);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof PartySpecificCycleWorkerGrouping that)) return false;
        return Objects.equals(cycleWorkerGrouping, that.cycleWorkerGrouping) && Objects.equals(party, that.party);
    }

    @Override
    public String toString() {
        return "PartySpecificCycleWorkerGrouping{" +
                "cycleWorkerGrouping=" + cycleWorkerGrouping +
                ", party=" + party +
                ", workerSet=" + workerSet.stream().map(Worker::toString).reduce(String::concat) +
                '}';
    }

    @Override
    public void setScarcityFactor(double scarcityFactor) {
        cycleWorkerGrouping.setScarcityFactor(scarcityFactor);
    }



    @Override
    public double getScarcityFactor() {
        return cycleWorkerGrouping.getScarcityFactor();
    }

    @Override
    public TaskCost calculateMaxWorkerCost(TaskRequest<WorkProjectSeriesFactory, CycleWorkerGrouping> taskRequest) {
        TaskCost taskCost = cycleWorkerGrouping.calculateMaxWorkerCost(taskRequest);
        applyVersatilityMultiplier(taskCost);
        return taskCost;
    }

    @Override
    public TaskCost calculateMinWorkerCost(TaskRequest<WorkProjectSeriesFactory, CycleWorkerGrouping> taskRequest) {
        TaskCost taskCost = cycleWorkerGrouping.calculateMinWorkerCost(taskRequest);
        applyVersatilityMultiplier(taskCost);
        return taskCost;
    }

    @Override
    public TaskCost calculateTotalCost(TaskRequest<WorkProjectSeriesFactory, CycleWorkerGrouping> taskRequest) {
        TaskCost taskCost = cycleWorkerGrouping.calculateTotalCost(taskRequest);
        applyVersatilityMultiplier(taskCost);
        return taskCost;
    }

    private void applyVersatilityMultiplier(TaskCost taskCost) {
        taskCost.modifyProduct(resourceTestWorkerPoolManager.getPartyVersatilityValue(this.party));
    }

    @Override
    public CycleWorkerGrouping unboxWorkerGrouping(TaskRequest<WorkProjectSeriesFactory, CycleWorkerGrouping> taskRequest) {
        return cycleWorkerGrouping.unboxWorkerGrouping(taskRequest);
    }

    @Override
    public boolean boxedWorkerGroupingIsEqual(CycleWorkerGrouping workerGroup) {
        return this.cycleWorkerGrouping.boxedWorkerGroupingIsEqual(workerGroup);
    }


}
