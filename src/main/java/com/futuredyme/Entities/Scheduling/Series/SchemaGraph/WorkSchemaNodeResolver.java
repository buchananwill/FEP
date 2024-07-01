package com.futuredyme.Entities.Scheduling.Series.SchemaGraph;

import com.futuredyme.Entities.CarouselScheduling.CarouselOption;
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

        Boolean allowBundleHere = workSchemaNode.getAllowBundle();
        boolean useBundle = allowBundleParent && allowBundleHere;
        boolean allowBundleChildren = workSchemaNode.getResolutionMode() == WorkSchemaNodeTypes.OPEN ? allowBundleParent && allowBundleHere : allowBundleHere; // If this node has an OPEN mode, pass through the parent's restriction.

        boolean preferCarousel = workSchemaNode.isPreferCarousel();
        CarouselOption carouselOption = workSchemaNode.getCarouselOption();
        WorkProjectSeriesSchema workProjectSeriesSchema = workSchemaNode.getWorkProjectSeriesSchema();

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
        List<WorkSchemaNodeTaskSource> childTaskSourceList = resolveChildren(baseResolverFunction, allowBundleChildren);

        if (useBundle || childTaskSourceList.size() <= 1) {
            return childTaskSourceList;
        } else if (preferCarousel) {
            return List.of(new CarouselSchemaNodeFactory(new HashSet<>(childTaskSourceList), workSchemaNode));
        } else {
            return List.of(new SerialSchemaNodeFactory(childTaskSourceList, workSchemaNode));
        }

    }

    private List<WorkSchemaNodeTaskSource> resolveChildren(BiFunction<WorkProjectSeriesSchema, WorkSchemaNode, WorkSchemaNodeTaskSource> resolverFunction, boolean allowBundleChildren) {
        return workSchemaNode.getClosureManager().getChildren(1).stream()
                .map(child -> child.resolve(resolverFunction, allowBundleChildren))
                .flatMap(List::stream)
                .toList();
    }

}
