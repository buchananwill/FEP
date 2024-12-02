package com.futuredyme.Entities.Scheduling.Series.SchemaGraph;

import com.futuredyme.Dto.Generic.Tertiary.WorkSchemaNodeDto;
import com.futuredyme.Dto.GenericNestedDto;
import com.futuredyme.Scheduling.Cache.AllocationContext;
import com.futuredyme.Scheduling.TaskSources.Factories.Carousel.CarouselSchemaNodeFactory;
import com.futuredyme.Scheduling.TaskSources.Factories.Serial.SerialSchemaNodeFactory;
import com.futuredyme.Scheduling.TaskSources.Interfaces.WorkSchemaNodeTaskSource;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.function.Function;

public class WorkSchemaNodeDtoResolver implements WorkSchemaNodeDtoToTaskSourceResolver{

    private final WorkSchemaNodeDto workSchemaNode;
    private final List<GenericNestedDto<WorkSchemaNodeDto>> children;

    public WorkSchemaNodeDtoResolver(GenericNestedDto<WorkSchemaNodeDto> workSchemaNode) {
        this.workSchemaNode = workSchemaNode.data();
        children = workSchemaNode.getChildren();
    }


    @Override
    public List<WorkSchemaNodeTaskSource> resolve(Function<WorkSchemaNodeDto, WorkSchemaNodeTaskSource> baseResolverFunction, AllocationContext allocationContext, WorkSchemaNodeResolutionState currentPathState) {

        WorkSchemaNodeType baseType = workSchemaNode.getResolutionMode();

        WorkSchemaNodeResolutionState nextState = currentPathState.determineNextState(baseType);


        Long carouselOptionId = workSchemaNode.getCarouselOptionId();
        Long workProjectSeriesSchemaId = workSchemaNode.getWorkProjectSeriesSchemaId();

        // TODO: merge the early returns with a condition that builds the child sources OR resolves this node as a leaf.
        /*
            LEAF RETURN PATHS:
        */
        // If CarouselOption is not null
        if (carouselOptionId != null) {
            int repeatedOptions = allocationContext.getCarouselOptionCoursesNeeded(carouselOptionId);
            List<WorkSchemaNodeTaskSource> sources = new ArrayList<>();
            for (int i = 0; i < repeatedOptions; i++) {
                sources.add(
                        baseResolverFunction.apply(workSchemaNode)
                );
            }
            return sources;
        }

        // If there is a workProjectSeriesSchema, return singleton list.
        if (workProjectSeriesSchemaId != null) {
            return List.of(baseResolverFunction.apply(workSchemaNode));
        }

        /*
             BRANCH RETURN PATHS:
        */
        // Otherwise, resolve children with propagated bundle permission.
        List<WorkSchemaNodeTaskSource> childTaskSourceList = resolveChildren(baseResolverFunction, allocationContext, nextState);

        switch (nextState.getNodeType()) {
            case OPEN -> {
                return childTaskSourceList;
            }
            case SERIAL -> {
                return List.of(new SerialSchemaNodeFactory(childTaskSourceList, workSchemaNode, allocationContext));
            }
            case CAROUSEL -> {
                return List.of(new CarouselSchemaNodeFactory(new HashSet<>(childTaskSourceList), workSchemaNode, allocationContext));
            }
        }
        throw new IllegalStateException(String.format("Unable to match type %s with resolution branch.", nextState.getNodeType()));

    }

    private List<WorkSchemaNodeTaskSource> resolveChildren(Function<WorkSchemaNodeDto, WorkSchemaNodeTaskSource> resolverFunction, AllocationContext allocationContext, WorkSchemaNodeResolutionState nextState) {
        return children.stream()
                .map(WorkSchemaNodeDtoResolver::new)
                .map(resolver -> resolver.resolve(resolverFunction, allocationContext, nextState))
                .flatMap(List::stream)
                .toList();
    }

}
