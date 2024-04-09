package com.futuredyme.ServiceLayers.V2.Interfaces;

import com.futuredyme.Dto.Interfaces.DtoWrapper;
import com.futuredyme.Entities.Interfaces.SelfSerializing;
import jakarta.persistence.Id;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface BaseService<
        Entity extends SelfSerializing<Entity, Dto, IdClass>,
        Dto extends DtoWrapper<Entity, Dto, IdClass>,
        IdClass> {


    Dto getDtoById(IdClass id);

    Entity getEntityById(IdClass id);
    List<Dto> getEntitiesFromIdList(List<IdClass> idList);

    Dto createEntity(Dto entityDto);

    Dto putEntity(IdClass id, Dto dto);

    void deleteEntity(IdClass id);

    Page<Dto> getDtoPage(Pageable pageable);
    List<Dto> getDtoList();

}
