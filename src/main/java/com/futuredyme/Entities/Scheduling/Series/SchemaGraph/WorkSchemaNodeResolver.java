package com.futuredyme.Entities.Scheduling.Series.SchemaGraph;

import com.futuredyme.Entities.CarouselScheduling.Carousel;
import com.futuredyme.Entities.CarouselScheduling.CarouselGroup;
import com.futuredyme.Entities.CarouselScheduling.CarouselOption;
import com.futuredyme.Entities.Closures.ClosureManager;
import com.futuredyme.Entities.Scheduling.Series.Schema.WorkProjectSeriesSchema;
import com.futuredyme.Scheduling.TaskSources.Factories.Carousel.CarouselSchemaNodeFactory;
import com.futuredyme.Scheduling.TaskSources.Factories.Serial.SerialSchemaNodeFactory;
import com.futuredyme.Scheduling.TaskSources.Interfaces.WorkSchemaNodeTaskSource;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.function.BiFunction;

public class WorkSchemaNodeResolver implements WorkSchemaNodeTaskSourceResolver{

    private final WorkSchemaNode workSchemaNode;

    public WorkSchemaNodeResolver(WorkSchemaNode workSchemaNode) {
        this.workSchemaNode = workSchemaNode;
    }


    @Override
    public List<WorkSchemaNodeTaskSource> resolve(BiFunction<WorkProjectSeriesSchema, WorkSchemaNode, WorkSchemaNodeTaskSource> baseResolverFunction, boolean allowBundle) {
        Carousel carousel = workSchemaNode.getCarousel();
        CarouselGroup carouselGroup = workSchemaNode.getCarouselGroup();
        CarouselOption carouselOption = workSchemaNode.getCarouselOption();
        WorkProjectSeriesSchema workProjectSeriesSchema = workSchemaNode.getWorkProjectSeriesSchema();
        ClosureManager<WorkSchemaNode, WorkSchemaClosure> closureManager = workSchemaNode.getClosureManager();

        // If there are no children
        if (closureManager.hasNoChildren() && carouselOption == null) {
            return (workProjectSeriesSchema != null) ?
                    List.of(baseResolverFunction.apply(workSchemaNode.getWorkProjectSeriesSchema(), workSchemaNode)) :
                    new ArrayList<>();
        }

        // If bundling is allowed and carouselGroup is not null
        if (allowBundle && (carousel == null && carouselOption == null)) {
            return resolveChildren(baseResolverFunction, true);
        }


        // If CarouselOption is only a base WorkProjectSeriesSchema
        if (carouselOption != null && carouselOption.getWorkProjectSeriesSchema() != null) {
            double repeatedOptions = Math.ceil(carouselOption.getAssignedCarouselOrderItems().size() / carouselOption.getWorkProjectSeriesSchema().getUserToProviderRatio());
            List<WorkSchemaNodeTaskSource> sources = new ArrayList<>();
            for (int i = 0; i < repeatedOptions; i++) {
                sources.add(
                        baseResolverFunction.apply(carouselOption.getWorkProjectSeriesSchema(), workSchemaNode)
                );
            }
            return sources;
        };

        // Otherwise, resolve children without bundling
        List<WorkSchemaNodeTaskSource> childTaskSourceList = resolveChildren(baseResolverFunction, false);


        // Handle various cases of carousel, carouselGroup, and workSchemaList
        if (carousel != null) {
            return List.of(new CarouselSchemaNodeFactory(new HashSet<>(childTaskSourceList), carousel, workSchemaNode));
        }
        if (carouselOption != null) {
            return List.of(new CarouselSchemaNodeFactory(new HashSet<>(childTaskSourceList), null, workSchemaNode)); // TODO this technically works, but do we need a better way to handle returning something more complex from a CarouselOption
        }

        return List.of(new SerialSchemaNodeFactory(childTaskSourceList, workSchemaNode));


    }

    private List<WorkSchemaNodeTaskSource> resolveChildren(BiFunction<WorkProjectSeriesSchema, WorkSchemaNode, WorkSchemaNodeTaskSource> resolverFunction, boolean allowBundle) {
        return workSchemaNode.getClosureManager().getChildren(1).stream()
                .map(child -> child.resolve(resolverFunction, allowBundle))
                .flatMap(List::stream)
                .toList();
    }

}
