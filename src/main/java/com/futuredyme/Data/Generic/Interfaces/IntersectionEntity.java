package com.futuredyme.Data.Generic.Interfaces;

import com.futuredyme.ServiceLayers.Dto.Interfaces.DtoWrapper;

public interface IntersectionEntity<
        C extends CollectionEntity<C, I, E, J, ? extends DtoWrapper<C, ?>>,
        I extends IntersectionEntity<C, I, E, J>,
        E extends Identifiable<J>,
        J
        > extends LongIdentifiable {

    C getCollectionEntity();

    E getElementEntity();
}
