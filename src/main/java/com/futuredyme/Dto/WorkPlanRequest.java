package com.futuredyme.Dto;

import com.futuredyme.ServiceLayers.Experimental.WorkPlanGenerator.SynchronizedWorkPlanRequest;

import java.util.List;


/**
 * @param synchronizedWorkPlanRequests Use of a map prevents ambiguity about the root node and
 *                                              forces compressing equal repeat counts into shared WorkSchemaNode graphs.
 */
public record WorkPlanRequest(
        String planName,
        String organizationTypeName,
        int numberOfUsers,
        List<Long> independentWorkSchemas,
        List<SynchronizedWorkPlanRequest> synchronizedWorkPlanRequests
) {
}
