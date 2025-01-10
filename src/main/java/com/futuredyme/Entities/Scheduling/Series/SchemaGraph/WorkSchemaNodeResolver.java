package com.futuredyme.Entities.Scheduling.Series.SchemaGraph;

import com.futuredyme.Entities.Scheduling.Series.Schema.WorkSchema;
import com.futuredyme.Entities.Scheduling.Series.SchemaGraph.Carousel.CarouselOption;
import com.futuredyme.Scheduling.Cache.SchedulingContext;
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
    public List<WorkSchemaNodeTaskSource> resolve(BiFunction<WorkSchema, WorkSchemaNode, WorkSchemaNodeTaskSource> baseResolverFunction, SchedulingContext schedulingContext) {

        boolean useBundle = workSchemaNode.resolveAllowBundleRollup();
//        boolean allowBundleChildren = workSchemaNode.getResolutionMode() == WorkSchemaNodeTypes.OPEN ? allowBundleParent && allowBundleHere : allowBundleHere; // If this node has an OPEN mode, pass through the parent's restriction.

        boolean preferCarousel = workSchemaNode.isPreferCarousel();
        CarouselOption carouselOption = workSchemaNode.getCarouselOption();
        WorkSchema workSchema = workSchemaNode.getWorkSchema();

        /*
            LEAF RETURN PATHS:
        */
        // If CarouselOption is not null
        if (carouselOption != null) {
            double repeatedOptions = Math.ceil(carouselOption.getAssignedCarouselOrderItems().size() / carouselOption.getWorkSchema().getUserToProviderRatio());
            List<WorkSchemaNodeTaskSource> sources = new ArrayList<>();
            for (int i = 0; i < repeatedOptions; i++) {
                sources.add(
                        baseResolverFunction.apply(carouselOption.getWorkSchema(), workSchemaNode)
                );
            }
            return sources;
        }

        // If there is a workProjectSeriesSchema, return singleton list.
        if (workSchema != null) {
            return List.of(baseResolverFunction.apply(workSchemaNode.getWorkSchema(), workSchemaNode));
        }

        /*
             BRANCH RETURN PATHS:
        */

        // Otherwise, resolve children with propagated bundle permission.
        List<WorkSchemaNodeTaskSource> childTaskSourceList = resolveChildren(baseResolverFunction, schedulingContext);

        if (useBundle || childTaskSourceList.size() <= 1) {
            return childTaskSourceList;
        } else if (preferCarousel) {
            return List.of(new CarouselSchemaNodeFactory(new HashSet<>(childTaskSourceList), workSchemaNode.convertToDto(), schedulingContext));
        } else {
            return List.of(new SerialSchemaNodeFactory(childTaskSourceList, workSchemaNode.convertToDto(), schedulingContext));
        }

    }

    private List<WorkSchemaNodeTaskSource> resolveChildren(BiFunction<WorkSchema, WorkSchemaNode, WorkSchemaNodeTaskSource> resolverFunction, SchedulingContext schedulingContext) {
        return workSchemaNode.getClosureManager().getChildren(1).stream()
                .map(child -> child.resolve(resolverFunction, schedulingContext))
                .flatMap(List::stream)
                .toList();
    }

}
