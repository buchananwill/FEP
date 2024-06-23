package com.futuredyme.EducationScheduling.Boxes.BoxTools;

import com.futuredyme.EducationScheduling.Boxes.NoOverlapDomainBox;
import com.futuredyme.EducationScheduling.Build.Boxes.CycleDomainFactory;
import com.futuredyme.EducationScheduling.Cache.TimetableQuery;
import com.futuredyme.Entities.Party.Organization.Organization;

import java.time.Duration;
import java.time.temporal.ChronoUnit;

public class OrgToCycleBoxAssigner implements OrganizationToBoxAssigner{

    public static final Duration STANDARD_DOMAIN_SIZE = Duration.of(12, ChronoUnit.HOURS);
    private final CycleDomainFactory domainFactory;
    private final CycleBoxCache cycleBoxCache;

    public OrgToCycleBoxAssigner(TimetableQuery timetableQuery, CycleBoxCache cycleBoxCache) {
        domainFactory = new CycleDomainFactory(timetableQuery);
        this.cycleBoxCache = cycleBoxCache;
    }

    public CycleBoxSource getCycleBoxSource() {
        return this.cycleBoxCache;
    }

    @Override
    public NoOverlapDomainBox assignBox(Organization organization) {
        NoOverlapDomainBox yearGroupBox = new NoOverlapDomainBox(domainFactory.createDomains(STANDARD_DOMAIN_SIZE));
        cycleBoxCache.addBox(yearGroupBox);
        return yearGroupBox;
    }
}
