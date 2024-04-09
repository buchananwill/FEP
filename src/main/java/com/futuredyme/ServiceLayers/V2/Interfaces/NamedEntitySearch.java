package com.futuredyme.ServiceLayers.V2.Interfaces;

import com.futuredyme.Dto.Interfaces.DtoWrapper;
import com.futuredyme.Entities.Interfaces.HasName;
import com.futuredyme.Entities.Interfaces.Nameable;
import com.futuredyme.Entities.Interfaces.SelfSerializing;

import java.util.List;

public interface NamedEntitySearch<
        Entity extends SelfSerializing<Entity, Dto, IdClass> & Nameable,
        Dto extends DtoWrapper<Entity, Dto, IdClass> & HasName,
        IdClass> {
    List<Entity> getEntitiesByNameLike(String typeNameLike);

    List<Dto> getDtoListByNameLike(String typeNameLike);
}
