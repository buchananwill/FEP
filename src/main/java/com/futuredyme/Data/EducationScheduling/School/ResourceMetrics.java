package com.futuredyme.Data.EducationScheduling.School;

import com.futuredyme.Data.Generic.ConceptualEntities.ServiceProductCategory;
import com.futuredyme.Data.EducationScheduling.Cycle.Functions.CycleFactory;
import com.futuredyme.Data.EducationScheduling.Cycle.Functions.CycleFactoryRegistryReadOnly;

public class ResourceMetrics {

    public static int countVenuePeriodRequirements(CycleFactoryRegistryReadOnly cycleFactoryRegistryReadOnly, ServiceProductCategory subject) {
        return cycleFactoryRegistryReadOnly.getFactories(subject).stream().mapToInt(ResourceMetrics::calculateVenuePeriodsNeeded).sum();
    }

    private static int calculateVenuePeriodsNeeded(CycleFactory cycleFactory) {
        return cycleFactory.getTaskBandwidth() * cycleFactory.getCourse().getSpanAllocationsPerCycle();
    }
}
