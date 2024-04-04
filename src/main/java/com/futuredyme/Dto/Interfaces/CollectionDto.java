package com.futuredyme.Dto.Interfaces;

import java.util.List;

public interface CollectionDto<IdTypeOfReferencedEntity> {

    List<IdTypeOfReferencedEntity> getElementIdList();

}
