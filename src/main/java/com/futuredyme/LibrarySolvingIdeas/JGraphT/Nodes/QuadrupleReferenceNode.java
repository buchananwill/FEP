package com.futuredyme.LibrarySolvingIdeas.JGraphT.Nodes;

import java.util.Objects;
import java.util.concurrent.atomic.AtomicInteger;

public class QuadrupleReferenceNode<T, U, V, W> implements ReferenceNode<T, U, V, W> {

    private static final AtomicInteger nodeIdCounter = new AtomicInteger();
    private final Integer id;
    private V thirdReference;
    private T reference;
    private U secondReference;
    private W fourthReference;

    public QuadrupleReferenceNode(T reference, U secondReference, V thirdReference, W fourthReference) {
        this.thirdReference = thirdReference;
        this.reference = reference;
        this.secondReference = secondReference;
        this.fourthReference = fourthReference;
        id = nodeIdCounter.incrementAndGet();
    }

    public QuadrupleReferenceNode() {
        id = nodeIdCounter.incrementAndGet();
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(id);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof QuadrupleReferenceNode<?, ?, ?, ?> that)) return false;
        return Objects.equals(id, that.id);
    }    @Override
    public void setReference(T reference) {
        this.reference = reference;
    }



    @Override
    public void setSecondReference(U reference) {
        this.secondReference = reference;
    }

    @Override
    public void setThirdReference(V reference) {
        this.thirdReference = reference;
    }

    @Override
    public void setFourthReference(W reference) {
        this.fourthReference = reference;
    }

    @Override
    public T getReference() {
        return reference;
    }

    @Override
    public U getSecondReference() {
        return secondReference;
    }

    public V getThirdReference() {
        return thirdReference;
    }

    @Override
    public W getFourthReference() {
        return fourthReference;
    }


    @Override
    public Integer getId() {
        return id;
    }

    @Override
    public ReferenceCount getReferenceCount() {
        return ReferenceCount.QUADRUPLE;
    }
}
