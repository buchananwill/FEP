package com.futuredyme.ServiceLayers.V2.Interfaces;

import com.futuredyme.Dto.Generic.Graph.GraphDto;
import com.futuredyme.Dto.Generic.Graph.GraphDtoPutRequestBody;
import com.futuredyme.Dto.Interfaces.DtoWrapper;
import com.futuredyme.Entities.Closures.Closure;
import com.futuredyme.Entities.Closures.ClosureNode;
import com.futuredyme.Entities.Interfaces.SelfSerializing;

public interface GraphService<Entity extends SelfSerializing<Entity, Dto, Long> & ClosureNode<Entity, EntityClosure>,
        Dto extends DtoWrapper<Entity, Dto, Long>,
        EntityClosure extends Closure<Entity, EntityClosure>> {
    GraphDto<Dto> getGraph();

    GraphDto<Dto> putGraphDto(GraphDtoPutRequestBody<Dto> graphDtoPutRequestBody);

    GraphDto<Dto> getGraphByRootId(Long id);
}
