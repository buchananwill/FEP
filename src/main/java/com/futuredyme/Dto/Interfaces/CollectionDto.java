package com.futuredyme.Dto.Interfaces;

import com.fasterxml.jackson.annotation.JsonIgnore;

import java.util.List;
import java.util.Set;

public interface CollectionDto<ItemDto, IdTypeOfReferencedEntity> {

    @JsonIgnore
    List<ItemDto> getItemDtoList();

    @JsonIgnore
    Set<IdTypeOfReferencedEntity> getElementIdSet();

}
