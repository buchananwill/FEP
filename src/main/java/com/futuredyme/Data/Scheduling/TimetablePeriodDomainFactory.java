package com.futuredyme.Data.Scheduling;

import com.futuredyme.Data.EducationScheduling.Cycle.CycleFactory;
import com.futuredyme.Data.HungarianAuction.Elements.Worker;
import com.futuredyme.Data.Tessellation.Domain;
import com.futuredyme.Data.Tessellation.SubDomain;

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
public class TimetablePeriodDomainFactory {
    private final Map<Duration, Set<Domain<Worker<CycleFactory>>>> domainSizeTemplateMap = new HashMap<>();

    private final TimetableQuery timetableQuery;

    public TimetablePeriodDomainFactory(TimetableQuery timetableQuery) {
        this.timetableQuery = timetableQuery;
    }

    public Set<Domain<Worker<CycleFactory>>> createDomains(Duration domainSize) {
        Set<Domain<Worker<CycleFactory>>> domainTemplates = domainSizeTemplateMap.computeIfAbsent(domainSize, k -> this.createTemplates(domainSize));

        return new HashSet<>(domainTemplates);
    }

    private Domain<Worker<CycleFactory>> cloneDomain(Domain<Worker<CycleFactory>> timetablePeriodDomain) {
        Domain<Worker<CycleFactory>> clonedDomain = new Domain<>(timetablePeriodDomain.unitsInThisDomain());
        timetablePeriodDomain.getAllSubDomains().forEach(clonedDomain::addSubDomain);
        return clonedDomain;
    }

    private Set<Domain<Worker<CycleFactory>>> createTemplates(Duration domainSize) {
        Set<LessonTime> lessonsAllSizes = timetableQuery.getLessonsAllSizes();
        Set<TimetablePeriod> allPeriods = timetableQuery.getAllPeriods();
        Set<Domain<Worker<CycleFactory>>> domains = DomainDivisionViaHourDurations.calculateDomains(timetableQuery, allPeriods, domainSize);

        domains.forEach(timetablePeriodDomain ->
            lessonsAllSizes.forEach(timetablePeriodDomain::addSubDomain)
        );

        return domains;
    }
}
