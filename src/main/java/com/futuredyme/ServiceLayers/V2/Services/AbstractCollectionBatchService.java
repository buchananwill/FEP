package com.futuredyme.ServiceLayers.V2.Services;

import com.futuredyme.Dto.Interfaces.CollectionDto;
import com.futuredyme.Dto.Interfaces.DtoWrapper;
import com.futuredyme.Entities.Interfaces.*;
import com.futuredyme.ServiceLayers.Services.Utils.MappingFunctions;
import com.futuredyme.ServiceLayers.V2.Interfaces.BaseBatchingService;
import com.futuredyme.ServiceLayers.V2.Interfaces.CollectionBatchService;
import org.jetbrains.annotations.NotNull;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.function.Function;

public abstract class AbstractCollectionBatchService<
        CollectionE extends CollectionEntity<CollectionE, CollectionIdType, ItemEntity, EntityReferencedByItem> & SelfSerializing<CollectionE, DtoForCollection, CollectionIdType>,
        CollectionIdType,
        ItemEntity extends ItemEntityRead<CollectionE, CollectionIdType, ItemEntity, EntityReferencedByItem> & LongIdentifiable & IntersectionEntityRead<CollectionE, EntityReferencedByItem>,
        EntityReferencedByItem extends Identifiable<ReferencedIdType>,
        ReferencedIdType,
        DtoForCollection extends DtoWrapper<CollectionE, DtoForCollection, CollectionIdType> & CollectionDto<ReferencedIdType>
        > extends AbstractCollectionService<
        CollectionE,
        CollectionIdType,
        ItemEntity,
        EntityReferencedByItem,
        ReferencedIdType,
        DtoForCollection
        > implements CollectionBatchService<CollectionE,
        CollectionIdType,
        ItemEntity,
        EntityReferencedByItem,
        ReferencedIdType,
        DtoForCollection> {

    @Transactional
    @Override
    public List<DtoForCollection> createEntitiesFromDtoList(List<DtoForCollection> entityDtoList) {
        Function<DtoForCollection, CollectionE> creatorFunction = getEntityCreationWithoutItemsFunction();
        List<CollectionE> entityList = entityDtoList.stream().map(creatorFunction).toList();
        getRepository().saveAll(entityList);
        List<CollectionE> updatedCollections = getCollectionHandler().addOrRemoveItems(entityDtoList, entityList);
        getRepository().flush();
        return updatedCollections.stream().map(CollectionE::convertToDto).toList();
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
        getRepository().deleteAllByIdInBatch(idList);
    }
}
