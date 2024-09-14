package com.futuredyme.ServiceLayers.V2.Interfaces;

import com.futuredyme.Dto.Interfaces.CollectionDto;
import com.futuredyme.Dto.Interfaces.DtoWrapper;
import com.futuredyme.Entities.Interfaces.*;

import java.util.UUID;

public interface CollectionBatchService<
        CollectionE extends CollectionEntity<CollectionE, ItemEntity, EntityReferencedByItem, UUID> & SelfSerializing<CollectionE, DtoForCollection, UUID>,
        ItemEntity extends ItemEntityRead<CollectionE, ItemEntity, EntityReferencedByItem> & LongIdentifiable & IntersectionEntityRead<CollectionE, EntityReferencedByItem>,
        EntityReferencedByItem extends Identifiable<ReferencedIdType>,
        ReferencedIdType,
        DtoForCollection extends DtoWrapper<CollectionE, DtoForCollection, UUID> & CollectionDto<ItemDto, ReferencedIdType>,
        ItemDto
        >
         extends BaseBatchService<CollectionE, DtoForCollection, UUID>, BaseService<CollectionE, DtoForCollection, UUID>, CollectionService<CollectionE, ItemEntity, EntityReferencedByItem, ReferencedIdType, DtoForCollection, ItemDto> {


}
