package com.futuredyme.Scheduling.TaskSources.Factories.Serial;

import com.futuredyme.Algorithms.HungarianAuction.WorkerElements.WorkerDomain;
import com.futuredyme.Algorithms.HungarianAuction.WorkerElements.WorkerDomainManager;
import com.futuredyme.Algorithms.HungarianAuction.WorkerElements.WorkerGrouping;
import com.futuredyme.Scheduling.TaskSources.Artifacts.CycleWorkerGrouping;
import com.futuredyme.Scheduling.TaskSources.Factories.WorkProjectSeriesFactory;
import com.futuredyme.Scheduling.TaskSources.Interfaces.WorkSchemaNodeTaskSource;
import org.jetbrains.annotations.NotNull;

import javax.swing.text.html.Option;
import java.util.HashSet;
import java.util.Optional;
import java.util.Set;

public class SerialDomainManager implements WorkerDomainManager<WorkProjectSeriesFactory, CycleWorkerGrouping> {

    private final SerialSchemaNodeFactory serialSchemaNodeFactory;

    public SerialDomainManager(SerialSchemaNodeFactory serialSchemaNodeFactory) {
        this.serialSchemaNodeFactory = serialSchemaNodeFactory;
    }

    @Override
    public void update() {
        serialSchemaNodeFactory.getWorkSchemaNodeTaskSources().forEach(WorkSchemaNodeTaskSource::update);
    }

    @Override
    public void removeDomainAvailability(@NotNull WorkerGrouping<WorkProjectSeriesFactory, CycleWorkerGrouping> acquiredWorkerGrouping) {
        /*
        * Doesn't have to do anything because allocation constraints are deferred to the children
        * */
    }
    @Override
    public void restoreDomainAvailability(@NotNull WorkerGrouping<WorkProjectSeriesFactory, CycleWorkerGrouping> recalledCycleSubspanGroup) {
        /*
         * Doesn't have to do anything because allocation constraints are deferred to the children
         * */
    }

    @Override
    public void acquireDomains() {
        /*
         * Doesn't have to do anything because allocation constraints are deferred to the children
         * */
    }
    @Override
    public Set<WorkerDomain<WorkProjectSeriesFactory, CycleWorkerGrouping>> getUnusedDomains() {
        return Optional.ofNullable(serialSchemaNodeFactory.getTaskSourceDeque().peekFirst()).map(WorkSchemaNodeTaskSource::getUnusedDomains).orElse(new HashSet<>());
    }



    @Override
    public boolean lessonTimeIsDomainFeasible(CycleWorkerGrouping workerGrouping) {
        /*
         * Returns true because allocation constraints are deferred to the children.
         * */
        return true;
    }
}
