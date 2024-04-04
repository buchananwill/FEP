package com.futuredyme.ServiceLayers.Controllers.V2;

import com.futuredyme.Dto.Interfaces.DtoWrapper;
import com.futuredyme.Entities.Interfaces.SelfSerializing;

import java.util.List;

public interface BaseService<
        Entity extends SelfSerializing<Entity, Dto, IdClass>,
        Dto extends DtoWrapper<Entity, Dto, IdClass>,
        IdClass> {
    Dto getDtoById(IdClass id);

    Dto createEntity(DtoWrapper<Entity, Dto, IdClass> entityDto);

    Dto updateEntity(IdClass id, Dto dto);

    void deleteEntity(IdClass id);

    List<Dto> getDtoList();
}
