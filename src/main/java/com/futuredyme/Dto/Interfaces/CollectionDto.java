package com.futuredyme.Dto.Interfaces;

import com.fasterxml.jackson.annotation.JsonIgnore;

import java.util.List;

public interface CollectionDto<IdTypeOfReferencedEntity> {

    @JsonIgnore
    List<IdTypeOfReferencedEntity> getElementIdList();

}
