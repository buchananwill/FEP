package com.futuredyme.Data.EducationScheduling.School;

import com.futuredyme.Data.EducationScheduling.Cycle.CycleFactory;
import com.futuredyme.Data.HungarianAuction.Elements.WorkerGrouping;

import java.util.Set;

public interface RaisePriorityAllocation<C> {
    void singleSoDokuAllocation(CycleFactory singletonFactory, WorkerGrouping<CycleFactory> singletonWorkerGrouping);

    void priorityAllocation(Set<C> priorityConsumers, Set<WorkerGrouping<C>> specifiedResources, ResourceMonitor<C> requestSource);
}
