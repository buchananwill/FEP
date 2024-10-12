package com.futuredyme.Scheduling.Cache;

import com.futuredyme.Sandbox.ResourceFlowQueries.ResourceFlowQueryHandler;
import com.futuredyme.Scheduling.TaskSources.CostFunctions.ResourceType;

public interface AllocationFramework {

    TimetableQuery getTimetableQuery();

    ResourceFlowQueryHandler getResourceFlowQueryHandler(ResourceType resourceType);
}
