package com.futuredyme.EducationScheduling.Cycle;

import com.futuredyme.EducationScheduling.Boxes.NoOverlapCycleBox;
import com.futuredyme.Entities.CarouselScheduling.Carousel;
import com.futuredyme.Entities.Scheduling.Series.Schema.WorkProjectSeriesSchema;
import org.jetbrains.annotations.NotNull;

import java.util.List;

public interface SchemaToFactoryConvertor {
    void convertNonCarouselSchemasToFactories(List<WorkProjectSeriesSchema> schemas, NoOverlapCycleBox box);

    void initCarouselFactories(@NotNull List<Carousel> carousels, NoOverlapCycleBox boxForCarousels);
}
