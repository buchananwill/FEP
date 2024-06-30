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
    public List<WorkSchemaNodeTaskSource> resolve(BiFunction<WorkProjectSeriesSchema, WorkSchemaNode, WorkSchemaNodeTaskSource> baseResolverFunction, boolean allowBundleParent) {

        Boolean allowBundleHereOrChildren = workSchemaNode.getAllowBundle();
        boolean allowBundleHere = allowBundleParent && allowBundleHereOrChildren;

        boolean preferCarousel = workSchemaNode.isPreferCarousel();
        CarouselGroup carouselGroup = workSchemaNode.getCarouselGroup();
        CarouselOption carouselOption = workSchemaNode.getCarouselOption();
        WorkProjectSeriesSchema workProjectSeriesSchema = workSchemaNode.getWorkProjectSeriesSchema();
        ClosureManager<WorkSchemaNode, WorkSchemaClosure> closureManager = workSchemaNode.getClosureManager();

        /*
            LEAF RETURN PATHS:
        */

        // If there is a workProjectSeriesSchema, return singleton list.
        if (workProjectSeriesSchema != null) {
            return List.of(baseResolverFunction.apply(workSchemaNode.getWorkProjectSeriesSchema(), workSchemaNode));
        }

        // If CarouselOption is not null
        if (carouselOption != null) {
            double repeatedOptions = Math.ceil(carouselOption.getAssignedCarouselOrderItems().size() / carouselOption.getWorkProjectSeriesSchema().getUserToProviderRatio());
            List<WorkSchemaNodeTaskSource> sources = new ArrayList<>();
            for (int i = 0; i < repeatedOptions; i++) {
                sources.add(
                        baseResolverFunction.apply(carouselOption.getWorkProjectSeriesSchema(), workSchemaNode)
                );
            }
            return sources;
        }

        /*
             BRANCH RETURN PATHS:
        */

        // Otherwise, resolve children with propagated bundle permission.
        List<WorkSchemaNodeTaskSource> childTaskSourceList = resolveChildren(baseResolverFunction, allowBundleHereOrChildren);

        if (allowBundleHere || childTaskSourceList.size() <= 1) {
            return childTaskSourceList;
        } else if (preferCarousel) {
            return List.of(new CarouselSchemaNodeFactory(new HashSet<>(childTaskSourceList), workSchemaNode));
        } else {
            return List.of(new SerialSchemaNodeFactory(childTaskSourceList, workSchemaNode));
        }

    }

    private List<WorkSchemaNodeTaskSource> resolveChildren(BiFunction<WorkProjectSeriesSchema, WorkSchemaNode, WorkSchemaNodeTaskSource> resolverFunction, boolean allowBundleParent) {
        return workSchemaNode.getClosureManager().getChildren(1).stream()
                .map(child -> child.resolve(resolverFunction, allowBundleParent))
                .flatMap(List::stream)
                .toList();
    }

}
