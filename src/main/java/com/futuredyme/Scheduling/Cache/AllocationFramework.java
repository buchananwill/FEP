package com.futuredyme.Scheduling.Cache;

import com.futuredyme.Sandbox.ResourceFlowQueries.ResourceFlowQueryHandler;

public interface AllocationFramework {

    TimetableQuery getTimetableQuery();

    ResourceFlowQueryHandler getResourceFlowQueryHandler();
}
