package com.futuredyme.Dto.Interfaces;

import com.fasterxml.jackson.annotation.JsonIgnore;

import java.util.List;
import java.util.Set;

public interface CollectionDto<ItemDto, IdTypeOfReferencedEntity> {

    @JsonIgnore
    List<ItemDto> getItemDtoList();

    /**
     * This Set is used to determine whether to delete or create items.
     * If an item references an ID not found in this set, the ListEntityHandler deletes it when performing an update.
     * */
    @JsonIgnore
    Set<IdTypeOfReferencedEntity> getElementIdSet();

}
