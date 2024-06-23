package com.futuredyme.EducationScheduling.Build.Boxes;

import com.futuredyme.Algorithms.HungarianAuction.WorkerElements.WorkerDomain;
import com.futuredyme.EducationScheduling.Cache.TimetableQuery;
import com.futuredyme.EducationScheduling.WorkSchemaNodeFactory.CycleWorker;
import com.futuredyme.EducationScheduling.WorkSchemaNodeFactory.CycleWorkerGrouping;
import com.futuredyme.EducationScheduling.WorkSchemaNodeFactory.WorkProjectSeriesFactory;
import com.futuredyme.Entities.Time.CycleSubspanGroup;
import com.futuredyme.Entities.Time.CycleSubspan;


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
    private final Map<Duration, Set<WorkerDomain<WorkProjectSeriesFactory, CycleWorkerGrouping>>> domainSizeTemplateMap = new HashMap<>();

    private final TimetableQuery timetableQuery;

    public CycleDomainFactory(TimetableQuery timetableQuery) {
        this.timetableQuery = timetableQuery;
    }

    public Set<WorkerDomain<WorkProjectSeriesFactory, CycleWorkerGrouping>> createDomains(Duration domainSize) {
        Set<WorkerDomain<WorkProjectSeriesFactory, CycleWorkerGrouping>> workerDomainTemplates = domainSizeTemplateMap.computeIfAbsent(domainSize, k -> this.createTemplates(domainSize));

        return new HashSet<>(workerDomainTemplates);
    }

    private Set<WorkerDomain<WorkProjectSeriesFactory, CycleWorkerGrouping>> createTemplates(Duration domainSize) {
        Set<CycleSubspanGroup> groupsAllSizes = timetableQuery.getAllCycleSubspanGroups();
        Set<CycleWorkerGrouping> cycleWorkerGroupings = groupsAllSizes.stream().map(CycleWorkerGrouping::new).collect(Collectors.toSet());
        Set<CycleSubspan> allCycleSubspans = timetableQuery.getCycleSubspans();
        Set<CycleWorker> cycleWorkers = allCycleSubspans.stream().map(CycleWorker::new).collect(Collectors.toSet());
        Set<WorkerDomain<WorkProjectSeriesFactory, CycleWorkerGrouping>> workerDomains = DomainDivisionViaHourDurations.calculateDomains(timetableQuery, allCycleSubspans, domainSize);

        workerDomains.forEach(workerDomain ->
            groupsAllSizes.stream().map(CycleWorkerGrouping::new).forEach(workerDomain::addSubDomain)
        );

        return workerDomains;
    }
}
