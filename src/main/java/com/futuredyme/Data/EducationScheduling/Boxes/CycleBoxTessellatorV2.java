package com.futuredyme.Data.EducationScheduling.Boxes;

import com.futuredyme.Data.EducationScheduling.Cycle.Functions.CycleDomainFactory;
import com.futuredyme.Data.EducationScheduling.Cycle.Functions.CycleFactory;
import com.futuredyme.Data.Generic.Scheduling.Functions.TimetableQuery;
import com.futuredyme.Data.HungarianAuction.Elements.WorkerDomain;
import com.futuredyme.Data.Generic.ConceptualEntities.ServiceProductBasis;
import com.futuredyme.Data.Tessellation.TessellationBoxSolverV2;

import java.time.Duration;
import java.time.temporal.ChronoUnit;
import java.util.HashSet;
import java.util.Set;

public class CycleBoxTessellatorV2 extends TessellationBoxSolverV2<CycleFactory> {

    private final ServiceProductBasis serviceProductBasis;

    private final TimetableQuery queryEngine;

    private final CycleDomainFactory domainFactory;

    private final Set<WorkerDomain<CycleFactory>> workerDomainSet;

    public CycleBoxTessellatorV2(ServiceProductBasis serviceProductBasis, TimetableQuery queryEngine) {
        this.serviceProductBasis = serviceProductBasis;
        this.queryEngine = queryEngine;
        domainFactory = new CycleDomainFactory(queryEngine);
        workerDomainSet = domainFactory.createDomains(Duration.of(12, ChronoUnit.HOURS));
    }

    @Override
    protected TessellationBox<CycleFactory> createBox() {
            MultiLayerCycleBox createdBox = new MultiLayerCycleBox(workerDomainSet);
            tessellationBoxSetMap.put(createdBox, new HashSet<>());
            return createdBox;

    }
}
