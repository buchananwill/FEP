package com.futuredyme.EducationScheduling.Cycle;

import com.futuredyme.EducationScheduling.Boxes.NoOverlapDomainBox;
import com.futuredyme.Entities.CarouselScheduling.Carousel;
import com.futuredyme.Entities.Scheduling.Series.Schema.WorkProjectSeriesSchema;
import org.jetbrains.annotations.NotNull;

import java.util.List;

public interface SchemaToFactoryConvertor {
    void convertNonCarouselSchemasToFactories(List<WorkProjectSeriesSchema> schemas, NoOverlapDomainBox box);

    void registerBoxWithTaskSources(NoOverlapDomainBox box, List<WorkSchemaNodeTaskSource> taskSourceList);

    @NotNull
    WorkProjectSeriesFactory convert(WorkProjectSeriesSchema workProjectSeriesSchema);

    void initCarouselFactories(@NotNull List<Carousel> carousels, NoOverlapDomainBox boxForCarousels);


}
