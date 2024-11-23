package com.futuredyme.ServiceLayers.V3;

import com.futuredyme.Dto.Generic.Graph.GraphDto;
import com.futuredyme.Dto.Generic.Graph.GraphDtoPutRequestBody;
import com.futuredyme.Dto.GenericNestedDto;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public interface GraphProcessor {
    
    GraphDto<?> getGraph();

    GraphDto<?> putGraphDto(GraphDtoPutRequestBody<?> graphDtoPutRequestBody);

    GraphDto<?> postNestedEntityTree(GenericNestedDto<?> nestedDto);

    List<GraphDto<?>> postNestedEntityTreeList(List<GenericNestedDto<?>> nestedDto);

    List<?> getDtoListOfRootNodes();

    GraphDto<?> getGraphByRootId(Long id);


    GraphDto<?> getEntitiesWithDepthCondition(Long parentTypeId, @Nullable Integer depth, String depthOp);

    GraphDto<?> getGraph(List<Long> idList);
    
}
