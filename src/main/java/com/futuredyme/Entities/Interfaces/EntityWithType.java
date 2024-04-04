package com.futuredyme.Entities.Interfaces;

public interface EntityWithType<E extends EntityWithType<E,T>,T extends TypeFor<E,T>> {

    T getType();

    void setType(T type);

}
