package com.futuredyme.Data.Generic.Interfaces;

import com.futuredyme.ServiceLayers.Dto.Interfaces.DtoWrapper;

public interface ItemEntity<
        C extends CollectionEntity<C, U, I, E>,
        U,
        I extends ItemEntity<C,U, I, E>,
        E
        > extends LongIdentifiable, IntersectionEntity<C, E> {


}
