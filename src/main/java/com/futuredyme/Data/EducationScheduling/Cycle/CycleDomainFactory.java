package com.futuredyme.Data.EducationScheduling.Cycle;

import com.futuredyme.Data.EducationScheduling.Cycle.CycleFactory;
import com.futuredyme.Data.HungarianAuction.Elements.WorkerDomain;
import com.futuredyme.Data.Scheduling.Functions.DomainDivisionViaHourDurations;
import com.futuredyme.Data.Scheduling.Functions.TimetableQuery;
import com.futuredyme.Data.Scheduling.Models.CombinedCycleTimeSpan;
import com.futuredyme.Data.Scheduling.Models.CycleTimeSpan;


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

    private Set<WorkerDomain<CycleFactory>> createTemplates(Duration domainSize) {
        Set<CombinedCycleTimeSpan> lessonsAllSizes = timetableQuery.getLessonsAllSizes();
        Set<CycleTimeSpan> allPeriods = timetableQuery.getAllPeriods();
        Set<WorkerDomain<CycleFactory>> workerDomains = DomainDivisionViaHourDurations.calculateDomains(timetableQuery, allPeriods, domainSize);

        workerDomains.forEach(timetablePeriodDomain ->
            lessonsAllSizes.forEach(timetablePeriodDomain::addSubDomain)
        );

        return workerDomains;
    }
}
