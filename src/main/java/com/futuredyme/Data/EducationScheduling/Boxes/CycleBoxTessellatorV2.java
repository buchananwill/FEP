package com.futuredyme.Data.EducationScheduling.Boxes;

import com.futuredyme.Data.EducationScheduling.Cycle.Functions.CycleDomainFactory;
import com.futuredyme.Data.EducationScheduling.Cycle.Functions.CycleFactory;
import com.futuredyme.Data.EducationScheduling.Cycle.Functions.CycleWorkerGrouping;
import com.futuredyme.Data.Generic.Scheduling.Functions.TimetableQuery;
import com.futuredyme.Algorithms.HungarianAuction.WorkerElements.WorkerDomain;
import com.futuredyme.Data.Generic.Services.ProductTypeAttributes.KnowledgeDomain;
import com.futuredyme.Data.Tessellation.TessellationBoxSolverV2;

import java.time.Duration;
import java.time.temporal.ChronoUnit;
import java.util.HashSet;
import java.util.Set;

public class CycleBoxTessellatorV2 extends TessellationBoxSolverV2<CycleFactory, CycleWorkerGrouping> {

    private final KnowledgeDomain knowledgeDomain;

    private final TimetableQuery queryEngine;

    private final CycleDomainFactory domainFactory;

    private final Set<WorkerDomain<CycleFactory, CycleWorkerGrouping>> workerDomainSet;

    public CycleBoxTessellatorV2(KnowledgeDomain knowledgeDomain, TimetableQuery queryEngine) {
        this.knowledgeDomain = knowledgeDomain;
        this.queryEngine = queryEngine;
        domainFactory = new CycleDomainFactory(queryEngine);
        workerDomainSet = domainFactory.createDomains(Duration.of(12, ChronoUnit.HOURS));
    }

    @Override
    protected TessellationBox<CycleFactory, CycleWorkerGrouping> createBox() {
            MultiLayerCycleBox createdBox = new MultiLayerCycleBox(workerDomainSet);
            tessellationBoxSetMap.put(createdBox, new HashSet<>());
            return createdBox;

    }
}
