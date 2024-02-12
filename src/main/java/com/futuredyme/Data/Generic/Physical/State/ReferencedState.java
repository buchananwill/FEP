package com.futuredyme.Data.Generic.Physical.State;

public interface ReferencedState<E, S> extends EntityState<E, S> {

    E getReference();

}
