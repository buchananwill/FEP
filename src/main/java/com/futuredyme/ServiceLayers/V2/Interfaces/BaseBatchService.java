package com.futuredyme.ServiceLayers.V2.Interfaces;


import com.futuredyme.Dto.Interfaces.DtoWrapper;
import com.futuredyme.Entities.Interfaces.SelfSerializing;
import org.jetbrains.annotations.NotNull;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

public interface BaseBatchService<Entity extends SelfSerializing<Entity, Dto, IdClass>,
        Dto extends DtoWrapper<Entity, Dto, IdClass>,
        IdClass> {

    @Transactional
    List<Dto> createSaveAndFlushEntitiesFromDtoList(List<Dto> dtoList);

    @NotNull List<Entity> createAndSaveEntities(List<Dto> entityDto);

    @Transactional
    List<Dto> updateEntitiesFromDtoListAndSave(List<Dto> dtoList);

    @Transactional
    void deleteEntitiesFromIdList(List<IdClass> idList);


}
