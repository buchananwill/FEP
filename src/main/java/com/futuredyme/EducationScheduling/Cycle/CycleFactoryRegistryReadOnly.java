package com.futuredyme.EducationScheduling.Cycle;

import com.futuredyme.EducationScheduling.Boxes.NoOverlapDomainBox;
import com.futuredyme.Entities.CarouselScheduling.CarouselOption;
import com.futuredyme.Entities.Scheduling.Series.Schema.WorkProjectSeriesSchema;
import com.futuredyme.Entities.Scheduling.Series.Project.WorkProjectSeries;
import com.futuredyme.Entities.ServiceCategory.WorkTaskTypeAttributes.KnowledgeDomain;
import com.futuredyme.Entities.ServiceCategory.WorkTaskTypeAttributes.KnowledgeLevel;

import java.util.List;
import java.util.Map;
import java.util.Set;

public interface CycleFactoryRegistryReadOnly {
    Map<CarouselOption, WorkProjectSeriesFactory> getCarouselOptionCycleFactoryMap();

    Set<WorkProjectSeriesFactory> getFactories();

    List<? extends WorkProjectSeriesFactory> getFactories(NoOverlapDomainBox box);

    Set<WorkProjectSeriesFactory> getFactories(KnowledgeDomain knowledgeDomain);

    List<WorkProjectSeries> getCyclesFromCarousel(KnowledgeLevel currentServiceProductGroup, Set<WorkProjectSeriesSchema> electives);
}
