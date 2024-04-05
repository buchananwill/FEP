package com.futuredyme.ServiceLayers.Controllers.V2;

import com.futuredyme.Dto.Interfaces.DtoWrapper;
import com.futuredyme.Entities.Interfaces.SelfSerializing;
import com.futuredyme.ServiceLayers.Services.Utils.MappingFunctions;
import org.jetbrains.annotations.NotNull;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.function.Function;

public abstract class AbstractBatchService<Entity extends SelfSerializing<Entity, Dto, IdClass>,
        Dto extends DtoWrapper<Entity, Dto, IdClass>,
        IdClass> implements BaseBatchingService<Entity, Dto, IdClass> {

    abstract AbstractBaseService<Entity, Dto, IdClass> getAbstractBaseService();

    protected Function<Entity, Entity> getDoubleCurriedPatchingFunction(Map<IdClass, Dto> idToDtoMap) {
        return entity -> {
            Dto dto = idToDtoMap.get(entity.getId());
            return getAbstractBaseService().getCurriedPatchingFunction(dto).apply(entity);
        };
    }

    @Transactional
    @Override
    public List<Dto> createEntitiesFromDtoList(List<Dto> entityDto) {
        Function<Dto, Entity> entityCreationFunction = getAbstractBaseService().getEntityCreationFunction();
        List<Entity> list = entityDto.stream().map(entityCreationFunction).toList();
        List<Entity> savedEntities = getAbstractBaseService().getRepository().saveAllAndFlush(list);
        return savedEntities.stream().map(Entity::convertToDto).toList();
    }

    @Transactional
    @Override
    public List<Dto> updateEntitiesFromDtoList(List<Dto> dtos) {
        @NotNull Map<IdClass, Dto> idToDtoMap = MappingFunctions.mapIdsToEntities(dtos);
        JpaRepository<Entity, IdClass> repository = getAbstractBaseService().getRepository();
        List<Entity> allById = repository.findAllById(idToDtoMap.keySet());
        Function<Entity, Entity> patchingFunction = getDoubleCurriedPatchingFunction(idToDtoMap);
        List<Entity> updatedList = allById.stream().map(patchingFunction).toList();
        return repository.saveAllAndFlush(updatedList).stream().map(Entity::convertToDto).toList();
    }

    @Transactional
    @Override
    public void deleteEntitiesFromIdList(List<IdClass> idList) {
        getAbstractBaseService().getRepository().deleteAllByIdInBatch(idList);
    }
}
