package com.futuredyme.Data.Generic.Physical.State;


public interface EntityState<E, S > {

    E getEntity();

    S getState();

}