package com.futuredyme.Data.Generic.Interfaces;

import java.util.List;

public interface CollectionDto<IdTypeOfReferencedEntity> {

    List<IdTypeOfReferencedEntity> getElementIdList();

}
