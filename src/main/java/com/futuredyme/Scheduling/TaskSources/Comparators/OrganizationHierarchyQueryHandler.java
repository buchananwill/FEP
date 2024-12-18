package com.futuredyme.Scheduling.TaskSources.Comparators;

import com.futuredyme.Dto.ScheduleBom.OrganizationWorkPlanDto;

public interface OrganizationHierarchyQueryHandler {
    int getTopologicalIndex(OrganizationWorkPlanDto owner1);

    int getNetworkSize(OrganizationWorkPlanDto organizationWorkPlanDto);
}
