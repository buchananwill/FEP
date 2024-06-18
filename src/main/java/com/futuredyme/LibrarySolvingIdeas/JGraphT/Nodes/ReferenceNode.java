package com.futuredyme.LibrarySolvingIdeas.JGraphT.Nodes;

public interface ReferenceNode<T, U, V, W> {

    void setReference(T reference);
    void setSecondReference(U reference);
    void setThirdReference(V reference);
    void setFourthReference(W reference);

    T getReference();
    U getSecondReference();
    V getThirdReference();
    W getFourthReference();
    ReferenceCount getReferenceCount();
    Integer getId();

}
