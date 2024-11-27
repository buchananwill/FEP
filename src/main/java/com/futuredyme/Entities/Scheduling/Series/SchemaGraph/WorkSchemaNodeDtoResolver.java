package com.futuredyme.Entities.Scheduling.Series.SchemaGraph;

import com.futuredyme.Dto.Generic.Tertiary.WorkSchemaNodeDto;
import com.futuredyme.Entities.Scheduling.Series.Schema.WorkProjectSeriesSchema;
import com.futuredyme.Entities.Scheduling.Series.SchemaGraph.Carousel.CarouselOption;
import com.futuredyme.Scheduling.Cache.AllocationContext;
import com.futuredyme.Scheduling.TaskSources.Factories.Carousel.CarouselSchemaNodeFactory;
import com.futuredyme.Scheduling.TaskSources.Factories.Serial.SerialSchemaNodeFactory;
import com.futuredyme.Scheduling.TaskSources.Interfaces.WorkSchemaNodeTaskSource;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.function.BiFunction;
import java.util.function.Function;

public class WorkSchemaNodeDtoResolver implements WorkSchemaNodeDtoToTaskSourceResolver{

    private final WorkSchemaNodeDto workSchemaNode;

    public WorkSchemaNodeDtoResolver(WorkSchemaNodeDto workSchemaNode) {
        this.workSchemaNode = workSchemaNode;
    }


    @Override
    public List<WorkSchemaNodeTaskSource> resolve(Function<WorkSchemaNodeDto, WorkSchemaNodeTaskSource> baseResolverFunction, AllocationContext allocationContext, WorkSchemaNodeResolutionState currentPathState) {

        WorkSchemaNodeType baseType = workSchemaNode.getResolutionMode();

        currentPathState.transition()

        boolean useBundle = workSchemaNode.resolveAllowBundleRollup();
//        boolean allowBundleChildren = workSchemaNode.getResolutionMode() == WorkSchemaNodeTypes.OPEN ? allowBundleParent && allowBundleHere : allowBundleHere; // If this node has an OPEN mode, pass through the parent's restriction.

        boolean preferCarousel = workSchemaNode.isPreferCarousel();
        CarouselOption carouselOption = workSchemaNode.getCarouselOption();
        WorkProjectSeriesSchema workProjectSeriesSchema = workSchemaNode.getWorkProjectSeriesSchema();

        /*
            LEAF RETURN PATHS:
        */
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

        // If there is a workProjectSeriesSchema, return singleton list.
        if (workProjectSeriesSchema != null) {
            return List.of(baseResolverFunction.apply(workSchemaNode.getWorkProjectSeriesSchema(), workSchemaNode));
        }

        /*
             BRANCH RETURN PATHS:
        */

        // Otherwise, resolve children with propagated bundle permission.
        List<WorkSchemaNodeTaskSource> childTaskSourceList = resolveChildren(baseResolverFunction, allocationContext);

        if (useBundle || childTaskSourceList.size() <= 1) {
            return childTaskSourceList;
        } else if (preferCarousel) {
            return List.of(new CarouselSchemaNodeFactory(new HashSet<>(childTaskSourceList), workSchemaNode.convertToDto(), allocationContext));
        } else {
            return List.of(new SerialSchemaNodeFactory(childTaskSourceList, workSchemaNode.convertToDto(), allocationContext));
        }

    }

    private List<WorkSchemaNodeTaskSource> resolveChildren(BiFunction<WorkProjectSeriesSchema, WorkSchemaNode, WorkSchemaNodeTaskSource> resolverFunction, AllocationContext allocationContext) {
        return workSchemaNode.getClosureManager().getChildren(1).stream()
                .map(child -> child.resolve(resolverFunction, allocationContext))
                .flatMap(List::stream)
                .toList();
    }

}
