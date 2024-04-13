package com.futuredyme.ServiceLayers.V2.Interfaces;

import com.futuredyme.Dto.Interfaces.CollectionDto;
import com.futuredyme.Dto.Interfaces.DtoWrapper;
import com.futuredyme.Entities.Interfaces.*;

public interface CollectionBatchService<
        CollectionE extends CollectionEntity<CollectionE, CollectionIdType, ItemEntity, EntityReferencedByItem> & SelfSerializing<CollectionE, DtoForCollection, CollectionIdType>,
        CollectionIdType,
        ItemEntity extends ItemEntityRead<CollectionE, CollectionIdType, ItemEntity, EntityReferencedByItem> & LongIdentifiable & IntersectionEntityRead<CollectionE, EntityReferencedByItem>,
        EntityReferencedByItem extends Identifiable<ReferencedIdType>,
        ReferencedIdType,
        DtoForCollection extends DtoWrapper<CollectionE, DtoForCollection, CollectionIdType> & CollectionDto<ItemDto, ReferencedIdType>,
        ItemDto
        >
         extends BaseBatchService<CollectionE, DtoForCollection, CollectionIdType>, BaseService<CollectionE, DtoForCollection, CollectionIdType>, CollectionService<CollectionE, CollectionIdType, ItemEntity, EntityReferencedByItem, ReferencedIdType, DtoForCollection, ItemDto> {


}
