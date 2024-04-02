package com.futuredyme.Data.Generic.Interfaces;

public interface EntityWithType<E extends EntityWithType<E,T>,T extends TypeFor<E,T>> {

    T getType();

    void setType(T type);

}
