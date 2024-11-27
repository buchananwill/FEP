package com.futuredyme.Scheduling.Cache;

import com.futuredyme.EntityViews.time.CycleSubspanGroupViewDto;
import com.futuredyme.ServiceLayers.V2.ResourceFlowQueries.ResourceFlowQueryHandler;
import com.futuredyme.Scheduling.TaskSources.CostFunctions.ResourceType;
import org.jetbrains.annotations.NotNull;

public interface AllocationFramework {

    TimetableQuery getTimetableQuery();

    ResourceFlowQueryHandler getResourceFlowQueryHandler(ResourceType resourceType);

    @NotNull
    Integer getAssetClassificationForWorkTaskTypeIndex(@NotNull Integer workTaskTypeIndex);

    @NotNull
    Integer getPartyClassificationForWorkTaskTypeIndex(@NotNull Integer workTaskTypeIndex);

    Long getCycleId();


}
