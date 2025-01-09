package com.futuredyme.Scheduling.Cache;

import com.futuredyme.Dto.CycleSubspanGroupIndexDto;
import com.futuredyme.Dto.Generic.Secondary.WorkProjectSeriesSchemaDto;
import com.futuredyme.Dto.ScheduleBom.ScheduleBom;
import com.futuredyme.EntityViews.WorkTypeAreaRankDto;
import com.futuredyme.Scheduling.Build.Boxes.PartyBoxCache;
import com.futuredyme.ServiceLayers.V2.ResourceFlowQueries.ResourceFlowQueryHandler;
import com.futuredyme.Scheduling.TaskSources.CostFunctions.ResourceType;
import org.jetbrains.annotations.NotNull;

import java.util.List;
import java.util.Map;

public interface SchedulingFramework {

    TimetableQueryInterface getTimetableQuery();

    ResourceFlowQueryHandler getResourceFlowQueryHandler(ResourceType resourceType);

    @NotNull
    Integer getAssetClassificationZeroIndexForWorkTypeIndex(@NotNull Integer workTypeZeroIndex);

    @NotNull
    Integer getPartyClassificationZeroIndexForWorkTypeIndex(@NotNull Integer workTypeZeroIndex);

    CycleSubspanGroupIndexDto getCycleSubspanGroupIndexDto(Long cycleSubspanGroupId);

    Map<Integer, List<CycleSubspanGroupIndexDto>> getCacheOfSmallerCycleSubspanGroups(Integer cycleSubspanGroupZeroIndex);

    Integer getProviderRequirementCount(int workTypeZeroIndex);

    WorkTypeAreaRankDto getWorkTypeIndexFromId(Long id);

    int getCarouselOptionCoursesNeeded(Long carouselOptionId);

    WorkProjectSeriesSchemaDto getWorkProjectSeriesSchemaDto(Long workProjectSeriesSchemaId);

    ScheduleBom getScheduleBom();

    PartyBoxCache getPartyBoxCache();
}
