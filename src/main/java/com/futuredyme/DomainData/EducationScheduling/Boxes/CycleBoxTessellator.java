package com.futuredyme.DomainData.EducationScheduling.Boxes;

import com.futuredyme.DomainData.EducationScheduling.Cycle.CycleDomainFactory;
import com.futuredyme.DomainData.EducationScheduling.Cycle.CycleFactory;
import com.futuredyme.DomainData.EducationScheduling.Cycle.CycleWorkerGrouping;
import com.futuredyme.GenericData.Scheduling.Functions.TimetableQuery;
import com.futuredyme.Algorithms.HungarianAuction.WorkerElements.WorkerDomain;
import com.futuredyme.Algorithms.Tessellation.TessellationBoxSolver;

import java.time.Duration;
import java.time.temporal.ChronoUnit;
import java.util.HashSet;
import java.util.Set;

public class CycleBoxTessellator extends TessellationBoxSolver<CycleFactory, CycleWorkerGrouping> {

    private final CycleDomainFactory domainFactory;

    private final Set<WorkerDomain<CycleFactory, CycleWorkerGrouping>> workerDomainSet;

    public CycleBoxTessellator(TimetableQuery queryEngine) {
        domainFactory = new CycleDomainFactory(queryEngine);
        workerDomainSet = domainFactory.createDomains(Duration.of(12, ChronoUnit.HOURS));
    }

    @Override
    protected void createBox() {
            MultiLayerCycleBox createdBox = new MultiLayerCycleBox(workerDomainSet);
            tessellationBoxSetMap.put(createdBox, new HashSet<>());

    }
}
