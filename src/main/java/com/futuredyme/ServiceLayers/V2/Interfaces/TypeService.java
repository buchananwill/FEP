package com.futuredyme.ServiceLayers.V2.Interfaces;

import com.futuredyme.Dto.Interfaces.TypeDto;
import com.futuredyme.Entities.Interfaces.EntityWithType;
import com.futuredyme.Entities.Interfaces.TypeFor;
import org.springframework.transaction.annotation.Transactional;

public interface TypeService<
        Entity extends EntityWithType<Entity, TypeForE, DtoForType>,
        TypeForE extends TypeFor<Entity, TypeForE, DtoForType>,
        DtoForType extends TypeDto<TypeForE, DtoForType>
        > extends BaseService<TypeForE, DtoForType, Long>
{
    @Transactional
    TypeForE getOrCreateEntity(DtoForType dto);


}
