package com.futuredyme.Data.Generic.Physical.State;


import com.futuredyme.Data.Generic.Interfaces.LongIdentifiable;

public interface EntityState<E, S > extends LongIdentifiable {

    E getEntity();

    S getState();

    void setState(S updatedState);

}