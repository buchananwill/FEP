package com.futuredyme.ServiceLayers.V2.ResourceFlowQueries;

import com.futuredyme.Dto.ResourceFlowQueries.ResourceFlowQueryInterface;
import com.futuredyme.Dto.ResourceFlowQueries.ResourceFlowQueryMapRecord;
import com.futuredyme.Dto.ResourceFlowQueries.ResourceFlowResponse;
import org.jetbrains.annotations.NotNull;

public interface ResourceFlowQueryHandler {
    @NotNull
    ResourceFlowResponse getResourceFlowResponse(ResourceFlowQueryInterface resourceFlowQuery);

    int getCacheSize();
}
