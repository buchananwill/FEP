package com.futuredyme.ServiceLayers.V2.Services;

import com.futuredyme.Dto.Interfaces.TypeDto;
import com.futuredyme.Entities.Interfaces.EntityWithType;
import com.futuredyme.Entities.Interfaces.PatchFromDto;
import com.futuredyme.Entities.Interfaces.TypeFor;
import com.futuredyme.ServiceLayers.V2.Interfaces.TypeService;

public abstract class AbstractTypeService<
        Entity extends EntityWithType<Entity, TypeForE, DtoForType>,
        TypeForE extends TypeFor<Entity, TypeForE, DtoForType>,
        DtoForType extends TypeDto<TypeForE, DtoForType>
        > extends AbstractBaseService<TypeForE, DtoForType, Long> implements TypeService<Entity, TypeForE, DtoForType> {


    @Override
    public TypeForE getOrCreateType(DtoForType dto) {
        return getRepository().findById(dto.getId()).orElse(getEntityCreationFunction().apply(dto));
    }


    /**
     * This is a default, minimalist implementation, which may need augmenting in more complex types.
     * */
    @Override
    PatchFromDto<TypeForE, DtoForType> getPatchingFunction() {
        return ((typeForE, dto) -> {
            typeForE.setName(dto.getName());
            return typeForE;
        });
    }
}
