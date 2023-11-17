package com.futuredyme.Data.EducationScheduling.Boxes;

import com.futuredyme.Data.EducationScheduling.Cycle.Functions.CycleDomainFactory;
import com.futuredyme.Data.EducationScheduling.Cycle.Functions.CycleFactory;
import com.futuredyme.Data.Generic.Scheduling.Functions.TimetableQuery;
import com.futuredyme.Data.HungarianAuction.Elements.WorkerDomain;
import com.futuredyme.Data.Generic.Services.ServiceCategory;
import com.futuredyme.Data.Tessellation.CanTessellate;
import com.futuredyme.Data.Tessellation.TessellationBoxSolverV1;

import java.time.Duration;
import java.time.temporal.ChronoUnit;
import java.util.Set;

public class CycleBoxTessellatorV1 extends TessellationBoxSolverV1<CycleFactory> {

    private final ServiceCategory serviceCategory;

    private final TimetableQuery queryEngine;

    private final CycleDomainFactory domainFactory;

    private final Set<WorkerDomain<CycleFactory>> workerDomainSet;

    public CycleBoxTessellatorV1(ServiceCategory serviceCategory, TimetableQuery queryEngine) {
        this.serviceCategory = serviceCategory;
        this.queryEngine = queryEngine;
        domainFactory = new CycleDomainFactory(queryEngine);
        workerDomainSet = domainFactory.createDomains(Duration.of(12, ChronoUnit.HOURS));
    }

    @Override
    protected void createBox(CanTessellate<CycleFactory> iCanTessellate) {
        MultiLayerCycleBox createdBox = new MultiLayerCycleBox(workerDomainSet);
        createdBox.add(iCanTessellate);
        tessellationBoxTreeSet.add(createdBox);
    }
}
