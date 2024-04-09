package com.futuredyme.ServiceLayers.V2.Services;

import com.futuredyme.Dto.Interfaces.DtoWrapper;
import com.futuredyme.Entities.Interfaces.HasName;
import com.futuredyme.Entities.Interfaces.Nameable;
import com.futuredyme.Entities.Interfaces.SelfSerializing;
import com.futuredyme.ServiceLayers.Repositories.Interface.NameSearchRepository;
import com.futuredyme.ServiceLayers.V2.Interfaces.NamedEntitySearch;

import java.util.List;


public class NameSearchHandler<Entity extends SelfSerializing<Entity, Dto, IdClass> & Nameable,
        Dto extends DtoWrapper<Entity, Dto, IdClass> & HasName,
        IdClass> implements NamedEntitySearch<Entity, Dto, IdClass> {

    private final NameSearchRepository<Entity, IdClass> nameSearchRepository;

    public NameSearchHandler(NameSearchRepository<Entity, IdClass> nameSearchRepository) {
        this.nameSearchRepository = nameSearchRepository;
    }


    @Override
    public List<Entity> getEntitiesByNameLike(String typeNameLike) {
        return nameSearchRepository.findByNameLikeIgnoreCase(String.format("%%%s%%", typeNameLike));

    }

    @Override
    public List<Dto> getDtoListByNameLike(String typeNameLike) {
        return getEntitiesByNameLike(typeNameLike).stream().map(Entity::convertToDto).toList();
    }

}
