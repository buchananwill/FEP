package com.futuredyme.ServiceLayers.V2.Controllers;

import com.futuredyme.Dto.Interfaces.DtoWrapper;
import com.futuredyme.Entities.Interfaces.CollectionEntity;
import com.futuredyme.Entities.Interfaces.ItemEntityRead;
import com.futuredyme.Entities.Interfaces.SelfSerializing;
import com.futuredyme.ServiceLayers.V2.Interfaces.CollectionService;

public abstract class AbstractCrudControllerForItems<
        Entity extends SelfSerializing<Entity, Dto, IdClass> & CollectionEntity<Entity, IdClass, ItemEntity, ReferencedEntity>,
        Dto extends DtoWrapper<Entity, Dto, IdClass>,
        IdClass,
        ItemEntity extends ItemEntityRead<Entity, IdClass, ItemEntity, ReferencedEntity>,
        ReferencedEntity
        > {

    public static final String COLLECTION_ID = "collectionId";

    protected abstract CollectionService<Entity, Dto, IdClass, ItemEntity, ReferencedEntity> getService();



}