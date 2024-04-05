package com.futuredyme.ServiceLayers.V2.Services;

import com.futuredyme.Dto.Interfaces.DtoWrapper;
import com.futuredyme.Entities.Interfaces.SelfSerializing;
import com.futuredyme.ServiceLayers.V2.Interfaces.CollectionService;

public abstract class AbstractCollectionService<
        Entity extends SelfSerializing<Entity, Dto, IdClass>,
        Dto extends DtoWrapper<Entity, Dto, IdClass>,
        IdClass, ItemEntity, ReferencedEntity> implements CollectionService<Entity, Dto, IdClass, ItemEntity, ReferencedEntity> {


}
