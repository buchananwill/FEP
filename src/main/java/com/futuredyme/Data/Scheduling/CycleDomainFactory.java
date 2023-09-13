package com.futuredyme.Data.Scheduling;

import com.futuredyme.Data.EducationScheduling.Cycle.CycleFactory;
import com.futuredyme.Data.HungarianAuction.Elements.Worker;
import com.futuredyme.Data.HungarianAuction.Elements.WorkerDomain;


import java.time.Duration;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

/** Takes a duration, uses the division calculation already in place, and compiles the list of domains corresponding to this division.
 * Caches a template of this time domain size.
 * Future requests for this domain size retrieve the cached calculation and make a new domain instance from that.
 * */
public class CycleDomainFactory {
    private final Map<Duration, Set<WorkerDomain<CycleFactory>>> domainSizeTemplateMap = new HashMap<>();

    private final TimetableQuery timetableQuery;

    public CycleDomainFactory(TimetableQuery timetableQuery) {
        this.timetableQuery = timetableQuery;
    }

    public Set<WorkerDomain<CycleFactory>> createDomains(Duration domainSize) {
        Set<WorkerDomain<CycleFactory>> workerDomainTemplates = domainSizeTemplateMap.computeIfAbsent(domainSize, k -> this.createTemplates(domainSize));

        return new HashSet<>(workerDomainTemplates);
    }

    private WorkerDomain<CycleFactory> cloneDomain(WorkerDomain<CycleFactory> timetablePeriodWorkerDomain) {
        WorkerDomain<CycleFactory> clonedWorkerDomain = new WorkerDomain<>(timetablePeriodWorkerDomain.workersInThisDomain());
        timetablePeriodWorkerDomain.getAllSubDomains().forEach(clonedWorkerDomain::addSubDomain);
        return clonedWorkerDomain;
    }

    private Set<WorkerDomain<CycleFactory>> createTemplates(Duration domainSize) {
        Set<LessonTime> lessonsAllSizes = timetableQuery.getLessonsAllSizes();
        Set<TimetablePeriod> allPeriods = timetableQuery.getAllPeriods();
        Set<WorkerDomain<CycleFactory>> workerDomains = DomainDivisionViaHourDurations.calculateDomains(timetableQuery, allPeriods, domainSize);

        workerDomains.forEach(timetablePeriodDomain ->
            lessonsAllSizes.forEach(timetablePeriodDomain::addSubDomain)
        );

        return workerDomains;
    }
}
