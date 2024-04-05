package com.futuredyme.ServiceLayers.Controllers.V2;

import com.futuredyme.Dto.Interfaces.DtoWrapper;
import com.futuredyme.Entities.Interfaces.SelfSerializing;

public interface CollectionService<
        Entity extends SelfSerializing<Entity, Dto, IdClass>,
        Dto extends DtoWrapper<Entity, Dto, IdClass>,
        IdClass, ItemEntity, ReferencedEntity>
        extends BaseService<Entity, Dto, IdClass> {
}
