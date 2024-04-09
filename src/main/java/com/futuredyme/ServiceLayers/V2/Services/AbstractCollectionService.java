package com.futuredyme.ServiceLayers.V2.Services;

import com.cosium.spring.data.jpa.entity.graph.repository.EntityGraphJpaRepository;
import com.cosium.spring.data.jpa.entity.graph.repository.EntityGraphJpaSpecificationExecutor;
import com.futuredyme.Dto.Interfaces.CollectionDto;
import com.futuredyme.Dto.Interfaces.DtoWrapper;
import com.futuredyme.Entities.Interfaces.*;
import com.futuredyme.ServiceLayers.Services.Utils.CollectionEntityHandler;
import com.futuredyme.ServiceLayers.V2.Interfaces.CollectionService;
import jakarta.persistence.EntityGraph;
import org.jetbrains.annotations.NotNull;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.query.JpaEntityGraph;

import java.util.List;
import java.util.Map;
import java.util.function.BiFunction;
import java.util.function.Function;
import java.util.stream.Collectors;

public abstract class AbstractCollectionService<
        CollectionE extends CollectionEntity<CollectionE, CollectionIdType, ItemEntity, EntityReferencedByItem> & SelfSerializing<CollectionE, DtoForCollection, CollectionIdType>,
        CollectionIdType,
        ItemEntity extends ItemEntityRead<CollectionE, CollectionIdType, ItemEntity, EntityReferencedByItem> & LongIdentifiable & IntersectionEntityRead<CollectionE, EntityReferencedByItem>,
        EntityReferencedByItem extends Identifiable<ReferencedIdType>,
        ReferencedIdType,
        DtoForCollection extends DtoWrapper<CollectionE, DtoForCollection, CollectionIdType> & CollectionDto<ReferencedIdType>
        >
        extends AbstractBaseService<CollectionE, DtoForCollection, CollectionIdType>
        implements CollectionService<CollectionE, CollectionIdType, ItemEntity, EntityReferencedByItem, ReferencedIdType, DtoForCollection> {

    @Override
    protected Function<DtoForCollection, CollectionE> getEntityCreateAndSaveFunction() {
        return (dto) -> {
            CollectionE createdEntity = getEntityCreationWithoutItemsFunction().apply(dto);
            CollectionE savedE = getRepository().save(createdEntity);
            if (!dto.getElementIdList().isEmpty()) {
                savedE = getCollectionHandler().addOrRemoveItems(savedE, dto);
            }
            return savedE;
        };
    }

    @Override
    protected Function<DtoForCollection, CollectionE> getEntityCreationFunction() {
        return getEntityCreationWithoutItemsFunction();
    }

    abstract protected Function<DtoForCollection, CollectionE> getEntityCreationWithoutItemsFunction();

    @NotNull
    protected CollectionEntityHandler<CollectionE, CollectionIdType, ItemEntity, EntityReferencedByItem, ReferencedIdType, DtoForCollection> getCollectionHandler() {
        return new CollectionEntityHandler<>(
                getRepository(),
                getItemRepository(),
                getEntityReferencedRepository(),
                getCollectionElementItemMapper()
        );
    }

    abstract protected JpaRepository<ItemEntity, Long> getItemRepository();

    abstract protected JpaRepository<EntityReferencedByItem, ReferencedIdType> getEntityReferencedRepository();

    abstract protected JpaSpecificationExecutor<ItemEntity> getItemExecutor();

    abstract protected Specification<ItemEntity> getCollectionIdItemSpecification(List<CollectionIdType> idList);

    abstract protected BiFunction<CollectionE, EntityReferencedByItem, ItemEntity> getCollectionElementItemMapper();

    @Override
    protected PatchFromDto<CollectionE, DtoForCollection> getPuttingFunction() {
        return ((collectionE, dtoForCollection) -> {
            CollectionE collectionWithUpdatedItems = getCollectionHandler().addOrRemoveItems(collectionE, dtoForCollection);
            return getPutEntityItselfFunction().apply(collectionWithUpdatedItems, dtoForCollection);
        });
    }

    protected Map<CollectionIdType, List<ItemEntity>> getCollectionIdToItemEntityList(List<CollectionIdType> idList) {
        return getItemExecutor().findAll(
                getCollectionIdItemSpecification(idList)).stream().collect(Collectors.groupingBy(itemEntity -> itemEntity.getEntityA().getId()));
    }

    abstract protected PatchFromDto<CollectionE, DtoForCollection> getPutEntityItselfFunction();

}
