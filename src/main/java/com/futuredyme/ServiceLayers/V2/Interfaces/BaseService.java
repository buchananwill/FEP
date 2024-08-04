package com.futuredyme.ServiceLayers.V2.Interfaces;

import com.futuredyme.Dto.Interfaces.DtoWrapper;
import com.futuredyme.Entities.Interfaces.SelfSerializing;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

public interface BaseService<
        Entity extends SelfSerializing<Entity, Dto, IdClass>,
        Dto extends DtoWrapper<Entity, Dto, IdClass>,
        IdClass> {


    List<IdClass> getEntityIdList();

    Dto getDtoById(IdClass id);

    Entity getEntityById(IdClass id);
    List<Dto> getDtosFromIdList(List<IdClass> idList);

    @Transactional
    Dto createEntity(Dto entityDto);

    @Transactional
    Dto putEntity(IdClass id, Dto dto);

    @Transactional
    void deleteEntity(IdClass id);

    Page<Dto> getDtoPage(Pageable pageable);
    List<Dto> getDtoList();

    @Transactional
    Entity getOrCreateEntity(Dto dto);

    List<Dto> getDtosFromExampleList(List<Dto> exampleList);
}
