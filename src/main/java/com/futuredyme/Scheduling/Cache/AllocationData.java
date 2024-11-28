package com.futuredyme.Scheduling.Cache;




import com.futuredyme.Dto.CycleSubspanGroupIndexDto;
import com.futuredyme.Dto.Generic.Secondary.WorkProjectSeriesSchemaDto;
import com.futuredyme.Entities.Scheduling.Series.SchemaGraph.Carousel.CarouselOption;
import com.futuredyme.EntityViews.WorkSchemaNode.ParallelWpsNeededForCarouselOptionDto;
import com.futuredyme.EntityViews.WorkTaskTypeAreaIndexDto;
import com.futuredyme.EntityViews.time.CycleSubspanGroupViewDto;
import com.futuredyme.ServiceLayers.V2.ResourceFlowQueries.ResourceFlowQueryHandler;
import com.futuredyme.Scheduling.TaskSources.CostFunctions.ResourceType;
import lombok.Setter;
import org.jetbrains.annotations.NotNull;

import java.util.List;
import java.util.Map;
import java.util.Optional;

public class AllocationData implements AllocationContext {

    private final Map<ResourceType, ResourceFlowQueryHandler> resourceFlowQueryHandlerMap;
    private final Map<Long, ParallelWpsNeededForCarouselOptionDto> optionMap;
    private final Map<Long, WorkProjectSeriesSchemaDto> schemaDtoMap;
    @Setter
    private SchedulingWorkProjectSeriesCache masterAllocationStateTracker;
    @Setter
    private TimetableQuery timetableQuery;

    @Override
    public WorkProjectSeriesSchemaDto getWorkProjectSeriesSchemaDto(Long workProjectSeriesSchemaId) {
        return schemaDtoMap.get(workProjectSeriesSchemaId);
    }

    public AllocationData(SchedulingWorkProjectSeriesCache masterAllocationStateTracker, TimetableQuery timetableQuery, Map<ResourceType, ResourceFlowQueryHandler> resourceFlowQueryHandlerMap, Map<Long, ParallelWpsNeededForCarouselOptionDto> optionMap, Map<Long, WorkProjectSeriesSchemaDto> schemaDtoMap) {
        this.resourceFlowQueryHandlerMap = resourceFlowQueryHandlerMap;
        this.optionMap = optionMap;
        this.schemaDtoMap = schemaDtoMap;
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
    public Long getCycleId() {
        return timetableQuery.getCycleId();
    }

    @Override
    public CycleSubspanGroupIndexDto getCycleSubspanGroupIndexDto(Long cycleSubspanGroupId) {
        return timetableQuery.getCycleSubspanGroupIndexDto(cycleSubspanGroupId);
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
    public Integer getProviderRequirementCount(int workTaskTypeIndex) {
        return masterAllocationStateTracker.getWorkTaskTypeIndexDto(workTaskTypeIndex).providerRolesRequired().intValue();
    }

    @Override
    public WorkTaskTypeAreaIndexDto getWorkTaskTypeIndexFromId(Long id) {
        return masterAllocationStateTracker.getWorkTaskTypeIndexDto(id);
    }

    @Override
    public int getCarouselOptionCoursesNeeded(Long carouselOptionId) {
        return Optional.ofNullable(optionMap.get(carouselOptionId))
                .map(ParallelWpsNeededForCarouselOptionDto::coursesNeeded)
                .map(Math::ceil)
                .map(Double::longValue)
                .map(Long::intValue)
                .orElse(0);
    }

    @Override
    public SchedulingWorkProjectSeriesCache getWorkProjectSeriesCache() {
        return masterAllocationStateTracker;
    }
}
