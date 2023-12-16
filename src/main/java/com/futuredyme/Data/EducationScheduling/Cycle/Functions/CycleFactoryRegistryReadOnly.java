package com.futuredyme.Data.EducationScheduling.Cycle.Functions;

import com.futuredyme.Data.EducationScheduling.Carousel.CarouselOption;
import com.futuredyme.Data.Generic.ServiceScheduling.Schema.ServiceProductCycleSchema;
import com.futuredyme.Data.EducationScheduling.Boxes.AbstractCycleBox;
import com.futuredyme.Data.Generic.ServiceScheduling.ServiceProductCycle;
import com.futuredyme.Data.Generic.Services.ProductTypeAttributes.KnowledgeDomain;
import com.futuredyme.Data.Generic.Services.ProductTypeAttributes.KnowledgeLevel;

import java.util.List;
import java.util.Map;
import java.util.Set;

public interface CycleFactoryRegistryReadOnly {
    Map<CarouselOption, CycleFactory> getCarouselOptionCycleFactoryMap();

    Set<CycleFactory> getFactories();

    List<? extends CycleFactory> getFactories(AbstractCycleBox box);

    Set<CycleFactory> getFactories(KnowledgeDomain knowledgeDomain);

    List<ServiceProductCycle> getCyclesFromCarousel(KnowledgeLevel currentServiceProductGroup, Set<ServiceProductCycleSchema> electives);
}
