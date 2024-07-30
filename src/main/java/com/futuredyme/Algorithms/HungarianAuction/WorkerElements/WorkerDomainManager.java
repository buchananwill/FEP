package com.futuredyme.Algorithms.HungarianAuction.WorkerElements;

import com.futuredyme.Algorithms.HungarianAuction.TaskElements.DomainConstrainedTaskSource;
import com.futuredyme.Development.Annotations.SchedulingLogic;
import com.futuredyme.Scheduling.TaskSources.Artifacts.CycleWorkerGrouping;
import com.futuredyme.Scheduling.TaskSources.Factories.WorkProjectSeriesFactory;
import org.jetbrains.annotations.NotNull;

import java.util.Set;

public interface WorkerDomainManager<T extends DomainConstrainedTaskSource<T, W>, W extends WorkerGrouping<T, W>> {
    void update();

    @SchedulingLogic.SchedulingConstraint("One task per domain.")
    void removeDomainAvailability(@NotNull WorkerGrouping<T, W> acquiredWorkerGrouping);

    Set<WorkerDomain<T, W>> getUnusedDomains();

    void restoreDomainAvailability(@NotNull WorkerGrouping<WorkProjectSeriesFactory, CycleWorkerGrouping> recalledCycleSubspanGroup);

    void acquireDomains();

    boolean workerGroupingIsDomainFeasible(W workerGrouping);
}
