package com.futuredyme.Dto;

import com.futuredyme.ServiceLayers.Experimental.WorkPlanGenerator.ParallelWorkPlanRequest;

import java.util.List;
import java.util.Map;


/**
 * @param repeatCountToParallelWorkPlanRequests Use of a map prevents ambiguity about the root node and
 *                                              forces compressing equal repeat counts into shared WorkSchemaNode graphs.
 */
public record WorkPlanRequest(
        String planName,
        String organizationTypeName,
        int numberOfUsers,
        List<Long> independentWorkSchemas,
        Map<Integer, ParallelWorkPlanRequest> repeatCountToParallelWorkPlanRequests
) {
}
