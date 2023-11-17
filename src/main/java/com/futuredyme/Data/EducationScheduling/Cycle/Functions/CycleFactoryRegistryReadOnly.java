package com.futuredyme.Data.EducationScheduling.Cycle.Functions;

import com.futuredyme.Data.Generic.ServiceScheduling.Schema.ServiceProductCycleSchema;
import com.futuredyme.Data.EducationScheduling.Boxes.AbstractCycleBox;
import com.futuredyme.Data.Generic.ServiceScheduling.ServiceProductCycle;
import com.futuredyme.Data.Generic.Services.ServiceCategory;

import java.util.List;
import java.util.Set;

public interface CycleFactoryRegistryReadOnly {
    Set<CycleFactory> getFactories();

    List<? extends CycleFactory> getFactories(AbstractCycleBox box);

    Set<CycleFactory> getFactories(ServiceCategory serviceCategory);

    List<ServiceProductCycle> getCyclesFromCarousel(ServiceCategory currentServiceProductGroup, Set<ServiceProductCycleSchema> electives);
}
