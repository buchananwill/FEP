package com.futuredyme.Scheduling.TaskSources.Comparators;

import com.futuredyme.Algorithms.HungarianAuction.TaskElements.TaskBatch;
import com.futuredyme.Algorithms.HungarianAuction.TaskElements.TaskRequest;
import com.futuredyme.Dto.ScheduleBom.OrganizationWorkPlanDto;
import com.futuredyme.Scheduling.Build.TaskBatchQueue.BoxOwnerAwareTaskBatch;
import com.futuredyme.Scheduling.Cache.SchedulingContext;
import com.futuredyme.Scheduling.TaskSources.Artifacts.CycleWorkerGrouping;
import com.futuredyme.Scheduling.TaskSources.Factories.WorkProjectSeriesFactory;

import java.util.Collection;
import java.util.Comparator;
import java.util.List;

public class Factory {

    protected final SchedulingContext schedulingContext;
    private OrganizationHierarchyQueryHandler organizationHierarchyQueryHandler = null;

    public Factory(SchedulingContext schedulingContext) {

        this.schedulingContext = schedulingContext;
    }

    private OrganizationHierarchyQueryHandler getOrganizationHierarchyQueryHandler() {
        if (organizationHierarchyQueryHandler == null) {
            organizationHierarchyQueryHandler = new OrganizationHierarchyQueryHandlerImpl(schedulingContext.getScheduleBom().getWorkPlanData().getOrganizationDtoGraphDto());
        }
        return organizationHierarchyQueryHandler;
    }

    public Comparator<TaskBatch<WorkProjectSeriesFactory, CycleWorkerGrouping>> get(BatchComparator batchComparator) {
        return batchComparator.creator.apply(this);
    }

    public int getTopologicalIndex(OrganizationWorkPlanDto owner1) {
        return getOrganizationHierarchyQueryHandler().getTopologicalIndex(owner1);
    }

    public int getTotalBoxTaskCount(TaskBatch<WorkProjectSeriesFactory, CycleWorkerGrouping> taskBatch) {
        // TODO: implement this - via view or inspecting the task sources?
        return 0;
    }

    public List<Integer> getAggregatedIndexList(TaskBatch<WorkProjectSeriesFactory, CycleWorkerGrouping> batch1) {
        return batch1.getTasks().stream().map(this::getWorkTaskTypeIndexList).flatMap(Collection::stream).sorted(Integer::compareTo).toList();
    }

    private List<Integer> getWorkTaskTypeIndexList(TaskRequest<WorkProjectSeriesFactory, CycleWorkerGrouping> taskRequest) {
        return taskRequest.getTaskSource().getNodeLinks().stream().map(WorkProjectSeriesFactory::getWorkTaskTypeZeroIndex).toList();
    }

    public int getNumberOfDescendantsOfOwner(TaskBatch<WorkProjectSeriesFactory, CycleWorkerGrouping> batch) {

        // TODO: implement...
        return 0;
    }

    public int getNetworkSize(TaskBatch<WorkProjectSeriesFactory, CycleWorkerGrouping> taskBatch) {
        if (taskBatch instanceof BoxOwnerAwareTaskBatch ownedBatch) {
            return getOrganizationHierarchyQueryHandler().getNetworkSize(ownedBatch.getOrganizationWorkPlanDto());
        }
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
