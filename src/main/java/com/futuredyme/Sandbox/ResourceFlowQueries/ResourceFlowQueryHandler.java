package com.futuredyme.Sandbox.ResourceFlowQueries;

import com.futuredyme.Dto.ResourceFlowQueries.ResourceFlowQuery;
import com.futuredyme.Dto.ResourceFlowQueries.ResourceFlowResponse;
import org.jetbrains.annotations.NotNull;

public interface ResourceFlowQueryHandler {
    @NotNull
    ResourceFlowResponse getResourceFlowResponse(ResourceFlowQuery resourceFlowQuery);
}
