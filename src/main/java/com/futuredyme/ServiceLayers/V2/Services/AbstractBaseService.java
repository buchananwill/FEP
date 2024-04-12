package com.futuredyme.ServiceLayers.V2.Services;

import com.futuredyme.Dto.Interfaces.DtoWrapper;
import com.futuredyme.Entities.Interfaces.PatchFromDto;
import com.futuredyme.Entities.Interfaces.SelfSerializing;
import com.futuredyme.ServiceLayers.Repositories.SpecificationUtils;
import com.futuredyme.ServiceLayers.V2.Interfaces.BaseService;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.function.Function;

public abstract class AbstractBaseService<Entity extends SelfSerializing<Entity, Dto, IdClass>,
        Dto extends DtoWrapper<Entity, Dto, IdClass>,
        IdClass> implements BaseService<Entity, Dto, IdClass> {

    protected Function<Dto, Entity> getEntityCreateAndSaveFunction() {
        return getEntityCreationFunction().andThen(getRepository()::save);
    };
    protected abstract Function<Dto, Entity> getEntityCreationFunction();

    protected abstract PatchFromDto<Entity, Dto> getPuttingFunction();

    protected Function<Entity, Entity> getCurriedPatchingFunction(Dto dto) {
        return entity -> getPuttingFunction().apply(entity, dto);
    }

    protected abstract JpaRepository<Entity, IdClass> getRepository();

    protected abstract JpaSpecificationExecutor<Entity> getSpecificationExecutor();



    @Override
    public Dto getDtoById(IdClass id) {
        return getById(id).convertToDto();
    }

    private Entity getById(IdClass id) {
        return getRepository().findById(id).orElseThrow();
    }

    @Override
    public Entity getEntityById(IdClass id) {
        return null;
    }

    @Transactional
    @Override
    public Dto createEntity(Dto entityDto) {
        Entity createdEntity = getEntityCreateAndSaveFunction().apply(entityDto);
        getRepository().flush();
        return createdEntity.convertToDto();

    }

    @Override
    public Entity getOrCreateEntity(Dto dto) {
        // Try to find by ID first
        Optional<Entity> byIdPresent = getRepository().findById(dto.getId());

        return byIdPresent.orElseGet(() -> getEntityCreateAndSaveFunction().apply(dto));

    }

    @Transactional
    @Override
    public Dto putEntity(IdClass id, Dto dto) {
        return getRepository().findById(id).map(getCurriedPatchingFunction(dto)).map(Entity::convertToDto).orElseThrow();

    }

    @Transactional
    @Override
    public void deleteEntity(IdClass id) {
        getRepository().deleteById(id);
    }

    @Transactional(readOnly = true)
    @Override
    public Page<Dto> getDtoPage(Pageable pageable) {
        return getRepository().findAll(pageable).map(Entity::convertToDto);
    }

    @Transactional(readOnly = true)
    @Override
    public List<Dto> getDtoList() {
        return getRepository().findAll().stream().map(Entity::convertToDto).toList();
    }

    @Override
    public List<Dto> getDtosFromIdList(List<IdClass> idList) {
        HashSet<IdClass> idSet = new HashSet<>(idList);
        List<Entity> allById = getRepository().findAllById(idSet);
        if (allById.size() == idSet.size()) {
            return allById.stream().map(Entity::convertToDto).toList();
        } else {
            throw new EntityNotFoundException();
        }
    }


    @org.jetbrains.annotations.NotNull
    protected List<Entity> getEntitiesWithSpecification(Specification<Entity> combinedSpec) {
        return getSpecificationExecutor().findAll(combinedSpec);
    }
}
