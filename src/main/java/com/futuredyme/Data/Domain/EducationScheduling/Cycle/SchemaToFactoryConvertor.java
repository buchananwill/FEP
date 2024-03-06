package com.futuredyme.Data.Domain.EducationScheduling.Cycle;

import com.futuredyme.Data.Domain.EducationScheduling.Boxes.MultiLayerCycleBox;
import com.futuredyme.Data.Generic.CarouselScheduling.Carousel;
import com.futuredyme.Data.Generic.Scheduling.Series.Schema.WorkProjectSeriesSchema;
import org.jetbrains.annotations.NotNull;

import java.util.List;

public interface SchemaToFactoryConvertor {
    void convertNonCarouselSchemasToFactories(List<WorkProjectSeriesSchema> schemas, MultiLayerCycleBox box);

    void initCarouselFactories(@NotNull List<Carousel> carousels, MultiLayerCycleBox boxForCarousels);
}
