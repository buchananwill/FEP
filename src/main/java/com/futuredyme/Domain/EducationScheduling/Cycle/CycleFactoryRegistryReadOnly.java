package com.futuredyme.Domain.EducationScheduling.Cycle;

import com.futuredyme.Generic.CarouselScheduling.CarouselOption;
import com.futuredyme.Generic.ServiceScheduling.Schema.ServiceProductSeriesSchema;
import com.futuredyme.Domain.EducationScheduling.Boxes.AbstractCycleBox;
import com.futuredyme.Generic.ServiceScheduling.ServiceProductSeries;
import com.futuredyme.Generic.Services.ProductTypeAttributes.KnowledgeDomain;
import com.futuredyme.Generic.Services.ProductTypeAttributes.KnowledgeLevel;

import java.util.List;
import java.util.Map;
import java.util.Set;

public interface CycleFactoryRegistryReadOnly {
    Map<CarouselOption, CycleFactory> getCarouselOptionCycleFactoryMap();

    Set<CycleFactory> getFactories();

    List<? extends CycleFactory> getFactories(AbstractCycleBox box);

    Set<CycleFactory> getFactories(KnowledgeDomain knowledgeDomain);

    List<ServiceProductSeries> getCyclesFromCarousel(KnowledgeLevel currentServiceProductGroup, Set<ServiceProductSeriesSchema> electives);
}
