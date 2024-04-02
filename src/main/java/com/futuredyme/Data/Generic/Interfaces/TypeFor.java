package com.futuredyme.Data.Generic.Interfaces;

import java.util.Collection;

public interface TypeFor<E extends EntityWithType<E,T>, T extends TypeFor<E,T>> extends Nameable, LongIdentifiable {

    Collection<E> getEntities();
}
