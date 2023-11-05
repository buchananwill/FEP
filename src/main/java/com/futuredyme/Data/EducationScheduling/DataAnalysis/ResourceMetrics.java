package com.futuredyme.Data.EducationScheduling.DataAnalysis;

import com.futuredyme.Data.Generic.Services.ServiceProductCategory;
import com.futuredyme.Data.EducationScheduling.Cycle.Functions.CycleFactory;
import com.futuredyme.Data.EducationScheduling.Cycle.Functions.CycleFactoryRegistryReadOnly;

public class ResourceMetrics {

    public static int countSubjectPeriodRequirements(CycleFactoryRegistryReadOnly cycleFactoryRegistryReadOnly, ServiceProductCategory subject) {
        return cycleFactoryRegistryReadOnly.getFactories(subject).stream().mapToInt(ResourceMetrics::calculateContactBandwidthNeeded).sum();
    }

    public static int calculateContactBandwidthNeeded(CycleFactory cycleFactory) {
        return cycleFactory.getTotalTaskBandwidth() * cycleFactory.getCourse().getSpanAllocationsPerCycle();
    }
}
