package com.futuredyme.Scheduling.Cache;




import com.futuredyme.Dto.CycleSubspanGroupIndexDto;
import com.futuredyme.EntityViews.time.CycleSubspanGroupViewDto;
import com.futuredyme.ServiceLayers.V2.ResourceFlowQueries.ResourceFlowQueryHandler;
import com.futuredyme.Scheduling.TaskSources.CostFunctions.ResourceType;
import lombok.Setter;
import org.jetbrains.annotations.NotNull;

import java.util.List;
import java.util.Map;

public class AllocationData implements AllocationContext {

    @Setter
    private SchedulingWorkProjectSeriesCache masterAllocationStateTracker;
    @Setter
    private TimetableQuery timetableQuery;

    private final Map<ResourceType, ResourceFlowQueryHandler> resourceFlowQueryHandlerMap;

    public AllocationData(SchedulingWorkProjectSeriesCache masterAllocationStateTracker, TimetableQuery timetableQuery, Map<ResourceType, ResourceFlowQueryHandler> resourceFlowQueryHandlerMap) {
        this.resourceFlowQueryHandlerMap = resourceFlowQueryHandlerMap;
        setMasterAllocationStateTracker(masterAllocationStateTracker);
        setTimetableQuery(timetableQuery);
    }

    @Override
    public TimetableQuery getTimetableQuery() {
        return timetableQuery;
    }

    @Override
    public ResourceFlowQueryHandler getResourceFlowQueryHandler(ResourceType resourceType) {
        return resourceFlowQueryHandlerMap.get(resourceType);
    }

    @Override
    public @NotNull Integer getAssetClassificationForWorkTaskTypeIndex(@NotNull Integer workTaskTypeIndex) {
        return masterAllocationStateTracker.getAssetClassificationIndex(workTaskTypeIndex);
    }

    @Override
    public @NotNull Integer getPartyClassificationForWorkTaskTypeIndex(@NotNull Integer workTaskTypeIndex) {
        return masterAllocationStateTracker.getPartyClassificationIndex(workTaskTypeIndex);
    }

    @Override
    public SchedulingWorkProjectSeriesCache getWorkProjectSeriesCache() {
        return masterAllocationStateTracker;
    }

    @Override
    public Long getCycleId() {
        return timetableQuery.getCycleId();
    }

    @Override
    public Map<Integer, List<CycleSubspanGroupIndexDto>> getCacheOfSmallerCycleSubspanGroups(Integer cycleSubspanGroupIndex) {
        return timetableQuery.getCacheOfSmallerCycleSubspanGroups(cycleSubspanGroupIndex);
    }

    @Override
    public CycleSubspanGroupViewDto getcycleSubspanGroupViewDto(CycleSubspanGroupIndexDto cycleSubspanGroupIndexDto) {
        return timetableQuery.getCycleSubspanGroupView(cycleSubspanGroupIndexDto);
    }

    @Override
    public CycleSubspanGroupIndexDto getCycleSubspanGroupIndexDto(Long cycleSubspanGroupId) {
        return timetableQuery.getCycleSubspanGroupIndexDto(cycleSubspanGroupId);
    }
}
