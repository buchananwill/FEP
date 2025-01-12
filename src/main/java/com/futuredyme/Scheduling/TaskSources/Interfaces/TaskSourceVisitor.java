package com.futuredyme.Scheduling.TaskSources.Interfaces;

import com.futuredyme.Scheduling.TaskSources.Factories.Carousel.CarouselSchemaNodeFactory;
import com.futuredyme.Scheduling.TaskSources.Factories.Serial.SerialSchemaNodeFactory;
import com.futuredyme.Scheduling.TaskSources.Factories.WorkProjectSeriesFactory;

import java.util.Collection;

public interface TaskSourceVisitor {

    void visitCarouselNode(CarouselSchemaNodeFactory carouselSchemaNodeFactory, Collection<WorkSchemaNodeTaskSource> childNodes);
    void visitSerialNode(SerialSchemaNodeFactory carouselSchemaNodeFactory, Collection<WorkSchemaNodeTaskSource> childNodes);
    void visitLeafNode(WorkProjectSeriesFactory workProjectSeriesFactory);

}
