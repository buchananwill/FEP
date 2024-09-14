package com.futuredyme.Entities.Interfaces;

public interface ItemEntityRead<
        C extends CollectionEntity<C, I, E, ?>,
        I extends ItemEntityRead<C, I, E>,
        E
        > extends LongIdentifiable, IntersectionEntityRead<C, E> {


}
