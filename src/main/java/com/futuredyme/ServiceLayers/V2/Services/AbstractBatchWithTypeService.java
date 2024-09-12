package com.futuredyme.ServiceLayers.V2.Services;

import com.futuredyme.Dto.Interfaces.DtoWrapper;
import com.futuredyme.Dto.Interfaces.TypeDto;
import com.futuredyme.Entities.Interfaces.EntityWithType;
import com.futuredyme.Entities.Interfaces.PatchFromDto;
import com.futuredyme.Entities.Interfaces.SelfSerializing;
import com.futuredyme.Entities.Interfaces.TypeFor;
import com.futuredyme.ServiceLayers.Repositories.SpecificationUtils;
import com.futuredyme.ServiceLayers.Utils.CreateEntityFromDto;
import com.futuredyme.ServiceLayers.Utils.MappingFunctions;
import com.futuredyme.ServiceLayers.V2.Interfaces.BatchWithTypeService;
import org.jetbrains.annotations.NotNull;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.function.BiConsumer;
import java.util.function.Function;

public abstract class AbstractBatchWithTypeService<
        Entity extends SelfSerializing<Entity, Dto, IdClass> & EntityWithType<Entity, TypeForEntity, DtoForType>,
        Dto extends DtoWrapper<Entity, Dto, IdClass>,
        IdClass,
        TypeForEntity extends TypeFor<Entity, TypeForEntity, DtoForType>,
        DtoForType extends TypeDto<TypeForEntity, DtoForType>
        > extends AbstractBatchService<Entity, Dto, IdClass> implements BatchWithTypeService<Entity, Dto, IdClass, TypeForEntity, DtoForType> {

    protected abstract AbstractBaseWithTypeService<Entity, Dto, IdClass, TypeForEntity, DtoForType> getBaseWithTypeService();

    protected abstract AbstractBatchService<TypeForEntity, DtoForType, Long> getBatchServiceForType();

    protected JpaRepository<TypeForEntity, Long> getTypeRepository() {
        return getBatchServiceForType().getAbstractBaseService().getRepository();
    };

    protected abstract Function<Dto, DtoForType> getTypeDtoAccessor();

    protected abstract BiConsumer<Entity, TypeForEntity> getEntityTypeSetter();

    @Override
    protected AbstractBaseService<Entity, Dto, IdClass> getAbstractBaseService() {
        return getBaseWithTypeService();
    }



    @Transactional
    @Override
    public List<Dto> createSaveAndFlushEntitiesFromDtoList(List<Dto> entityDto) {
        List<Dto> list = createAndSaveEntities(entityDto).stream().map(Entity::convertToDto).toList();
        getAbstractBaseService().getRepository().flush();
        return list;
    }

    @Override
    public @NotNull List<Entity> createAndSaveEntities(List<Dto> entityDtoList) {
        Function<Dto, Entity> entityCreationFunction = getAbstractBaseService().getEntityCreateAndSaveFunction();
        Map<IdClass, Entity> entitiesWithType = CreateEntityFromDto.createEntitiesWithType(
                entityDtoList,
                getTypeRepository(),
                getTypeDtoAccessor(),
                entityCreationFunction,
                getEntityTypeSetter(),
                getBaseWithTypeService().getTypeService()
        );
        getAbstractBaseService().getRepository().saveAll(entitiesWithType.values());
        return entitiesWithType.values().stream().toList();
    }

    @Transactional
    @Override
    public List<Dto> updateEntitiesFromDtoListAndSave(List<Dto> dtos) {
        List<Entity> entities = updateEntities(dtos);
        getAbstractBaseService().getRepository().saveAllAndFlush(entities);
        return entities.stream().map(Entity::convertToDto).toList();
    }

    @Override
    public List<Dto> getDtosWithType(DtoForType dtoForType) {
        Long typeId = dtoForType.getId();
        List<Entity> entitiesWithSpecification = getWithTypeSpecification(typeId);
        return entitiesWithSpecification.stream().map(Entity::convertToDto).toList();
    }

    @NotNull
    public List<Entity> getWithTypeSpecification(Long typeId) {
        Specification<Entity> specification = SpecificationUtils.createSpecification(root -> root.get("type").get("id"), typeId);
        return getAbstractBaseService().getEntitiesWithSpecification(specification);
    }

    @Override
    protected @NotNull List<Entity> updateEntities(List<Dto> dtos) {
        Function<Dto, DtoForType> typeIdAccessor = getTypeDtoAccessor();

        List<Long> typeIdList = dtos.stream().map(typeIdAccessor).map(DtoForType::getId).toList();
        List<TypeForEntity> allById = getBatchServiceForType().getAbstractBaseService().getRepository().findAllById(typeIdList);
        Map<Long, TypeForEntity> typeIdTypeEntityMap = MappingFunctions.mapIdsToEntities(allById);
        PatchFromDto<Entity, Dto> patchWithoutType = getBaseWithTypeService().getPatchWithoutType();
        BiConsumer<Entity, TypeForEntity> entityTypeSetter = getEntityTypeSetter();
        Map<IdClass, Dto> idClassDtoMap = MappingFunctions.mapIdsToEntities(dtos);
        List<Entity> entityList = getAbstractBaseService().getRepository().findAllById(idClassDtoMap.keySet());

        return entityList.stream().map(entity -> {
            Dto dto = idClassDtoMap.get(entity.getId());
            Long typeId = typeIdAccessor.apply(dto).getId();
            TypeForEntity typeForEntity = typeIdTypeEntityMap.get(typeId);
            Entity updatedEntity = patchWithoutType.apply(entity, dto);
            entityTypeSetter.accept(updatedEntity, typeForEntity);
            return updatedEntity;
        }).toList();
    }
}
