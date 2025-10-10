package com.futuredyme.ServiceLayers.V2.Interfaces;

import com.futuredyme.Dto.Generic.Graph.GraphDto;
import com.futuredyme.Dto.Generic.Graph.GraphDtoPutRequestBody;
import com.futuredyme.Dto.GenericNestedDto;
import com.futuredyme.Dto.Interfaces.DtoWrapper;
import com.futuredyme.Entities.Interfaces.Identifiable;
import com.futuredyme.Entities.Interfaces.SelfSerializing;
import org.jetbrains.annotations.Nullable;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

public interface GraphService<
        Dto extends Identifiable<?>
        > {
    @Transactional(readOnly = true)
    GraphDto<Dto> getGraph();

    @Transactional
    GraphDto<Dto> putGraphDto(GraphDtoPutRequestBody<Dto> graphDtoPutRequestBody);

    @Transactional
    GraphDto<Dto> postNestedEntityTree(GenericNestedDto<Dto> nestedDto);

    List<GenericNestedDto<Dto>> getNestedEntityTreeList();

    List<GenericNestedDto<Dto>> getNestedEntityTreeList(List<Long> idList);

    @Transactional
    List<GraphDto<Dto>> postNestedEntityTreeList(List<GenericNestedDto<Dto>> nestedDto);

    List<Dto> getDtoListOfRootNodes();

    @Transactional(readOnly = true)
    GraphDto<Dto> getGraphByRootId(Long id);


    @Transactional(readOnly = true)
    GraphDto<Dto> getEntitiesWithDepthCondition(Long parentTypeId, @Nullable Integer depth, String depthOp);

    @Transactional(readOnly = true)
    GraphDto<Dto> getGraph(List<Long> idList);

    /**
     * return id of root of new subtree
     * */
    @Transactional(readOnly = false)
    Long cloneSubTree(Long rootId);

}
