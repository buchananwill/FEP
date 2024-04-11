package com.futuredyme.ServiceLayers.V2.Interfaces;


import com.futuredyme.Dto.Interfaces.DtoWrapper;
import com.futuredyme.Entities.Interfaces.SelfSerializing;

import java.util.List;

public interface BaseBatchService<Entity extends SelfSerializing<Entity, Dto, IdClass>,
        Dto extends DtoWrapper<Entity, Dto, IdClass>,
        IdClass> {

    List<Dto> createAndSaveEntitiesFromDtoList(List<Dto> dtoList);
    List<Dto> updateEntitiesFromDtoList(List<Dto> dtoList);
    void deleteEntitiesFromIdList(List<IdClass> dtoList);


}
