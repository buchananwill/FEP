package com.futuredyme.Data.Domain.EducationScheduling.Boxes.BoxTools;

import com.futuredyme.Data.Domain.EducationScheduling.Boxes.MultiLayerCycleBox;
import com.futuredyme.Data.Domain.EducationScheduling.Boxes.SingleLayerCycleBox;
import com.futuredyme.Data.Domain.EducationScheduling.Cycle.CycleDomainFactory;
import com.futuredyme.Data.Domain.EducationScheduling.Functions.TimetableQuery;
import com.futuredyme.Data.Generic.Party.Organization;
import com.futuredyme.Data.Generic.Roles.UserRole;
import com.futuredyme.Data.Generic.Services.ProductTypeAttributes.KnowledgeLevel;

import java.time.Duration;
import java.time.temporal.ChronoUnit;
import java.util.*;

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
    public MultiLayerCycleBox assignBox(Organization organization) {
        MultiLayerCycleBox yearGroupBox = new MultiLayerCycleBox(domainFactory.createDomains(STANDARD_DOMAIN_SIZE));
        cycleBoxCache.addBox(yearGroupBox);
        return yearGroupBox;
    }
}
