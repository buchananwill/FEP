package com.futuredyme.EducationScheduling.Cycle.FactoryManagers;

import com.futuredyme.Algorithms.HungarianAuction.TaskElements.DomainConstrainedTaskSource;
import com.futuredyme.Algorithms.HungarianAuction.WorkerElements.WorkerDomain;
import com.futuredyme.Algorithms.HungarianAuction.WorkerElements.WorkerGrouping;
import com.futuredyme.Development.Annotations.SchedulingLogic;
import com.futuredyme.EducationScheduling.Cycle.CycleWorker;
import com.futuredyme.EducationScheduling.Cycle.CycleWorkerGrouping;
import com.futuredyme.EducationScheduling.Cycle.WorkProjectSeriesFactory;
import com.futuredyme.Entities.Time.CycleSubspanGroup;
import org.jetbrains.annotations.NotNull;

import java.util.*;
import java.util.stream.Collectors;

public class WorkerDomainManager<T extends DomainConstrainedTaskSource<T, W>, W extends WorkerGrouping<T, W>> {

    private final Set<WorkerDomain<T, W>> unusedWorkerDomains = new HashSet<>();
    private final Map<WorkerGrouping<T, W>, Set<WorkerDomain<T, W>>> usedDomainMap = new HashMap<>();
    private final T taskSource;

    public WorkerDomainManager(T taskSource) {
        this.taskSource = taskSource;
    }

    public void update() {
        if (taskSource.isDomainConstraint()) {

            Set<WorkerDomain<T, W>> domainsWithAvailability = taskSource.getDomainsWithAvailability();
        unusedWorkerDomains.clear();
        unusedWorkerDomains.addAll(domainsWithAvailability);
        unusedWorkerDomains.removeAll(usedDomainMap.values().stream().flatMap(Set::stream).collect(Collectors.toSet()));
        }

    }

    @SchedulingLogic.SchedulingConstraint("One lesson per domain.")
    public void removeDomainAvailability(@NotNull WorkerGrouping<T, W> acquiredWorkerGrouping) {
        if (taskSource.isDomainConstraint()) {
            Set<WorkerDomain<T, W>> domainsUsed = taskSource.getDomains(acquiredWorkerGrouping);
            unusedWorkerDomains.removeAll(domainsUsed);
            usedDomainMap.put(acquiredWorkerGrouping, domainsUsed);
        }
    }

    public Set<WorkerDomain<T, W>> getUnusedDomains() {
        return Collections.unmodifiableSet(unusedWorkerDomains);
    }

    public void restoreDomainAvailability(@NotNull WorkerGrouping<WorkProjectSeriesFactory, CycleWorkerGrouping> recalledCycleSubspanGroup) {
        if (!taskSource.isDomainConstraint()) {
            return;
        }

        Set<WorkerDomain<T, W>> removedDomains = usedDomainMap.remove(recalledCycleSubspanGroup);
            if (removedDomains == null) return;
            unusedWorkerDomains.addAll(removedDomains);

    }

    public void acquireDomains() {
        if (taskSource.isDomainConstraint()) {
            Set<WorkerDomain<T, W>> workerDomains = taskSource.getDomainsWithAvailability();
        this.unusedWorkerDomains.addAll(workerDomains);

        }
    }

/**
 * Not sure if this method currently works after mangling it and moving it around...
 * */
    public boolean lessonTimeIsDomainFeasible(W workerGrouping) {
        if (!taskSource.isDomainConstraint()) return true;
//        return cycleSubSpanGroup.streamPeriods().allMatch(tP ->
//                unusedWorkerDomains.stream().anyMatch(domain -> domain.workersInThisDomain().stream().map().contains(new CycleWorker(tP)))
        return unusedWorkerDomains.stream().anyMatch(domain -> domain.getAllSubDomains().stream().anyMatch(wg -> wg.boxedWorkerGroupingIsEqual(workerGrouping)));

    }
}
