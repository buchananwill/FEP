package com.futuredyme.EducationScheduling.Cycle.AllocationCostFunctions;

import com.futuredyme.EducationScheduling.Cycle.SubjectConcurrencySnapshot;
import com.futuredyme.EducationScheduling.Cycle.WorkProjectSeriesFactory;
import com.futuredyme.Entities.Scheduling.Series.Project.WorkProjectSeries;
import com.futuredyme.Entities.Time.CycleSubspanGroup;

import java.util.Set;

public class SelfOverlapCostFunction extends AllocationCostFunction{

    private final WorkProjectSeriesFactory workProjectSeriesFactory;
    private final SubjectConcurrencySnapshot registrySnapshot;

    public SelfOverlapCostFunction(WorkProjectSeriesFactory workProjectSeriesFactory, SubjectConcurrencySnapshot registrySnapshot) {
        this.workProjectSeriesFactory = workProjectSeriesFactory;
        this.registrySnapshot = registrySnapshot;
    }

    @Override
    public Double apply(CycleSubspanGroup cycleSubspanGroup) {
        Set<WorkProjectSeries> cycleOverlaps = registrySnapshot.getCycleOverlaps(workProjectSeriesFactory.getWorkProjectSeriesSchema().getKnowledgeDomain(), cycleSubspanGroup);
        if (!cycleOverlaps.isEmpty()) {
            /**/
        }
        if (workProjectSeriesFactory.checkForSelfOverlap(cycleOverlaps)) return Double.POSITIVE_INFINITY;
        else return 0.0;
    }
}
