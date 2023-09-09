package com.futuredyme.Data.EducationScheduling.Cycle.AllocationCostFunctions;

import com.futuredyme.Data.EducationScheduling.Cycle.CycleFactory;
import com.futuredyme.Data.EducationScheduling.Cycle.LessonCycle;
import com.futuredyme.Data.HungarianAuction.Elements.Worker;
import com.futuredyme.Data.Registry.RegistryReadQueries;
import com.futuredyme.Data.Scheduling.LessonTime;

import com.futuredyme.Data.EducationScheduling.Boxes.TessellationBox;
import com.futuredyme.Data.Tessellation.CanTessellate;

import java.util.List;
import java.util.Map;
import java.util.Set;

public class DomainDeficitCost extends AllocationCostFunction{

    private final Map<LessonCycle, CycleFactory> factoryRegistryReadQueries;

    private final CycleFactory functionOwner;

    // TODO - make this function work now!!
    public DomainDeficitCost(Map<LessonCycle, CycleFactory> cycleToFactoryMap, CycleFactory functionOwner) {
        this.functionOwner = functionOwner;
        this.factoryRegistryReadQueries = cycleToFactoryMap;
    }

    @Override
    public Double apply(LessonTime lessonTime) {
        TessellationBox<Worker<CycleFactory>> boxConstrainingCycle = functionOwner.getBoxConstrainingCycle();
        if (boxConstrainingCycle==null) return 0D;
        Set<CanTessellate<Worker<CycleFactory>>> contentsIncludingChildren = boxConstrainingCycle.getContentsIncludingChildren();
        boolean anyMatch = false;
        for (CanTessellate<Worker<CycleFactory>> canTessellate : contentsIncludingChildren) {
            if (canTessellate.isIncomplete()) {
                LessonCycle tessellate = (LessonCycle) canTessellate;
                CycleFactory cycleFactory = factoryRegistryReadQueries.get(tessellate);
                if (!cycleFactory.equals(functionOwner)) {
                    if (cycleFactory.projectDomainSurplusWithout(lessonTime) < 0) {
                        anyMatch = true;
                        break;
                    }
                }
            }
        }
        return anyMatch ? Double.POSITIVE_INFINITY : 0D;
        }

    private Double oneDayOfPhase() {
        return null;
    }
}

