package com.futuredyme.ServiceLayers.V2.Services;

import com.futuredyme.Dto.Interfaces.DtoWrapper;
import com.futuredyme.Dto.Interfaces.TypeDto;
import com.futuredyme.Entities.Interfaces.EntityWithType;
import com.futuredyme.Entities.Interfaces.PatchFromDto;
import com.futuredyme.Entities.Interfaces.SelfSerializing;
import com.futuredyme.Entities.Interfaces.TypeFor;
import com.futuredyme.ServiceLayers.Repositories.SpecificationUtils;
import com.futuredyme.ServiceLayers.V2.Interfaces.BaseWithTypeService;
import com.futuredyme.ServiceLayers.V2.Interfaces.TypeService;
import org.jetbrains.annotations.NotNull;
import org.springframework.data.jpa.domain.Specification;

import java.util.List;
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
            TypeForEntity typeFoundOrMade = getTypeService().getOrCreateEntity(dtoForType);
            return getCreateEntityWithTypeAndDtoFunction().apply(typeFoundOrMade, dto);
        };
    }

    @Override
    protected PatchFromDto<Entity, Dto> getPatchingFunction() {
        return ((entity, dto) -> {
            getPatchWithoutType().apply(entity, dto);
            DtoForType dtoForType = getTypeDtoFromDtoExtractor().apply(dto);
            Long id = entity.getType().getId();
            if (!id.equals(dtoForType.getId())) {
                TypeForEntity retrievedType = getTypeService().getOrCreateEntity(dtoForType);
                entity.setType(retrievedType);
            }
            return entity;
        });
    }


    @Override
    public List<Dto> getDtoListByTypeIdList(List<Long> id) {
        List<Entity> all = getEntitiesByTypeIdList(id);
        return all.stream().map(Entity::convertToDto).toList();
    }

    @NotNull
    private List<Entity> getEntitiesByTypeIdList(List<Long> id) {
        Specification<Entity> specificationIn = getSpecificationInTypeIdList(id);
        return getEntitiesWithSpecification(specificationIn);
    }

    @NotNull
    private Specification<Entity> getSpecificationInTypeIdList(List<Long> id) {
        return SpecificationUtils.createSpecificationIn(root -> root.get("type").get("id"), id);
    }
}
