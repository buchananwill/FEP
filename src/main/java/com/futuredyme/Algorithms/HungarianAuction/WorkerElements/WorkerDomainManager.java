package com.futuredyme.Algorithms.HungarianAuction.WorkerElements;

import com.futuredyme.Algorithms.HungarianAuction.TaskElements.DomainConstrainedTaskSource;
import com.futuredyme.Development.Annotations.SchedulingLogic;
import com.futuredyme.EducationScheduling.WorkSchemaNodeFactory.CycleWorkerGrouping;
import com.futuredyme.EducationScheduling.WorkSchemaNodeFactory.WorkProjectSeriesFactory;
import org.jetbrains.annotations.NotNull;

import java.util.*;
import java.util.stream.Collectors;

public class WorkerDomainManager<T extends DomainConstrainedTaskSource<T, W>, W extends WorkerGrouping<T, W>> {

    private final Set<WorkerDomain<T, W>> unusedWorkerDomains = new HashSet<>();
    private final Map<WorkerGrouping<T, W>, Set<WorkerDomain<T, W>>> usedDomainMap = new HashMap<>();
    private final DomainConstrainedTaskSource<T,W> taskSource;

    public WorkerDomainManager(DomainConstrainedTaskSource<T, W> taskSource) {
        this.taskSource = taskSource;
    }

    public void update() {
        if (taskSource.isDomainConstrained()) {
            Set<WorkerDomain<T, W>> domainsWithAvailability = taskSource.getDomainsWithAvailability();
            unusedWorkerDomains.clear();
            unusedWorkerDomains.addAll(domainsWithAvailability);
            unusedWorkerDomains.removeAll(usedDomainMap.values().stream().flatMap(Set::stream).collect(Collectors.toSet()));
        }

    }

    @SchedulingLogic.SchedulingConstraint("One task per domain.")
    public void removeDomainAvailability(@NotNull WorkerGrouping<T, W> acquiredWorkerGrouping) {
        if (taskSource.isDomainConstrained()) {
            Set<WorkerDomain<T, W>> domainsUsed = taskSource.getDomains(acquiredWorkerGrouping);
            unusedWorkerDomains.removeAll(domainsUsed);
            usedDomainMap.put(acquiredWorkerGrouping, domainsUsed);
        }
    }

    public Set<WorkerDomain<T, W>> getUnusedDomains() {
        return Collections.unmodifiableSet(unusedWorkerDomains);
    }

    public void restoreDomainAvailability(@NotNull WorkerGrouping<WorkProjectSeriesFactory, CycleWorkerGrouping> recalledCycleSubspanGroup) {
        if (!taskSource.isDomainConstrained()) {
            return;
        }

        Set<WorkerDomain<T, W>> removedDomains = usedDomainMap.remove(recalledCycleSubspanGroup);
            if (removedDomains == null) return;
            unusedWorkerDomains.addAll(removedDomains);

    }

    public void acquireDomains() {
        if (taskSource.isDomainConstrained()) {
            Set<WorkerDomain<T, W>> workerDomains = taskSource.getDomainsWithAvailability();
        this.unusedWorkerDomains.addAll(workerDomains);

        }
    }

/**
 * Not sure if this method currently works after mangling it and moving it around...
 * */
    public boolean lessonTimeIsDomainFeasible(W workerGrouping) {
        if (!taskSource.isDomainConstrained()) return true;
//        return cycleSubSpanGroup.streamPeriods().allMatch(tP ->
//                unusedWorkerDomains.stream().anyMatch(domain -> domain.workersInThisDomain().stream().map().contains(new CycleWorker(tP)))
        return unusedWorkerDomains.stream().anyMatch(domain -> domain.getAllSubDomains().stream().anyMatch(wg -> wg.boxedWorkerGroupingIsEqual(workerGrouping)));

    }
}
