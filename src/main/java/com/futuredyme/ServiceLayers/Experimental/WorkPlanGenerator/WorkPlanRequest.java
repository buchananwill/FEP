package com.futuredyme.ServiceLayers.Experimental.WorkPlanGenerator;

import java.util.List;

public record WorkPlanRequest(
        String planName,
        int numberOfUsers,
        List<Long> independentWorkSchemas,
        List<ParallelWorkPlanRequest> parallelWorkPlanRequests
) {
}
