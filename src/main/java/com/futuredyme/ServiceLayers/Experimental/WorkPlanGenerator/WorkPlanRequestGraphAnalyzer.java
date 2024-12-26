package com.futuredyme.ServiceLayers.Experimental.WorkPlanGenerator;


import com.futuredyme.Dto.WorkPlanRequest;
import com.futuredyme.ServiceLayers.Repositories.WorkProjectSeriesSchemaRepository;
import com.futuredyme.ServiceLayers.Repositories.WorkProjectSeriesSchemaUserToProviderRatio;
import org.springframework.stereotype.Component;

import java.util.Map;

@Component
public class WorkPlanRequestGraphAnalyzer {
    private final WorkProjectSeriesSchemaRepository workProjectSeriesSchemaRepository;

    public WorkPlanRequestGraphAnalyzer(WorkProjectSeriesSchemaRepository workProjectSeriesSchemaRepository) {
        this.workProjectSeriesSchemaRepository = workProjectSeriesSchemaRepository;
    }

    public RequestGraphRequirements analyze(
            WorkPlanRequest workPlanRequest,
            Map<Long, SynchronizedWorkPlanRequest> rootNodeIdToRequestMap) {

        int requiredLeafCount = calculateRequiredLeafCount(workPlanRequest);
        boolean hasMultipleSynchronizedRoots = rootNodeIdToRequestMap.size() > 1;
        boolean leafBundleRequiresParallelScaling = requiredLeafCount > 1;
        boolean hasSegmentedSynchronizedNodes = hasSegmentedSynchronizedNodes(rootNodeIdToRequestMap);

        WorkPlanGraphType graphType = determineGraphType(
                hasMultipleSynchronizedRoots,
                leafBundleRequiresParallelScaling,
                hasSegmentedSynchronizedNodes,
                rootNodeIdToRequestMap
        );

        boolean canUseExistingRoot = canUseExistingRoot(rootNodeIdToRequestMap);

        return new RequestGraphRequirements(graphType, canUseExistingRoot, requiredLeafCount);
    }

    private int calculateRequiredLeafCount(WorkPlanRequest workPlanRequest) {

        Float lowestRatio = workProjectSeriesSchemaRepository
                .findDistinctByIdInOrderByUserToProviderRatioAsc(workPlanRequest.independentWorkSchemas())
                .findFirst()
                .map(WorkProjectSeriesSchemaUserToProviderRatio::getUserToProviderRatio)
                .orElse(1F);

        return (int) Math.round(Math.ceil((float) workPlanRequest.numberOfUsers() / lowestRatio));
    }

    private boolean hasSegmentedSynchronizedNodes(
            Map<Long, SynchronizedWorkPlanRequest> rootNodeIdToRequestMap) {
        return rootNodeIdToRequestMap.values().stream()
                .anyMatch(request -> request.organizationRepeatCount() > 1);
    }

    private static WorkPlanGraphType determineGraphType(
            boolean hasMultipleSchemaRoots,
            boolean requiresParallelScaling,
            boolean hasSegmentedSynchronizedNodes, Map<Long, SynchronizedWorkPlanRequest> rootNodeIdToRequestMap) {

        // Single node conditions
        if (!hasMultipleSchemaRoots &&
                !requiresParallelScaling &&
                !hasSegmentedSynchronizedNodes) {
            return WorkPlanGraphType.SINGLE_NODE;
        }

        // Two generations conditions
        if (!hasSegmentedSynchronizedNodes &&
                rootNodeIdToRequestMap.size() == 1) {
            return WorkPlanGraphType.TWO_GENERATIONS;
        }

        // Three generations for all other cases
        return WorkPlanGraphType.THREE_GENERATIONS;
    }

    private static boolean canUseExistingRoot(
            Map<Long, SynchronizedWorkPlanRequest> rootNodeIdToRequestMap) {
        return rootNodeIdToRequestMap.values().stream()
                .anyMatch(request -> request.organizationRepeatCount() == 1);
    }
}