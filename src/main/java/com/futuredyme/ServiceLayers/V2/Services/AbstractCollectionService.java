package com.futuredyme.ServiceLayers.V2.Services;

import com.futuredyme.Dto.Interfaces.CollectionDto;
import com.futuredyme.Dto.Interfaces.DtoWrapper;
import com.futuredyme.Entities.Interfaces.*;
import com.futuredyme.ServiceLayers.Services.Utils.IntersectionCollectionHandler;
import com.futuredyme.ServiceLayers.V2.Interfaces.CollectionService;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.function.BiFunction;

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

    abstract protected JpaRepository<EntityReferencedByItem, ReferencedIdType> getEntityReferencedRepository();
    abstract protected JpaRepository<ItemEntity, Long> getItemRepository();

    abstract protected BiFunction<CollectionE, EntityReferencedByItem, ItemEntity> getCollectionElementItemMapper();

    @Override
    public List<DtoForCollection> putCollections(List<DtoForCollection> dtoForCollectionList) {

        IntersectionCollectionHandler<CollectionE, CollectionIdType, ItemEntity, EntityReferencedByItem, ReferencedIdType, DtoForCollection> collectionHandler = new IntersectionCollectionHandler<>(
                getRepository(),
                getItemRepository(),
                getEntityReferencedRepository(),
                getCollectionElementItemMapper()
        );
        return collectionHandler.putCollections(
                dtoForCollectionList,
                getPatchingFunction()
        );
    }
}
