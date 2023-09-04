package com.futuredyme.Data.EducationScheduling.Cycle.AllocationCostFunctions;

import com.futuredyme.Data.EducationScheduling.Cycle.CycleFactory;
import com.futuredyme.Data.Registry.RegistryReadQueries;
import com.futuredyme.Data.Scheduling.LessonTime;
import com.futuredyme.Data.Scheduling.TimetablePeriod;
import com.futuredyme.Data.EducationScheduling.Boxes.TessellationBox;

import java.util.List;

public class DomainDeficitCost extends AllocationCostFunction{

    private final RegistryReadQueries<CycleFactory> factoryRegistryReadQueries;

    private final CycleFactory functionOwner;

    // TODO - make this function work now!!
    public DomainDeficitCost(RegistryReadQueries<CycleFactory> factoryRegistryReadQueries, CycleFactory functionOwner) {
        this.functionOwner = functionOwner;
        this.factoryRegistryReadQueries = factoryRegistryReadQueries;
    }

    @Override
    public Double apply(LessonTime lessonTime) {
        TessellationBox<TimetablePeriod> boxConstrainingCycle = functionOwner.getBoxConstrainingCycle();
        boolean anyMatch = factoryRegistryReadQueries.getAllEntries().stream()
                .filter(cycleFactory -> cycleFactory.getBoxConstrainingCycle()!=null)
                .filter(cycleFactory -> !cycleFactory.equals(functionOwner))
                .filter(cycleFactory -> cycleFactory.getBoxConstrainingCycle().equals(boxConstrainingCycle))
                .anyMatch(cycleFactory -> cycleFactory.projectDomainSurplusWithout(lessonTime) < 0);
        if (anyMatch) {
            List<CycleFactory> cycleFactoryList = factoryRegistryReadQueries.getAllEntries().stream()
                    .filter(cycleFactory -> cycleFactory.getBoxConstrainingCycle() != null)
                    .filter(cycleFactory -> !cycleFactory.equals(functionOwner))
                    .filter(cycleFactory -> cycleFactory.getBoxConstrainingCycle().equals(boxConstrainingCycle))
                    .filter(cycleFactory -> cycleFactory.projectDomainSurplusWithout(lessonTime) < 0)
                    .toList();
            System.out.println("MATCH!");
        }
        return anyMatch ? Double.POSITIVE_INFINITY : 0D;
        }

    private Double oneDayOfPhase() {
        return null;
    }
}

