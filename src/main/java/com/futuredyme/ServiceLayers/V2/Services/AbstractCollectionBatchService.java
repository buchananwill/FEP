package com.futuredyme.ServiceLayers.V2.Services;

import com.futuredyme.Dto.Interfaces.CollectionDto;
import com.futuredyme.Dto.Interfaces.DtoWrapper;
import com.futuredyme.Dto.Interfaces.IntersectionDto;
import com.futuredyme.Entities.Interfaces.*;
import com.futuredyme.ServiceLayers.Utils.MappingFunctions;
import com.futuredyme.ServiceLayers.V2.Interfaces.CollectionBatchService;
import org.jetbrains.annotations.NotNull;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

public abstract class AbstractCollectionBatchService<
        CollectionE extends CollectionEntity<CollectionE, CollectionIdType, ItemEntity, EntityReferencedByItem> & SelfSerializing<CollectionE, DtoForCollection, CollectionIdType>,
        DtoForCollection extends DtoWrapper<CollectionE, DtoForCollection, CollectionIdType> & CollectionDto<ItemDto, ReferencedIdType>, CollectionIdType,
        ItemEntity extends ItemEntityRead<CollectionE, CollectionIdType, ItemEntity, EntityReferencedByItem> & SelfSerializing<ItemEntity, ItemDto, Long> & IntersectionEntityRead<CollectionE, EntityReferencedByItem>,
        EntityReferencedByItem extends Identifiable<ReferencedIdType>,
        ReferencedIdType,
        ItemDto extends DtoWrapper<ItemEntity, ItemDto, Long> & IntersectionDto<CollectionIdType, ReferencedIdType>
        > extends AbstractCollectionService<
        CollectionE,
        DtoForCollection, CollectionIdType,
        ItemEntity,
        EntityReferencedByItem,
        ReferencedIdType,
        ItemDto
        > implements CollectionBatchService<CollectionE,
        CollectionIdType,
        ItemEntity,
        EntityReferencedByItem,
        ReferencedIdType,
        DtoForCollection, ItemDto> {

    protected abstract Function<Map<CollectionE, List<ItemEntity>>, List<DtoForCollection>> getMapToDtoListFunction();


    @Override
    public List<DtoForCollection> getDtosFromIdList(List<CollectionIdType> idList) {
        Map<CollectionIdType, List<ItemEntity>> collectionIdToItemEntityList = getCollectionIdToItemEntityList(idList);
        Map<CollectionE, List<ItemEntity>> collect = getRepository().findAllById(idList).stream().collect(Collectors.toMap(
                Function.identity(),
                collection -> collectionIdToItemEntityList.get(collection.getId())
        ));
        return getMapToDtoListFunction().apply(collect);

    }

    @Transactional
    @Override
    public List<DtoForCollection> createAndSaveEntitiesFromDtoList(List<DtoForCollection> entityDtoList) {
        List<CollectionE> updatedCollections = createAndSaveEntities(entityDtoList);
        getRepository().flush();
        return updatedCollections.stream().map(CollectionE::convertToDto).toList();
    }

    @Override
    @NotNull
    public List<CollectionE> createAndSaveEntities(List<DtoForCollection> entityDtoList) {
        Function<DtoForCollection, CollectionE> creatorFunction = getEntityCreationWithoutItemsFunction();
        Map<DtoForCollection, CollectionE> dtoForCollectionCollectionEMap = entityDtoList.stream().collect(Collectors.toMap(
                Function.identity(),
                creatorFunction
        ));
        Map<CollectionIdType, CollectionE> collectionIdTypeCollectionEMapBeforeSaving = MappingFunctions.mapIdsToEntities(dtoForCollectionCollectionEMap.values());

        Map<CollectionIdType, CollectionE> collectionIdTypeCollectionEMap = MappingFunctions.mapIdsToEntities(getRepository().saveAll(dtoForCollectionCollectionEMap.values()));


        return getCollectionHandler().addOrRemoveItems(dtoForCollectionCollectionEMap).values().stream().toList();
    }


    @Transactional
    @Override
    public List<DtoForCollection> updateEntitiesFromDtoList(List<DtoForCollection> dtos) {
        return getCollectionHandler().putCollections(
                dtos,
                getPutEntityItselfFunction()
        );

    }

    @Transactional
    @Override
    public void deleteEntitiesFromIdList(List<CollectionIdType> idList) {
        JpaRepository<CollectionE, CollectionIdType> repository = getRepository();
        List<CollectionE> allById = repository.findAllById(idList);
        repository.deleteAll(allById);
        repository.flush();
    }
}
