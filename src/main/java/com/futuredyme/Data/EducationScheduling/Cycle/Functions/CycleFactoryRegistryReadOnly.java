package com.futuredyme.Data.EducationScheduling.Cycle.Functions;

import com.futuredyme.Data.Generic.ConceptualEntities.ServiceProductGroup;
import com.futuredyme.Data.Generic.ConceptualEntities.ServiceProductCategory;
import com.futuredyme.Data.EducationScheduling.Course.ServiceProductCycleSchema;
import com.futuredyme.Data.EducationScheduling.Boxes.AbstractCycleBox;
import com.futuredyme.Data.EducationScheduling.Cycle.Data.LessonCycle;

import java.util.List;
import java.util.Set;

public interface CycleFactoryRegistryReadOnly {
    Set<CycleFactory> getFactories();

    List<? extends CycleFactory> getFactories(AbstractCycleBox box);

    Set<CycleFactory> getFactories(ServiceProductCategory serviceProductCategory);

    List<LessonCycle> getCyclesFromCarousel(ServiceProductGroup currentServiceProductGroup, Set<ServiceProductCycleSchema> electives);
}
