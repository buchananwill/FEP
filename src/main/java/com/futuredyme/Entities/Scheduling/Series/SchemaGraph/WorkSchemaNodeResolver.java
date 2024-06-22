package com.futuredyme.Entities.Scheduling.Series.SchemaGraph;

import com.futuredyme.EducationScheduling.Carousel.CarouselSchemaNodeFactory;
import com.futuredyme.EducationScheduling.Cycle.WorkSchemaNodeTaskSource;
import com.futuredyme.EducationScheduling.Serial.SerialWorkProjectSeriesFactory;
import com.futuredyme.Entities.CarouselScheduling.Carousel;
import com.futuredyme.Entities.CarouselScheduling.CarouselGroup;
import com.futuredyme.Entities.CarouselScheduling.CarouselOption;
import com.futuredyme.Entities.Closures.ClosureManager;
import com.futuredyme.Entities.Scheduling.Series.Schema.WorkProjectSeriesSchema;
import com.futuredyme.Entities.Scheduling.Series.Schema.WorkSchemaList;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.function.Function;

public class WorkSchemaNodeResolver implements WorkSchemaNodeTaskSourceResolver{

    private final WorkSchemaNode workSchemaNode;

    public WorkSchemaNodeResolver(WorkSchemaNode workSchemaNode) {
        this.workSchemaNode = workSchemaNode;
    }


    @Override
    public List<WorkSchemaNodeTaskSource> resolve(Function<WorkProjectSeriesSchema, WorkSchemaNodeTaskSource> baseResolverFunction, boolean allowBundle) {
        Carousel carousel = workSchemaNode.getCarousel();
        CarouselGroup carouselGroup = workSchemaNode.getCarouselGroup();
        CarouselOption carouselOption = workSchemaNode.getCarouselOption();
        WorkProjectSeriesSchema workProjectSeriesSchema = workSchemaNode.getWorkProjectSeriesSchema();
        WorkSchemaList workSchemaList = workSchemaNode.getWorkSchemaList();
        ClosureManager<WorkSchemaNode, WorkSchemaClosure> closureManager = workSchemaNode.getClosureManager();

        // If there are no children
        if (closureManager.hasNoChildren()) {
            return (workProjectSeriesSchema != null) ?
                    List.of(baseResolverFunction.apply(workSchemaNode.getWorkProjectSeriesSchema())) :
                    new ArrayList<>();
        }

        // If bundling is allowed and carouselGroup is not null
        if (allowBundle && carouselGroup != null) {
            return closureManager.getChildren(1).stream()
                    .map(child -> child.resolve(baseResolverFunction, true))
                    .flatMap(List::stream)
                    .toList();
        }

        // If CarouselOption is only a base WorkProjectSeriesSchema
        if (carouselOption != null && carouselOption.getWorkProjectSeriesSchema() != null) return List.of(baseResolverFunction.apply(this.workSchemaNode.getWorkProjectSeriesSchema()));

        // Otherwise, resolve children without bundling
        List<WorkSchemaNodeTaskSource> childTaskSourceList = resolveChildrenWithoutBundling(baseResolverFunction);


        // Handle various cases of carousel, carouselGroup, and workSchemaList
        if (carousel != null) {
            return List.of(new CarouselSchemaNodeFactory(new HashSet<>(childTaskSourceList), carousel));
        }
        if (carouselGroup != null) {
            return List.of(new SerialWorkProjectSeriesFactory(childTaskSourceList, carouselGroup));
        }
        if (workSchemaList != null) {
            return List.of(new SerialWorkProjectSeriesFactory(childTaskSourceList, workSchemaList));
        }
        if (carouselOption != null) {
            return List.of(new CarouselSchemaNodeFactory(new HashSet<>(childTaskSourceList), null)); // TODO this technically works, but do we need a better way to handle returning something more complex from a CarouselOption
        }

        // Default case if none of the above conditions are met
        return new ArrayList<>();
    }

    private @NotNull List<WorkSchemaNodeTaskSource> resolveChildrenWithoutBundling(Function<WorkProjectSeriesSchema, WorkSchemaNodeTaskSource> resolverFunction) {
        return workSchemaNode.getClosureManager().getChildren(1).stream()
                .map(child -> child.resolve(resolverFunction, false))
                .flatMap(List::stream)
                .toList();
    }

}
