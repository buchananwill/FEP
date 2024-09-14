package com.futuredyme.ServiceLayers.V2.Controllers;

import com.futuredyme.Dto.Interfaces.CollectionDto;
import com.futuredyme.Dto.Interfaces.DtoWrapper;
import com.futuredyme.Entities.Interfaces.CollectionEntity;
import com.futuredyme.Entities.Interfaces.Identifiable;
import com.futuredyme.Entities.Interfaces.ItemEntityRead;
import com.futuredyme.Entities.Interfaces.SelfSerializing;
import com.futuredyme.ServiceLayers.V2.Interfaces.BaseBatchService;
import com.futuredyme.ServiceLayers.V2.Interfaces.BaseService;
import com.futuredyme.ServiceLayers.V2.Interfaces.CollectionBatchService;

import java.util.UUID;

public abstract class AbstractCrudControllerForCollections<
        Entity extends SelfSerializing<Entity, Dto, UUID> & CollectionEntity<Entity, ItemEntity, ReferencedEntity, UUID>,
        Dto extends DtoWrapper<Entity, Dto, UUID> & CollectionDto<ItemDto, ReferencedIdType>,
        ItemEntity extends ItemEntityRead<Entity, ItemEntity, ReferencedEntity> & SelfSerializing<ItemEntity, ItemDto, Long>,
        ReferencedEntity extends Identifiable<ReferencedIdType>,
        ReferencedIdType,
        ItemDto extends DtoWrapper<ItemEntity, ItemDto, Long>
        > extends AbstractCrudBatchController<Entity, Dto, UUID> {


    @Override
    protected BaseBatchService<Entity, Dto, UUID> getBatchingService() {
        return getCollectionBatchService();
    }

    @Override
    protected BaseService<Entity, Dto, UUID> getBaseService() {
        return getCollectionBatchService();
    }

    protected abstract CollectionBatchService<
            Entity,
            ItemEntity,
            ReferencedEntity,
            ReferencedIdType,
            Dto,
            ItemDto
            > getCollectionBatchService();



}