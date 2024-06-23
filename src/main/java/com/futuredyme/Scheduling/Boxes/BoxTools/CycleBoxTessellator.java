package com.futuredyme.Scheduling.Boxes.BoxTools;

import com.futuredyme.Scheduling.Boxes.NoOverlapDomainBox;
import com.futuredyme.Scheduling.Build.Boxes.CycleDomainFactory;
import com.futuredyme.Scheduling.WorkSchemaNodeFactory.WorkProjectSeriesFactory;
import com.futuredyme.Scheduling.WorkSchemaNodeFactory.CycleWorkerGrouping;
import com.futuredyme.Scheduling.Cache.TimetableQuery;
import com.futuredyme.Algorithms.HungarianAuction.WorkerElements.WorkerDomain;
import com.futuredyme.Algorithms.Tessellation.TessellationBoxSolver;

import java.time.Duration;
import java.time.temporal.ChronoUnit;
import java.util.HashSet;
import java.util.Set;

public class CycleBoxTessellator extends TessellationBoxSolver<WorkProjectSeriesFactory, CycleWorkerGrouping> {

    private final CycleDomainFactory domainFactory;

    private final Set<WorkerDomain<WorkProjectSeriesFactory, CycleWorkerGrouping>> workerDomainSet;

    public CycleBoxTessellator(TimetableQuery queryEngine) {
        domainFactory = new CycleDomainFactory(queryEngine);
        workerDomainSet = domainFactory.createDomains(Duration.of(12, ChronoUnit.HOURS));
    }

    @Override
    protected void createBox() {
            NoOverlapDomainBox createdBox = new NoOverlapDomainBox(workerDomainSet);
            tessellationBoxSetMap.put(createdBox, new HashSet<>());

    }
}
