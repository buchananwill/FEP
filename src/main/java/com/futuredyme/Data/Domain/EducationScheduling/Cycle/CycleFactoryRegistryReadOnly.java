package com.futuredyme.Data.Domain.EducationScheduling.Cycle;

import com.futuredyme.Data.Generic.CarouselScheduling.CarouselOption;
import com.futuredyme.Data.Generic.Scheduling.Series.Schema.WorkProjectSeriesSchema;
import com.futuredyme.Data.Domain.EducationScheduling.Boxes.AbstractCycleBox;
import com.futuredyme.Data.Generic.Scheduling.Series.Project.WorkProjectSeries;
import com.futuredyme.Data.Generic.Services.WorkTaskTypeAttributes.KnowledgeDomain;
import com.futuredyme.Data.Generic.Services.WorkTaskTypeAttributes.KnowledgeLevel;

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
