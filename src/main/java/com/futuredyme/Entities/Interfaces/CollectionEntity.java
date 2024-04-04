package com.futuredyme.Entities.Interfaces;

import java.util.List;

public interface CollectionEntity<
        C extends CollectionEntity<C,U, I, E>,
        U,
        I extends ItemEntityRead<C, U, I, E>,
        E
        >
        extends Identifiable<U> {

    List<I> getIntersectionItems();
}
