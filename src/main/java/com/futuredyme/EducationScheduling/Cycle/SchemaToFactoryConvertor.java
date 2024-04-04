package com.futuredyme.EducationScheduling.Cycle;

import com.futuredyme.EducationScheduling.Boxes.MultiLayerCycleBox;
import com.futuredyme.Entities.CarouselScheduling.Carousel;
import com.futuredyme.Entities.Scheduling.Series.Schema.WorkProjectSeriesSchema;
import org.jetbrains.annotations.NotNull;

import java.util.List;

public interface SchemaToFactoryConvertor {
    void convertNonCarouselSchemasToFactories(List<WorkProjectSeriesSchema> schemas, MultiLayerCycleBox box);

    void initCarouselFactories(@NotNull List<Carousel> carousels, MultiLayerCycleBox boxForCarousels);
}
