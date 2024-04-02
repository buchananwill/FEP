package com.futuredyme.Data.Generic.Interfaces;

public interface IntersectionEntityRead<T, U> {
    T getFirstType();

    U getSecondType();
}
