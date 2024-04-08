package com.futuredyme.ServiceLayers.V2.Services;

import com.futuredyme.Dto.Interfaces.DtoWrapper;
import com.futuredyme.Entities.Interfaces.PatchFromDto;
import com.futuredyme.Entities.Interfaces.SelfSerializing;
import com.futuredyme.ServiceLayers.V2.Interfaces.BaseBatchService;
import com.futuredyme.ServiceLayers.Services.Utils.MappingFunctions;
import jakarta.persistence.EntityNotFoundException;
import org.jetbrains.annotations.NotNull;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.function.Function;

public abstract class AbstractBatchService<Entity extends SelfSerializing<Entity, Dto, IdClass>,
        Dto extends DtoWrapper<Entity, Dto, IdClass>,
        IdClass> implements BaseBatchService<Entity, Dto, IdClass> {

    @Transactional
    @Override
    public List<Dto> createEntitiesFromDtoList(List<Dto> entityDto) {
        List<Entity> createdEntities = createEntities(entityDto);
        getAbstractBaseService().getRepository().flush();
        return createdEntities.stream().map(Entity::convertToDto).toList();
    }

    @NotNull
    protected List<Entity> createEntities(List<Dto> entityDto) {
        Function<Dto, Entity> entityCreationFunction = getAbstractBaseService().getEntityCreationFunction();
        List<Entity> list = entityDto.stream().map(entityCreationFunction).toList();
        return getAbstractBaseService().getRepository().saveAll(list);
    }

    protected abstract AbstractBaseService<Entity, Dto, IdClass> getAbstractBaseService();

    @Transactional
    @Override
    public List<Dto> updateEntitiesFromDtoList(List<Dto> dtos) {
        JpaRepository<Entity, IdClass> repository = getAbstractBaseService().getRepository();
        List<Entity> updatedList = updateEntities(dtos);
        repository.flush();
        return updatedList.stream().map(Entity::convertToDto).toList();
    }

    @NotNull
    protected List<Entity> updateEntities(List<Dto> dtos) {
        JpaRepository<Entity, IdClass> repository = getAbstractBaseService().getRepository();
        @NotNull Map<IdClass, Dto> idToDtoMap = MappingFunctions.mapIdsToEntities(dtos);
        List<Entity> allById = repository.findAllById(idToDtoMap.keySet());
        List<Entity> updatedList = new ArrayList<>();
        AbstractBaseService<Entity, Dto, IdClass> entityDtoIdClassAbstractBaseService = getAbstractBaseService();
        PatchFromDto<Entity, Dto> patchingFunction = entityDtoIdClassAbstractBaseService.getPuttingFunction();
        for (Entity nextEntity : allById) {
            Dto dto = idToDtoMap.get(nextEntity.getId());
            Entity apply = patchingFunction.apply(nextEntity, dto);
            updatedList.add(apply);
        }
        return updatedList;
    }

    @Transactional
    @Override
    public void deleteEntitiesFromIdList(List<IdClass> idList) {
        getAbstractBaseService().getRepository().deleteAllByIdInBatch(idList);
    }


}
