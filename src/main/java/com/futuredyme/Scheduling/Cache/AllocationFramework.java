package com.futuredyme.Scheduling.Cache;

import com.futuredyme.Dto.CycleSubspanGroupIndexDto;
import com.futuredyme.Dto.Generic.Secondary.WorkProjectSeriesSchemaDto;
import com.futuredyme.EntityViews.WorkTaskTypeAreaIndexDto;
import com.futuredyme.EntityViews.time.CycleSubspanGroupViewDto;
import com.futuredyme.ServiceLayers.V2.ResourceFlowQueries.ResourceFlowQueryHandler;
import com.futuredyme.Scheduling.TaskSources.CostFunctions.ResourceType;
import org.jetbrains.annotations.NotNull;

import java.util.List;
import java.util.Map;

public interface AllocationFramework {

    TimetableQuery getTimetableQuery();

    ResourceFlowQueryHandler getResourceFlowQueryHandler(ResourceType resourceType);

    @NotNull
    Integer getAssetClassificationForWorkTaskTypeIndex(@NotNull Integer workTaskTypeIndex);

    @NotNull
    Integer getPartyClassificationForWorkTaskTypeIndex(@NotNull Integer workTaskTypeIndex);

    Long getCycleId();


    CycleSubspanGroupIndexDto getCycleSubspanGroupIndexDto(Long cycleSubspanGroupId);

    Map<Integer, List<CycleSubspanGroupIndexDto>> getCacheOfSmallerCycleSubspanGroups(Integer cycleSubspanGroupIndex);

    CycleSubspanGroupViewDto getcycleSubspanGroupViewDto(CycleSubspanGroupIndexDto cycleSubspanGroupIndexDto);

    Integer getProviderRequirementCount(int workTaskTypeIndex);

    WorkTaskTypeAreaIndexDto getWorkTaskTypeIndexFromId(Long id);

    int getCarouselOptionCoursesNeeded(Long carouselOptionId);

    WorkProjectSeriesSchemaDto getWorkProjectSeriesSchemaDto(Long workProjectSeriesSchemaId);
}
