package com.futuredyme.Data.Generic.Interfaces;

public interface ItemEntityRead<
        C extends CollectionEntity<C, U, I, E>,
        U,
        I extends ItemEntityRead<C,U, I, E>,
        E
        > extends LongIdentifiable, IntersectionEntityRead<C, E> {


}
