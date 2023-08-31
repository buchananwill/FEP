package com.futuredyme.Data.EducationScheduling.Cycle.AllocationCostFunctions;

import com.futuredyme.Data.EducationScheduling.Cycle.CycleFactory;
import com.futuredyme.Data.EducationScheduling.Cycle.FactoryRegistry;
import com.futuredyme.Data.Scheduling.LessonTime;

public class DomainDeficitCost extends AllocationCostFunction{

    private final FactoryRegistry factoryRegistry;

    public DomainDeficitCost(FactoryRegistry factoryRegistry) {
        this.factoryRegistry = factoryRegistry;
    }

    @Override
    public Double apply(LessonTime lessonTime) {

            return 0D;
        }

    private Double oneDayOfPhase() {
        return null;
    }
}

