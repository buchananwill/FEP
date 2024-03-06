package com.futuredyme.Data.Generic.Interfaces;

import com.futuredyme.ServiceLayers.Dto.Interfaces.DtoWrapper;

import java.util.List;

public interface CollectionEntity<
        C extends CollectionEntity<C, I, E, J, D>,
        I extends IntersectionEntity<C, I, E, J>,
        E extends Identifiable<J>,
        J,
        D extends DtoWrapper<C, D>>
        extends LongIdentifiable,
        SelfSerializing<C, D>,
        Nameable {

    List<I> getIntersectionItems();
}
