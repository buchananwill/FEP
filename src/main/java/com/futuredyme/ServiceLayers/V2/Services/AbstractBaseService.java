package com.futuredyme.ServiceLayers.V2.Services;

import com.futuredyme.Dto.Interfaces.DtoWrapper;
import com.futuredyme.Entities.Interfaces.PatchFromDto;
import com.futuredyme.Entities.Interfaces.SelfSerializing;
import com.futuredyme.ServiceLayers.Utils.MappingFunctions;
import com.futuredyme.ServiceLayers.V2.Interfaces.BaseService;
import com.futuredyme.ServiceLayers.V3.BaseDtoService;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityNotFoundException;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Path;
import jakarta.persistence.criteria.Root;
import org.jetbrains.annotations.NotNull;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Supplier;
import java.util.stream.Collectors;

public abstract class AbstractBaseService<Entity extends SelfSerializing<Entity, Dto, Long>,
        Dto extends DtoWrapper<Entity, Dto, Long>
        > implements BaseService<Entity, Dto, Long>, BaseDtoService<Dto> {

    public static final String NOT_IMPLEMENTED = "Not implemented";
    protected Function<Root<Entity>, Path<Long>> ID_PATH_FUNCTION = root -> root.get("id");

    protected Function<Dto, Entity> getEntityCreateAndSaveFunction() {
        return getEntityCreationFunction().andThen(getRepository()::save);
    };
    protected abstract Function<Dto, Entity> getEntityCreationFunction();

    protected abstract PatchFromDto<Entity, Dto> getPatchingFunction();

    protected Function<Entity, Entity> getCurriedPatchingFunction(Dto dto) {
        return entity -> getPatchingFunction().apply(entity, dto);
    }

    protected void copyFromFirstToSecond(Entity first, Entity second){
        getPatchingFunction().apply(second, first.convertToDto());
    }

    protected abstract JpaRepository<Entity, Long> getRepository();

    protected abstract JpaSpecificationExecutor<Entity> getSpecificationExecutor();

    protected Specification<Entity> createSpecFromDto(Dto dto) {
        throw new IllegalArgumentException(NOT_IMPLEMENTED);
    };

    protected EntityManager getEntityManager() {
        throw new UnsupportedOperationException(String.format("Not implemented for %s", getClass()));
    };

    protected Class<Entity> getEntityClass() {
        throw new UnsupportedOperationException(String.format("Not implemented for %s", getClass()));
    };

    @Override
    public List<Long> getEntityIdList() {

        return fetchAllIds(getEntityClass());
    }

    public List<Long> fetchAllIds(Class<Entity> entityType) {
        EntityManager entityManager = getEntityManager();
        CriteriaBuilder cb = entityManager.getCriteriaBuilder();
        CriteriaQuery<Long> query = cb.createQuery(Long.class);
        Root<?> root = query.from(entityType);
        query.select(root.get("id")); // Replace "id" with your ID field name
        return entityManager.createQuery(query).getResultList();
    }




    @Override
    public Dto getDtoById(Long id) {
        return getById(id).map(SelfSerializing::convertToDto).orElseThrow(NoSuchElementException::new);
//        return getById(id).map(SelfSerializing::convertToDto).orElseThrow(IllegalArgumentException::new);
    }

    private Optional<Entity> getById(Long id) {
        return Optional.ofNullable(id).flatMap(getRepository()::findById);
    }

    @Override
    public Entity getEntityById(Long id) {
        return getById(id).orElse(null);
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

            try {
                List<Entity> entitiesFromDtoExampleList = getEntitiesFromDtoExampleList(List.of(dto));
                if (entitiesFromDtoExampleList.size() == 1) {
                    return entitiesFromDtoExampleList.get(0);
                }
                if (entitiesFromDtoExampleList.size() > 1) throw new IllegalArgumentException("Ambiguous search criteria - unable to find singleton entity to return");
            } catch (IllegalArgumentException notImplemented) {
                // If the error wasn't the default not-implemented error, we re-throw it.
                if (!notImplemented.getMessage().equals(NOT_IMPLEMENTED)) {
                    throw new IllegalArgumentException(notImplemented.getMessage());
                }
            }
            return getEntityCreateAndSaveFunction().apply(dto);
//        } else return byIdPresent.get();
    }

    protected <DtoField, EntityField> void applyUpdate(Supplier<DtoField> dtoFieldSupplier,
                                                       Function<DtoField, EntityField> transformer,
                                                       Consumer<EntityField> entityFieldConsumer,
                                                       EntityField fallback) {
        MappingFunctions.updateFromDtoWithFallback(dtoFieldSupplier, transformer, entityFieldConsumer, fallback);
    }


    @Override
    @Transactional(readOnly = true)
    public List<Dto> getDtosFromExampleList(List<Dto> exampleList) {
        List<Entity> entitiesFromSpecificationOptional = getEntitiesFromDtoExampleList(exampleList);
        return entitiesFromSpecificationOptional.stream().map(Entity::convertToDto).toList();
    }

    @NotNull
    public List<Entity> getEntitiesFromDtoExampleList(List<Dto> exampleList) {
        Optional<Specification<Entity>> reduce = getEntitySpecification(exampleList);
        return reduce.map(this::getEntitiesFromSpecificationOptional).orElseGet(ArrayList::new);
    }


    @NotNull
    protected Optional<Specification<Entity>> getEntitySpecification(List<Dto> exampleList) {
        return exampleList.stream().map(this::createSpecFromDto).reduce(Specification::or);
    }

    protected List<Entity> getEntitiesFromSpecificationOptional(Specification<Entity> entitySpecification) {
        return getSpecificationExecutor().findAll(entitySpecification);
    }

    @Transactional
    @Override
    public Dto putEntity(Long id, Dto dto) {
        Dto updatedDto = getRepository().findById(id).map(getCurriedPatchingFunction(dto)).map(Entity::convertToDto).orElseThrow();
        getRepository().flush();
        return updatedDto;
    }

    @Transactional
    @Override
    public void deleteEntity(Long id) {
        JpaRepository<Entity, Long> repository = getRepository();
        Optional<Entity> optionalEntity = repository.findById(id);
        optionalEntity.ifPresent(repository::delete);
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
    public List<Dto> getDtosFromIdList(List<Long> idList) {
        Set<Long> nonNullIdSet = idList.stream().filter(Objects::nonNull).collect(Collectors.toSet());
        List<Entity> allById = getEntitiesByIdList(nonNullIdSet);
        if (allById.size() == nonNullIdSet.size()) {
            return allById.stream().map(Entity::convertToDto).toList();
        } else {
            throw new EntityNotFoundException();
        }
    }

    @NotNull
    public List<Entity> getEntitiesByIdList(Collection<Long> idSet) {
        return getRepository().findAllById(idSet);
    }

    public List<Entity> getEntitiesByDtosWithIdList(List<Dto> dtoList) {
        return MappingFunctions.getEntityListFromDtoListPreserveOrder(dtoList, getRepository()::findAllById);
    }

    public List<Entity> getEntityList() {
        return getRepository().findAll();
    }

    protected Map<Dto, Entity> createEntitiesAndReturnMap(List<Dto> dtos) {
        return dtos.stream().collect(Collectors.toMap(
                Function.identity(),
                this::getOrCreateEntity
        ));
    }


    @org.jetbrains.annotations.NotNull
    protected List<Entity> getEntitiesWithSpecification(Specification<Entity> combinedSpec) {
        return getSpecificationExecutor().findAll(combinedSpec);
    }

    protected <AnyEntity extends SelfSerializing<AnyEntity, AnyDto, ?>, AnyDto extends DtoWrapper<AnyEntity, AnyDto, ?>> List<AnyDto> toDtoList(Collection<AnyEntity> entityCollection) {
        return entityCollection.stream().filter(Objects::nonNull).map(SelfSerializing::convertToDto).toList();
    }
}
