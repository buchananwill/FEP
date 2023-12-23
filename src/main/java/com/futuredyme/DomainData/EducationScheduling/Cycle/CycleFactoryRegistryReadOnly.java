package com.futuredyme.DomainData.EducationScheduling.Cycle;

import com.futuredyme.DomainData.EducationScheduling.Carousel.CarouselOption;
import com.futuredyme.GenericData.Schema.ServiceProductCycleSchema;
import com.futuredyme.DomainData.EducationScheduling.Boxes.AbstractCycleBox;
import com.futuredyme.GenericData.ServiceScheduling.ServiceProductCycle;
import com.futuredyme.GenericData.Services.ProductTypeAttributes.KnowledgeDomain;
import com.futuredyme.GenericData.Services.ProductTypeAttributes.KnowledgeLevel;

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
