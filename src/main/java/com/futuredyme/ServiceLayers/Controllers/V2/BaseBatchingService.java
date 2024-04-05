package com.futuredyme.ServiceLayers.Controllers.V2;


import com.futuredyme.Dto.Interfaces.DtoWrapper;
import com.futuredyme.Entities.Interfaces.SelfSerializing;

import java.util.List;

public interface BaseBatchingService<Entity extends SelfSerializing<Entity, Dto, IdClass>,
        Dto extends DtoWrapper<Entity, Dto, IdClass>,
        IdClass> {

    List<Dto> createEntitiesFromDtoList(List<Dto> dtoList);
    List<Dto> updateEntitiesFromDtoList(List<Dto> dtoList);
    void deleteEntitiesFromIdList(List<IdClass> dtoList);

}
