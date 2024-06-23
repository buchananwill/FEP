package com.futuredyme.LibrarySolvingIdeas.JGraphT.Nodes;

public class GenericBiPartiteNode<A, B> implements BiPartiteNode<A, B> {

    private final A dataTypeA;
    private final B dataTypeB;

    public GenericBiPartiteNode(A dataTypeA, B dataTypeB) {
        if ((dataTypeA == null && dataTypeB == null) || (dataTypeA != null && dataTypeB != null))
            throw new IllegalArgumentException("Exactly one non-null data field must be supplied.");
        this.dataTypeA = dataTypeA;
        this.dataTypeB = dataTypeB;
    }

    @Override
    public boolean isTypeA() {
        return dataTypeA != null;
    }

    @Override
    public A getTypeAReference() {
        return dataTypeA;
    }

    @Override
    public B getTypeBReference() {
        return dataTypeB;
    }
}
