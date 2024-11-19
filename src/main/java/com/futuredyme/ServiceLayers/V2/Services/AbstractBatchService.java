package com.futuredyme.ServiceLayers.V2.Services;

import com.futuredyme.Dto.Interfaces.DtoWrapper;
import com.futuredyme.Entities.Interfaces.PatchFromDto;
import com.futuredyme.Entities.Interfaces.SelfSerializing;
import com.futuredyme.ServiceLayers.V2.Interfaces.BaseBatchService;
import com.futuredyme.ServiceLayers.Utils.MappingFunctions;
import com.futuredyme.ServiceLayers.V3.BaseDtoBatchService;
import org.jetbrains.annotations.NotNull;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

public abstract class AbstractBatchService<
        Entity extends SelfSerializing<Entity, Dto, Long>,
        Dto extends DtoWrapper<Entity, Dto, Long>
        > implements BaseBatchService<Entity, Dto, Long>, BaseDtoBatchService<Dto> {

    @Transactional
    @Override
    public List<Dto> createSaveAndFlushEntitiesFromDtoList(List<Dto> entityDto) {
        List<Entity> createdEntities = createAndSaveEntities(entityDto);
        getAbstractBaseService().getRepository().flush();
        return createdEntities.stream().map(Entity::convertToDto).toList();
    }

    @Override
    @NotNull
    public List<Entity> createAndSaveEntities(List<Dto> entityDto) {
        List<Entity> list = createEntities(entityDto).values().stream().toList();
        return getAbstractBaseService().getRepository().saveAll(list);
    }

    @NotNull
    protected Map<Dto, Entity> createEntities(List<Dto> entityDto) {
        Function<Dto, Entity> entityCreationFunction = getAbstractBaseService().getEntityCreationFunction();
        return entityDto.stream().collect(Collectors.toMap(
                Function.identity(),
                entityCreationFunction
                ));
    }

    protected abstract AbstractBaseService<Entity, Dto> getAbstractBaseService();

    @Transactional
    @Override
    public List<Dto> updateEntitiesFromDtoListAndSave(List<Dto> dtos) {
        JpaRepository<Entity, Long> repository = getAbstractBaseService().getRepository();
        List<Entity> updatedList = updateEntities(dtos);
        repository.flush();
        return updatedList.stream().map(Entity::convertToDto).toList();
    }

    @NotNull
    protected List<Entity> updateEntities(List<Dto> dtos) {
        JpaRepository<Entity, Long> repository = getAbstractBaseService().getRepository();
        @NotNull Map<Long, Dto> idToDtoMap = MappingFunctions.mapIdsToEntities(dtos);
        List<Entity> allById = repository.findAllById(idToDtoMap.keySet());
        List<Entity> updatedList = new ArrayList<>();
        AbstractBaseService<Entity, Dto> entityDtoIdClassAbstractBaseService = getAbstractBaseService();
        PatchFromDto<Entity, Dto> patchingFunction = entityDtoIdClassAbstractBaseService.getPatchingFunction();
        for (Entity nextEntity : allById) {
            Dto dto = idToDtoMap.get(nextEntity.getId());
            Entity apply = patchingFunction.apply(nextEntity, dto);
            updatedList.add(apply);
        }
        return updatedList;
    }

    @Transactional
    @Override
    public void deleteEntitiesFromIdList(List<Long> idList) {
        JpaRepository<Entity, Long> repository = getAbstractBaseService().getRepository();
        List<Entity> entities = repository.findAllById(idList);
        repository.deleteAll(entities);

    }


}
