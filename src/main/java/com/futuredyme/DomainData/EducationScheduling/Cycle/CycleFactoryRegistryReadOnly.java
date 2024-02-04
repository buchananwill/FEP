package com.futuredyme.DomainData.EducationScheduling.Cycle;

import com.futuredyme.Generic.Data.CarouselScheduling.CarouselOption;
import com.futuredyme.Generic.Data.ServiceScheduling.Schema.WorkProjectSeriesSchema;
import com.futuredyme.DomainData.EducationScheduling.Boxes.AbstractCycleBox;
import com.futuredyme.Generic.Data.ServiceScheduling.WorkProjectSeries;
import com.futuredyme.Generic.Data.Services.ProductTypeAttributes.KnowledgeDomain;
import com.futuredyme.Generic.Data.Services.ProductTypeAttributes.KnowledgeLevel;

import java.util.List;
import java.util.Map;
import java.util.Set;

public interface CycleFactoryRegistryReadOnly {
    Map<CarouselOption, CycleFactory> getCarouselOptionCycleFactoryMap();

    Set<CycleFactory> getFactories();

    List<? extends CycleFactory> getFactories(AbstractCycleBox box);

    Set<CycleFactory> getFactories(KnowledgeDomain knowledgeDomain);

    List<WorkProjectSeries> getCyclesFromCarousel(KnowledgeLevel currentServiceProductGroup, Set<WorkProjectSeriesSchema> electives);
}
