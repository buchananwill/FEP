package com.futuredyme.Data.EducationScheduling.Cycle.Functions;

import com.futuredyme.Data.HungarianAuction.WorkerElements.WorkerDomain;
import com.futuredyme.Data.Generic.Scheduling.Functions.DomainDivisionViaHourDurations;
import com.futuredyme.Data.Generic.Scheduling.Functions.TimetableQuery;
import com.futuredyme.Data.Generic.Scheduling.Models.CycleSubspanGroup;
import com.futuredyme.Data.Generic.Scheduling.Models.CycleSubspan;


import java.time.Duration;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

/** Takes a duration, uses the division calculation already in place, and compiles the list of domains corresponding to this division.
 * Caches a template of this time domain size.
 * Future requests for this domain size retrieve the cached calculation and make a new domain instance from that.
 * */
public class CycleDomainFactory {
    private final Map<Duration, Set<WorkerDomain<CycleFactory, CycleFactoryWorkerGrouping>>> domainSizeTemplateMap = new HashMap<>();

    private final TimetableQuery timetableQuery;

    public CycleDomainFactory(TimetableQuery timetableQuery) {
        this.timetableQuery = timetableQuery;
    }

    public Set<WorkerDomain<CycleFactory, CycleFactoryWorkerGrouping>> createDomains(Duration domainSize) {
        Set<WorkerDomain<CycleFactory, CycleFactoryWorkerGrouping>> workerDomainTemplates = domainSizeTemplateMap.computeIfAbsent(domainSize, k -> this.createTemplates(domainSize));

        return new HashSet<>(workerDomainTemplates);
    }

    private Set<WorkerDomain<CycleFactory, CycleFactoryWorkerGrouping>> createTemplates(Duration domainSize) {
        Set<CycleSubspanGroup> lessonsAllSizes = timetableQuery.getAllCycleSubspanGroups();
        Set<CycleFactoryWorkerGrouping> cycleFactoryWorkerGroupings = lessonsAllSizes.stream().map(CycleFactoryWorkerGrouping::new).collect(Collectors.toSet());
        Set<CycleSubspan> allPeriods = timetableQuery.getAllPeriods();
        Set<CycleFactoryWorker> cycleFactoryWorkers = allPeriods.stream().map(CycleFactoryWorker::new).collect(Collectors.toSet());
        Set<WorkerDomain<CycleFactory, CycleFactoryWorkerGrouping>> workerDomains = DomainDivisionViaHourDurations.calculateDomains(timetableQuery, allPeriods, domainSize);

        workerDomains.forEach(workerDomain ->
            lessonsAllSizes.stream().map(CycleFactoryWorkerGrouping::new).forEach(workerDomain::addSubDomain)
        );

        return workerDomains;
    }
}
