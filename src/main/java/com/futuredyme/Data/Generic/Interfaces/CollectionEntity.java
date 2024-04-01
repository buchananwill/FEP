package com.futuredyme.Data.Generic.Interfaces;

import com.futuredyme.ServiceLayers.Dto.Interfaces.DtoWrapper;

import java.util.List;

public interface CollectionEntity<
        C extends CollectionEntity<C,U, I, E>,
        U,
        I extends ItemEntity<C, U, I, E>,
        E
        >
        extends Identifiable<U> {

    List<I> getIntersectionItems();
}
