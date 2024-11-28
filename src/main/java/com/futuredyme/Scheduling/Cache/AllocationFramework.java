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
    Integer getAssetClassificationZeroIndexForWorkTaskTypeIndex(@NotNull Integer workTaskTypeZeroIndex);

    @NotNull
    Integer getPartyClassificationZeroIndexForWorkTaskTypeIndex(@NotNull Integer workTaskTypeZeroIndex);

    CycleSubspanGroupIndexDto getCycleSubspanGroupIndexDto(Long cycleSubspanGroupId);

    Map<Integer, List<CycleSubspanGroupIndexDto>> getCacheOfSmallerCycleSubspanGroups(Integer cycleSubspanGroupZeroIndex);

    CycleSubspanGroupViewDto getcycleSubspanGroupViewDto(CycleSubspanGroupIndexDto cycleSubspanGroupIndexDto);

    Integer getProviderRequirementCount(int workTaskTypeZeroIndex);

    WorkTaskTypeAreaIndexDto getWorkTaskTypeIndexFromId(Long id);

    int getCarouselOptionCoursesNeeded(Long carouselOptionId);

    WorkProjectSeriesSchemaDto getWorkProjectSeriesSchemaDto(Long workProjectSeriesSchemaId);
}
