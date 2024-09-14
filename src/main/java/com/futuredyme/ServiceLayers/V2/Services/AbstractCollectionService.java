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

import java.util.*;
import java.util.function.BiConsumer;
import java.util.function.BiFunction;
import java.util.function.Function;
import java.util.stream.Collectors;

public abstract class AbstractCollectionService<
        CollectionE extends CollectionEntity<CollectionE, ItemEntity, EntityReferencedByItem, UUID> & SelfSerializing<CollectionE, DtoForCollection, UUID>,
        DtoForCollection extends DtoWrapper<CollectionE, DtoForCollection, UUID> & CollectionDto<ItemDto, ReferencedIdType>,
        ItemEntity extends ItemEntityRead<CollectionE, ItemEntity, EntityReferencedByItem> & SelfSerializing<ItemEntity, ItemDto, Long> & IntersectionEntityRead<CollectionE, EntityReferencedByItem>,
        EntityReferencedByItem extends Identifiable<ReferencedIdType>,
        ReferencedIdType,
        ItemDto extends DtoWrapper<ItemEntity, ItemDto, Long> & IntersectionDto<UUID, ReferencedIdType>
        >
        extends AbstractBaseService<CollectionE, DtoForCollection, UUID>
        implements CollectionService<CollectionE, ItemEntity, EntityReferencedByItem, ReferencedIdType, DtoForCollection, ItemDto> {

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
    protected ListEntityHandler<CollectionE, ItemEntity, EntityReferencedByItem, ReferencedIdType, DtoForCollection, ItemDto> getCollectionHandler() {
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

    abstract protected Specification<ItemEntity> getCollectionIdItemSpecification(List<UUID> idList);

    abstract protected BiFunction<CollectionE, EntityReferencedByItem, ItemEntity> getCollectionElementItemMapper();

    @Override
    protected PatchFromDto<CollectionE, DtoForCollection> getPatchingFunction() {
        return ((collectionE, dtoForCollection) -> {
            CollectionE collectionWithUpdatedItems = getCollectionHandler().addOrRemoveItems(collectionE, dtoForCollection);
            return getPutEntityItselfFunction().apply(collectionWithUpdatedItems, dtoForCollection);
        });
    }

    @Override
    public void deleteEntity(UUID id) {
        JpaRepository<CollectionE, UUID> repository = getRepository();
        repository.findById(id).ifPresent(repository::delete);
        repository.flush();
    }


    protected Map<UUID, List<ItemEntity>> getCollectionIdToItemEntityList(List<UUID> idList) {
        Map<UUID, List<ItemEntity>> uuidListMap = getItemExecutor().findAll(
                getCollectionIdItemSpecification(idList)).stream().collect(Collectors.groupingBy(itemEntity -> itemEntity.getEntityA().getId()));
        Map<UUID, List<ItemEntity>> responseList = new HashMap<>(uuidListMap);
        idList.stream().filter(uuid -> !responseList.containsKey(uuid)).forEach(uuid -> responseList.put(uuid, new ArrayList<>()));
        return responseList;
    }

    abstract protected PatchFromDto<CollectionE, DtoForCollection> getPutEntityItselfFunction();

}
