package com.futuredyme.ServiceLayers.V2.Services;

import com.futuredyme.Dto.Interfaces.DtoWrapper;
import com.futuredyme.Dto.Interfaces.TypeDto;
import com.futuredyme.Entities.Interfaces.EntityWithType;
import com.futuredyme.Entities.Interfaces.PatchFromDto;
import com.futuredyme.Entities.Interfaces.SelfSerializing;
import com.futuredyme.Entities.Interfaces.TypeFor;
import com.futuredyme.ServiceLayers.V2.Interfaces.BaseWithTypeService;
import com.futuredyme.ServiceLayers.V2.Interfaces.TypeService;

import java.util.function.BiFunction;
import java.util.function.Function;

public abstract class AbstractBaseWithTypeService<
        Entity extends SelfSerializing<Entity, Dto, IdClass> & EntityWithType<Entity, TypeForEntity, DtoForType>,
        Dto extends DtoWrapper<Entity, Dto, IdClass>,
        IdClass,
        TypeForEntity extends TypeFor<Entity, TypeForEntity, DtoForType>,
        DtoForType extends TypeDto<TypeForEntity, DtoForType>
        > extends AbstractBaseService<Entity, Dto, IdClass> implements BaseWithTypeService<Entity, Dto, IdClass, TypeForEntity, DtoForType> {

    protected abstract TypeService<Entity, TypeForEntity, DtoForType> getTypeService();

    protected abstract BiFunction<TypeForEntity, Dto, Entity> getCreateEntityWithTypeAndDtoFunction();

    protected abstract Function<Dto, DtoForType> getTypeDtoFromDtoExtractor();

    protected abstract PatchFromDto<Entity, Dto> getPatchWithoutType();

    @Override
    protected Function<Dto, Entity> getEntityCreationFunction() {
        Function<Dto, DtoForType> typeIdFromDtoExtractor = getTypeDtoFromDtoExtractor();
        return (dto) -> {
            DtoForType dtoForType = typeIdFromDtoExtractor.apply(dto);
            TypeForEntity typeFoundOrMade = getTypeService().getOrCreateType(dtoForType);
            return getCreateEntityWithTypeAndDtoFunction().apply(typeFoundOrMade, dto);
        };
    }

    @Override
    protected Function<Dto, Entity> getEntityCreateAndSaveFunction() {
        return getEntityCreationFunction().andThen(getRepository()::save);
    }
}
