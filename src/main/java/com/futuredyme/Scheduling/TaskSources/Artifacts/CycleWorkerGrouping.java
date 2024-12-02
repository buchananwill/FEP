package com.futuredyme.Scheduling.TaskSources.Artifacts;

import com.futuredyme.Algorithms.HungarianAuction.TaskElements.TaskCost;
import com.futuredyme.Algorithms.HungarianAuction.TaskElements.TaskRequest;
import com.futuredyme.Algorithms.HungarianAuction.TaskElements.TaskSource;
import com.futuredyme.Algorithms.HungarianAuction.WorkerElements.Worker;
import com.futuredyme.Algorithms.HungarianAuction.WorkerElements.WorkerGrouping;
import com.futuredyme.Dto.CycleSubspanGroupIndexDto;
import com.futuredyme.Scheduling.TaskSources.Factories.WorkProjectSeriesFactory;

import java.util.BitSet;
import java.util.HashSet;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

public class CycleWorkerGrouping implements WorkerGrouping<WorkProjectSeriesFactory, CycleWorkerGrouping> {

    // TODO Swap the CycleSubspanGroup for Long, i.e. CSG.id
    private final CycleSubspanGroupIndexDto cycleSubspanGroupIndexDto;
    private final Set<CycleWorker> workerSet;
    private final BitSet workerBitSet;
    private Double scarcityFactor = 1D;

    // TODO add field for the Set/Bitset of CycleWorkers.

    public CycleWorkerGrouping(CycleSubspanGroupIndexDto cycleSubspanGroupIndexDto) {
        this.cycleSubspanGroupIndexDto = cycleSubspanGroupIndexDto;
        Set<CycleWorker> set = new HashSet<>();
        int maxIndex = 0;
        for (Integer i : cycleSubspanGroupIndexDto.getCycleSubspanIndexIntSetZeroIndexed()) {
            CycleWorker cycleWorker = new CycleWorker(i);
            set.add(cycleWorker);
            maxIndex = Math.max(i, maxIndex);
        }
        workerSet = set;
        workerBitSet = new BitSet(maxIndex+1);
        set.forEach(cw -> workerBitSet.set(cw.getIndex()));
    }

    @Override
    public CycleWorkerGrouping unboxWorkerGrouping(TaskRequest<WorkProjectSeriesFactory, CycleWorkerGrouping> taskRequest) {
        return this;
    }

    @Override
    public Set<? extends Worker<WorkProjectSeriesFactory, CycleWorkerGrouping>> getWorkers() {
        return workerSet;
    }

    @Override
    public BitSet getWorkerBitSet() {
        return (BitSet) workerBitSet.clone();
    }

    @Override
    public int getSize() {
        return Math.toIntExact(cycleSubspanGroupIndexDto.size());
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

            double cost = taskSource.offerFee(this, taskRequest);
            return new TaskCost(cost);

    }

    @Override
    public TaskCost calculateMinWorkerCost(TaskRequest<WorkProjectSeriesFactory, CycleWorkerGrouping> taskRequest) {
        return null;
    }

    @Override
    public TaskCost calculateTotalCost(TaskRequest<WorkProjectSeriesFactory, CycleWorkerGrouping> taskRequest) {
        TaskSource<WorkProjectSeriesFactory, CycleWorkerGrouping> taskSource = taskRequest.getTaskSource();

        double fee = taskSource.offerFee(this, taskRequest);
        TaskCost taskCost = new TaskCost(fee);
        taskCost.modifyProduct(this.scarcityFactor);
        return taskCost;

    }

    @Override
    public int hashCode() {
        return Objects.hash(cycleSubspanGroupIndexDto);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof CycleWorkerGrouping that)) return false;
        return Objects.equals(cycleSubspanGroupIndexDto, that.getCycleSubspanGroupIndexDto());
    }

    public CycleSubspanGroupIndexDto getCycleSubspanGroupIndexDto() {
        return cycleSubspanGroupIndexDto;
    }

    @Override
    public boolean boxedWorkerGroupingIsEqual(CycleWorkerGrouping workerGroup) {
        return workerGroup.getCycleSubspanGroupIndexDto().equals(this.cycleSubspanGroupIndexDto);
    }
}
