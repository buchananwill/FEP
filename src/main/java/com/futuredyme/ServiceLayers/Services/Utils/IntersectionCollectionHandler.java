package com.futuredyme.ServiceLayers.Services.Utils;

import com.futuredyme.Dto.Interfaces.CollectionDto;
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


    public List<DtoForCollection> putCollections(List<DtoForCollection> dtoList, PatchFromDto<CollectionEntity, DtoForCollection> collectionPatchingFunction) {
        List<CollectionIdType> ids = MappingFunctions.getIds(dtoList);
        List<CollectionEntity> allById = collectionJpaRepository.findAllById(ids);
        Map<ReferencedIdType, EntityReferencedByItem> idToSchemaMap = getIdToElementMap(dtoList);
        Map<CollectionIdType, CollectionEntity> idToCollectionMap = MappingFunctions.mapIdsToEntities(allById);
        Set<ItemEntity> deletionSet = new HashSet<>();

        for (DtoForCollection collectionDto : dtoList) {
            CollectionEntity collectionEntity = idToCollectionMap.get(collectionDto.getId());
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
                    intersectionItems.add(collectionElementItemMapper.apply(collectionEntity, idToSchemaMap.get(elementId)));
                }
            }
            collectionPatchingFunction.apply(collectionEntity, collectionDto);

        }
        itemJpaRepository.deleteAll(deletionSet);
        collectionJpaRepository.saveAllAndFlush(allById);

        return allById.stream().map(CollectionEntity::convertToDto).toList();
    }
}
