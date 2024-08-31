package com.futuredyme.ServiceLayers.V2.Interfaces;

import com.futuredyme.Dto.Interfaces.DtoWrapper;
import com.futuredyme.Dto.Interfaces.TypeDto;
import com.futuredyme.Entities.Interfaces.EntityWithType;
import com.futuredyme.Entities.Interfaces.SelfSerializing;
import com.futuredyme.Entities.Interfaces.TypeFor;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

public interface BatchWithTypeService<Entity extends SelfSerializing<Entity, Dto, IdClass> & EntityWithType<Entity, TypeForEntity, DtoForType>, Dto extends DtoWrapper<Entity, Dto, IdClass>, IdClass, TypeForEntity extends TypeFor<Entity, TypeForEntity, DtoForType>, DtoForType extends TypeDto<TypeForEntity, DtoForType>> extends BaseBatchService<Entity, Dto, IdClass> {
    @Transactional
    List<Dto> createSaveAndFlushEntitiesFromDtoList(List<Dto> entityDto);

    @Transactional
    List<Dto> updateEntitiesFromDtoListAndSave(List<Dto> dtos);

    List<Dto> getDtosWithType(DtoForType dtoForType);
}
