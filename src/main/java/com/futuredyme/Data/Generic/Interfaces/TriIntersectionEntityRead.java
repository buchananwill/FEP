package com.futuredyme.Data.Generic.Interfaces;

public interface TriIntersectionEntityRead<A, B, C> extends IntersectionEntityRead<A, B>{

    C getEntityC();
}
