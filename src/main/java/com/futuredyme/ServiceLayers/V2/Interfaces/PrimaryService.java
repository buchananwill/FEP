package com.futuredyme.ServiceLayers.V2.Interfaces;

import com.futuredyme.Dto.Interfaces.DtoWrapper;
import com.futuredyme.Entities.Interfaces.SelfSerializing;

public interface PrimaryService<Entity extends SelfSerializing<Entity, Dto, IdClass>,
        Dto extends DtoWrapper<Entity, Dto, IdClass>,
        IdClass> extends BaseService<Entity, Dto, IdClass>{


}
