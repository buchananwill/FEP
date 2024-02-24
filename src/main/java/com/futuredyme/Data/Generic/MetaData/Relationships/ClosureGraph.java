package com.futuredyme.Data.Generic.MetaData.Relationships;

public interface ClosureGraph<N extends ClosureNodeWithGraph<N, C, G>, C extends ClosureWithGraph<N, C, G>, G extends ClosureGraph<N,C,G>> {

    ClosureNodeWithGraph<N, C, G> getRoot();

}
