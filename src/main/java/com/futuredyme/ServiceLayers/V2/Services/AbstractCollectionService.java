package com.futuredyme.ServiceLayers.V2.Services;

import com.futuredyme.Dto.Interfaces.CollectionDto;
import com.futuredyme.Dto.Interfaces.DtoWrapper;
import com.futuredyme.Dto.Interfaces.IntersectionDto;
import com.futuredyme.Entities.Interfaces.*;
import com.futuredyme.ServiceLayers.Utils.ListEntityHandler;
import com.futuredyme.ServiceLayers.V2.Interfaces.CollectionService;
import org.jetbrains.annotations.NotNull;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.List;
import java.util.Map;
import java.util.function.BiConsumer;
import java.util.function.BiFunction;
import java.util.function.Function;
import java.util.stream.Collectors;

public abstract class AbstractCollectionService<
        CollectionE extends CollectionEntity<CollectionE, CollectionIdType, ItemEntity, EntityReferencedByItem> & SelfSerializing<CollectionE, DtoForCollection, CollectionIdType>,
        DtoForCollection extends DtoWrapper<CollectionE, DtoForCollection, CollectionIdType> & CollectionDto<ItemDto, ReferencedIdType>, CollectionIdType,
        ItemEntity extends ItemEntityRead<CollectionE, CollectionIdType, ItemEntity, EntityReferencedByItem> & SelfSerializing<ItemEntity, ItemDto, Long> & IntersectionEntityRead<CollectionE, EntityReferencedByItem>,
        EntityReferencedByItem extends Identifiable<ReferencedIdType>,
        ReferencedIdType,
        ItemDto extends DtoWrapper<ItemEntity, ItemDto, Long> & IntersectionDto<CollectionIdType, ReferencedIdType>
        >
        extends AbstractBaseService<CollectionE, DtoForCollection, CollectionIdType>
        implements CollectionService<CollectionE, CollectionIdType, ItemEntity, EntityReferencedByItem, ReferencedIdType, DtoForCollection, ItemDto> {

    @Override
    protected Function<DtoForCollection, CollectionE> getEntityCreateAndSaveFunction() {
        return (dto) -> {
            CollectionE createdEntity = getEntityCreationWithoutItemsFunction().apply(dto);
            CollectionE savedE = getRepository().save(createdEntity);
            if (!dto.getElementIdSet().isEmpty() || !savedE.getIntersectionItems().isEmpty()) {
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
    
    protected BiConsumer<ItemEntity, ItemDto> getMetaDataPatcher() {
        return (itemEntity, itemDto) -> {};
    }

    @NotNull
    protected ListEntityHandler<CollectionE, CollectionIdType, ItemEntity, EntityReferencedByItem, ReferencedIdType, DtoForCollection, ItemDto> getCollectionHandler() {
        return new ListEntityHandler<>(
                getRepository(),
                getItemRepository(),
                getEntityReferencedRepository(),
                getCollectionElementItemMapper(),
                getMetaDataPatcher());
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

    @Override
    public void deleteEntity(CollectionIdType id) {
        JpaRepository<CollectionE, CollectionIdType> repository = getRepository();
        repository.findById(id).ifPresent(repository::delete);
        repository.flush();
    }

    protected Map<CollectionIdType, List<ItemEntity>> getCollectionIdToItemEntityList(List<CollectionIdType> idList) {
        return getItemExecutor().findAll(
                getCollectionIdItemSpecification(idList)).stream().collect(Collectors.groupingBy(itemEntity -> itemEntity.getEntityA().getId()));
    }

    abstract protected PatchFromDto<CollectionE, DtoForCollection> getPutEntityItselfFunction();

}
