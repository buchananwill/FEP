package com.futuredyme.Data.Generic.Interfaces;

public interface TriIntersectionDto<A, B, C> extends IntersectionDto<A, B> {
    C getIdEntityC();
}
