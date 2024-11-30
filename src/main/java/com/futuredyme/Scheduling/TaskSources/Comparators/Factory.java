package com.futuredyme.Scheduling.TaskSources.Comparators;

import com.futuredyme.Algorithms.HungarianAuction.TaskElements.TaskBatch;
import com.futuredyme.Algorithms.HungarianAuction.TaskElements.TaskRequest;
import com.futuredyme.Dto.ScheduleBom.OrganizationWorkPlanDto;
import com.futuredyme.Dto.ScheduleBom.ScheduleBom;
import com.futuredyme.Scheduling.Boxes.NoOverlapDomainBox;
import com.futuredyme.Scheduling.Build.Boxes.PartyBoxCache;
import com.futuredyme.Scheduling.TaskSources.Artifacts.CycleWorkerGrouping;
import com.futuredyme.Scheduling.TaskSources.Factories.WorkProjectSeriesFactory;

import java.util.Collection;
import java.util.Comparator;
import java.util.List;
import java.util.Map;

public class Factory {
    protected final ScheduleBom scheduleBom;
    protected final PartyBoxCache partyBoxCache;
    protected final Map<TaskBatch<WorkProjectSeriesFactory, CycleWorkerGrouping>, NoOverlapDomainBox> taskBatchBoxMap;

    public Factory(ScheduleBom scheduleBom, PartyBoxCache partyBoxCache, Map<TaskBatch<WorkProjectSeriesFactory, CycleWorkerGrouping>, NoOverlapDomainBox> taskbatchBoxMap) {
        this.scheduleBom = scheduleBom;
        this.partyBoxCache = partyBoxCache;
        this.taskBatchBoxMap = taskbatchBoxMap;
    }

    public Comparator<TaskBatch<WorkProjectSeriesFactory, CycleWorkerGrouping>> get(BatchComparator batchComparator) {
        return batchComparator.creator.apply(this);
    }

    protected OrganizationWorkPlanDto getOwner(TaskBatch<WorkProjectSeriesFactory, CycleWorkerGrouping> taskBatch) {
        return partyBoxCache.getOwner(this.taskBatchBoxMap.get(taskBatch));
    }

    public int getRelativeGeneration(OrganizationWorkPlanDto owner1, OrganizationWorkPlanDto owner2) {
        // TODO: Implement this with JGraphT.
        return scheduleBom.getWorkPlanData().getRelativeGeneration(owner1, owner2);
    }

    public int getTotalBoxTaskCount(TaskBatch<WorkProjectSeriesFactory, CycleWorkerGrouping> taskBatch) {
        // TODO: implement this - via view or inspecting the task sources?
        return 0;
    }

    public List<Integer> getWorkTaskTypeIndexList(TaskRequest<WorkProjectSeriesFactory, CycleWorkerGrouping> taskRequest) {
        // TODO: implement...
        return List.of(0);
    }

    public List<Integer> getAggregatedIndexList(TaskBatch<WorkProjectSeriesFactory, CycleWorkerGrouping> batch1) {
        return batch1.getTasks().stream().map(this::getWorkTaskTypeIndexList).flatMap(Collection::stream).sorted(Integer::compareTo).toList();
    }

    public int getNumberOfDescendantsOfOwner(TaskBatch<WorkProjectSeriesFactory, CycleWorkerGrouping> batch) {
        // TODO: implement...
        return 0;
    }
    /*
    *     private Comparator<OrganizationWorkPlanDto> getComparingTotalAllocationAsc(Long cycleId) {
        Map<Long, OrganizationLeafTotalAllocationFeasibility> allocationFeasibilityMap = organizationLeafTotalAllocationFeasibilityRepository.findById_CycleId(cycleId).stream().collect(Collectors.toMap(feasibility -> feasibility.getId().getOrganizationId(), f -> f));

        return Comparator.comparing(organization ->
                Optional.ofNullable(allocationFeasibilityMap.get(organization.getId()))
                .map(OrganizationLeafTotalAllocationFeasibility::getResidualCycleSubspanCount)
                .orElse(Integer.MAX_VALUE));
    }
    * */
}
