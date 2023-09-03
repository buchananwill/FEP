package com.futuredyme.Data.Scheduling;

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
    private final Map<Duration, Set<Domain<TimetablePeriod>>> domainSizeTemplateMap = new HashMap<>();

    private final TimetableQuery timetableQuery;

    public TimetablePeriodDomainFactory(TimetableQuery timetableQuery) {
        this.timetableQuery = timetableQuery;
    }

    public Set<Domain<TimetablePeriod>> createDomains(Duration domainSize) {
        Set<Domain<TimetablePeriod>> domainTemplates = domainSizeTemplateMap.computeIfAbsent(domainSize, k -> this.createTemplates(domainSize));

        return new HashSet<>(domainTemplates);
    }

    private Domain<TimetablePeriod> cloneDomain(Domain<TimetablePeriod> timetablePeriodDomain) {
        Domain<TimetablePeriod> clonedDomain = new Domain<>(timetablePeriodDomain.unitsInThisDomain());
        timetablePeriodDomain.getAllSubDomains().forEach(clonedDomain::addSubDomain);
        return clonedDomain;
    }

    private Set<Domain<TimetablePeriod>> createTemplates(Duration domainSize) {
        Set<LessonTime> lessonsAllSizes = timetableQuery.getLessonsAllSizes();
        Set<TimetablePeriod> allPeriods = timetableQuery.getAllPeriods();
        Set<Domain<TimetablePeriod>> domains = DomainDivisionViaHourDurations.calculateDomains(timetableQuery, allPeriods, domainSize);

        domains.forEach(timetablePeriodDomain ->
            lessonsAllSizes.forEach(timetablePeriodDomain::addSubDomain)
        );

        return domains;
    }
}
