package com.futuredyme.EducationScheduling.Boxes.BoxTools;

import com.futuredyme.EducationScheduling.Boxes.NoOverlapDomainBox;
import com.futuredyme.EducationScheduling.Build.Boxes.CycleDomainFactory;
import com.futuredyme.EducationScheduling.WorkSchemaNodeFactory.WorkProjectSeriesFactory;
import com.futuredyme.EducationScheduling.WorkSchemaNodeFactory.CycleWorkerGrouping;
import com.futuredyme.EducationScheduling.Cache.TimetableQuery;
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
