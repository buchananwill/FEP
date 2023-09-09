package com.futuredyme.Data.EducationScheduling.School;

import com.futuredyme.Data.HungarianAuction.Elements.WorkerGrouping;

import java.util.Set;

public interface RaisePriorityAllocation<C> {
    void priorityAllocation(Set<C> priorityConsumers, Set<WorkerGrouping<C>> specifiedResources, ResourceMonitor<C> requestSource);
}
