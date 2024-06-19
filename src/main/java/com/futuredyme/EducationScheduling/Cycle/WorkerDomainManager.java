package com.futuredyme.EducationScheduling.Cycle;

import com.futuredyme.Algorithms.HungarianAuction.WorkerElements.WorkerDomain;
import com.futuredyme.Algorithms.HungarianAuction.WorkerElements.WorkerGrouping;
import com.futuredyme.Algorithms.Tessellation.TessellationBox;
import com.futuredyme.Development.Annotations.SchedulingLogic;
import org.jetbrains.annotations.NotNull;

import java.util.*;
import java.util.stream.Collectors;

public class WorkerDomainManager {

    private final Set<WorkerDomain<WorkProjectSeriesFactory, CycleWorkerGrouping>> unusedWorkerDomains = new HashSet<>();
    private final Map<WorkerGrouping<WorkProjectSeriesFactory, CycleWorkerGrouping>, Set<WorkerDomain<WorkProjectSeriesFactory, CycleWorkerGrouping>>> usedDomainMap = new HashMap<>();
    private final WorkProjectSeriesFactory workProjectSeriesFactory;

    public WorkerDomainManager(WorkProjectSeriesFactory workProjectSeriesFactory) {
        this.workProjectSeriesFactory = workProjectSeriesFactory;
    }

    public void update() {
        Set<WorkerDomain<WorkProjectSeriesFactory, CycleWorkerGrouping>> domainsWithAvailability = workProjectSeriesFactory.getBoxConstrainingCycle().getDomainsWithAvailability();
        unusedWorkerDomains.clear();
        unusedWorkerDomains.addAll(domainsWithAvailability);
        unusedWorkerDomains.removeAll(usedDomainMap.values().stream().flatMap(Set::stream).collect(Collectors.toSet()));

    }

    @SchedulingLogic.SchedulingConstraint("One lesson per domain.")
    public void removeDomainAvailability(@NotNull WorkerGrouping<WorkProjectSeriesFactory, CycleWorkerGrouping> acquiredWorkerGrouping) {
        if (workProjectSeriesFactory.getBoxConstrainingCycle() == null) {
            return;
        }
        if (workProjectSeriesFactory.isDomainConstraint()) {
            Set<WorkerDomain<WorkProjectSeriesFactory, CycleWorkerGrouping>> domainsUsed = workProjectSeriesFactory.getBoxConstrainingCycle().getDomains(acquiredWorkerGrouping);
            unusedWorkerDomains.removeAll(domainsUsed);
            usedDomainMap.put(acquiredWorkerGrouping, domainsUsed);
        }
    }

    public Set<WorkerDomain<WorkProjectSeriesFactory, CycleWorkerGrouping>> getUnusedDomains() {
        return Collections.unmodifiableSet(unusedWorkerDomains);
    }

    protected void restoreDomainAvailability(@NotNull WorkerGrouping<WorkProjectSeriesFactory, CycleWorkerGrouping> recalledCycleSubspanGroup) {
        if (workProjectSeriesFactory.getBoxConstrainingCycle() == null) {
            return;
        }
        if (workProjectSeriesFactory.isDomainConstraint()) {
            Set<WorkerDomain<WorkProjectSeriesFactory, CycleWorkerGrouping>> removedDomains = usedDomainMap.remove(recalledCycleSubspanGroup);
            if (removedDomains == null) return;
            unusedWorkerDomains.addAll(removedDomains);
        }
    }

    protected void acquireDomains() {
        TessellationBox<WorkProjectSeriesFactory, CycleWorkerGrouping> boxConstrainingCycle = workProjectSeriesFactory.getBoxConstrainingCycle();
        if (boxConstrainingCycle == null)
            throw new IllegalStateException("Attempting to acquire domains when the Factory does not have a constraining box.");
        Set<WorkerDomain<WorkProjectSeriesFactory, CycleWorkerGrouping>> workerDomains = boxConstrainingCycle
                .getDomainsWithAvailability();
        this.unusedWorkerDomains.addAll(workerDomains);
    }


}
