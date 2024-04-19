package com.futuredyme.ServiceLayers.Utils;

import com.futuredyme.Dto.Interfaces.CollectionDto;
import com.futuredyme.Dto.Interfaces.IntersectionDto;
import com.futuredyme.Entities.Interfaces.*;

import com.futuredyme.Dto.Interfaces.DtoWrapper;
import org.jetbrains.annotations.NotNull;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.*;
import java.util.function.BiConsumer;
import java.util.function.BiFunction;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * Handles updating of the collections themselves. Adds or removes items based on the list of referenced IDs in the CollectionDto.
 * */
public class ListEntityHandler<
        CollectionE extends CollectionEntity<CollectionE, CollectionIdType, ItemEntity, EntityReferencedByItem> & SelfSerializing<CollectionE, DtoForCollection, CollectionIdType>,
        CollectionIdType,
        ItemEntity extends ItemEntityRead<CollectionE, CollectionIdType, ItemEntity, EntityReferencedByItem> & SelfSerializing<ItemEntity, ItemDto, Long> & IntersectionEntityRead<CollectionE, EntityReferencedByItem>,
        EntityReferencedByItem extends Identifiable<ReferencedIdType>,
        ReferencedIdType,
        DtoForCollection extends DtoWrapper<CollectionE, DtoForCollection, CollectionIdType> & CollectionDto<ItemDto, ReferencedIdType>,
        ItemDto extends DtoWrapper<ItemEntity, ItemDto, Long> & IntersectionDto<CollectionIdType, ReferencedIdType>
        > {
    
    private final JpaRepository<CollectionE, CollectionIdType> collectionJpaRepository;

    private final JpaRepository<ItemEntity, Long> itemJpaRepository;

    private final JpaRepository<EntityReferencedByItem, ReferencedIdType> elementJpaRepository;

    /**
     * The collection item mapper must encapsulate the behaviour of adding the item to the collection, either directly or within the item's constructor.
     * */
    private final BiFunction<CollectionE, EntityReferencedByItem, ItemEntity> collectionElementItemMapper;
    private final BiConsumer<ItemEntity, ItemDto> metaDataPatcher;

    public ListEntityHandler(JpaRepository<CollectionE, CollectionIdType> collectionJpaRepository, JpaRepository<ItemEntity, Long> itemJpaRepository, JpaRepository<EntityReferencedByItem, ReferencedIdType> elementReferencedJpaRepository, BiFunction<CollectionE, EntityReferencedByItem, ItemEntity> collectionElementItemMapper, BiConsumer<ItemEntity, ItemDto> metaDataPatcher) {
        this.collectionJpaRepository = collectionJpaRepository;
        this.itemJpaRepository = itemJpaRepository;
        this.elementJpaRepository = elementReferencedJpaRepository;
        this.collectionElementItemMapper = collectionElementItemMapper;
        this.metaDataPatcher = metaDataPatcher;
    }

    @NotNull
    private Map<ReferencedIdType, EntityReferencedByItem> getIdToElementMap(Collection<DtoForCollection> collectionDtoCollection) {
        Set<ReferencedIdType> referencedIds = collectionDtoCollection.stream().map(DtoForCollection::getElementIdSet).flatMap(Collection::stream).collect(Collectors.toSet());
        return MappingFunctions.mapIdsToEntities(elementJpaRepository.findAllById(referencedIds));
    }


    public List<DtoForCollection> putCollections(List<DtoForCollection> dtoList, PatchFromDto<CollectionE, DtoForCollection> collectionPutSelfFunction) {
        List<CollectionE> allById = addOrRemoveItems(dtoList);
        List<CollectionE> fullyUpdatedEntities = updateCollectionsThemselves(dtoList, collectionPutSelfFunction, allById);
        collectionJpaRepository.saveAllAndFlush(fullyUpdatedEntities);

        return fullyUpdatedEntities.stream().map(CollectionE::convertToDto).toList();
    }

    @NotNull
    public List<CollectionE> updateCollectionsThemselves(List<DtoForCollection> dtoList, PatchFromDto<CollectionE, DtoForCollection> collectionPatchingFunction, List<CollectionE> allById) {
        Map<CollectionIdType, DtoForCollection> collectionIdTypeDtoForCollectionMap = MappingFunctions.mapIdsToEntities(dtoList);
        return allById.stream().map(entity -> collectionPatchingFunction.apply(entity, collectionIdTypeDtoForCollectionMap.get(entity.getId()))).toList();
    }

    @NotNull
    public List<CollectionE> addOrRemoveItems(List<DtoForCollection> dtoList) {
        List<CollectionIdType> ids = MappingFunctions.getIds(dtoList);
        List<CollectionE> entityList = collectionJpaRepository.findAllById(ids);
        return addOrRemoveItems(dtoList, entityList);
    }

    @NotNull
    public List<CollectionE> addOrRemoveItems(List<DtoForCollection> dtoList, List<CollectionE> allById) {
        Map<CollectionIdType, CollectionE> idToCollectionMap = MappingFunctions.mapIdsToEntities(allById);
        Map<CollectionIdType, DtoForCollection> collectionIdTypeDtoForCollectionMap = MappingFunctions.mapIdsToEntities(dtoList);
        Map<DtoForCollection, CollectionE> dtoForCollectionCollectionEMap = MappingFunctions.joinMapsOnCommonKey(collectionIdTypeDtoForCollectionMap, idToCollectionMap);

        addOrRemoveItems(dtoForCollectionCollectionEMap);

        return allById;
    }

    public Map<DtoForCollection, CollectionE> addOrRemoveItems(Map<DtoForCollection, CollectionE> dtoForCollectionCollectionEMap) {
        Set<ItemEntity> deletionSet = new HashSet<>();
        Map<ReferencedIdType, EntityReferencedByItem> idToSchemaMap = getIdToElementMap(dtoForCollectionCollectionEMap.keySet());
        for (Map.Entry<DtoForCollection, CollectionE> collectionEDtoForCollectionEntry : dtoForCollectionCollectionEMap.entrySet()) {
            CollectionE collectionDto = collectionEDtoForCollectionEntry.getValue();
            DtoForCollection collectionE = collectionEDtoForCollectionEntry.getKey();
            addOrRemoveItems(collectionE, collectionDto, deletionSet, idToSchemaMap);
        }
        itemJpaRepository.deleteAll(deletionSet);
        return dtoForCollectionCollectionEMap;
    }

    private CollectionE addOrRemoveItems(DtoForCollection collectionDto, CollectionE collectionE, Set<ItemEntity> deletionSet, Map<ReferencedIdType, EntityReferencedByItem> idToReferencedEntityMap) {
//        Set<ReferencedIdType> elementIds = new HashSet<>(collectionDto.getElementIdSet());
        List<ItemEntity> intersectionItems = collectionE.getIntersectionItems();
        Map<Long, ItemEntity> idToItemMap = intersectionItems.stream().collect(Collectors.toMap(
                        ItemEntity::getId,
                        Function.identity()
                )
        );
        Map<Long, ItemDto> longItemDtoMap = MappingFunctions.mapIdsToEntities(collectionDto.getItemDtoList());
//        Map<ReferencedIdType, ItemEntity> referencedIdTypeItemEntityMap = intersectionItems.stream().collect(Collectors.toMap(
//                        item -> item.getEntityB().getId(),
//                        Function.identity()
//                )
//        );
        Map<Boolean, List<ItemEntity>> deleteIfTrue = idToItemMap.values().stream().collect(Collectors.partitioningBy(item -> !longItemDtoMap.containsKey(item.getId())));
        List<ItemEntity> notDeleting = new ArrayList<>(deleteIfTrue.get(false));
        intersectionItems.clear();
        intersectionItems.addAll(notDeleting);
        deletionSet.addAll(deleteIfTrue.get(true));
        Map<ItemEntity, ItemDto> newItemsToDtoMap = new HashMap<>();

        for (ItemDto itemDto : longItemDtoMap.values()) {
            if (!idToItemMap.containsKey(itemDto.getId())) {
                ItemEntity itemEntity = collectionElementItemMapper.apply(collectionE, idToReferencedEntityMap.get(itemDto.getIdEntityB()));
                newItemsToDtoMap.put(itemEntity, itemDto);
            }
        }
        for (ItemEntity intersectionItem : intersectionItems) {
            ItemDto itemDto = longItemDtoMap.get(intersectionItem.getId());
            if (itemDto == null) {
                itemDto = newItemsToDtoMap.get(intersectionItem);
            }
            getItemMetaDataPatcher().accept(intersectionItem, itemDto);
        }
        return collectionE;
    }

    private BiConsumer<ItemEntity, ItemDto> getItemMetaDataPatcher() {
        return this.metaDataPatcher;
    }

    public CollectionE addOrRemoveItems(@NotNull DtoForCollection dto) {
        Optional<CollectionE> byId = collectionJpaRepository.findById(dto.getId());
        if (byId.isEmpty()) throw new NoSuchElementException(String.format("Entity not found in database: %s", dto));
        CollectionE collectionE = byId.get();
        return addOrRemoveItems(collectionE, dto);
    }

    @NotNull
    public CollectionE addOrRemoveItems(CollectionE collectionE, @NotNull DtoForCollection dto) {
        Map<ReferencedIdType, EntityReferencedByItem> idToElementMap = getIdToElementMap(List.of(dto));
        Set<ItemEntity> deletionSet = new HashSet<>();
        return addOrRemoveItems(dto, collectionE, deletionSet, idToElementMap);
    }

}
