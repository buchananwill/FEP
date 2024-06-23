package com.futuredyme.LibrarySolvingIdeas.JGraphT.Nodes;

public interface BiPartiteNode<A, B> {

    boolean isTypeA();

    A getTypeAReference();
    B getTypeBReference();

}
