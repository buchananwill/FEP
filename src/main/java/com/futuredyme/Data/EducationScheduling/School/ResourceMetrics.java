package com.futuredyme.Data.EducationScheduling.School;

import com.futuredyme.Data.Specific.Education.AcademicSubject;
import com.futuredyme.Data.EducationScheduling.Cycle.Functions.CycleFactory;
import com.futuredyme.Data.EducationScheduling.Cycle.Functions.CycleFactoryRegistryReadOnly;

public class ResourceMetrics {

    public static int countVenuePeriodRequirements(CycleFactoryRegistryReadOnly cycleFactoryRegistryReadOnly, AcademicSubject subject) {
        return cycleFactoryRegistryReadOnly.getFactories(subject).stream().mapToInt(ResourceMetrics::calculateVenuePeriodsNeeded).sum();
    }

    private static int calculateVenuePeriodsNeeded(CycleFactory cycleFactory) {
        return cycleFactory.getTaskBandwidth() * cycleFactory.getCourse().getSpanAllocationsPerCycle();
    }
}
