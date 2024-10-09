package com.futuredyme.Entities.Scheduling.Series.SchemaGraph.Carousel;

import com.futuredyme.Entities.Scheduling.Series.Schema.WorkProjectSeriesSchema;
import com.futuredyme.Entities.Scheduling.Series.SchemaGraph.WorkSchemaNode;
import com.futuredyme.ServiceLayers.Repositories.WorkSchemaNodeRepository;
import org.jetbrains.annotations.NotNull;

import java.util.UUID;
import java.util.function.Function;

public class Factory {

    public static Carousel create(Function<String, WorkSchemaNode> stringToNodeFunction, CarouselGroup carouselGroup, Integer carouselOrdinal) {
        WorkSchemaNode workSchemaNode = stringToNodeFunction.apply(WorkSchemaNode.generateCarouselName(carouselGroup, carouselOrdinal));
        attachToParent(carouselGroup.getWorkSchemaNode(), workSchemaNode);
        return carouselGroup.addCarousel(workSchemaNode);
    }

    private static void attachToParent(WorkSchemaNode parent, WorkSchemaNode workSchemaNode) {
        workSchemaNode.getClosureManager().attachToParent(parent);
    }

    public static CarouselGroup create(Function<String, WorkSchemaNode> stringToNodeFunction, String name) {
        WorkSchemaNode schemaNode = stringToNodeFunction.apply(name);
        return new CarouselGroup(schemaNode);
    }

    public static @NotNull WorkSchemaNode getWorkSchemaNode(WorkSchemaNodeRepository workSchemaNodeRepository, String name) {
        return workSchemaNodeRepository.saveAndFlush(new WorkSchemaNode(name));
    }

    public static CarouselOption create(Function<String, WorkSchemaNode> stringToNodeFunction, Carousel carousel, WorkProjectSeriesSchema workProjectSeriesSchema) {
        WorkSchemaNode workSchemaNode = stringToNodeFunction.apply(UUID.randomUUID().toString());
        attachToParent(carousel.getWorkSchemaNode(), workSchemaNode);
        CarouselOption carouselOption = carousel.addItem(workProjectSeriesSchema);
        carouselOption.setWorkSchemaNode(workSchemaNode);
        return carouselOption;
    }


}
