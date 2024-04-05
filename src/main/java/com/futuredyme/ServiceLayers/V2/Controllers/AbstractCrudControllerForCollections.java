package com.futuredyme.ServiceLayers.V2.Controllers;

import com.futuredyme.Dto.Interfaces.CollectionDto;
import com.futuredyme.Dto.Interfaces.DtoWrapper;
import com.futuredyme.Entities.Interfaces.CollectionEntity;
import com.futuredyme.Entities.Interfaces.Identifiable;
import com.futuredyme.Entities.Interfaces.ItemEntityRead;
import com.futuredyme.Entities.Interfaces.SelfSerializing;
import com.futuredyme.ServiceLayers.V2.Interfaces.CollectionService;

public abstract class AbstractCrudControllerForCollections<
        Entity extends SelfSerializing<Entity, Dto, IdClass> & CollectionEntity<Entity, IdClass, ItemEntity, ReferencedEntity>,
        Dto extends DtoWrapper<Entity, Dto, IdClass> & CollectionDto<ReferencedIdType>,
        IdClass,
        ItemEntity extends ItemEntityRead<Entity, IdClass, ItemEntity, ReferencedEntity>,
        ReferencedEntity extends Identifiable<ReferencedIdType>,
        ReferencedIdType
        > {

    public static final String COLLECTION_ID = "collectionId";

    protected abstract CollectionService<
            Entity,
            IdClass,
            ItemEntity,
            ReferencedEntity,
            ReferencedIdType,
            Dto
            > getService();



}