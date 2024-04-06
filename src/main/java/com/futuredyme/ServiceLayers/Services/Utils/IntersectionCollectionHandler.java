package com.futuredyme.ServiceLayers.Services.Utils;

import com.futuredyme.Dto.Interfaces.CollectionDto;
import com.futuredyme.Entities.Interfaces.*;

import com.futuredyme.Dto.Interfaces.DtoWrapper;
import org.jetbrains.annotations.NotNull;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.*;
import java.util.function.BiFunction;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * Handles updating of the collections themselves. Adds or removes items based on the list of referenced IDs in the CollectionDto.
 * */
public class IntersectionCollectionHandler<
        CollectionEntity extends com.futuredyme.Entities.Interfaces.CollectionEntity<CollectionEntity, CollectionIdType, ItemEntity, EntityReferencedByItem> & SelfSerializing<CollectionEntity, DtoForCollection, CollectionIdType>,
        CollectionIdType,
        ItemEntity extends ItemEntityRead<CollectionEntity, CollectionIdType, ItemEntity, EntityReferencedByItem> & LongIdentifiable & IntersectionEntityRead<CollectionEntity, EntityReferencedByItem>,
        EntityReferencedByItem extends Identifiable<ReferencedIdType>,
        ReferencedIdType,
        DtoForCollection extends DtoWrapper<CollectionEntity, DtoForCollection, CollectionIdType> & CollectionDto<ReferencedIdType>
        > {
    
    private final JpaRepository<CollectionEntity, CollectionIdType> collectionJpaRepository;

    private final JpaRepository<ItemEntity, Long> itemJpaRepository;

    private final JpaRepository<EntityReferencedByItem, ReferencedIdType> elementJpaRepository;

    /**
     * The collection item mapper must encapsulate the behaviour of adding the item to the collection, either directly or within the item's constructor.
     * */
    private final BiFunction<CollectionEntity, EntityReferencedByItem, ItemEntity> collectionElementItemMapper;

    public IntersectionCollectionHandler(JpaRepository<CollectionEntity, CollectionIdType> collectionJpaRepository, JpaRepository<ItemEntity, Long> itemJpaRepository, JpaRepository<EntityReferencedByItem, ReferencedIdType> elementReferencedJpaRepository, BiFunction<CollectionEntity, EntityReferencedByItem, ItemEntity> collectionElementItemMapper) {
        this.collectionJpaRepository = collectionJpaRepository;
        this.itemJpaRepository = itemJpaRepository;
        this.elementJpaRepository = elementReferencedJpaRepository;
        this.collectionElementItemMapper = collectionElementItemMapper;
    }

    @NotNull
    private Map<ReferencedIdType, EntityReferencedByItem> getIdToElementMap(List<DtoForCollection> collectionList) {
        Set<ReferencedIdType> schemaIds = collectionList.stream().map(DtoForCollection::getElementIdList).flatMap(List::stream).collect(Collectors.toSet());
        return MappingFunctions.mapIdsToEntities(elementJpaRepository.findAllById(schemaIds));
    }


    public List<DtoForCollection> putCollections(List<DtoForCollection> dtoList, PatchFromDto<CollectionEntity, DtoForCollection> collectionPutSelfFunction) {
        List<CollectionEntity> allById = addOrRemoveItems(dtoList);
        List<CollectionEntity> fullyUpdatedEntities = updateCollectionsThemselves(dtoList, collectionPutSelfFunction, allById);
        collectionJpaRepository.saveAllAndFlush(fullyUpdatedEntities);

        return fullyUpdatedEntities.stream().map(CollectionEntity::convertToDto).toList();
    }

    @NotNull
    public List<CollectionEntity> updateCollectionsThemselves(List<DtoForCollection> dtoList, PatchFromDto<CollectionEntity, DtoForCollection> collectionPatchingFunction, List<CollectionEntity> allById) {
        Map<CollectionIdType, DtoForCollection> collectionIdTypeDtoForCollectionMap = MappingFunctions.mapIdsToEntities(dtoList);
        return allById.stream().map(entity -> collectionPatchingFunction.apply(entity, collectionIdTypeDtoForCollectionMap.get(entity.getId()))).toList();
    }

    @NotNull
    public List<CollectionEntity> addOrRemoveItems(List<DtoForCollection> dtoList) {
        List<CollectionIdType> ids = MappingFunctions.getIds(dtoList);
        List<CollectionEntity> entityList = collectionJpaRepository.findAllById(ids);
        return addOrRemoveItems(dtoList, entityList);
    }

    @NotNull
    public List<CollectionEntity> addOrRemoveItems(List<DtoForCollection> dtoList, List<CollectionEntity> allById) {
        Map<ReferencedIdType, EntityReferencedByItem> idToSchemaMap = getIdToElementMap(dtoList);
        Map<CollectionIdType, CollectionEntity> idToCollectionMap = MappingFunctions.mapIdsToEntities(allById);
        Set<ItemEntity> deletionSet = new HashSet<>();

        for (DtoForCollection collectionDto : dtoList) {
            CollectionEntity collectionEntity = idToCollectionMap.get(collectionDto.getId());
            addOrRemoveItems(collectionDto, collectionEntity, deletionSet, idToSchemaMap);

        }
        itemJpaRepository.deleteAll(deletionSet);
        return allById;
    }

    private CollectionEntity addOrRemoveItems(DtoForCollection collectionDto, CollectionEntity collectionEntity, Set<ItemEntity> deletionSet, Map<ReferencedIdType, EntityReferencedByItem> idToSchemaMap) {
        Set<ReferencedIdType> elementIds = new HashSet<>(collectionDto.getElementIdList());
        List<ItemEntity> intersectionItems = collectionEntity.getIntersectionItems();
        Map<ReferencedIdType, ItemEntity> referencedIdTypeItemEntityMap = intersectionItems.stream().collect(Collectors.toMap(
                        item -> item.getEntityB().getId(),
                        Function.identity()
                )
        );
        Map<Boolean, List<ItemEntity>> deleteIfTrue = intersectionItems.stream().collect(Collectors.partitioningBy(item -> !elementIds.contains(item.getEntityB().getId())));
        List<ItemEntity> notDeleting = new ArrayList<>(deleteIfTrue.get(false));
        intersectionItems.clear();
        intersectionItems.addAll(notDeleting);
        deletionSet.addAll(deleteIfTrue.get(true));

        for (ReferencedIdType elementId : elementIds) {
            if (!referencedIdTypeItemEntityMap.containsKey(elementId)) {
                collectionElementItemMapper.apply(collectionEntity, idToSchemaMap.get(elementId));
            }
        }
        return collectionEntity;
    }

    public CollectionEntity addOrRemoveItems(@NotNull DtoForCollection dto) {
        Optional<CollectionEntity> byId = collectionJpaRepository.findById(dto.getId());
        if (byId.isEmpty()) throw new NoSuchElementException(String.format("Entity not found in database: %s", dto));
        CollectionEntity collectionEntity = byId.get();
        return addOrRemoveItems(collectionEntity, dto);
    }

    @NotNull
    public CollectionEntity addOrRemoveItems(CollectionEntity collectionEntity, @NotNull DtoForCollection dto) {
        Map<ReferencedIdType, EntityReferencedByItem> idToElementMap = getIdToElementMap(List.of(dto));
        Set<ItemEntity> deletionSet = new HashSet<>();
        return addOrRemoveItems(dto, collectionEntity, deletionSet, idToElementMap);
    }


}
